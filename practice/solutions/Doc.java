package practice.recursion;

import java.util.List;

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
        return size;                                    // base case
    }

    @Override
    public List<String> pathTo(String target) {
        return name.equals(target) ? List.of(name) : List.of();
    }

    @Override
    public boolean namesUnique() {
        return true;                                    // one name can't repeat
    }

    @Override
    public List<String> allNames() {
        return List.of(name);
    }
}
