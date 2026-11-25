package practice.adts;

import java.util.List;

/**
 * An immutable menu. The abstract value is an ordered list of dish names with
 * no duplicates: the first time a name occurs is the one that stays.
 *
 * <p>The rep is private. A client must not be able to change a menu by mutating
 * a list it passed in, or a list a method returned.
 */
public final class Menu {
    private final List<String> dishes;

    /**
     * requires: {@code dishes} is not null and contains no nulls.
     * effects: a menu of those names, dropping a later duplicate, in first-seen order.
     */
    public Menu(List<String> dishes) {
        throw new UnsupportedOperationException("TODO");
    }

    /** effects: the names in menu order. The returned list cannot be modified. */
    public List<String> dishes() {
        throw new UnsupportedOperationException("TODO");
    }

    /** effects: true when {@code dish} is on the menu. Does not modify this menu. */
    public boolean contains(String dish) {
        throw new UnsupportedOperationException("TODO");
    }

    /**
     * requires: {@code dish} is not null.
     * effects: a menu with the same names as this one, plus {@code dish} at the end
     * if it was not already present. This menu is unchanged. If {@code dish} is
     * already present, the result has the same names as this menu.
     */
    public Menu with(String dish) {
        throw new UnsupportedOperationException("TODO");
    }
}
