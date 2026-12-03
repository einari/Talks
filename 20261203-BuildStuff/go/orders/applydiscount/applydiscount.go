// Package applydiscount is the slice that gives an order its discount.
package applydiscount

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

// DiscountPolicy is the business rule that changes over time. Today: 10% for orders of 100 or more.
// Change it tomorrow and old orders keep what they were granted, because the event stored the outcome.
var DiscountPolicy = struct {
	EligibleFrom concepts.Money
	Percentage   float64
}{EligibleFrom: 100, Percentage: 10}

// ApplyDiscount is the intent: give this order its discount.
type ApplyDiscount struct {
	OrderID concepts.OrderID `json:"orderId" arc:"key" validate:"required"`
}

// Handle loads the order's history, decides against it and stages the resulting fact.
// The commit is guarded: if anything was recorded for the order since it was read, nothing is appended.
func handle(ctx context.Context, inv *commands.Invocation, c ApplyDiscount) (commands.NoResponse, error) {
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

// Register exposes the command at /api/orders/apply-discount.
func Register(builder *arc.Builder) error {
	return commands.Register[ApplyDiscount](builder,
		commands.Invoke(handle),
		commands.WithNoResponse[ApplyDiscount](),
		commands.WithPath[ApplyDiscount]("/api/orders/apply-discount"))
}

// Decide is the decision, against the order's history. It is pure, so a spec needs no kernel.
func (ApplyDiscount) Decide(order orderstate.State) (events.DiscountApplied, *orderstate.Refusal) {
	switch {
	case !order.Exists():
		return events.DiscountApplied{}, orderstate.Refuse("The order does not exist.")
	case order.Status != concepts.Placed:
		return events.DiscountApplied{}, orderstate.Refuse("Only an order that has not been paid can be discounted.")
	case order.HasDiscount:
		return events.DiscountApplied{}, orderstate.Refuse("The order already has a discount.")
	case order.Subtotal < DiscountPolicy.EligibleFrom:
		return events.DiscountApplied{}, orderstate.Refuse(fmt.Sprintf("Orders below %v are not eligible for a discount.", float64(DiscountPolicy.EligibleFrom)))
	}
	return events.DiscountApplied{Percentage: DiscountPolicy.Percentage, Amount: order.Subtotal.Percent(DiscountPolicy.Percentage)}, nil
}
