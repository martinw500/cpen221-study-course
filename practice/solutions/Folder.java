package practice.recursion;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;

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
        long total = 0;
        for (Item child : children) {
            total += child.totalSize();                 // recurse where the type recurses
        }
        return total;                                   // empty folder: 0, no special case
    }

    @Override
    public List<String> pathTo(String target) {
        if (name.equals(target)) return List.of(name);
        for (Item child : children) {
            List<String> below = child.pathTo(target);
            if (!below.isEmpty()) {                     // found under this child
                List<String> path = new ArrayList<>();
                path.add(name);
                path.addAll(below);
                return path;
            }
        }
        return List.of();
    }

    @Override
    public boolean namesUnique() {
        // A local check (each child unique on its own) misses a name repeated
        // in two different children. Collect every name and compare counts.
        List<String> names = allNames();
        return new HashSet<>(names).size() == names.size();
    }

    @Override
    public List<String> allNames() {
        List<String> names = new ArrayList<>();
        names.add(name);
        for (Item child : children) {
            names.addAll(child.allNames());
        }
        return names;
    }
}
