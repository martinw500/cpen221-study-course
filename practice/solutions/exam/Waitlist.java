package practice.exam;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.NoSuchElementException;

public class Waitlist {
    // Rep invariant: capacity >= 1; names is not null; names.size() <= capacity;
    //   names contains no null and no repeated name.
    // Abstraction function: the waiting list whose places 1, 2, ... hold names.get(0), names.get(1), ...
    //   with room for `capacity` names.
    private final int capacity;
    private final List<String> names;

    public Waitlist(int capacity, List<String> initial) {
        if (capacity < 1 || initial == null || initial.size() > capacity) {
            throw new IllegalArgumentException("bad arguments");
        }
        for (String s : initial) {
            if (s == null) throw new IllegalArgumentException("null name");
        }
        if (new HashSet<>(initial).size() != initial.size()) throw new IllegalArgumentException("repeated name");
        this.capacity = capacity;
        this.names = new ArrayList<>(initial);
        checkRep();
    }

    private void checkRep() {
        if (capacity < 1 || names == null || names.size() > capacity) throw new IllegalStateException("size");
        for (String s : names) {
            if (s == null) throw new IllegalStateException("null name");
        }
        if (new HashSet<>(names).size() != names.size()) throw new IllegalStateException("repeat");
    }

    public int capacity() {
        return capacity;
    }

    public int size() {
        return names.size();
    }

    public boolean join(String name) {
        if (name == null) throw new IllegalArgumentException("null name");
        if (names.size() == capacity || names.contains(name)) return false;
        names.add(name);
        checkRep();
        return true;
    }

    public boolean leave(String name) {
        boolean removed = names.remove(name);
        checkRep();
        return removed;
    }

    public int position(String name) {
        int i = names.indexOf(name);
        return i < 0 ? -1 : i + 1;
    }

    public String next() {
        if (names.isEmpty()) throw new NoSuchElementException("empty");
        String first = names.remove(0);
        checkRep();
        return first;
    }

    public void bump(String name) {
        int i = names.indexOf(name);
        if (name == null || i < 0) throw new IllegalArgumentException("not on the list");
        names.remove(i);
        names.add(0, name);
        checkRep();
    }

    public List<String> toList() {
        return new ArrayList<>(names);
    }

    public Waitlist withCapacity(int newCapacity) {
        return new Waitlist(newCapacity, names);
    }
}
