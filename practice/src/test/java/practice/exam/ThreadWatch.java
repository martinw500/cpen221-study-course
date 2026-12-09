package practice.exam;

import static org.junit.jupiter.api.Assertions.fail;

import java.lang.management.ManagementFactory;
import java.lang.management.ThreadInfo;
import java.lang.management.ThreadMXBean;

/** Test helpers that watch threads without guessing at timing. */
final class ThreadWatch {
    private ThreadWatch() {
    }

    /** Starts r on a new daemon thread (so a stuck thread cannot keep the tests running). */
    static Thread start(Runnable r) {
        Thread t = new Thread(r);
        t.setDaemon(true);
        t.start();
        return t;
    }

    /**
     * Waits until t is blocked waiting for the lock of {@code lock} (returns true) or has
     * finished (returns false). Fails if neither happens within 3 seconds.
     */
    static boolean blockedOn(Thread t, Object lock) {
        ThreadMXBean mx = ManagementFactory.getThreadMXBean();
        long end = System.nanoTime() + 3_000_000_000L;
        while (System.nanoTime() < end) {
            if (t.getState() == Thread.State.TERMINATED) {
                return false;
            }
            ThreadInfo info = mx.getThreadInfo(t.threadId());
            if (info != null && info.getThreadState() == Thread.State.BLOCKED && info.getLockInfo() != null
                    && info.getLockInfo().getIdentityHashCode() == System.identityHashCode(lock)) {
                return true;
            }
            Thread.onSpinWait();
        }
        fail("a thread was still running after 3 seconds without waiting for the lock");
        return false;
    }

    /** Joins t for up to 3 seconds and fails if it is still running. */
    static void finish(Thread t, String what) throws InterruptedException {
        t.join(3000);
        if (t.isAlive()) {
            fail(what + " did not finish within 3 seconds");
        }
    }
}
