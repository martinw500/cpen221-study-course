package practice.recursion;

import java.util.List;
import java.util.Set;

/**
 * An immutable discussion thread: a post and the threads that reply to it.
 *
 * <pre>
 * Post = Post(author: String, time: int, replies: List&lt;Post&gt;)
 * </pre>
 *
 * There is only one variant. A post with an empty replies list is where the
 * recursion stops. time is in minutes since the thread opened. The
 * constructor accepts invalid threads; isValid() tells them apart.
 */
public final class Post {
    private final String author;
    private final int time;
    private final List<Post> replies;

    public Post(String author, int time, List<Post> replies) {
        this.author = author;
        this.time = time;
        this.replies = List.copyOf(replies);   // defensive copy, and unmodifiable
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

    /** Number of posts on the longest chain down from this one. A post with no replies has depth 1. */
    public int depth() {
        throw new UnsupportedOperationException("TODO");
    }

    /** How many posts in this thread, including this one, were written by author. */
    public int countBy(String author) {
        throw new UnsupportedOperationException("TODO");
    }

    /** Every author who wrote at least one post in this thread, including this one. */
    public Set<String> participants() {
        throw new UnsupportedOperationException("TODO");
    }

    /**
     * True if and only if all three rules hold everywhere in this thread:
     * 1. every reply's time is greater than the time of the post it replies to;
     * 2. the replies to any one post are in strictly increasing time order;
     * 3. no two posts anywhere in the thread have the same time.
     * You may add private helper methods.
     */
    public boolean isValid() {
        throw new UnsupportedOperationException("TODO");
    }
}
