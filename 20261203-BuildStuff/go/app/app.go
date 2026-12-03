// Package app is the composition root: it wires the slices to Arc (commands and queries) and Chronicle (facts and read models).
// Nothing here is business logic; it is the list of what exists.
package app

import (
	"context"
	"errors"

	arc "github.com/cratis/arc.go"
	integration "github.com/cratis/arc.go/integrations/chronicle"
	"github.com/cratis/arc.go/integrations/chronicle/sdk"
	chronicle "github.com/cratis/chronicle.go"

	"github.com/cratis/chronicle.go/readmodels"
	"shop/concepts"
	"shop/orders/applydiscount"
	"shop/orders/customeractivity"
	"shop/orders/events"
	"shop/orders/notifyshipment"
	"shop/orders/orderdetails"
	"shop/orders/ordertimeline"
	"shop/orders/placeorder"
	"shop/orders/receivepayment"
	"shop/orders/refundorder"
	"shop/orders/shiporder"
	"shop/orders/storeaccess"
)

// Shop is the running application and the pieces a caller may need to reach.
type Shop struct {
	// App serves the HTTP API and executes commands.
	App *arc.Application
	// Adapter connects Arc commands to Chronicle.
	Adapter *integration.Integration
	// Store resolves the event store.
	Store storeaccess.Store
}

// Options configure a Shop.
type Options struct {
	// ConnectionString addresses the Chronicle kernel.
	ConnectionString string
	// Store is the event store name.
	Store chronicle.StoreName
	// Notices receives shipment notices. Defaults to logging.
	Notices notifyshipment.Notices
}

// New builds the shop. Nothing connects until Start.
func New(options Options) (*Shop, error) {
	notices := options.Notices
	if notices == nil {
		notices = notifyshipment.LoggedNotices{}
	}
	notice := &notifyshipment.ShipmentNotice{Notices: notices}

	registry := chronicle.NewRegistry()
	types, err := events.Register(registry)
	if err != nil {
		return nil, err
	}
	for _, register := range []func(*chronicle.Registry) error{
		func(r *chronicle.Registry) error { return orderdetails.Register(r, types) },
		func(r *chronicle.Registry) error { return customeractivity.Register(r, types) },
		ordertimeline.Register,
		func(r *chronicle.Registry) error { return notifyshipment.Register(r, notice) },
	} {
		if err := register(registry); err != nil {
			return nil, err
		}
	}

	client, err := chronicle.NewClient(
		chronicle.WithAppendOriginResolver(sdk.ResolveAppendOrigin),
		chronicle.WithRegistry(registry),
		chronicle.WithConnectionString(options.ConnectionString),
		chronicle.WithDevelopmentDefaults())
	if err != nil {
		return nil, err
	}
	fail := func(err error) (*Shop, error) { return nil, errors.Join(err, client.Close()) }

	store := func(ctx context.Context) (*chronicle.EventStore, error) { return client.EventStore(ctx, options.Store) }
	notice.CustomerOf = func(ctx context.Context, order concepts.OrderID) (concepts.CustomerID, error) {
		s, err := store(ctx)
		if err != nil {
			return "", err
		}
		instance, err := readmodels.For(s.ReadModels(), orderdetails.Model).Get(ctx, readmodels.Key(order))
		return instance.Value.CustomerID, err
	}

	builder, err := arc.NewBuilder(arc.Options{Namespace: "Orders"})
	if err != nil {
		return fail(err)
	}
	adapter, err := sdk.New(client, sdk.Config{Store: options.Store, OwnClient: true, StartupNamespaces: []chronicle.Namespace{chronicle.DefaultNamespace}})
	if err != nil {
		return fail(err)
	}
	if err := adapter.Install(builder); err != nil {
		return fail(err)
	}

	for _, register := range []func(*arc.Builder) error{
		placeorder.Register,
		applydiscount.Register,
		receivepayment.Register,
		shiporder.Register,
		refundorder.Register,
		func(b *arc.Builder) error { return orderdetails.RegisterQueries(b, store) },
		func(b *arc.Builder) error { return customeractivity.RegisterQueries(b, store) },
		func(b *arc.Builder) error { return ordertimeline.RegisterQueries(b, store) },
	} {
		if err := register(builder); err != nil {
			return fail(err)
		}
	}

	application, err := builder.Build()
	if err != nil {
		return fail(err)
	}
	return &Shop{App: application, Adapter: adapter, Store: store}, nil
}

// Start brings Arc up and connects Chronicle. Serve HTTP only after it succeeds.
func (s *Shop) Start(ctx context.Context) error {
	if err := s.App.Start(ctx); err != nil {
		return err
	}
	return s.Adapter.Start(ctx)
}

// Close drains Arc and closes the Chronicle client.
func (s *Shop) Close(ctx context.Context) error {
	return errors.Join(s.App.Shutdown(ctx), s.Adapter.Close())
}
