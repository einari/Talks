// Package notifyshipment is the reactor slice: an effect that follows a fact.
// Projections fold and can be rebuilt as often as we like, so they must not send email;
// a reactor acts, and OnceOnly keeps a replay of history from telling the customer twice.
package notifyshipment

import (
	"context"
	"log"

	chronicle "github.com/cratis/chronicle.go"
	cevents "github.com/cratis/chronicle.go/events"
	"github.com/cratis/chronicle.go/reactors"

	"shop/concepts"
	"shop/orders/events"
)

// Notices is the outside world the reactor talks to. The demo only logs; a real one would send an email.
type Notices interface {
	// Send tells a customer their order is on its way.
	Send(ctx context.Context, customer concepts.CustomerID, order concepts.OrderID, trackingNumber string) error
}

// LoggedNotices writes the notice to the log instead of sending it.
type LoggedNotices struct{}

// Send logs the notice.
func (LoggedNotices) Send(_ context.Context, customer concepts.CustomerID, order concepts.OrderID, trackingNumber string) error {
	log.Printf("Shipment notice to customer %s: order %s is on its way, tracking %s", customer, order, trackingNumber)
	return nil
}

// CustomerOf finds who placed an order. The facts of a shipment do not say; the order read model does.
type CustomerOf func(ctx context.Context, order concepts.OrderID) (concepts.CustomerID, error)

// ShipmentNotice reacts to OrderShipped.
type ShipmentNotice struct {
	Notices    Notices
	CustomerOf CustomerOf
}

// Shipped is discovered by its event parameter, not by its name.
func (r *ShipmentNotice) Shipped(ctx context.Context, shipped events.OrderShipped, c cevents.Context) error {
	order := concepts.OrderID(c.SourceID)
	customer, err := r.CustomerOf(ctx, order)
	if err != nil {
		return err
	}
	return r.Notices.Send(ctx, customer, order, shipped.TrackingNumber)
}

// Register admits the reactor. OnceOnly stops the kernel replaying it when a read model is rebuilt.
func Register(registry *chronicle.Registry, reactor *ShipmentNotice) error {
	return chronicle.RegisterReactor[*ShipmentNotice](registry,
		func() *ShipmentNotice { return reactor },
		reactors.WithID("shipment-notice"), reactors.OnceOnly())
}
