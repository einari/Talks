// Package refundorder is the slice that refunds a paid order.
package refundorder

import (
	"context"

	arc "github.com/cratis/arc.go"
	"github.com/cratis/arc.go/commands"
	"github.com/cratis/arc.go/validation"

	"shop/concepts"
	"shop/orders/events"
	"shop/orders/orderstate"
)

// RefundOrder is the intent: refund a paid order, once. What was paid — after any discount — is what is returned.
type RefundOrder struct {
	OrderID concepts.OrderID `json:"orderId" arc:"key" validate:"required"`
	Reason  string           `json:"reason" validate:"required"`
}

// Handle loads the order's history, decides against it and stages the resulting fact.
// The commit is guarded: if anything was recorded for the order since it was read, nothing is appended.
func handle(ctx context.Context, inv *commands.Invocation, c RefundOrder) (commands.NoResponse, error) {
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

// Register exposes the command at /api/orders/refund-order.
func Register(builder *arc.Builder) error {
	return commands.Register[RefundOrder](builder,
		commands.Invoke(handle),
		commands.WithNoResponse[RefundOrder](),
		commands.WithPath[RefundOrder]("/api/orders/refund-order"))
}

// Decide is the decision, against the order's history. It is pure, so a spec needs no kernel.
func (c RefundOrder) Decide(order orderstate.State) (events.OrderRefunded, *orderstate.Refusal) {
	switch order.Status {
	case concepts.NotPlaced:
		return events.OrderRefunded{}, orderstate.Refuse("The order does not exist.")
	case concepts.Placed:
		return events.OrderRefunded{}, orderstate.Refuse("An order that has not been paid cannot be refunded.")
	case concepts.Refunded:
		return events.OrderRefunded{}, orderstate.Refuse("The order has already been refunded.")
	}
	return events.OrderRefunded{Amount: order.AmountDue, Reason: c.Reason}, nil
}
