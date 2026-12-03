package receivepayment

import (
	"testing"

	"shop/orders/orderstate"
	"shop/sample"
)

// Scenario C (command side): given an order with an outstanding amount (after its discount), when payment is received, then PaymentReceived is recorded.
func TestPayingTheOutstandingAmountRecordsPaymentReceived(t *testing.T) {
	order := orderstate.After(sample.Placed, sample.Discounted)

	event, refusal := ReceivePayment{OrderID: sample.OrderID, Amount: sample.AmountDue}.Decide(order)

	if refusal != nil {
		t.Fatalf("refused: %s", refusal.Message)
	}
	if event.Amount != sample.AmountDue {
		t.Fatalf("got %+v", event)
	}
}

// The discount is part of the history, so paying the undiscounted total is refused.
func TestPayingTheUndiscountedTotalIsRefused(t *testing.T) {
	order := orderstate.After(sample.Placed, sample.Discounted)

	_, refusal := ReceivePayment{OrderID: sample.OrderID, Amount: sample.Subtotal}.Decide(order)

	if refusal == nil || refusal.Message != "Payment must be exactly the outstanding amount, 102.60." {
		t.Fatalf("want refusal %q, got %v", "Payment must be exactly the outstanding amount, 102.60.", refusal)
	}
}
