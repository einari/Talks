// Package storeaccess is the one place the read slices get the event store from.
package storeaccess

import (
	"context"

	chronicle "github.com/cratis/chronicle.go"
)

// Store resolves the event store a query reads from.
type Store func(ctx context.Context) (*chronicle.EventStore, error)
