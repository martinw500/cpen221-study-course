package practice.adts;

import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

public class ProbableGroup {
    private final Set<String> elements;
    private final Map<Pair<String>, String> opTable;

    public ProbableGroup(Set<String> elements, Map<Pair<String>, String> opTable) {
        if (elements == null || opTable == null || elements.isEmpty()) {
            throw new IllegalArgumentException("elements and table must be non-null, elements non-empty");
        }
        for (String e : elements) {
            if (e == null || e.isEmpty()) {
                throw new IllegalArgumentException("element must not be null or empty");
            }
        }
        for (String a : elements) {
            for (String b : elements) {
                if (opTable.get(new Pair<>(a, b)) == null) {
                    throw new IllegalArgumentException("missing entry for " + a + " * " + b);
                }
            }
        }
        this.elements = Collections.unmodifiableSet(new HashSet<>(elements));
        this.opTable = Collections.unmodifiableMap(new HashMap<>(opTable));
    }

    public Set<String> getElements() {
        return elements;
    }

    public Map<Pair<String>, String> getOpTable() {
        return opTable;
    }

    public String product(String a, String b) {
        return opTable.get(new Pair<>(a, b));
    }

    public String getIdentity() {
        for (String e : elements) {
            boolean identity = true;
            for (String a : elements) {
                if (!product(a, e).equals(a) || !product(e, a).equals(a)) {
                    identity = false;
                    break;
                }
            }
            if (identity) {
                return e;
            }
        }
        return "";
    }

    public boolean isCommutative() {
        for (String a : elements) {
            for (String b : elements) {
                if (!product(a, b).equals(product(b, a))) {
                    return false;
                }
            }
        }
        return true;
    }
}
