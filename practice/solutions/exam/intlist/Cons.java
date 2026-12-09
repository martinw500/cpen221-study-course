package practice.exam.intlist;

/** A non-empty list: a head value in front of a tail list. */
public final class Cons implements IntList {
    private final int head;
    private final IntList tail;

    public Cons(int head, IntList tail) {
        this.head = head;
        this.tail = tail;
    }

    @Override
    public int size() {
        return 1 + tail.size();
    }

    @Override
    public int sum() {
        return head + tail.sum();
    }

    @Override
    public boolean contains(int x) {
        return head == x || tail.contains(x);
    }

    @Override
    public IntList append(IntList other) {
        return new Cons(head, tail.append(other));   // same head, in front of (tail then other)
    }

    @Override
    public IntList reverse() {
        return reverseOnto(Empty.get());
    }

    @Override
    public int max() {
        if (tail == Empty.get()) {
            return head;                  // one value: it is the max
        }
        return Math.max(head, tail.max());   // never ask the empty list
    }

    @Override
    public IntList reverseOnto(IntList acc) {
        return tail.reverseOnto(new Cons(head, acc));   // move the head onto acc, then the rest
    }

    /** head :: tail. Example: 1 :: 2 :: [] */
    @Override
    public String toString() {
        return head + " :: " + tail;
    }
}
