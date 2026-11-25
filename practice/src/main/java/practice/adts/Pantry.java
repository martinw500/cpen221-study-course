package practice.adts;

import java.util.ArrayList;
import java.util.List;

/**
 * A mutable pantry. The abstract value is a map from item name to a positive count.
 *
 * <p>Rep: {@code names} and {@code qty} are parallel lists.
 *
 * <pre>
 * RI: names != null, qty != null, names.size() == qty.size(),
 *     every name != null, names strictly increasing (compareTo),
 *     every qty &gt; 0.
 * AF: the map that sends names.get(i) to qty.get(i). Defined only where the RI holds.
 * </pre>
 */
public final class Pantry {
    private final List<String> names;
    private final List<Integer> qty;

    /** Creator. The empty map. The RI holds. */
    public Pantry() {
        names = new ArrayList<>();
        qty = new ArrayList<>();
    }

    /** Builds a pantry from a raw rep and does not check the RI. Tests use this. */
    Pantry(List<String> names, List<Integer> qty) {
        this.names = new ArrayList<>(names);
        this.qty = new ArrayList<>(qty);
    }

    /**
     * Throws {@code IllegalStateException} if the RI is false. Does nothing if it is true.
     * A null name is an RI failure, not a {@code NullPointerException} from this method.
     */
    public void checkRep() {
        throw new UnsupportedOperationException("TODO");
    }

    /**
     * requires: the RI holds, {@code item} is not null, and {@code n > 0}.
     * effects: the count of {@code item} increases by {@code n}. A new item is inserted
     * so that {@code names} stays strictly increasing. The RI holds on return.
     */
    public void add(String item, int n) {
        throw new UnsupportedOperationException("TODO");
    }

    /**
     * requires: the RI holds and {@code item} is not null.
     * effects: the count of {@code item}, or 0 if it is absent. Does not modify this pantry.
     */
    public int count(String item) {
        throw new UnsupportedOperationException("TODO");
    }
}
