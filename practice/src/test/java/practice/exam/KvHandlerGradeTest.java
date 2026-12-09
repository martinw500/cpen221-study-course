package practice.exam;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTimeoutPreemptively;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;

import java.io.BufferedReader;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.io.Reader;
import java.io.StringReader;
import java.net.ServerSocket;
import java.net.Socket;
import java.net.SocketTimeoutException;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

@Tag("grade")
class KvHandlerGradeTest {
    private static List<String> replies(String requests, Map<String, String> store) {
        return KvHandlerSmokeTest.replies(requests, store);
    }

    @Test
    void everyCommand() {
        Map<String, String> store = new ConcurrentHashMap<>();
        String requests = """
                PUT city Vancouver BC
                GET city
                PUT city Victoria
                GET city
                SIZE
                DEL city
                DEL city
                GET city
                SIZE
                QUIT
                """;
        assertEquals(List.of("OK", "VALUE Vancouver BC", "OK", "VALUE Victoria", "SIZE 1",
                "OK", "ERR NOT_FOUND", "ERR NOT_FOUND", "SIZE 0", "BYE"), replies(requests, store));
        assertTrue(store.isEmpty(), "serve must use the store it is given");
    }

    @Test
    void theValueIsEverythingAfterTheSecondSpace() {
        Map<String, String> store = new ConcurrentHashMap<>();
        assertEquals(List.of("OK", "VALUE a  b: c", "SIZE 1"), replies("PUT k a  b: c\nGET k\nSIZE\n", store));
        assertEquals("a  b: c", store.get("k"));
    }

    @Test
    void badRequestsAndServeGoesOn() {
        List<String> bad = List.of("", "HELLO", "get a", "GET", "GET a b", "GET  a", "GET a ", " GET a",
                "PUT", "PUT a", "PUT a ", "PUT  a b", "DEL", "DEL a b", "SIZE 3", "QUIT now", "Quit");
        Map<String, String> store = new ConcurrentHashMap<>();
        List<String> got = replies(String.join("\n", bad) + "\nPUT x 1\nSIZE\n", store);
        assertEquals(bad.size() + 2, got.size(), "one reply per request");
        for (int i = 0; i < bad.size(); i++) {
            assertEquals("ERR BAD_REQUEST", got.get(i), "reply to \"" + bad.get(i) + "\"");
        }
        assertEquals(List.of("OK", "SIZE 1"), got.subList(bad.size(), got.size()),
                "after bad requests, serve must go on answering");
    }

    @Test
    void returnsWhenTheClientHangsUp() {
        assertEquals(List.of(), replies("", new ConcurrentHashMap<>()), "no requests, no replies");
        assertEquals(List.of("OK", "VALUE 1"), replies("PUT a 1\nGET a", new ConcurrentHashMap<>()),
                "the last line may end without a newline; then readLine returns null and serve returns");
    }

    @Test
    void quitStopsReading() throws IOException {
        Map<String, String> store = new ConcurrentHashMap<>();
        BufferedReader in = new BufferedReader(new StringReader("QUIT\nPUT a 1\n"));
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        PrintWriter out = new PrintWriter(new OutputStreamWriter(bytes, StandardCharsets.UTF_8));
        assertTimeoutPreemptively(Duration.ofSeconds(3), () -> KvHandler.serve(in, out, store));
        assertEquals(List.of("BYE"), bytes.toString(StandardCharsets.UTF_8).lines().toList());
        assertEquals("PUT a 1", in.readLine(), "after QUIT, serve must not read another line");
        assertTrue(store.isEmpty());
    }

    @Test
    void twoClientsShareTheStore() {
        Map<String, String> store = new ConcurrentHashMap<>();
        assertEquals(List.of("OK", "BYE"), replies("PUT x 1\nQUIT\n", store));
        assertEquals(List.of("VALUE 1", "OK", "SIZE 0"), replies("GET x\nDEL x\nSIZE\n", store),
                "the second client must see what the first one stored");
    }

    /** Hands serve one line per read; before each line after the first, records what had been written. */
    private static final class OneLineAtATime extends Reader {
        private final List<String> lines;
        private final ByteArrayOutputStream written;
        private final List<List<String>> writtenBefore = new ArrayList<>();
        private int next = 0;

        OneLineAtATime(List<String> lines, ByteArrayOutputStream written) {
            this.lines = lines;
            this.written = written;
        }

        @Override
        public int read(char[] buf, int off, int len) {
            if (next == lines.size()) {
                return -1;
            }
            writtenBefore.add(written.toString(StandardCharsets.UTF_8).lines().toList());
            String s = lines.get(next++) + "\n";
            s.getChars(0, s.length(), buf, off);
            return s.length();
        }

