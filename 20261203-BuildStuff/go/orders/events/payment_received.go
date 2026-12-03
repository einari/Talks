package events

import "shop/concepts"

// PaymentReceived: The fact: money arrived for an order.
type PaymentReceived struct {
	Amount concepts.Money `json:"amount"`
}
