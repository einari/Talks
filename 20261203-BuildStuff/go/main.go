// Command shop runs the order demo: Arc serves the commands and queries, Chronicle keeps the facts.
package main

import (
	"context"
	"log"
	"os"
	"os/signal"
	"time"

	"shop/app"
)

func main() {
	ctx, stop := signal.NotifyContext(context.Background(), os.Interrupt)
	defer stop()

	shop, err := app.New(app.Options{
		ConnectionString: env("CHRONICLE_CONNECTION_STRING", "chronicle://chronicle-dev-client:chronicle-dev-secret@localhost:35100"),
		Store:            "TimelineDemoGo",
	})
	if err != nil {
		log.Fatal(err)
	}
	if err := shop.Start(ctx); err != nil {
		log.Fatal(err)
	}
	defer func() {
		closing, cancel := context.WithTimeout(context.WithoutCancel(ctx), 10*time.Second)
		defer cancel()
		if err := shop.Close(closing); err != nil {
			log.Print(err)
		}
	}()

	address := env("ADDRESS", "127.0.0.1:5500")
	log.Printf("Shop listening on http://%s", address)
	if err := shop.App.Run(ctx, address); err != nil {
		log.Fatal(err)
	}
}

func env(name, fallback string) string {
	if value := os.Getenv(name); value != "" {
		return value
	}
	return fallback
}
