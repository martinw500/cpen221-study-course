package practice.exam.message;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * An immutable email thread: a message together with the threads that reply to it.
 *
 * <pre>
 * Message = Message(id: int, author: String, time: int, body: String, replies: List&lt;Message&gt;)
 * </pre>
 *
 * A message with no replies is the base case. Times are written as hhmm: 941 is 9:41,
 * and a later time is a larger number. The constructor accepts invalid threads;
 * isValid() is how a client tells them apart.
 *
 * <p>You may add helper methods.
 */
public final class Message {
    private final int id;
    private final String author;
    private final int time;
    private final String body;
    private final List<Message> replies;

    public Message(int id, String author, int time, String body, List<Message> replies) {
        this.id = id;
        this.author = author;
        this.time = time;
        this.body = body;
        this.replies = List.copyOf(replies);   // defensive copy, and unmodifiable
    }

    public int id() {
        return id;
    }

    public String author() {
        return author;
    }

    public int time() {
        return time;
    }

    public String body() {
        return body;
    }

    /** @return the direct replies, earliest first (an unmodifiable list) */
    public List<Message> replies() {
        return replies;
    }

    /** @return the number of messages in the thread */
    public int size() {
        int n = 1;                        // this message
        for (Message r : replies) {
            n += r.size();                // plus every message in each reply's thread
        }
        return n;
    }

    /**
     * @return the number of messages on the longest chain of replies, starting with this
     *         message. A message with no replies has depth 1.
     */
    public int depth() {
        int deepest = 0;                  // no replies: the chain below is empty
        for (Message r : replies) {
            deepest = Math.max(deepest, r.depth());
        }
        return 1 + deepest;
    }

    /** @return the authors of the messages in the thread */
    public Set<String> participants() {
        Set<String> authors = new HashSet<>();
        authors.add(author);
        for (Message r : replies) {
            authors.addAll(r.participants());
        }
        return authors;
    }

    /** @return true if and only if a message in the thread has this id */
    public boolean contains(int id) {
        if (this.id == id) {
            return true;
        }
        for (Message r : replies) {
            if (r.contains(id)) {
                return true;
            }
        }
        return false;
    }

    /** @return the number of messages in the thread written by author */
    public int countBy(String author) {
        int n = this.author.equals(author) ? 1 : 0;
        for (Message r : replies) {
            n += r.countBy(author);
        }
        return n;
    }

    /**
     * A thread is valid if:
     * (1) every reply is later than the message it replies to;
     * (2) the replies to each message are listed from earliest to latest: each reply is
     *     earlier than the next one in the list;
     * (3) no id appears more than once in the thread.
     *
     * @return true if and only if all three rules hold everywhere in the thread, not only at
     *         the first message
     */
    public boolean isValid() {
        // rules 1 and 2 are local (a message against its replies), checked everywhere by timesOk;
        // rule 3 is global, so collect every id once and look for a repeat
        List<Integer> ids = new ArrayList<>();
        addIds(ids);
        return timesOk() && new HashSet<>(ids).size() == ids.size();
    }

    /** True if and only if rules 1 and 2 hold at this message and everywhere below it. */
    private boolean timesOk() {
        int previous = time;              // the first reply must be later than this message
        for (Message r : replies) {
            if (r.time <= previous || !r.timesOk()) {
                return false;
            }
            previous = r.time;            // the next reply must be later than this one
        }
        return true;
    }

    /** Adds the id of every message in this thread to ids. */
    private void addIds(List<Integer> ids) {
        ids.add(id);
        for (Message r : replies) {
            r.addIds(ids);
        }
    }

    /** #id author h:mm [replies]. Example: #6 Ben 9:41 [] */
    @Override
    public String toString() {
        return "#" + id + " " + author + " " + time / 100 + ":" + String.format("%02d", time % 100) + " " + replies;
    }
}
