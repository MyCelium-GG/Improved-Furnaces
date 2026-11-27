package my.celium.org.furnacecollect;

/**
 * Whether Furnace Collect started, i.e. Mycel is installed. Mixins run even without Mycel, so they
 * check this first; this class must never touch a Mycel class.
 */
public final class FurnaceGate {
    private static volatile boolean ready;

    private FurnaceGate() {
    }

    public static boolean ready() {
        return ready;
    }

    static void markReady() {
        ready = true;
    }
}
