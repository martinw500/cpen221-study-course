package practice.exam;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

@Tag("smoke")
class AccountSmokeTest {
    @Test
    void depositAndWithdraw() {
        Account a = new Account(1, 100);
        a.deposit(50);
        assertEquals(150, a.balance());
        assertTrue(a.withdraw(30));
        assertEquals(120, a.balance());
    }

    @Test
    void withdrawTooMuchChangesNothing() {
        Account a = new Account(1, 20);
        assertFalse(a.withdraw(21), "only 20 in the account");
        assertEquals(20, a.balance());
    }

    @Test
    void transferMovesMoney() {
        Account a = new Account(1, 100);
        Account b = new Account(2, 5);
        assertTrue(Account.transfer(a, b, 40));
        assertEquals(60, a.balance());
        assertEquals(45, b.balance());
    }

    @Test
    void depositRejectsZero() {
        assertThrows(IllegalArgumentException.class, () -> new Account(1, 0).deposit(0));
    }

    @Test
    void twoThreadsDepositing() throws InterruptedException {
        Account a = new Account(1, 0);
        Runnable job = () -> {
            for (int i = 0; i < 10_000; i++) {
                a.deposit(1);
            }
        };
        Thread t1 = new Thread(job);
        Thread t2 = new Thread(job);
        t1.start();
        t2.start();
        t1.join();
        t2.join();
        assertEquals(20_000, a.balance(), "a deposit was lost");
    }
}
