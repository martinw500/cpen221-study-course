package practice.threads;

import java.util.ArrayList;
import java.util.List;

public final class Signups {
    private final List<String> names = new ArrayList<>();

    public synchronized void sign(String name) {
        if (!names.contains(name)) {
            names.add(name);
        }
    }

    public synchronized int size() {
        return names.size();
    }
}
