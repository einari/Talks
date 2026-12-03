package events

import (
	chronicle "github.com/cratis/chronicle.go"
	cevents "github.com/cratis/chronicle.go/events"
)

// Types are the registered handles of every fact. An event type is registered with Chronicle exactly once,
// so the composition root registers them all and hands the handles to the slices that need them.
type Types struct {
	OrderPlaced     cevents.Type[OrderPlaced]
	DiscountApplied cevents.Type[DiscountApplied]
	PaymentReceived cevents.Type[PaymentReceived]
	OrderShipped    cevents.Type[OrderShipped]
	OrderRefunded   cevents.Type[OrderRefunded]
}

// Register registers every fact with Chronicle.
func Register(registry *chronicle.Registry) (Types, error) {
	var types Types
	var err error
	if types.OrderPlaced, err = chronicle.RegisterEvent[OrderPlaced](registry); err != nil {
		return types, err
	}
	if types.DiscountApplied, err = chronicle.RegisterEvent[DiscountApplied](registry); err != nil {
		return types, err
	}
	if types.PaymentReceived, err = chronicle.RegisterEvent[PaymentReceived](registry); err != nil {
		return types, err
	}
	if types.OrderShipped, err = chronicle.RegisterEvent[OrderShipped](registry); err != nil {
		return types, err
	}
	if types.OrderRefunded, err = chronicle.RegisterEvent[OrderRefunded](registry); err != nil {
		return types, err
	}
	return types, nil
}
