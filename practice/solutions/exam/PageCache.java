package practice.exam;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Function;

/**
 * A web server's cache of pages, shared by every client thread. Loading a page is slow
 * (think: read it from disk or from another server), so each page is loaded once and
 * then served from the cache. Do not change any method signature, the loader field or
 * the first line of the constructor. You choose the rest of the representation.
 *
 * <p>Every method must be safe to call from many threads at once. The grading tests check:
 * <ul>
 *   <li>the loader is called at most once per url, even when several threads ask for
 *       the same url at the same time. While one thread is loading a url, another
 *       thread's get(url) waits and then returns the same page without loading it again;</li>
 *   <li>8 threads asking for the same 50 urls in different orders cause exactly 50 loads,
 *       and every thread gets the right page;</li>
 *   <li>if the loader throws, get throws the same exception and caches nothing, so the
 *       next get(url) calls the loader again;</li>
 *   <li>peek and evict never call the loader, and evict makes the next get load again.</li>
 * </ul>
 */
public final class PageCache {
    private final Function<String, String> loader;
    private final Map<String, String> pages;

    // Rep invariant: pages has no null keys or values.
    // Thread safety:
    //   - loader is final and never changes (the client promises it is safe to call
    //     from several threads).
    //   - pages is final and points to a ConcurrentHashMap, a thread-safe type, so each
    //     single call on it is atomic. Every method makes exactly one call on it.
    //   - get's check-then-load-then-put is one atomic call, computeIfAbsent, so two
    //     threads can never both load the same url: the second waits for the first.
    //   - pages is private and never returned, so no other code can reach it.

    /**
     * Makes an empty cache.
     *
     * @param loader returns the page for a url. It never returns null. It may throw a
     *        RuntimeException, and it may be slow. It is safe to call from several
     *        threads at once.
     */
    public PageCache(Function<String, String> loader) {
        this.loader = loader;
        this.pages = new ConcurrentHashMap<>();
    }

    /**
     * Returns the page for url: from the cache if it is there, otherwise from the loader,
     * keeping the result in the cache. The loader is called at most once per url (until
     * that url is evicted), however many threads ask at once.
     *
     * @throws IllegalArgumentException if url is null
     * @throws RuntimeException whatever the loader throws; then nothing is cached
     */
    public String get(String url) {
        if (url == null) {
            throw new IllegalArgumentException("null url");
        }
        return pages.computeIfAbsent(url, loader);
    }

    /**
     * The cached page for url, or null if it is not cached. Never calls the loader.
     *
     * @throws IllegalArgumentException if url is null
     */
    public String peek(String url) {
        if (url == null) {
            throw new IllegalArgumentException("null url");
        }
        return pages.get(url);
    }

    /**
     * Removes url from the cache.
     *
     * @return true if url was cached (and is now removed), false if it was not
     * @throws IllegalArgumentException if url is null
     */
    public boolean evict(String url) {
        if (url == null) {
            throw new IllegalArgumentException("null url");
        }
        return pages.remove(url) != null;
    }

    /** How many pages are cached. */
    public int size() {
        return pages.size();
    }
}
