package shiporder

import (
	"testing"

	"shop/orders/orderstate"
	"shop/sample"
)

// Scenario D (command side): given an order has been paid, when the order is shipped, then OrderShipped is recorded.
func TestShippingAPaidOrderRecordsOrderShipped(t *testing.T) {
	order := orderstate.After(sample.Placed, sample.Discounted, sample.Paid)

	event, refusal := ShipOrder{OrderID: sample.OrderID, TrackingNumber: sample.TrackingNumber}.Decide(order)

	if refusal != nil {
		t.Fatalf("refused: %s", refusal.Message)
	}
	if event.TrackingNumber != sample.TrackingNumber {
		t.Fatalf("got %+v", event)
	}
}

// An order that has not been paid cannot ship.
func TestAnOrderThatHasNotBeenPaidCannotShip(t *testing.T) {
	order := orderstate.After(sample.Placed)

	_, refusal := ShipOrder{OrderID: sample.OrderID, TrackingNumber: sample.TrackingNumber}.Decide(order)

	if refusal == nil || refusal.Message != "An order must be paid before it is shipped." {
		t.Fatalf("want refusal %q, got %v", "An order must be paid before it is shipped.", refusal)
	}
}
