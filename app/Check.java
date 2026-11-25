// Test harness injected after the student's Main by runner.py. Not a public class.
class Check {
    private static final java.io.PrintStream OUT = System.out;

    private static String esc(String s) {
        return s.replace("\\", "\\\\").replace("\t", "\\t").replace("\r", "").replace("\n", "\\n");
    }

    private static String show(Object o) {
        if (o != null && o.getClass().isArray()) {
            String s = java.util.Arrays.deepToString(new Object[]{o});
            return s.substring(1, s.length() - 1);
        }
        return String.valueOf(o);
    }

    private static void emit(boolean pass, String name, String msg) {
        OUT.println("\n@@CASE\t" + (pass ? "pass" : "fail") + "\t" + esc(name) + "\t" + esc(msg));
        OUT.flush();
    }

    // Runs body on a daemon thread; body returns null for a pass, else the failure message.
    private static void run(String name, String passMsg, java.util.concurrent.Callable<String> body) {
        String[] fail = {null};
        Thread t = new Thread(() -> {
            try {
                fail[0] = body.call();
            } catch (Throwable e) {
                fail[0] = e.toString();
            }
        });
        t.setDaemon(true);
        t.start();
        try {
            t.join(3000);
        } catch (InterruptedException e) {
            return;
        }
        if (t.isAlive()) {
            emit(false, name, "never finished (stopped after 3 seconds). Look for an infinite loop.");
            OUT.println("\n@@END");
            OUT.flush();
            Runtime.getRuntime().halt(0);
        }
        if (fail[0] == null) emit(true, name, passMsg); else emit(false, name, fail[0]);
    }

    static void check(String name, Object expected, java.util.function.Supplier<Object> actual) {
        run(name, "", () -> {
            Object got = actual.get();
            return java.util.Objects.deepEquals(expected, got) ? null : "expected " + show(expected) + ", got " + show(got);
        });
    }

    static String capture(Runnable r) {
        java.io.ByteArrayOutputStream buf = new java.io.ByteArrayOutputStream();
        java.io.PrintStream old = System.out;
        System.setOut(new java.io.PrintStream(buf, true));
        try {
            r.run();
        } finally {
            System.setOut(old);
        }
        return buf.toString().replace("\r\n", "\n");
    }

    static void repeat(String name, int times, java.util.function.BooleanSupplier trial, String failMessage) {
        run(name, "passed " + times + " runs", () -> {
            for (int i = 0; i < times; i++) if (!trial.getAsBoolean()) return failMessage;
            return null;
        });
    }

    static void end() {
        OUT.println("\n@@END");
        OUT.flush();
    }
}
