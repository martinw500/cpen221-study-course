package practice.adts;

import java.util.ArrayList;
import java.util.List;

public final class BorrowLog {
    private final List<String> titles;

    public BorrowLog(List<String> titles) {
        this.titles = List.copyOf(titles);
    }

    public List<String> titles() {
        return titles;
    }

    public BorrowLog plus(String title) {
        ArrayList<String> next = new ArrayList<>(titles);
        next.add(title);
        return new BorrowLog(next);
    }
}
