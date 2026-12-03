package shop.orders;

/** One line of an order: a product, how many, and the unit price at the time of ordering. */
public record OrderLine(ProductId productId, String productName, Quantity quantity, Money unitPrice) {
    /** What this line costs. A method, not a record component: it is derived, so it is not part of the stored shape. */
    public Money lineTotal() {
        return unitPrice.times(quantity);
    }
}
