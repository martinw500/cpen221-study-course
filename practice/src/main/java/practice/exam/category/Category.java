package practice.exam.category;

import java.util.List;
import java.util.Optional;

/**
 * An immutable tree of store categories: a category, the number of items listed directly
 * in it, and its subcategories, each of which is a Category.
 *
 * <pre>
 * Category = Category(name: String, items: int, subs: List&lt;Category&gt;)
 * </pre>
 *
 * A category with no subcategories is the base case. Names may repeat in different parts
 * of the tree. "Search order" means: this category first, then the whole tree of the
 * first subcategory, then the whole tree of the second, and so on (pre-order).
 *
 * <p>You may add helper methods.
 */
public final class Category {
    private final String name;
    private final int items;
    private final List<Category> subs;

    public Category(String name, int items, List<Category> subs) {
        this.name = name;
        this.items = items;
        this.subs = List.copyOf(subs);   // defensive copy, and unmodifiable
    }

    public String name() {
        return name;
    }

    /** @return the number of items listed directly in this category (not in subcategories) */
    public int items() {
        return items;
    }

    /** @return the direct subcategories (an unmodifiable list) */
    public List<Category> subs() {
        return subs;
    }

    /** @return the number of items in this category and in all of its subcategories, at every level */
    public int total() {
        throw new UnsupportedOperationException("TODO");
    }

    /**
     * @return the number of categories on the longest path down from this one, this one
     *         included. A category with no subcategories has depth 1.
     */
    public int depth() {
        throw new UnsupportedOperationException("TODO");
    }

    /**
     * @return the first category in search order whose name equals name, or an empty
     *         Optional if there is none
     */
    public Optional<Category> find(String name) {
        throw new UnsupportedOperationException("TODO");
    }

    /**
     * @return a new list of the names of every category in this tree that has no
     *         subcategories, in search order (left to right). A category with no
     *         subcategories gives a list of just its own name.
     */
    public List<String> leaves() {
        throw new UnsupportedOperationException("TODO");
    }

    /**
     * @return a new list of the names on the path from this category down to the first
     *         category in search order named target, starting with this category's name and
     *         ending with target; an empty list if no category in this tree is named target
     */
    public List<String> pathTo(String target) {
        throw new UnsupportedOperationException("TODO");
    }

    /** name items [subs]. Example: Tea 4 [] */
    @Override
    public String toString() {
        return name + " " + items + " " + subs;
    }
}
