package practice.net;

import java.util.ArrayList;
import java.util.List;

public final class LineBuffer {
    private String pending = "";

    public List<String> push(String chunk) {
        pending = pending + chunk;
        ArrayList<String> lines = new ArrayList<>();
        int start = 0;
        for (int i = 0; i < pending.length(); i++) {
            if (pending.charAt(i) == '\n') {
                lines.add(pending.substring(start, i));
                start = i + 1;
            }
        }
        pending = pending.substring(start);
        return List.copyOf(lines);
    }
}
