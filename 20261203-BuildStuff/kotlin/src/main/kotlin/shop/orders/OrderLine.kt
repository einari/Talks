package shop.orders

/** One line of an order: a product, how many, and the unit price at the time of ordering. */
data class OrderLine(
    val productId: ProductId = ProductId(),
    val productName: String = "",
    val quantity: Quantity = Quantity(),
    val unitPrice: Money = Money.ZERO
) {
    /** What this line costs. A function, not a property: it is derived, so it is not part of the stored or posted shape. */
    fun lineTotal(): Money = unitPrice * quantity
}
