package events

import "shop/concepts"

// DiscountApplied: The fact: a discount was granted. It records the decision (percentage and amount), not the rule that produced it.
type DiscountApplied struct {
	Percentage float64        `json:"percentage"`
	Amount     concepts.Money `json:"amount"`
}
