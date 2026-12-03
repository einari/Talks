package notifyshipment

import (
	cevents "github.com/cratis/chronicle.go/events"

	"shop/concepts"
)

func chronicletestSource(order concepts.OrderID) cevents.SourceID { return cevents.SourceID(order) }
