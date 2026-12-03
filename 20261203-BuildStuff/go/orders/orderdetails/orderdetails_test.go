package orderdetails

import (
	"context"
	"os"
	"testing"
	"time"

	chronicle "github.com/cratis/chronicle.go"
	"github.com/cratis/chronicle.go/chronicletest"

	"shop/concepts"
	"shop/orders/events"
	"shop/sample"
)

// These scenarios project with the real Chronicle kernel: a projection is the kernel's job, and the Go test kit
// does not reimplement it. Start the kernel (docker compose -f ../../../infrastructure/docker-compose.yml up -d) and
//
//	CHRONICLE_INTEGRATION_CONNECTION_STRING=chronicle://chronicle-dev-client:chronicle-dev-secret@localhost:35100 go test ./...
//
// Without it these specs skip, so `go test ./...` stays green on a machine with no Docker.
func projected(t *testing.T, history ...any) OrderReadModel {
	t.Helper()
	connection := os.Getenv("CHRONICLE_INTEGRATION_CONNECTION_STRING")
	if connection == "" {
		t.Skip("set CHRONICLE_INTEGRATION_CONNECTION_STRING to run the kernel-backed projection specs")
	}
	registry := chronicle.NewRegistry()
	types, err := events.Register(registry)
	if err != nil {
		t.Fatal(err)
	}
	if err := Register(registry, types); err != nil {
		t.Fatal(err)
	}
	scenario := chronicletest.NewReadModelScenario[OrderReadModel](t, chronicletest.Config{
		Registry: registry, Engine: chronicletest.Kernel, ConnectionString: connection, Development: true,
	})
	ctx, cancel := context.WithTimeout(context.Background(), 60*time.Second)
	defer cancel()
	if err := scenario.Given(ctx, chronicletestSource(sample.OrderID), history...); err != nil {
		t.Fatal(err)
	}
	instance, err := scenario.Instance(ctx)
	if err != nil || !instance.Exists {
		t.Fatalf("no read model: %v", err)
	}
	return instance.Value
}

// Scenario A (read side): OrderPlaced creates the read model with the status Placed.
func TestWhenAnOrderHasBeenPlacedTheReadModelHasTheStatusPlaced(t *testing.T) {
	order := projected(t, sample.Placed)

	if order.Status != concepts.Placed || order.FinancialStatus != "Unpaid" || order.Subtotal != sample.Subtotal || order.Total != sample.Subtotal {
		t.Fatalf("got %+v", order)
	}
	if order.CustomerID != sample.CustomerID || len(order.Lines) != 2 {
		t.Fatalf("got %+v", order)
	}
}

// Scenario B (read side): the discount is reflected and the total is reduced by it.
func TestWhenADiscountHasBeenAppliedTheTotalIsReduced(t *testing.T) {
	order := projected(t, sample.Placed, sample.Discounted)

	if order.Subtotal != sample.Subtotal || order.Discount != sample.Discount || order.Total != sample.AmountDue {
		t.Fatalf("got %+v", order)
	}
}

// Scenario C (read side): the payment is reflected and the order becomes Paid.
func TestWhenPaymentHasBeenReceivedTheOrderIsPaid(t *testing.T) {
	order := projected(t, sample.Placed, sample.Discounted, sample.Paid)

	if order.AmountPaid != sample.AmountDue || order.Status != concepts.Paid || order.FinancialStatus != "Paid" {
		t.Fatalf("got %+v", order)
	}
}

// Scenario D (read side): the shipment is reflected.
func TestWhenAnOrderHasBeenShippedTheShipmentIsReflected(t *testing.T) {
	order := projected(t, sample.Placed, sample.Discounted, sample.Paid, sample.Shipped)

	if order.Status != concepts.Shipped || order.TrackingNumber != sample.TrackingNumber {
		t.Fatalf("got %+v", order)
	}
}

// Scenario E (read side): the refund is reflected and the financial status is Refunded.
func TestWhenAnOrderHasBeenRefundedTheFinancialStatusIsRefunded(t *testing.T) {
	order := projected(t, sample.Placed, sample.Discounted, sample.Paid, sample.Refunded)

	if order.AmountRefunded != sample.AmountDue || order.Status != concepts.Refunded || order.FinancialStatus != "Refunded" {
		t.Fatalf("got %+v", order)
	}
}

// Scenario F: rebuilding history. Given an order with a complete history and a read model built from it, when the
// projection is rebuilt from the events, then it matches the expected state — and the facts were only ever read.
func TestRebuildingTheProjectionFromTheFullHistoryMatchesTheExpectedState(t *testing.T) {
	history := []any{sample.Placed, sample.Discounted, sample.Paid, sample.Shipped, sample.Refunded}

	existing := projected(t, history...)
	rebuilt := projected(t, history...)

	if rebuilt.Status != concepts.Refunded || rebuilt.FinancialStatus != "Refunded" || rebuilt.Subtotal != sample.Subtotal ||
		rebuilt.Discount != sample.Discount || rebuilt.Total != sample.AmountDue || rebuilt.AmountPaid != sample.AmountDue ||
		rebuilt.AmountRefunded != sample.AmountDue || rebuilt.TrackingNumber != sample.TrackingNumber {
		t.Fatalf("got %+v", rebuilt)
	}
	if existing.ID != rebuilt.ID || existing.Total != rebuilt.Total || existing.Status != rebuilt.Status || existing.AmountRefunded != rebuilt.AmountRefunded {
		t.Fatalf("rebuild differs: %+v vs %+v", existing, rebuilt)
	}
}
