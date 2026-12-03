// Package shiporder is the slice that ships a paid order.
package shiporder

import (
	"context"

	arc "github.com/cratis/arc.go"
	"github.com/cratis/arc.go/commands"
	"github.com/cratis/arc.go/validation"

	"shop/concepts"
	"shop/orders/events"
	"shop/orders/orderstate"
)

// ShipOrder is the intent: ship a paid order.
type ShipOrder struct {
	OrderID        concepts.OrderID `json:"orderId" arc:"key" validate:"required"`
	TrackingNumber string           `json:"trackingNumber" validate:"required"`
}

// Handle loads the order's history, decides against it and stages the resulting fact.
// The commit is guarded: if anything was recorded for the order since it was read, nothing is appended.
func handle(ctx context.Context, inv *commands.Invocation, c ShipOrder) (commands.NoResponse, error) {
	order, err := orderstate.Orders.Get(ctx, inv)
	if err != nil {
		return commands.NoResponse{}, err
	}
	event, refusal := c.Decide(order.State)
	if refusal != nil {
		return commands.NoResponse{}, order.Failed(refusal.Message, validation.Error)
	}
	return commands.NoResponse{}, order.Apply(ctx, event)
}

// Register exposes the command at /api/orders/ship-order.
func Register(builder *arc.Builder) error {
	return commands.Register[ShipOrder](builder,
		commands.Invoke(handle),
		commands.WithNoResponse[ShipOrder](),
		commands.WithPath[ShipOrder]("/api/orders/ship-order"))
}

// Decide is the decision, against the order's history. It is pure, so a spec needs no kernel.
func (c ShipOrder) Decide(order orderstate.State) (events.OrderShipped, *orderstate.Refusal) {
	switch order.Status {
	case concepts.NotPlaced:
		return events.OrderShipped{}, orderstate.Refuse("The order does not exist.")
	case concepts.Placed:
		return events.OrderShipped{}, orderstate.Refuse("An order must be paid before it is shipped.")
	case concepts.Shipped:
		return events.OrderShipped{}, orderstate.Refuse("The order has already been shipped.")
	case concepts.Refunded:
		return events.OrderShipped{}, orderstate.Refuse("A refunded order cannot be shipped.")
	}
	return events.OrderShipped{TrackingNumber: c.TrackingNumber}, nil
}
