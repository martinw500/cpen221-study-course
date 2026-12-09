package practice.exam;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.Map;

/**
 * The client handler of a small key-value server. The server accepts each client and
 * starts a new thread that calls {@code serve} with that client's streams and the one
 * store that every client shares. Do not change the method signature.
 *
 * <p>The protocol: each request is one line, and each request gets exactly one reply
 * line, in order.
 *
 * <pre>
 * request                  reply
 * PUT key value            OK                  stores value under key (replacing any old value)
 * GET key                  VALUE value         if key is stored
 *                          ERR NOT_FOUND       if it is not
 * DEL key                  OK                  if key was stored (it is now removed)
 *                          ERR NOT_FOUND       if it was not
 * SIZE                     SIZE n              n is how many keys are stored
 * QUIT                     BYE                 then serve returns without reading any more
 * anything else            ERR BAD_REQUEST     and serve goes on to the next line
 * </pre>
 *
 * <p>Words are separated by single spaces. A key is one word: not empty, no spaces. In
 * PUT the value is everything after the second space, so it may contain spaces, but it is
 * not empty. Commands are upper case and exact: "get a", "GET", "GET a b", "PUT a",
 * "PUT a " (empty value), "GET  a" (two spaces), "SIZE 3", "QUIT now" and the empty line
 * are all bad requests.
 *
 * <p>The grading tests check:
 * <ul>
 *   <li>every reply above, including bad requests in between good ones;</li>
 *   <li>each reply is flushed before the next request is read, so a client waiting for
 *       its reply gets it (tested with in-memory streams and once over a real socket);</li>
 *   <li>serve returns when the client hangs up (readLine returns null), with no reply;</li>
 *   <li>after QUIT, serve reads nothing more: the next line is still in {@code in};</li>
 *   <li>two clients share the store: what one PUTs, the other can GET;</li>
 *   <li>each request is one call on the store, so it is atomic: when two clients send
 *       "DEL k" at the same time, exactly one gets OK and the other ERR NOT_FOUND.</li>
 * </ul>
 */
public final class KvHandler {
    private KvHandler() {
    }

    /**
     * Answers one client's requests until it sends QUIT or hangs up.
     *
     * @param in    the client's requests, one per line
     * @param out   where the replies go, one per line
     * @param store the keys and values, shared by every client thread; a thread-safe map
     *              (such as a ConcurrentHashMap) with no null keys or values
     * @throws IOException if reading from in fails
     */
    public static void serve(BufferedReader in, PrintWriter out, Map<String, String> store) throws IOException {
        for (String line = in.readLine(); line != null; line = in.readLine()) {
            out.print(reply(line, store) + "\n");
            out.flush();
            if (line.equals("QUIT")) {
                return;
            }
        }
    }

    /** The reply to one request line. Each case makes at most one call on store. */
    private static String reply(String line, Map<String, String> store) {
        String[] w = line.split(" ", -1);
        if (w[0].equals("PUT")) {
            String[] kv = line.split(" ", 3);
            if (kv.length < 3 || kv[1].isEmpty() || kv[2].isEmpty()) {
                return "ERR BAD_REQUEST";
            }
            store.put(kv[1], kv[2]);
            return "OK";
        }
        if (w.length == 2 && !w[1].isEmpty() && w[0].equals("GET")) {
            String value = store.get(w[1]);
            return value == null ? "ERR NOT_FOUND" : "VALUE " + value;
        }
        if (w.length == 2 && !w[1].isEmpty() && w[0].equals("DEL")) {
            return store.remove(w[1]) == null ? "ERR NOT_FOUND" : "OK";
        }
        if (line.equals("SIZE")) {
            return "SIZE " + store.size();
        }
        if (line.equals("QUIT")) {
            return "BYE";
        }
        return "ERR BAD_REQUEST";
    }
}
