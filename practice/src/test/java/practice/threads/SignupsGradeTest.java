package practice.threads;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

@Tag("grade")
class SignupsGradeTest {
    @Test
    void signAndSizeShareALock() throws Exception {
        Signups sheet = new Signups();
        sheet.sign("Ada");
        assertEquals(1, sheet.size());
        String src = Files.readString(Path.of("src/main/java/practice/threads/Signups.java"));
        src = src.replaceAll("(?s)/\\*.*?\\*/|//[^\\n]*", "");
        assertTrue(src.contains("synchronized"),
                "the check-then-add has to be one critical section. synchronized does that");
    }

    @Test
    void twoThreadsDoNotLoseOrDuplicateNames() throws Exception {
        int n = 4_000;
        for (int trial = 0; trial < 20; trial++) {
            Signups sheet = new Signups();
            Thread a = new Thread(() -> {
                for (int i = 0; i < n; i++) {
                    sheet.sign("shared");
                    sheet.sign("a" + i);
                }
            });
            Thread b = new Thread(() -> {
                for (int i = 0; i < n; i++) {
                    sheet.sign("shared");
                    sheet.sign("b" + i);
                }
            });
            a.start();
            b.start();
            a.join();
            b.join();
            assertEquals(1 + 2 * n, sheet.size(),
                    "one shared name plus a0.. and b0... A data race drops a name or stores shared twice");
        }
    }
}
