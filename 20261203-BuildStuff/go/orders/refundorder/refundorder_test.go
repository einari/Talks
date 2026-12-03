package refundorder

import (
	"testing"

	"shop/orders/orderstate"
	"shop/sample"
)

// Scenario E (command side): given an order has been paid and not refunded, when a refund is issued, then OrderRefunded is recorded for the amount that was paid.
func TestRefundingAPaidOrderRecordsOrderRefundedForWhatWasPaid(t *testing.T) {
	order := orderstate.After(sample.Placed, sample.Discounted, sample.Paid)

	event, refusal := RefundOrder{OrderID: sample.OrderID, Reason: sample.RefundReason}.Decide(order)

	if refusal != nil {
		t.Fatalf("refused: %s", refusal.Message)
	}
	if event.Amount != sample.AmountDue || event.Reason != sample.RefundReason {
		t.Fatalf("got %+v", event)
	}
}

// An order cannot be refunded twice.
func TestAnOrderCannotBeRefundedTwice(t *testing.T) {
	order := orderstate.After(sample.Placed, sample.Discounted, sample.Paid, sample.Refunded)

	_, refusal := RefundOrder{OrderID: sample.OrderID, Reason: sample.RefundReason}.Decide(order)

	if refusal == nil || refusal.Message != "The order has already been refunded." {
		t.Fatalf("want refusal %q, got %v", "The order has already been refunded.", refusal)
	}
}