        @Override
        public void close() {
        }
    }

    @Test
    void eachReplyIsFlushedBeforeTheNextRead() {
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        PrintWriter out = new PrintWriter(new OutputStreamWriter(bytes, StandardCharsets.UTF_8));
        OneLineAtATime client = new OneLineAtATime(List.of("PUT a 1", "GET a", "SIZE"), bytes);
        BufferedReader in = new BufferedReader(client);
        assertTimeoutPreemptively(Duration.ofSeconds(3), () -> KvHandler.serve(in, out, new ConcurrentHashMap<>()));
        assertEquals(List.of("OK"), client.writtenBefore.get(1),
                "when serve read the second request, the reply to the first had not been flushed. "
                        + "A client waits for each reply before sending more, so flush() after every reply");
        assertEquals(List.of("OK", "VALUE 1"), client.writtenBefore.get(2));
        assertEquals(List.of("OK", "VALUE 1", "SIZE 1"), bytes.toString(StandardCharsets.UTF_8).lines().toList());
    }

    /**
     * A thread-safe map that makes get and containsKey wait until two threads have called
     * one of them, so a DEL written as "check, then remove" always shows its race.
     */
    private static final class MeetingMap extends ConcurrentHashMap<String, String> {
        private final Set<Thread> arrived = ConcurrentHashMap.newKeySet();
        private final CountDownLatch both = new CountDownLatch(2);

        private void meet() {
            if (arrived.add(Thread.currentThread())) {
                both.countDown();
            }
            try {
                both.await(3, TimeUnit.SECONDS);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }

        @Override
        public String get(Object key) {
            meet();
            return super.get(key);
        }

        @Override
        public boolean containsKey(Object key) {
            meet();
            return super.containsKey(key);
        }
    }

    @Test
    void twoClientsDeleteTheSameKeyAtOnce() throws InterruptedException {
        for (int trial = 0; trial < 3; trial++) {
            MeetingMap store = new MeetingMap();
            store.put("k", "v");
            List<List<String>> got = new ArrayList<>(List.of(List.of(), List.of()));
            Thread a = ThreadWatch.start(() -> got.set(0, replies("DEL k\n", store)));
            Thread b = ThreadWatch.start(() -> got.set(1, replies("DEL k\n", store)));
            a.join(5_000);
            b.join(5_000);
            List<String> both = new ArrayList<>(got.get(0));
            both.addAll(got.get(1));
            both.sort(null);
            assertEquals(List.of("ERR NOT_FOUND", "OK"), both, "two clients sent DEL k at the same time and got " + both
                    + ". Checking first (get or containsKey) and then removing is two steps; "
                    + "one call, store.remove(key), tells you whether the key was there");
        }
    }

    @Test
    void overARealSocket() throws Exception {
        Map<String, String> store = new ConcurrentHashMap<>();
        try (ServerSocket server = new ServerSocket(0)) {
            Thread handler = ThreadWatch.start(() -> {
                try (Socket s = server.accept()) {
                    BufferedReader in = new BufferedReader(new InputStreamReader(s.getInputStream(), StandardCharsets.UTF_8));
                    PrintWriter out = new PrintWriter(new OutputStreamWriter(s.getOutputStream(), StandardCharsets.UTF_8));
                    KvHandler.serve(in, out, store);
                } catch (IOException e) {
                    // the client side of the test reports what went wrong
                }
            });
            try (Socket client = new Socket("localhost", server.getLocalPort())) {
                client.setSoTimeout(2_000);
                BufferedReader in = new BufferedReader(new InputStreamReader(client.getInputStream(), StandardCharsets.UTF_8));
                PrintWriter out = new PrintWriter(new OutputStreamWriter(client.getOutputStream(), StandardCharsets.UTF_8));
                String[][] exchange = {{"PUT team Canucks", "OK"}, {"GET team", "VALUE Canucks"}, {"SIZE", "SIZE 1"}, {"QUIT", "BYE"}};
                for (String[] step : exchange) {
                    out.print(step[0] + "\n");
                    out.flush();
                    try {
                        assertEquals(step[1], in.readLine(), "reply to " + step[0]);
                    } catch (SocketTimeoutException e) {
                        fail("no reply to \"" + step[0] + "\" within 2 seconds. Did serve flush after the reply?");
                    }
                }
                try {
                    assertNull(in.readLine(), "after BYE, serve must return (and the server then closes the connection)");
                } catch (SocketTimeoutException e) {
                    fail("serve did not return after QUIT");
                }
            }
            ThreadWatch.finish(handler, "the server thread");
        }
    }
}
