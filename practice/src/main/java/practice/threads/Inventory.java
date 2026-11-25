package practice.threads;

/**
 * A store's stock of items, shared by many checkout threads at once.
 * Every method must be safe to call from several threads at the same time:
 * no reservation may ever be lost, and stock may never go below 0.
 *
 * <p>You choose the representation (a map from item name to count is natural).
 * Think about which steps must happen together under one lock.
 */
public final class Inventory {

    /** Creates an empty inventory: every item has 0 available. */
    public Inventory() {
        throw new UnsupportedOperationException("TODO");
    }

    /**
     * Adds n units of item.
     *
     * @throws IllegalArgumentException if item is null or n <= 0
     */
    public void restock(String item, int n) {
        throw new UnsupportedOperationException("TODO");
    }

    /**
     * If at least n units of item are available, removes n of them and returns true.
     * Otherwise changes nothing and returns false.
     *
     * @throws IllegalArgumentException if item is null or n <= 0
     */
    public boolean reserve(String item, int n) {
        throw new UnsupportedOperationException("TODO");
    }

    /**
     * requires: item is not null
     *
     * @return how many units of item are available. 0 for an item never restocked.
     */
    public int available(String item) {
        throw new UnsupportedOperationException("TODO");
    }
}
