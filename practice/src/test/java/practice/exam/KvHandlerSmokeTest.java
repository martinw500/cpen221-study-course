package practice.exam;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTimeoutPreemptively;

import java.io.BufferedReader;
import java.io.ByteArrayOutputStream;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.io.StringReader;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

@Tag("smoke")
class KvHandlerSmokeTest {
    /** Runs serve on the given requests and returns the reply lines it wrote (and flushed). */
    static List<String> replies(String requests, Map<String, String> store) {
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        PrintWriter out = new PrintWriter(new OutputStreamWriter(bytes, StandardCharsets.UTF_8));
        BufferedReader in = new BufferedReader(new StringReader(requests));
        assertTimeoutPreemptively(Duration.ofSeconds(3), () -> KvHandler.serve(in, out, store),
                "serve did not return within 3 seconds");
        return bytes.toString(StandardCharsets.UTF_8).lines().toList();
    }

    @Test
    void putThenGet() {
        assertEquals(List.of("OK", "VALUE 1"), replies("PUT a 1\nGET a\n", new ConcurrentHashMap<>()));
    }

    @Test
    void getMissingKey() {
        assertEquals(List.of("ERR NOT_FOUND"), replies("GET zz\n", new ConcurrentHashMap<>()));
    }

    @Test
    void quitSaysBye() {
        assertEquals(List.of("BYE"), replies("QUIT\n", new ConcurrentHashMap<>()));
    }

    @Test
    void unknownCommandIsABadRequest() {
        assertEquals(List.of("ERR BAD_REQUEST"), replies("HELLO\n", new ConcurrentHashMap<>()));
    }
}
