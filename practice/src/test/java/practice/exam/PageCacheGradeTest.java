package practice.exam;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

@Tag("grade")
class PageCacheGradeTest {

    // ---- one thread ----

    @Test
    void nullUrlsThrow() {
        PageCache c = new PageCache(url -> "page:" + url);
        assertThrows(IllegalArgumentException.class, () -> c.get(null));
        assertThrows(IllegalArgumentException.class, () -> c.peek(null));
        assertThrows(IllegalArgumentException.class, () -> c.evict(null));
    }

    @Test
    void differentUrlsAreDifferentPages() {
        PageCache c = new PageCache(url -> "page:" + url);
        assertEquals("page:/a", c.get("/a"));
        assertEquals("page:/b", c.get("/b"));
        assertEquals("page:/a", c.get("/a"));
        assertEquals(2, c.size());
    }

    @Test
    void peekAndEvictNeverLoad() {
        AtomicInteger loads = new AtomicInteger();
        PageCache c = new PageCache(url -> {
            loads.incrementAndGet();
            return "page:" + url;
        });
        assertNull(c.peek("/x"));
        assertFalse(c.evict("/x"));
        assertEquals(0, loads.get(), "peek and evict must never call the loader");
        assertEquals(0, c.size());
    }

    @Test
    void evictThenGetLoadsAgain() {
        AtomicInteger loads = new AtomicInteger();
        PageCache c = new PageCache(url -> "v" + loads.incrementAndGet());
        assertEquals("v1", c.get("/a"));
        assertTrue(c.evict("/a"));
        assertNull(c.peek("/a"));
        assertEquals("v2", c.get("/a"), "after evict, get must call the loader again");
        assertEquals("v2", c.get("/a"));
        assertEquals(1, c.size());
    }

    @Test
    void aLoaderExceptionCachesNothing() {
        AtomicInteger loads = new AtomicInteger();
        PageCache c = new PageCache(url -> {
            if (loads.incrementAndGet() == 1) {
                throw new IllegalStateException("server down");
            }
            return "page:" + url;
        });
        assertThrows(IllegalStateException.class, () -> c.get("/a"), "get must throw what the loader threw");
        assertNull(c.peek("/a"), "a failed load must not be cached");
        assertEquals(0, c.size());
        assertEquals("page:/a", c.get("/a"), "the next get must call the loader again");
        assertEquals(2, loads.get());
    }

    // ---- many threads ----

    /**
     * Waits until t has been stuck waiting (BLOCKED or WAITING) for 100 ms, or the loader
     * has been called a second time, or t has finished.
     */
    private static void waitUntilStuckOrLoadedTwice(Thread t, AtomicInteger loads) {
        long end = System.nanoTime() + 3_000_000_000L;
        long stuckSince = -1;
        while (System.nanoTime() < end) {
            Thread.State s = t.getState();
            if (loads.get() >= 2 || s == Thread.State.TERMINATED) {
                return;
            }
            if (s == Thread.State.BLOCKED || s == Thread.State.WAITING || s == Thread.State.TIMED_WAITING) {
                if (stuckSince < 0) {
                    stuckSince = System.nanoTime();
                } else if (System.nanoTime() - stuckSince > 100_000_000L) {
                    return;
                }
            } else {
                stuckSince = -1;
            }
            Thread.onSpinWait();
        }
        fail("the second get(url) neither waited nor finished within 3 seconds");
    }

    @Test
    void aSecondGetWaitsForTheLoadInProgress() throws InterruptedException {
        AtomicInteger loads = new AtomicInteger();
        CountDownLatch loading = new CountDownLatch(1);
        CountDownLatch release = new CountDownLatch(1);
        PageCache c = new PageCache(url -> {
            loads.incrementAndGet();
            loading.countDown();
            try {
                release.await(3, TimeUnit.SECONDS);
            } catch (InterruptedException e) {
                throw new IllegalStateException(e);
            }
            return "page:" + url;
        });
        String[] got = new String[2];
        Thread t1 = ThreadWatch.start(() -> got[0] = c.get("/home"));
        assertTrue(loading.await(3, TimeUnit.SECONDS), "get(\"/home\") never called the loader");
        Thread t2 = ThreadWatch.start(() -> got[1] = c.get("/home"));
        waitUntilStuckOrLoadedTwice(t2, loads);
        release.countDown();
        ThreadWatch.finish(t1, "the first get");
        ThreadWatch.finish(t2, "the second get");
        assertEquals(1, loads.get(), "two threads asked for /home at the same time and the loader ran twice: "
                + "the check (is it cached?) and the load-and-put must be one atomic action");
        assertEquals("page:/home", got[0]);
        assertEquals("page:/home", got[1], "the waiting thread must get the page the first thread loaded");
    }

    @Test
    void eightThreadsFiftyUrlsFiftyLoads() throws InterruptedException {
        List<String> urls = new ArrayList<>();
        for (int i = 0; i < 50; i++) {
            urls.add("/p" + i);
        }
        for (int trial = 0; trial < 5; trial++) {
            Map<String, AtomicInteger> loads = new ConcurrentHashMap<>();
            PageCache c = new PageCache(url -> {
                loads.computeIfAbsent(url, k -> new AtomicInteger()).incrementAndGet();
                Thread.yield();
                return "page:" + url;
            });
            AtomicBoolean wrongPage = new AtomicBoolean(false);
            List<Thread> ts = new ArrayList<>();
            for (int t = 0; t < 8; t++) {
                List<String> order = new ArrayList<>(urls);
                Collections.shuffle(order, new Random(trial * 8 + t));
                ts.add(ThreadWatch.start(() -> {
                    for (String u : order) {
                        if (!("page:" + u).equals(c.get(u))) {
                            wrongPage.set(true);
                        }
                    }
                }));
            }
            for (Thread t : ts) {
                ThreadWatch.finish(t, "a thread calling get");
            }
            assertFalse(wrongPage.get(), "trial " + trial + ": a thread got the wrong page");
            for (String u : urls) {
                AtomicInteger n = loads.get(u);
                assertEquals(1, n == null ? 0 : n.get(), "trial " + trial + ": " + u + " was loaded "
                        + (n == null ? 0 : n.get()) + " times; it must be loaded exactly once");
            }
            assertEquals(50, c.size(), "trial " + trial);
        }
    }
}
