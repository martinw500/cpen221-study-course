package practice.recursion;

import java.util.NoSuchElementException;

public final class Nil implements NumTree {
    private static final Nil INSTANCE = new Nil();

    private Nil() { }

    public static Nil get() {
        return INSTANCE;
    }

    @Override
    public int sum() {
        return 0;
    }

    @Override
    public boolean contains(int x) {
        return false;
    }

    @Override
    public int leaves() {
        return 0;
    }

    @Override
    public int max() {
        throw new NoSuchElementException("empty tree has no max");
    }

    @Override
    public NumTree mirror() {
        return this;                  // immutable and shared, so returning it is safe
    }

    @Override
    public boolean isBst() {
        return true;
    }

    @Override
    public int maxAtLeast(int floor) {
        return floor;                 // nothing here can beat floor
    }

    @Override
    public boolean isBstBetween(long lo, long hi) {
        return true;                  // no values, so nothing out of range
    }

    @Override
    public String toString() {
        return ".";
    }
}
