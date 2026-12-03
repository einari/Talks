// Package receivepayment is the slice that receives payment for an order.
package receivepayment

import (
	"context"
	"fmt"

	arc "github.com/cratis/arc.go"
	"github.com/cratis/arc.go/commands"
	"github.com/cratis/arc.go/validation"

	"shop/concepts"
	"shop/orders/events"
	"shop/orders/orderstate"
)

// ReceivePayment is the intent: the customer paid. The demo only accepts the exact outstanding amount.
type ReceivePayment struct {
	OrderID concepts.OrderID `json:"orderId" arc:"key" validate:"required"`
	Amount  concepts.Money   `json:"amount"`
}

// Handle loads the order's history, decides against it and stages the resulting fact.
// The commit is guarded: if anything was recorded for the order since it was read, nothing is appended.
func handle(ctx context.Context, inv *commands.Invocation, c ReceivePayment) (commands.NoResponse, error) {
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

// Register exposes the command at /api/orders/receive-payment.
func Register(builder *arc.Builder) error {
	return commands.Register[ReceivePayment](builder,
		commands.Invoke(handle),
		commands.WithNoResponse[ReceivePayment](),
		commands.WithPath[ReceivePayment]("/api/orders/receive-payment"))
}

// Decide is the decision, against the order's history. It is pure, so a spec needs no kernel.
func (c ReceivePayment) Decide(order orderstate.State) (events.PaymentReceived, *orderstate.Refusal) {
	switch {
	case !order.Exists():
		return events.PaymentReceived{}, orderstate.Refuse("The order does not exist.")
	case order.Status != concepts.Placed:
		return events.PaymentReceived{}, orderstate.Refuse("The order has already been paid.")
	case c.Amount != order.AmountDue:
		return events.PaymentReceived{}, orderstate.Refuse(fmt.Sprintf("Payment must be exactly the outstanding amount, %.2f.", float64(order.AmountDue)))
	}
	return events.PaymentReceived{Amount: c.Amount}, nil
}
