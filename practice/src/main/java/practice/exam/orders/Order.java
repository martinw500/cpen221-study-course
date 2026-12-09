package practice.exam.orders;

/**
 * An immutable order in a shop: one customer buys {@code quantity} units of one item at
 * {@code unitPrice} dollars each. This record is provided: do not change it.
 *
 * @param id        a unique order id, for example "o1"
 * @param customer  the customer's name
 * @param item      the item bought
 * @param quantity  how many units; &gt; 0
 * @param unitPrice the price of one unit in dollars; &gt; 0
 */
public record Order(String id, String customer, String item, int quantity, int unitPrice) {

    /** The cost of the whole order: quantity * unitPrice. */
    public int total() {
        return quantity * unitPrice;
    }
}
