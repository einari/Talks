// Package sample is the data every language implementation shares (see /shared/sample-data.json).
// Ada orders a keyboard and two cables: 89.00 + 2 x 12.50 = 114.00. The 10% discount is 11.40, so 102.60 is due.
package sample

import (
	"shop/concepts"
	"shop/orders/events"
)

// The sample order and customer.
const (
	OrderID    concepts.OrderID    = "6f1f4a3e-0c0d-4c6a-9a41-3b6a1a0e0101"
	CustomerID concepts.CustomerID = "0b9f3f7a-5d51-4a1e-9e2b-7a7d3b1c0001"

	TrackingNumber = "TRK-0001"
	RefundReason   = "Arrived damaged"

	Subtotal  concepts.Money = 114.00
	Discount  concepts.Money = 11.40
	AmountDue concepts.Money = 102.60
)

// The lines Ada orders, and one cheap line for an order that is not eligible for a discount.
var (
	Keyboard = concepts.OrderLine{ProductID: "KB-100", ProductName: "Mechanical keyboard", Quantity: 1, UnitPrice: 89.00}
	Cable    = concepts.OrderLine{ProductID: "CB-200", ProductName: "USB-C cable", Quantity: 2, UnitPrice: 12.50}
	Sticker  = concepts.OrderLine{ProductID: "ST-300", ProductName: "Sticker", Quantity: 1, UnitPrice: 4.00}
	Lines    = []concepts.OrderLine{Keyboard, Cable}
)

// The facts of the sample order's life.
var (
	Placed               = events.OrderPlaced{CustomerID: CustomerID, Lines: Lines, Total: Subtotal}
	PlacedBelowThreshold = events.OrderPlaced{CustomerID: CustomerID, Lines: []concepts.OrderLine{Sticker}, Total: 4.00}
	Discounted           = events.DiscountApplied{Percentage: 10, Amount: Discount}
	Paid                 = events.PaymentReceived{Amount: AmountDue}
	Shipped              = events.OrderShipped{TrackingNumber: TrackingNumber}
	Refunded             = events.OrderRefunded{Amount: AmountDue, Reason: RefundReason}
)
