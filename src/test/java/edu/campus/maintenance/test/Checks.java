package edu.campus.maintenance.test;

final class Checks {
    static int assertions;
    private Checks() { }
    static void check(boolean condition, String message) {
        assertions++;
        if (!condition) throw new AssertionError(message);
    }
    static void throwsType(Class<? extends Throwable> type, Runnable action, String message) {
        assertions++;
        try { action.run(); }
        catch (Throwable ex) {
            if (type.isInstance(ex)) return;
            throw new AssertionError(message + ": unexpected " + ex, ex);
        }
        throw new AssertionError(message + ": no exception");
    }
}
