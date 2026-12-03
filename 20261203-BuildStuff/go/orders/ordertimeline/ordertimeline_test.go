package ordertimeline

import (
	"context"
	"testing"

	chronicle "github.com/cratis/chronicle.go"
	"github.com/cratis/chronicle.go/chronicletest"

	"shop/orders/events"
	"shop/sample"
)

func scenario(t *testing.T) *chronicletest.ReadModelScenario[OrderTimeline] {
	t.Helper()
	registry := chronicle.NewRegistry()
	if _, err := events.Register(registry); err != nil {
		t.Fatal(err)
	}
	if err := Register(registry); err != nil {
		t.Fatal(err)
	}
	return chronicletest.NewReadModelScenario[OrderTimeline](t, chronicletest.Config{Registry: registry})
}

func fold(t *testing.T, history ...any) OrderTimeline {
	t.Helper()
	s := scenario(t)
	if err := s.Given(context.Background(), "order-1", history...); err != nil {
		t.Fatal(err)
	}
	instance, err := s.Instance(context.Background())
	if err != nil || !instance.Exists {
		t.Fatalf("no timeline: %v", err)
	}
	return instance.Value
}

var life = []any{sample.Placed, sample.Discounted, sample.Paid, sample.Shipped, sample.Refunded}

// The reducer folds the whole history into a story, in the order things happened.
func TestAnOrderThatHasLivedItsLifeTellsFiveChaptersInOrder(t *testing.T) {
	timeline := fold(t, life...)

	want := []string{"Placed", "Discounted", "Paid", "Shipped", "Refunded"}
	if len(timeline.Entries) != len(want) {
		t.Fatalf("got %d chapters", len(timeline.Entries))
	}
	for i, chapter := range want {
		if timeline.Entries[i].What != chapter {
			t.Fatalf("chapter %d: got %s, want %s", i, timeline.Entries[i].What, chapter)
		}
	}
	if timeline.Entries[1].Detail != "10% off, saving 11.40" || timeline.Entries[4].Detail != "102.60 — Arrived damaged" {
		t.Fatalf("got %+v", timeline.Entries)
	}
}

// Scenario F (history side): rebuilding from the same facts gives the same story and changes no fact.
func TestRebuildingFromTheSameFactsGivesTheSameStory(t *testing.T) {
	existing := fold(t, life...)
	rebuilt := fold(t, life...)

	if len(existing.Entries) != len(rebuilt.Entries) {
		t.Fatalf("got %d, want %d", len(rebuilt.Entries), len(existing.Entries))
	}
	for i := range existing.Entries {
		if existing.Entries[i].What != rebuilt.Entries[i].What || existing.Entries[i].Detail != rebuilt.Entries[i].Detail {
			t.Fatalf("chapter %d differs: %+v vs %+v", i, existing.Entries[i], rebuilt.Entries[i])
		}
	}
}
