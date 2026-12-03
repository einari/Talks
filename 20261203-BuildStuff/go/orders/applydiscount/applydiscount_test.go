package applydiscount

import (
	"testing"

	"shop/orders/orderstate"
	"shop/sample"
)

// Scenario B (command side): given an order has been placed and is eligible, when a discount is applied, then DiscountApplied is recorded with the percentage and the amount.
func TestAnEligibleOrderGetsItsDiscountRecorded(t *testing.T) {
	order := orderstate.After(sample.Placed)

	event, refusal := ApplyDiscount{OrderID: sample.OrderID}.Decide(order)

	if refusal != nil {
		t.Fatalf("refused: %s", refusal.Message)
	}
	if event.Percentage != 10 || event.Amount != sample.Discount {
		t.Fatalf("got %+v", event)
	}
}

// An order below the threshold is refused.
func TestAnOrderBelowTheThresholdIsRefused(t *testing.T) {
	order := orderstate.After(sample.PlacedBelowThreshold)

	_, refusal := ApplyDiscount{OrderID: sample.OrderID}.Decide(order)

	if refusal == nil || refusal.Message != "Orders below 100 are not eligible for a discount." {
		t.Fatalf("want refusal %q, got %v", "Orders below 100 are not eligible for a discount.", refusal)
	}
}

// History decides: an order that already has a discount is refused.
func TestHistoryDecidesAnOrderThatAlreadyHasADiscountIsRefused(t *testing.T) {
	order := orderstate.After(sample.Placed, sample.Discounted)

	_, refusal := ApplyDiscount{OrderID: sample.OrderID}.Decide(order)

	if refusal == nil || refusal.Message != "The order already has a discount." {
		t.Fatalf("want refusal %q, got %v", "The order already has a discount.", refusal)
	}
}
