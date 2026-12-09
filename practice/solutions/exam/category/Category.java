package practice.exam.category;

import java.util.ArrayList;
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
        int sum = items;
        for (Category c : subs) {
            sum += c.total();
        }
        return sum;
    }

    /**
     * @return the number of categories on the longest path down from this one, this one
     *         included. A category with no subcategories has depth 1.
     */
    public int depth() {
        int deepest = 0;
        for (Category c : subs) {
            deepest = Math.max(deepest, c.depth());
        }
        return 1 + deepest;
    }

    /**
     * @return the first category in search order whose name equals name, or an empty
     *         Optional if there is none
     */
    public Optional<Category> find(String name) {
        if (this.name.equals(name)) {
            return Optional.of(this);
        }
        for (Category c : subs) {
            Optional<Category> found = c.find(name);
            if (found.isPresent()) {
                return found;             // the first one found wins: stop looking
            }
        }
        return Optional.empty();
    }

    /**
     * @return a new list of the names of every category in this tree that has no
     *         subcategories, in search order (left to right). A category with no
     *         subcategories gives a list of just its own name.
     */
    public List<String> leaves() {
        List<String> result = new ArrayList<>();
        if (subs.isEmpty()) {
            result.add(name);
        }
        for (Category c : subs) {
            result.addAll(c.leaves());    // left to right
        }
        return result;
    }

    /**
     * @return a new list of the names on the path from this category down to the first
     *         category in search order named target, starting with this category's name and
     *         ending with target; an empty list if no category in this tree is named target
     */
    public List<String> pathTo(String target) {
        List<String> path = new ArrayList<>();
        if (name.equals(target)) {
            path.add(name);
            return path;
        }
        for (Category c : subs) {
            List<String> below = c.pathTo(target);
            if (!below.isEmpty()) {       // found under c: put my name in front
                path.add(name);
                path.addAll(below);
                return path;
            }
        }
        return path;
    }

    /** name items [subs]. Example: Tea 4 [] */
    @Override
    public String toString() {
        return name + " " + items + " " + subs;
    }
}
