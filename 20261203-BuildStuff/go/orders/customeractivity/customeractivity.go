// Package customeractivity is a different view of the same facts: one row per customer instead of one per order.
// Its projection is written with the fluent builder, because it re-keys OrderPlaced by the customer.
package customeractivity

import (
	"context"
	"sort"
	"time"

	arc "github.com/cratis/arc.go"
	"github.com/cratis/arc.go/queries"
	chronicle "github.com/cratis/chronicle.go"
	p "github.com/cratis/chronicle.go/projections"
	"github.com/cratis/chronicle.go/readmodels"

	"shop/concepts"
	"shop/orders/events"
	"shop/orders/storeaccess"
)

// CustomerActivity says how active a customer is.
type CustomerActivity struct {
	ID           string         `json:"id" chronicle:"key"`
	OrdersPlaced int32          `json:"ordersPlaced"`
	TotalOrdered concepts.Money `json:"totalOrdered"`
	LastOrderAt  time.Time      `json:"lastOrderAt"`
}

// Model is the registered read model.
var Model readmodels.Model[CustomerActivity]

// Register declares the projection with the fluent builder. The same facts, declared in code instead of tags:
// reach for it when the mapping needs more than a tag can say — here, a key taken from the event payload.
func Register(registry *chronicle.Registry, types events.Types) error {
	var err error
	Model, err = chronicle.RegisterReadModel[CustomerActivity](registry)
	if err != nil {
		return err
	}
	builder := p.NewBuilder("customer-activity", Model)
	p.From(builder, types.OrderPlaced, func(from *p.FromBuilder[CustomerActivity, events.OrderPlaced]) {
		p.Increment(from, p.Path[CustomerActivity, int32]("ordersPlaced"))
		p.Add(from, p.Path[CustomerActivity, concepts.Money]("totalOrdered"), p.Path[events.OrderPlaced, concepts.Money]("total"))
		p.Context(from, p.Path[CustomerActivity, time.Time]("lastOrderAt"), "occurred")
	}, p.UsingKey(p.Path[events.OrderPlaced, concepts.CustomerID]("customerId")))
	declaration, err := builder.Build()
	if err != nil {
		return err
	}
	return registry.AddProjection(declaration)
}

// RegisterQueries exposes /api/orders/all-customers, biggest spenders first.
func RegisterQueries(builder *arc.Builder, store storeaccess.Store) error {
	return queries.Register[CustomerActivity](builder, "AllCustomers", queries.Function(func(ctx context.Context, _ queries.NoArguments) ([]CustomerActivity, error) {
		s, err := store(ctx)
		if err != nil {
			return nil, err
		}
		all, err := readmodels.For(s.ReadModels(), Model).GetAll(ctx, nil)
		if err != nil {
			return nil, err
		}
		customers := make([]CustomerActivity, 0, len(all.Instances))
		for _, instance := range all.Instances {
			customers = append(customers, instance.Value)
		}
		sort.Slice(customers, func(i, j int) bool { return customers[i].TotalOrdered > customers[j].TotalOrdered })
		return customers, nil
	}), queries.WithPath[queries.NoArguments]("/api/orders/all-customers"))
}
