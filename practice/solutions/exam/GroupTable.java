package practice.exam;

import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import practice.adts.Pair;

public class GroupTable {
    // Rep invariant: elements and table are never null, never changed after construction;
    // elements is non-empty, has no null or ""; table has a non-null entry for every pair.
    // Abstraction function: the set `elements` with the operation a * b = table.get(Pair(a, b)).
    private final Set<String> elements;
    private final Map<Pair<String>, String> table;

    public GroupTable(Set<String> elements, Map<Pair<String>, String> table) {
        if (elements == null || table == null || elements.isEmpty()) {
            throw new IllegalArgumentException("bad arguments");
        }
        for (String e : elements) {
            if (e == null || e.isEmpty()) throw new IllegalArgumentException("bad element");
        }
        for (String a : elements) {
            for (String b : elements) {
                if (table.get(new Pair<>(a, b)) == null) throw new IllegalArgumentException("missing " + a + "*" + b);
            }
        }
        this.elements = Collections.unmodifiableSet(new HashSet<>(elements));
        this.table = Collections.unmodifiableMap(new HashMap<>(table));
    }

    public String product(String a, String b) {
        return table.get(new Pair<>(a, b));
    }

    public String power(String a, int n) {
        String result = a;
        for (int i = 1; i < n; i++) result = product(a, result);
        return result;
    }

    public String getIdentity() {
        for (String e : elements) {
            boolean ok = true;
            for (String a : elements) {
                if (!a.equals(product(a, e)) || !a.equals(product(e, a))) { ok = false; break; }
            }
            if (ok) return e;
        }
        return "";
    }

    public int order(String a) {
        String e = getIdentity();
        int m = 1;
        String p = a;
        while (!p.equals(e)) {
            p = product(a, p);
            m++;
        }
        return m;
    }

    public String getInverse(String a) {
        String e = getIdentity();
        for (String b : elements) {
            if (e.equals(product(a, b)) && e.equals(product(b, a))) return b;
        }
        throw new IllegalStateException("no inverse");
    }

    public boolean isGroup() {
        String e = getIdentity();
        if (e.isEmpty()) return false;
        for (String a : elements) {
            for (String b : elements) {
                if (!elements.contains(product(a, b))) return false;
            }
        }
        for (String a : elements) {
            boolean found = false;
            for (String b : elements) {
                if (e.equals(product(a, b)) && e.equals(product(b, a))) { found = true; break; }
            }
            if (!found) return false;
        }
        for (String a : elements) {
            for (String b : elements) {
                for (String c : elements) {
                    if (!product(a, product(b, c)).equals(product(product(a, b), c))) return false;
                }
            }
        }
        return true;
    }

    public boolean isSubgroup(Set<String> h) {
        for (String s : h) {
            if (!h.contains(getInverse(s))) return false;
            for (String t : h) {
                if (!h.contains(product(s, t))) return false;
            }
        }
        return true;
    }
}
