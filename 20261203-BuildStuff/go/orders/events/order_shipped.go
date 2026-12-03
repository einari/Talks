package events

// OrderShipped: The fact: the order left the warehouse.
type OrderShipped struct {
	TrackingNumber string `json:"trackingNumber"`
}
