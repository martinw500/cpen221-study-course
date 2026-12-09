package practice.exam;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.concurrent.atomic.AtomicInteger;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

@Tag("smoke")
class PageCacheSmokeTest {
    @Test
    void getLoadsOnceThenUsesTheCache() {
        AtomicInteger loads = new AtomicInteger();
        PageCache c = new PageCache(url -> {
            loads.incrementAndGet();
            return "page:" + url;
        });
        assertEquals("page:/home", c.get("/home"));
        assertEquals("page:/home", c.get("/home"));
        assertEquals(1, loads.get(), "the second get must come from the cache");
        assertEquals(1, c.size());
    }

    @Test
    void peekDoesNotLoad() {
        PageCache c = new PageCache(url -> "page:" + url);
        assertNull(c.peek("/home"));
        c.get("/home");
        assertEquals("page:/home", c.peek("/home"));
    }

    @Test
    void evictRemoves() {
        PageCache c = new PageCache(url -> "page:" + url);
        c.get("/a");
        assertTrue(c.evict("/a"));
        assertFalse(c.evict("/a"), "/a is no longer cached");
        assertEquals(0, c.size());
    }

    @Test
    void nullUrlThrows() {
        PageCache c = new PageCache(url -> "page:" + url);
        assertThrows(IllegalArgumentException.class, () -> c.get(null));
    }
}
