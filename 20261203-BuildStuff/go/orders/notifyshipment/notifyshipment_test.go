package notifyshipment

import (
	"context"
	"testing"

	chronicle "github.com/cratis/chronicle.go"
	"github.com/cratis/chronicle.go/chronicletest"

	"shop/concepts"
	"shop/orders/events"
	"shop/sample"
)

type recordedNotice struct {
	customer concepts.CustomerID
	order    concepts.OrderID
	tracking string
}

type recordingNotices struct{ sent []recordedNotice }

func (r *recordingNotices) Send(_ context.Context, customer concepts.CustomerID, order concepts.OrderID, tracking string) error {
	r.sent = append(r.sent, recordedNotice{customer, order, tracking})
	return nil
}

// When OrderShipped is recorded, the customer is told once, with the tracking number.
func TestWhenAnOrderHasBeenShippedTheCustomerIsToldOnce(t *testing.T) {
	notices := &recordingNotices{}
	reactor := &ShipmentNotice{
		Notices:    notices,
		CustomerOf: func(context.Context, concepts.OrderID) (concepts.CustomerID, error) { return sample.CustomerID, nil },
	}
	registry := chronicle.NewRegistry()
	if _, err := events.Register(registry); err != nil {
		t.Fatal(err)
	}
	if err := Register(registry, reactor); err != nil {
		t.Fatal(err)
	}
	scenario := chronicletest.NewReactorScenario[*ShipmentNotice](t, chronicletest.Config{Registry: registry})

	if err := scenario.Given(context.Background(), chronicletestSource(sample.OrderID), sample.Shipped); err != nil {
		t.Fatal(err)
	}

	if len(notices.sent) != 1 {
		t.Fatalf("sent %d notices", len(notices.sent))
	}
	got := notices.sent[0]
	if got.customer != sample.CustomerID || got.order != sample.OrderID || got.tracking != sample.TrackingNumber {
		t.Fatalf("got %+v", got)
	}
}
