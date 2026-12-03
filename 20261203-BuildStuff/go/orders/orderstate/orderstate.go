// Package orderstate is the decision model: what the state-changing slices need to know to accept or refuse a command.
// It is folded from the order's own history, and Chronicle guards the append so a competing write
// cannot slip in between reading the history and deciding.
package orderstate

import (
	integration "github.com/cratis/arc.go/integrations/chronicle"

	"shop/concepts"
	"shop/orders/events"
)

// State is the order as the decisions see it. It is plain data: easy to build in a spec.
type State struct {
	Status      concepts.Status
	Subtotal    concepts.Money
	HasDiscount bool
	AmountDue   concepts.Money
}

// Exists reports whether the order has been placed.
func (s State) Exists() bool { return s.Status != concepts.NotPlaced }

func (s *State) placed(e events.OrderPlaced) {
	*s = State{Status: concepts.Placed, Subtotal: e.Total, AmountDue: e.Total}
}

func (s *State) discounted(e events.DiscountApplied) {
	s.HasDiscount = true
	s.AmountDue = s.AmountDue.Minus(e.Amount)
}

func (s *State) paid(events.PaymentReceived)   { s.Status = concepts.Paid }
func (s *State) shipped(events.OrderShipped)   { s.Status = concepts.Shipped }
func (s *State) refunded(events.OrderRefunded) { s.Status = concepts.Refunded }

// After folds a history into a state. The aggregate below does the same with the events Chronicle loads.
func After(history ...any) State {
	var s State
	for _, event := range history {
		switch e := event.(type) {
		case events.OrderPlaced:
			s.placed(e)
		case events.DiscountApplied:
			s.discounted(e)
		case events.PaymentReceived:
			s.paid(e)
		case events.OrderShipped:
			s.shipped(e)
		case events.OrderRefunded:
			s.refunded(e)
		}
	}
	return s
}

// Refusal is a business rule saying no. Nothing is recorded and the caller learns why.
type Refusal struct{ Message string }

// Refuse builds a refusal.
func Refuse(message string) *Refusal { return &Refusal{Message: message} }

// Order is the aggregate: the state, plus the root that stages events and guards the commit.
type Order struct {
	*integration.AggregateRoot
	State
}

// Orders resolves an order from the command key, loading its history once per command.
var Orders = mustDefine(integration.DefineAggregate(
	func(root *integration.AggregateRoot) *Order { return &Order{AggregateRoot: root} },
	integration.OnAggregateEvent(func(o *Order, e events.OrderPlaced) error { o.placed(e); return nil }),
	integration.OnAggregateEvent(func(o *Order, e events.DiscountApplied) error { o.discounted(e); return nil }),
	integration.OnAggregateEvent(func(o *Order, e events.PaymentReceived) error { o.paid(e); return nil }),
	integration.OnAggregateEvent(func(o *Order, e events.OrderShipped) error { o.shipped(e); return nil }),
	integration.OnAggregateEvent(func(o *Order, e events.OrderRefunded) error { o.refunded(e); return nil }),
))

func mustDefine[T any](value T, err error) T {
	if err != nil {
		panic(err)
	}
	return value
}
