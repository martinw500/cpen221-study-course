package practice.exam;

/**
 * A bank account shared by many teller threads at once. Do not change any method
 * signature, the fields, the constructor or id().
 *
 * <p>Thread safety, the monitor pattern: the account object itself ({@code this}) is
 * the lock for its balance. Every method that reads or writes {@code balance} must
 * hold that lock, so a thread that holds {@code synchronized (account)} makes every
 * other thread's deposit, withdraw, balance and transfer on that account wait.
 *
 * <p>The grading tests check, with many threads:
 * <ul>
 *   <li>deposit, withdraw and balance wait while another thread holds the account's lock;</li>
 *   <li>transfer holds the locks of both accounts while it checks and moves the money,
 *       and always takes the lock of the account with the lower id first, whichever
 *       way the money goes, so two opposite transfers can never deadlock;</li>
 *   <li>no deposit, withdrawal or transfer is ever lost, no balance goes below 0, and
 *       money is never seen half-way: gone from one account but not yet in the other;</li>
 *   <li>8 threads making 20,000 random transfers each finish within a few seconds.</li>
 * </ul>
 */
public final class Account {
    // Rep invariant: balance >= 0.
    // Thread safety: id is final and an int, so it never changes; balance is guarded
    // by the lock of this account.
    private final int id;
    private int balance;

    /**
     * Makes an account. Different accounts must have different ids.
     *
     * @throws IllegalArgumentException if balance < 0
     */
    public Account(int id, int balance) {
        if (balance < 0) {
            throw new IllegalArgumentException("negative balance");
        }
        this.id = id;
        this.balance = balance;
    }

    /** This account's id. It never changes, so it needs no lock. */
    public int id() {
        return id;
    }

    /** The current balance. Holds this account's lock while it reads. */
    public synchronized int balance() {
        return balance;
    }

    /**
     * Adds amount to the balance.
     *
     * @throws IllegalArgumentException if amount <= 0
     */
    public synchronized void deposit(int amount) {
        if (amount <= 0) {
            throw new IllegalArgumentException("amount must be positive");
        }
        balance += amount;
    }

    /**
     * If the balance is at least amount, takes amount out and returns true.
     * Otherwise changes nothing and returns false. The check and the update
     * happen under one lock.
     *
     * @throws IllegalArgumentException if amount <= 0
     */
    public synchronized boolean withdraw(int amount) {
        if (amount <= 0) {
            throw new IllegalArgumentException("amount must be positive");
        }
        if (balance < amount) {
            return false;
        }
        balance -= amount;
        return true;
    }

    /**
     * If from has at least amount, moves amount from from to to and returns true.
     * Otherwise changes nothing and returns false. Holds the locks of both accounts
     * while it checks and moves the money, taking the lock of the account with the
     * lower id first.
     *
     * @throws IllegalArgumentException if from or to is null, if from and to are the
     *         same account, or if amount <= 0
     */
    public static boolean transfer(Account from, Account to, int amount) {
        if (from == null || to == null || from == to || amount <= 0) {
            throw new IllegalArgumentException("bad transfer");
        }
        Account first = from.id < to.id ? from : to;
        Account second = first == from ? to : from;
        synchronized (first) {
            synchronized (second) {
                if (from.balance < amount) {
                    return false;
                }
                from.balance -= amount;
                to.balance += amount;
                return true;
            }
        }
    }
}
