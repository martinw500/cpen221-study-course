package practice.recursion;

import java.util.List;

/** A folder: a name and any number of children, each a whole Item. */
public final class Folder implements Item {
    private final String name;
    private final List<Item> children;

    public Folder(String name, List<Item> children) {
        this.name = name;
        this.children = List.copyOf(children);
    }

    @Override
    public String name() {
        return name;
    }

    @Override
    public long totalSize() {
        throw new UnsupportedOperationException("TODO");
    }

    @Override
    public List<String> pathTo(String target) {
        throw new UnsupportedOperationException("TODO");
    }

    @Override
    public boolean namesUnique() {
        throw new UnsupportedOperationException("TODO");
    }
}
