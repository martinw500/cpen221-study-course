package practice.net;

import java.util.ArrayList;
import java.util.List;

/**
 * A newline-framed byte stream, the way TCP actually arrives: one {@code push}
 * is one read, not one message.
 *
 * <p>requires: {@code chunk} is not null.
 * effects: appends {@code chunk} to the text still waiting from earlier pushes.
 * Returns every complete line in order, without the {@code '\n'}. A line may be
 * empty ({@code "\n"} is one empty line). Text after the last newline stays
 * buffered for the next push. This method does not wait for a socket.
 */
public final class LineBuffer {
    private String pending = "";

    public List<String> push(String chunk) {
        throw new UnsupportedOperationException("TODO");
    }
}
