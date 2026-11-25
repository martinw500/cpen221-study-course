package practice.threads;

import java.util.ArrayList;
import java.util.List;

/**
 * A signup sheet several threads may write at once.
 *
 * <p>{@code sign} requires a non-null name. Its effect is: if that name is not
 * already on the sheet, it is added once. Two threads signing the same name,
 * or signing different names, must not lose a name and must not store a name
 * twice. {@code size} returns how many names are stored. Both methods share
 * one lock, so a call to either happens-before a later call to either.
 */
public final class Signups {
    private final List<String> names = new ArrayList<>();

    public void sign(String name) {
        throw new UnsupportedOperationException("TODO");
    }

    public int size() {
        throw new UnsupportedOperationException("TODO");
    }
}
