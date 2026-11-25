package practice.recursion;

import java.util.List;

public interface Item {
    String name();

    long totalSize();

    List<String> pathTo(String target);

    boolean namesUnique();

    /** Helper: every name in this item, this one first. Lets the root see the whole tree. */
    List<String> allNames();
}
