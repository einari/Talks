// Package concepts holds the small domain values every slice shares.
// A Go concept is a named primitive: it keeps ids, quantities and money from being mixed up,
// and Chronicle serializes it as the primitive it wraps.
package concepts

import "math"

// OrderID identifies an order. It is also the event source id: every fact about one order lives on its own timeline.
type OrderID string

// CustomerID identifies the customer who placed an order.
type CustomerID string

// ProductID is the stock keeping unit of a product.
type ProductID string

// Quantity is how many units of a product are ordered.
type Quantity int32

// Money is an amount in a single currency; the demo does not need more.
// It is rounded to cents on every operation, so 0.1 + 0.2 is 0.30 and equality can be trusted.
type Money float64

// Cents rounds an amount to whole cents.
func Cents(amount float64) Money { return Money(math.Round(amount*100) / 100) }

// Plus adds two amounts.
func (m Money) Plus(other Money) Money { return Cents(float64(m) + float64(other)) }

// Minus subtracts an amount.
func (m Money) Minus(other Money) Money { return Cents(float64(m) - float64(other)) }

// Percent returns a percentage of the amount, rounded to cents.
func (m Money) Percent(percentage float64) Money { return Cents(float64(m) * percentage / 100) }

// OrderLine is one line of an order: a product, how many, and the unit price at the time of ordering.
type OrderLine struct {
	ProductID   ProductID `json:"productId"`
	ProductName string    `json:"productName"`
	Quantity    Quantity  `json:"quantity"`
	UnitPrice   Money     `json:"unitPrice"`
}

// LineTotal is what this line costs.
func (l OrderLine) LineTotal() Money { return Cents(float64(l.UnitPrice) * float64(l.Quantity)) }

// Status is where an order is in its lifecycle.
type Status string

// The lifecycle of an order.
const (
	NotPlaced Status = ""
	Placed    Status = "Placed"
	Paid      Status = "Paid"
	Shipped   Status = "Shipped"
	Refunded  Status = "Refunded"
)
