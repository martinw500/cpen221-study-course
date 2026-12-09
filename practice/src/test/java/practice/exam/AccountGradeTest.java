package practice.exam;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Random;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

@Tag("grade")
class AccountGradeTest {

    // ---- one thread: the spec ----

    @Test
    void badArgumentsThrowAndChangeNothing() {
        Account a = new Account(1, 100);
        Account b = new Account(2, 100);
        assertThrows(IllegalArgumentException.class, () -> a.deposit(0));
        assertThrows(IllegalArgumentException.class, () -> a.deposit(-5));
        assertThrows(IllegalArgumentException.class, () -> a.withdraw(0));
        assertThrows(IllegalArgumentException.class, () -> a.withdraw(-1));
        assertThrows(IllegalArgumentException.class, () -> Account.transfer(null, b, 1));
        assertThrows(IllegalArgumentException.class, () -> Account.transfer(a, null, 1));
        assertThrows(IllegalArgumentException.class, () -> Account.transfer(a, a, 1), "from and to are the same account");
        assertThrows(IllegalArgumentException.class, () -> Account.transfer(a, b, 0));
        assertEquals(100, a.balance());
        assertEquals(100, b.balance());
    }

    @Test
    void withdrawExactlyAll() {
        Account a = new Account(1, 30);
        assertTrue(a.withdraw(30));
        assertEquals(0, a.balance());
        assertFalse(a.withdraw(1));
        assertEquals(0, a.balance());
    }

    @Test
    void transferNotEnoughChangesNothing() {
        Account a = new Account(1, 10);
        Account b = new Account(2, 0);
        assertFalse(Account.transfer(a, b, 11));
        assertEquals(10, a.balance());
        assertEquals(0, b.balance());
        assertTrue(Account.transfer(a, b, 10), "moving the whole balance is allowed");
        assertEquals(0, a.balance());
        assertEquals(10, b.balance());
    }

    @Test
    void transferWorksInBothDirections() {
        Account low = new Account(3, 50);
        Account high = new Account(9, 50);
        assertTrue(Account.transfer(high, low, 20));
        assertTrue(Account.transfer(low, high, 5));
        assertEquals(65, low.balance());
        assertEquals(35, high.balance());
    }

    // ---- the monitor pattern: the account itself is the lock ----

    @Test
    void depositWaitsForTheAccountsLock() throws InterruptedException {
        Account a = new Account(1, 0);
        Thread w;
        synchronized (a) {
            w = ThreadWatch.start(() -> a.deposit(5));
            assertTrue(ThreadWatch.blockedOn(w, a),
                    "deposit finished while another thread held synchronized (account): it must lock the account (this)");
        }
        ThreadWatch.finish(w, "deposit");
        assertEquals(5, a.balance());
    }

    @Test
    void withdrawWaitsForTheAccountsLock() throws InterruptedException {
        Account a = new Account(1, 10);
        Thread w;
        synchronized (a) {
            w = ThreadWatch.start(() -> a.withdraw(4));
            assertTrue(ThreadWatch.blockedOn(w, a),
                    "withdraw finished while another thread held synchronized (account): it must lock the account (this)");
        }
        ThreadWatch.finish(w, "withdraw");
        assertEquals(6, a.balance());
    }

    @Test
    void balanceWaitsForTheAccountsLock() throws InterruptedException {
        Account a = new Account(1, 10);
        int[] seen = {-1};
        Thread w;
        synchronized (a) {
            w = ThreadWatch.start(() -> seen[0] = a.balance());
            assertTrue(ThreadWatch.blockedOn(w, a),
                    "balance() finished while another thread held synchronized (account): reads need the lock too");
        }
        ThreadWatch.finish(w, "balance()");
        assertEquals(10, seen[0]);
    }

    @Test
    void transferWaitsForBothLocks() throws InterruptedException {
        Account from = new Account(1, 100);
        Account to = new Account(2, 100);
        Thread w;
        synchronized (from) {
            w = ThreadWatch.start(() -> Account.transfer(from, to, 10));
            assertTrue(ThreadWatch.blockedOn(w, from),
                    "transfer finished while another thread held the lock of from: transfer must lock both Account objects themselves");
        }
        ThreadWatch.finish(w, "transfer");
        synchronized (to) {
            w = ThreadWatch.start(() -> Account.transfer(from, to, 10));
            assertTrue(ThreadWatch.blockedOn(w, to),
                    "transfer finished while another thread held the lock of to: transfer must lock both Account objects themselves");
        }
        ThreadWatch.finish(w, "transfer");
        assertEquals(80, from.balance());
        assertEquals(120, to.balance());
    }

    /**
     * The test holds the lower-id account's lock and starts a transfer. A transfer that
     * takes the lower id first waits there holding nothing, so the higher-id account is
     * still free, and its balance has not changed.
     */
    private static void lowerIdFirst(Account low, Account high, boolean highToLow) throws InterruptedException {
        int highBefore = high.balance();
        int[] seen = {-1};
        Thread w;
        Thread probe;
        synchronized (low) {
            w = ThreadWatch.start(() -> {
                if (highToLow) {
                    Account.transfer(high, low, 10);
                } else {
                    Account.transfer(low, high, 10);
                }
            });
            assertTrue(ThreadWatch.blockedOn(w, low), "transfer finished while another thread held the lock of account "
                    + low.id() + ": it must lock both Account objects themselves (synchronized on the accounts, not on other objects)");
            probe = ThreadWatch.start(() -> {
                synchronized (high) {
                    seen[0] = high.balance();
                }
            });
            assertFalse(ThreadWatch.blockedOn(probe, high), "transfer(" + (highToLow ? "account 9 to account 3" : "account 3 to account 9")
                    + ") took the lock of account 9 first and then waited for account 3 while holding it. "
                    + "Two opposite transfers like that can deadlock: always lock the lower id first");
            assertEquals(highBefore, seen[0], "the balance of account 9 changed before transfer held the lock of account 3: "
                    + "the check and both updates must happen while holding both locks");
        }
        ThreadWatch.finish(w, "transfer");
        ThreadWatch.finish(probe, "a thread reading account 9");
    }

