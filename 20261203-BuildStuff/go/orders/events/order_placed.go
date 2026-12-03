package events

import "shop/concepts"

// OrderPlaced: The fact: an order was placed. The order id is the event source id and the time is the event's occurrence time.
type OrderPlaced struct {
	CustomerID concepts.CustomerID  `json:"customerId"`
	Lines      []concepts.OrderLine `json:"lines"`
	Total      concepts.Money       `json:"total"`
}
