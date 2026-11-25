package practice.recursion;

import java.util.List;

/** A document: a name and a size in bytes. */
public final class Doc implements Item {
    private final String name;
    private final long size;

    public Doc(String name, long size) {
        this.name = name;
        this.size = size;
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