    @Test
    void lowerIdFirstWhenMoneyGoesToTheLowerId() throws InterruptedException {
        Account low = new Account(3, 100);
        Account high = new Account(9, 100);
        lowerIdFirst(low, high, true);
        assertEquals(110, low.balance());
        assertEquals(90, high.balance());
    }

    @Test
    void lowerIdFirstWhenMoneyGoesToTheHigherId() throws InterruptedException {
        Account low = new Account(3, 100);
        Account high = new Account(9, 100);
        lowerIdFirst(low, high, false);
        assertEquals(90, low.balance());
        assertEquals(110, high.balance());
    }

    // ---- many threads ----

    @Test
    void withdrawNeverOversells() throws InterruptedException {
        for (int trial = 0; trial < 5; trial++) {
            Account a = new Account(1, 10_000);
            AtomicInteger ok = new AtomicInteger();
            List<Thread> ts = new ArrayList<>();
            for (int t = 0; t < 8; t++) {
                ts.add(ThreadWatch.start(() -> {
                    for (int i = 0; i < 2_000; i++) {
                        if (a.withdraw(1)) {
                            ok.incrementAndGet();
                        }
                    }
                }));
            }
            for (Thread t : ts) {
                ThreadWatch.finish(t, "withdrawing");
            }
            assertEquals(10_000, ok.get(), "16,000 withdraw(1) calls on 10,000 must succeed exactly 10,000 times");
            assertEquals(0, a.balance());
        }
    }

    @Test
    void oppositeTransfersFinish() throws InterruptedException {
        Account a = new Account(5, 1_000);
        Account b = new Account(6, 1_000);
        Thread t1 = ThreadWatch.start(() -> {
            for (int i = 0; i < 50_000; i++) {
                Account.transfer(a, b, 1);
            }
        });
        Thread t2 = ThreadWatch.start(() -> {
            for (int i = 0; i < 50_000; i++) {
                Account.transfer(b, a, 1);
            }
        });
        long deadline = System.currentTimeMillis() + 5_000;
        t1.join(5_000);
        t2.join(Math.max(1, deadline - System.currentTimeMillis()));
        if (t1.isAlive() || t2.isAlive()) {
            fail("transfer(a, b) and transfer(b, a) on two threads never finished: a deadlock. Lock the lower id first");
        }
        assertEquals(2_000, a.balance() + b.balance());
    }

    /** Sums the balances while holding every account's lock, taken in id order. */
    private static int lockedSum(Account[] byId, int i) {
        if (i == byId.length) {
            return 0;
        }
        synchronized (byId[i]) {
            return byId[i].balance() + lockedSum(byId, i + 1);
        }
    }

    @Test
    void manyRandomTransfersKeepTheTotal() throws InterruptedException {
        int[] ids = {40, 7, 23, 3, 91, 15};
        Account[] accounts = new Account[ids.length];
        for (int i = 0; i < ids.length; i++) {
            accounts[i] = new Account(ids[i], 1_000);
        }
        Account[] byId = accounts.clone();
        Arrays.sort(byId, Comparator.comparingInt(Account::id));
        AtomicBoolean negative = new AtomicBoolean(false);
        List<Thread> ts = new ArrayList<>();
        for (int t = 0; t < 8; t++) {
            Random rnd = new Random(t);
            ts.add(ThreadWatch.start(() -> {
                for (int i = 0; i < 20_000; i++) {
                    int f = rnd.nextInt(accounts.length);
                    int g = (f + 1 + rnd.nextInt(accounts.length - 1)) % accounts.length;
                    Account.transfer(accounts[f], accounts[g], 1 + rnd.nextInt(50));
                    if (accounts[f].balance() < 0) {
                        negative.set(true);
                    }
                }
            }));
        }
        // An observer takes every lock in id order and checks the total, again and again.
        AtomicBoolean done = new AtomicBoolean(false);
        List<Integer> wrongTotals = Collections.synchronizedList(new ArrayList<>());
        Thread observer = ThreadWatch.start(() -> {
            while (!done.get()) {
                int total = lockedSum(byId, 0);
                if (total != 6_000 && wrongTotals.size() < 5) {
                    wrongTotals.add(total);
                }
                Thread.yield();
            }
        });
        long deadline = System.currentTimeMillis() + 5_000;
        for (Thread t : ts) {
            t.join(Math.max(1, deadline - System.currentTimeMillis()));
        }
        if (ts.stream().anyMatch(Thread::isAlive)) {
            fail("8 threads making 20,000 transfers each did not finish within 5 seconds: a deadlock? Lock the lower id first");
        }
        done.set(true);
        ThreadWatch.finish(observer, "the thread checking the total");
        int total = 0;
        for (Account a : accounts) {
            total += a.balance();
        }
        assertEquals(6_000, total, "money was created or lost");
        assertFalse(negative.get(), "a balance went below 0");
        assertTrue(wrongTotals.isEmpty(), "while holding every account's lock, the total was " + wrongTotals
                + " instead of 6000: money was seen half-way through a transfer. Hold the locks of both Account objects "
                + "while the money moves");
    }
}
