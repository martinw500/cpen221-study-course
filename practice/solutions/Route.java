package practice.specs;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Set;

public final class Route {
    private final List<String> stops;

    public Route(String text) {
        if (text == null) {
            throw new IllegalArgumentException("text is null");
        }
        List<String> names = new ArrayList<>();
        for (String part : text.split(">", -1)) {      // -1 keeps empty parts like the one in "Main>"
            String name = part.trim();
            if (name.isEmpty()) {
                throw new IllegalArgumentException("empty stop name in: " + text);
            }
            if (!names.isEmpty() && names.get(names.size() - 1).equals(name)) {
                throw new IllegalArgumentException("same stop twice in a row: " + name);
            }
            names.add(name);
        }
        if (names.size() < 2) {
            throw new IllegalArgumentException("a route needs at least 2 stops: " + text);
        }
        stops = names;
    }

    public int stopCount() {
        return stops.size();
    }

    public Set<String> distinctStops() {
        return new HashSet<>(stops);
    }

    public int firstIndexOf(String stop) {
        int i = stops.indexOf(stop);
        if (i < 0) {
            throw new NoSuchElementException("not on the route: " + stop);
        }
        return i;
    }

    public int hops(String from, String to) {
        int start = firstIndexOf(from);
        for (int i = start + 1; i < stops.size(); i++) {
            if (stops.get(i).equals(to)) {
                return i - start;
            }
        }
        throw new NoSuchElementException(to + " is not visited after " + from);
    }
}
