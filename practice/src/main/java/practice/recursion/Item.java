package practice.recursion;

import java.util.List;

/**
 * An immutable file-system item.
 *
 * <pre>
 * Item = Doc(name: String, size: long) + Folder(name: String, children: List&lt;Item&gt;)
 * </pre>
 *
 * A Folder may have no children. You may add helper methods to this interface;
 * if you do, both Doc and Folder must implement them.
 */
public interface Item {
    String name();

    /** Total size of every Doc in this item. A Folder itself has size 0. */
    long totalSize();

    /**
     * Names on the path from this item down to the item named target, starting
     * with this item's name and ending with target. Empty if target is not here.
     * If the name appears more than once, any one path to it is fine.
     */
    List<String> pathTo(String target);

    /** True if and only if no name appears twice anywhere in this item, including this item's own name. */
    boolean namesUnique();
}
