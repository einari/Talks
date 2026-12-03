// Package placeorder is the slice that accepts an order.
package placeorder

import (
	"context"

	arc "github.com/cratis/arc.go"
	"github.com/cratis/arc.go/commands"
	"github.com/cratis/arc.go/validation"

	"shop/concepts"
	"shop/orders/events"
	"shop/orders/orderstate"
)

// PlaceOrder is the intent: a customer wants to place an order.
type PlaceOrder struct {
	OrderID    concepts.OrderID     `json:"orderId" arc:"key" validate:"required"`
	CustomerID concepts.CustomerID  `json:"customerId" validate:"required"`
	Lines      []concepts.OrderLine `json:"lines"`
}

// Decide is the decision: what happened. It is pure, so a spec needs no kernel.
func (c PlaceOrder) Decide(order orderstate.State) (events.OrderPlaced, *orderstate.Refusal) {
	if order.Exists() {
		return events.OrderPlaced{}, orderstate.Refuse("The order has already been placed.")
	}
	total := concepts.Money(0)
	for _, line := range c.Lines {
		total = total.Plus(line.LineTotal())
	}
	return events.OrderPlaced{CustomerID: c.CustomerID, Lines: c.Lines, Total: total}, nil
}

// handle records the decision on the order's own timeline: the same aggregate every other slice decides against.
func handle(ctx context.Context, inv *commands.Invocation, c PlaceOrder) (commands.NoResponse, error) {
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

// Validate runs before the handler does.
func Validate(_ context.Context, c PlaceOrder) ([]validation.Result, error) {
	var results []validation.Result
	if len(c.Lines) == 0 {
		results = append(results, validation.Result{Severity: validation.Error, Message: "An order needs at least one item.", Members: []string{"lines"}})
	}
	for _, line := range c.Lines {
		if line.Quantity < 1 {
			results = append(results, validation.Result{Severity: validation.Error, Message: "Quantity must be at least one.", Members: []string{"lines"}})
			break
		}
	}
	for _, line := range c.Lines {
		if line.UnitPrice <= 0 {
			results = append(results, validation.Result{Severity: validation.Error, Message: "Unit price must be greater than zero.", Members: []string{"lines"}})
			break
		}
	}
	return results, nil
}

// Register exposes the command at /api/orders/place-order.
func Register(builder *arc.Builder) error {
	return commands.Register[PlaceOrder](builder,
		commands.Invoke(handle),
		commands.WithNoResponse[PlaceOrder](),
		commands.WithValidator[PlaceOrder](validation.ValidatorFunc[PlaceOrder](Validate)),
		commands.WithPath[PlaceOrder]("/api/orders/place-order"))
}
