package practice.recursion;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public final class Post {
    private final String author;
    private final int time;
    private final List<Post> replies;

    public Post(String author, int time, List<Post> replies) {
        this.author = author;
        this.time = time;
        this.replies = List.copyOf(replies);
    }

    public String author() {
        return author;
    }

    public int time() {
        return time;
    }

    public List<Post> replies() {
        return replies;
    }

    public int depth() {
        int deepest = 0;
        for (Post r : replies) deepest = Math.max(deepest, r.depth());
        return 1 + deepest;                      // no replies: 1 + 0
    }

    public int countBy(String author) {
        int n = this.author.equals(author) ? 1 : 0;
        for (Post r : replies) n += r.countBy(author);
        return n;
    }

    public Set<String> participants() {
        Set<String> who = new HashSet<>();
        who.add(author);
        for (Post r : replies) who.addAll(r.participants());
        return who;
    }

    public boolean isValid() {
        List<Integer> times = allTimes();
        return localRulesHold() && new HashSet<>(times).size() == times.size();   // rule 3 is global
    }

    /** Rules 1 and 2, checked at every post. Each only needs a post and its own replies. */
    private boolean localRulesHold() {
        for (int i = 0; i < replies.size(); i++) {
            Post r = replies.get(i);
            if (r.time <= time) return false;                                       // rule 1
            if (i + 1 < replies.size() && r.time >= replies.get(i + 1).time) return false;   // rule 2
            if (!r.localRulesHold()) return false;                                 // and below
        }
        return true;
    }

    private List<Integer> allTimes() {
        List<Integer> times = new ArrayList<>();
        times.add(time);
        for (Post r : replies) times.addAll(r.allTimes());
        return times;
    }
}
