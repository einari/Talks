// Package ordertimeline tells an order as a story: an ordered history built by a reducer.
// A projection maps properties; a reducer folds: each event is a function from the story so far to the next story.
// The fold is pure — the order and the time come from the event's context, never from the machine.
package ordertimeline

import (
	"context"
	"fmt"
	"time"

	arc "github.com/cratis/arc.go"
	"github.com/cratis/arc.go/queries"
	chronicle "github.com/cratis/chronicle.go"
	cevents "github.com/cratis/chronicle.go/events"
	"github.com/cratis/chronicle.go/readmodels"
	"github.com/cratis/chronicle.go/reducers"

	"shop/orders/events"
	"shop/orders/storeaccess"
)

// Entry is one thing that happened to an order, and when.
type Entry struct {
	What   string    `json:"what"`
	At     time.Time `json:"at"`
	Detail string    `json:"detail"`
}

// OrderTimeline is the story of one order.
type OrderTimeline struct {
	ID      string  `json:"id" chronicle:"key"`
	Entries []Entry `json:"entries"`
}

// Model is the registered read model.
var Model readmodels.Model[OrderTimeline]

func add(current *OrderTimeline, context cevents.Context, what, detail string) *OrderTimeline {
	timeline := OrderTimeline{ID: string(context.SourceID)}
	if current != nil {
		timeline.Entries = append(timeline.Entries, current.Entries...)
	}
	timeline.Entries = append(timeline.Entries, Entry{What: what, At: context.Occurred, Detail: detail})
	return &timeline
}

// Register registers the facts, the read model and the reducer that folds one into the other.
func Register(registry *chronicle.Registry) error {
	var err error
	Model, err = chronicle.RegisterReadModel[OrderTimeline](registry)
	if err != nil {
		return err
	}
	return chronicle.RegisterReducerHandlers(registry, Model, "order-timeline", []reducers.Handler{
		reducers.On(func(_ context.Context, e events.OrderPlaced, current *OrderTimeline, c cevents.Context) (*OrderTimeline, error) {
			items := int32(0)
			for _, line := range e.Lines {
				items += int32(line.Quantity)
			}
			return add(current, c, "Placed", fmt.Sprintf("%d items, %.2f", items, float64(e.Total))), nil
		}),
		reducers.On(func(_ context.Context, e events.DiscountApplied, current *OrderTimeline, c cevents.Context) (*OrderTimeline, error) {
			return add(current, c, "Discounted", fmt.Sprintf("%g%% off, saving %.2f", e.Percentage, float64(e.Amount))), nil
		}),
		reducers.On(func(_ context.Context, e events.PaymentReceived, current *OrderTimeline, c cevents.Context) (*OrderTimeline, error) {
			return add(current, c, "Paid", fmt.Sprintf("%.2f", float64(e.Amount))), nil
		}),
		reducers.On(func(_ context.Context, e events.OrderShipped, current *OrderTimeline, c cevents.Context) (*OrderTimeline, error) {
			return add(current, c, "Shipped", "tracking "+e.TrackingNumber), nil
		}),
		reducers.On(func(_ context.Context, e events.OrderRefunded, current *OrderTimeline, c cevents.Context) (*OrderTimeline, error) {
			return add(current, c, "Refunded", fmt.Sprintf("%.2f — %s", float64(e.Amount), e.Reason)), nil
		}),
	})
}

// ByID is the query argument for one order's story.
type ByID struct {
	ID string `json:"id"`
}

// RegisterQueries exposes /api/orders/timeline-for-order.
func RegisterQueries(builder *arc.Builder, store storeaccess.Store) error {
	return queries.Register[OrderTimeline](builder, "TimelineForOrder", queries.Function(func(ctx context.Context, args ByID) (OrderTimeline, error) {
		s, err := store(ctx)
		if err != nil {
			return OrderTimeline{}, err
		}
		instance, err := readmodels.For(s.ReadModels(), Model).Get(ctx, readmodels.Key(args.ID))
		if err != nil {
			return OrderTimeline{}, err
		}
		return instance.Value, nil
	}), queries.WithPath[ByID]("/api/orders/timeline-for-order"))
}
