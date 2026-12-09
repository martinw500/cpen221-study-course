package practice.exam;

import java.util.List;

/**
 * A mutable waiting list of distinct names, first come first served, with a fixed capacity.
 * Example: capacity 3 with the list [ann, bob]: join("cy") gives [ann, bob, cy]; the list is
 * now full, so join("di") does nothing and returns false.
 *
 * <p>Choose the fields, write the rep invariant and abstraction function above them, and call
 * {@code checkRep()} before each exit point of the constructor and of every mutator. Do not
 * change any signature.
 *
 * <p>Rules the tests enforce:
 * <ul>
 *   <li>No client can change a Waitlist except through its mutators: not by changing the
 *       list passed to the constructor, nor the list returned by {@code toList()}, nor
 *       through a list from another Waitlist made by {@code withCapacity}.
 *   <li>A method that throws, or returns false where it says so, changes nothing.
 *   <li>Names are compared with {@code equals}. A null name is never allowed. (Careful: on a
 *       list made by {@code List.of}, {@code contains(null)} throws NullPointerException, so
 *       check the constructor's list for null with a loop.)
 * </ul>
 */
public class Waitlist {
    // TODO 1: fields, rep invariant, abstraction function

    /**
     * @param capacity the most names the list can hold
     * @param initial the starting names, in order
     * @throws IllegalArgumentException if capacity < 1, initial is null, initial contains
     *     null or a repeated name, or initial has more than capacity names
     */
    public Waitlist(int capacity, List<String> initial) {
        // TODO 2
    }

    /** The most names this list can hold. */
    public int capacity() {
        // TODO 3
        return -1;
    }

    /** How many names are on the list. */
    public int size() {
        // TODO 3
        return -1;
    }

    /**
     * Adds name at the back, if there is room and it is not already on the list.
     *
     * @return true if the name was added, false if the list is full or the name is already on it
     * @throws IllegalArgumentException if name is null
     */
    public boolean join(String name) {
        // TODO 4
        return false;
    }

    /**
     * Removes name from the list. The names behind it move up.
     *
     * @return true if the name was on the list, false otherwise
     */
    public boolean leave(String name) {
        // TODO 5
        return false;
    }

    /**
     * Where the name stands: 1 for the front of the list, 2 for the next, and so on.
     *
     * @return the place, or -1 if the name is not on the list (also for null)
     */
    public int position(String name) {
        // TODO 6
        return 0;
    }

    /**
     * Removes and returns the name at the front.
     *
     * @throws java.util.NoSuchElementException if the list is empty
     */
    public String next() {
        // TODO 7
        return null;
    }

    /**
     * Moves name to the front. The names that were ahead of it move back one place.
     *
     * @throws IllegalArgumentException if name is not on the list
     */
    public void bump(String name) {
        // TODO 8
    }

    /** The names, front first. A new list each call: changing it never changes this Waitlist. */
    public List<String> toList() {
        // TODO 9
        return null;
    }

    /**
     * A new Waitlist with the same names in the same order and the given capacity. The two
     * lists are independent: changing one never changes the other.
     *
     * @throws IllegalArgumentException if newCapacity < 1 or newCapacity < size()
     */
    public Waitlist withCapacity(int newCapacity) {
        // TODO 10
        return null;
    }
}
