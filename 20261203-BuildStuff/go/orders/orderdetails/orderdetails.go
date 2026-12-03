// Package orderdetails is the read slice that answers "what is the state of this order?".
// The read model is a declarative, model-bound projection: the mapping lives in tags on the fields it fills.
package orderdetails

import (
	"context"
	"time"

	arc "github.com/cratis/arc.go"
	"github.com/cratis/arc.go/queries"
	chronicle "github.com/cratis/chronicle.go"
	"github.com/cratis/chronicle.go/projections"
	"github.com/cratis/chronicle.go/readmodels"

	"shop/concepts"
	"shop/orders/events"
	"shop/orders/storeaccess"
)

// OrderReadModel is a derived view of an order, rebuilt from its facts whenever the projection changes.
// Each tag says which event contributes which property. Nothing here decides anything.
type OrderReadModel struct {
	ID              string               `json:"id" chronicle:"key"`
	CustomerID      concepts.CustomerID  `json:"customerId"`
	Lines           []concepts.OrderLine `json:"lines"`
	Subtotal        concepts.Money       `json:"subtotal" chronicle:"set(OrderPlaced,from=total)"`
	Discount        concepts.Money       `json:"discount" chronicle:"set(DiscountApplied,from=amount)"`
	Total           concepts.Money       `json:"total" chronicle:"subtract(DiscountApplied,from=amount)"`
	AmountPaid      concepts.Money       `json:"amountPaid" chronicle:"add(PaymentReceived,from=amount)"`
	AmountRefunded  concepts.Money       `json:"amountRefunded" chronicle:"add(OrderRefunded,from=amount)"`
	Status          concepts.Status      `json:"status" chronicle:"value(OrderPlaced,value=\"Placed\");value(PaymentReceived,value=\"Paid\");value(OrderShipped,value=\"Shipped\");value(OrderRefunded,value=\"Refunded\")"`
	FinancialStatus string               `json:"financialStatus" chronicle:"value(OrderPlaced,value=\"Unpaid\");value(PaymentReceived,value=\"Paid\");value(OrderRefunded,value=\"Refunded\")"`
	PlacedAt        time.Time            `json:"placedAt" chronicle:"context(OrderPlaced,from=occurred)"`
	TrackingNumber  string               `json:"trackingNumber"`
	ShippedAt       *time.Time           `json:"shippedAt,omitempty" chronicle:"context(OrderShipped,from=occurred)"`
}

// Model is the registered read model; the queries and the specs read through it.
var Model readmodels.Model[OrderReadModel]

// Register tells Chronicle about the facts, the read model and the projection that connects them.
func Register(registry *chronicle.Registry, types events.Types) error {
	var err error
	Model, err = chronicle.RegisterReadModel[OrderReadModel](registry)
	if err != nil {
		return err
	}
	return registry.AddProjection(projections.ModelBound(Model,
		projections.WithIdentifier("order-details"),
		projections.FromEvent(types.OrderPlaced),
		projections.FromEvent(types.DiscountApplied),
		projections.FromEvent(types.PaymentReceived),
		projections.FromEvent(types.OrderShipped),
		projections.FromEvent(types.OrderRefunded)))
}

// ByID is the query argument for one order.
type ByID struct {
	ID string `json:"id"`
}

// RegisterQueries exposes /api/orders/order-by-id and /api/orders/all-orders.
func RegisterQueries(builder *arc.Builder, store storeaccess.Store) error {
	if err := queries.Register[OrderReadModel](builder, "OrderById", queries.Function(func(ctx context.Context, args ByID) (OrderReadModel, error) {
		s, err := store(ctx)
		if err != nil {
			return OrderReadModel{}, err
		}
		instance, err := readmodels.For(s.ReadModels(), Model).Get(ctx, readmodels.Key(args.ID))
		if err != nil {
			return OrderReadModel{}, err
		}
		return instance.Value, nil
	}), queries.WithPath[ByID]("/api/orders/order-by-id")); err != nil {
		return err
	}
	return queries.Register[OrderReadModel](builder, "AllOrders", queries.Function(func(ctx context.Context, _ queries.NoArguments) ([]OrderReadModel, error) {
		s, err := store(ctx)
		if err != nil {
			return nil, err
		}
		all, err := readmodels.For(s.ReadModels(), Model).GetAll(ctx, nil)
		if err != nil {
			return nil, err
		}
		orders := make([]OrderReadModel, 0, len(all.Instances))
		for _, instance := range all.Instances {
			orders = append(orders, instance.Value)
		}
		return orders, nil
	}), queries.WithPath[queries.NoArguments]("/api/orders/all-orders"))
}
