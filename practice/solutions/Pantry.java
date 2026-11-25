package practice.adts;

import java.util.ArrayList;
import java.util.List;

public final class Pantry {
    private final List<String> names;
    private final List<Integer> qty;

    public Pantry() {
        names = new ArrayList<>();
        qty = new ArrayList<>();
    }

    Pantry(List<String> names, List<Integer> qty) {
        this.names = new ArrayList<>(names);
        this.qty = new ArrayList<>(qty);
    }

    public void checkRep() {
        if (names == null || qty == null || names.size() != qty.size()) {
            throw new IllegalStateException("parallel lists");
        }
        String previous = null;
        for (int i = 0; i < names.size(); i++) {
            String name = names.get(i);
            int count = qty.get(i);
            if (name == null || count <= 0) {
                throw new IllegalStateException("name or qty");
            }
            if (previous != null && name.compareTo(previous) <= 0) {
                throw new IllegalStateException("not strictly increasing");
            }
            previous = name;
        }
    }

    public void add(String item, int n) {
        int i = 0;
        while (i < names.size() && names.get(i).compareTo(item) < 0) {
            i++;
        }
        if (i < names.size() && names.get(i).equals(item)) {
            qty.set(i, qty.get(i) + n);
        } else {
            names.add(i, item);
            qty.add(i, n);
        }
    }

    public int count(String item) {
        int i = names.indexOf(item);
        return i < 0 ? 0 : qty.get(i);
    }
}
