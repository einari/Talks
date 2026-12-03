package placeorder

import (
	"context"
	"testing"

	"shop/concepts"
	"shop/orders/orderstate"
	"shop/sample"
)

// Scenario A (command side): given a customer who selected two items with valid prices, when the customer
// places the order, then OrderPlaced is recorded with the order's details.
func TestPlacingAnOrderRecordsOrderPlacedWithTheOrdersDetails(t *testing.T) {
	order := orderstate.After()

	event, refusal := PlaceOrder{OrderID: sample.OrderID, CustomerID: sample.CustomerID, Lines: sample.Lines}.Decide(order)

	if refusal != nil {
		t.Fatalf("refused: %s", refusal.Message)
	}
	if event.CustomerID != sample.CustomerID || len(event.Lines) != 2 || event.Total != sample.Subtotal {
		t.Fatalf("got %+v", event)
	}
}

// An order that has already been placed cannot be placed again.
func TestAnOrderCannotBePlacedTwice(t *testing.T) {
	_, refusal := PlaceOrder{OrderID: sample.OrderID, CustomerID: sample.CustomerID, Lines: sample.Lines}.Decide(orderstate.After(sample.Placed))

	if refusal == nil || refusal.Message != "The order has already been placed." {
		t.Fatalf("got %v", refusal)
	}
}

// Validation refuses an order with nothing in it, and a line with no quantity.
func TestValidationRefusesAnOrderWithoutItems(t *testing.T) {
	results, err := Validate(context.Background(), PlaceOrder{OrderID: sample.OrderID, CustomerID: sample.CustomerID})
	if err != nil || len(results) != 1 || results[0].Message != "An order needs at least one item." {
		t.Fatalf("got %v, %v", results, err)
	}

	results, _ = Validate(context.Background(), PlaceOrder{Lines: []concepts.OrderLine{{ProductID: "X", Quantity: 0, UnitPrice: 1}}})
	if len(results) != 1 || results[0].Message != "Quantity must be at least one." {
		t.Fatalf("got %v", results)
	}
}
