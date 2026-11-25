package practice.threads;

import java.util.HashMap;
import java.util.Map;

public final class Inventory {
    // Rep invariant: stock is not null; every key is non-null; every count is > 0
    //   (an item with nothing left is removed, so "missing" means 0).
    // Thread safety: every access to stock is inside a method synchronized on this,
    //   so each check-then-act in reserve runs as one step.
    private final Map<String, Integer> stock;

    public Inventory() {
        stock = new HashMap<>();
    }

    private static void check(String item, int n) {
        if (item == null || n <= 0) {
            throw new IllegalArgumentException("bad item or amount: " + item + ", " + n);
        }
    }

    public synchronized void restock(String item, int n) {
        check(item, n);
        stock.merge(item, n, Integer::sum);
    }

    public synchronized boolean reserve(String item, int n) {
        check(item, n);
        int have = stock.getOrDefault(item, 0);
        if (have < n) {
            return false;
        }
        if (have == n) {
            stock.remove(item);
        } else {
            stock.put(item, have - n);
        }
        return true;
    }

    public synchronized int available(String item) {
        return stock.getOrDefault(item, 0);
    }
}
