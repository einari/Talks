package events

import "shop/concepts"

// OrderRefunded: The fact: the money paid for an order went back to the customer.
type OrderRefunded struct {
	Amount concepts.Money `json:"amount"`
	Reason string         `json:"reason"`
}
