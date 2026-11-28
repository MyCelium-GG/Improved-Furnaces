package my.celium.org.improvedfurnaces.client;

import java.util.Locale;

/** Short numbers and times for the panels. No game classes, so it is unit tested. */
final class Numbers {
    private Numbers() {
    }

    /** Short numbers: "64", "1.2k", "12k", "345k", "1.5M". */
    static String count(long n) {
        if (n < 1000) {
            return Long.toString(n);
        }
        if (n < 1_000_000) {
            return shortened(n / 1000.0, "k");
        }
        return shortened(n / 1_000_000.0, "M");
    }

    private static String shortened(double value, String unit) {
        if (value >= 10) {
            return (long) Math.floor(value) + unit;
        }
        double tenths = Math.floor(value * 10) / 10;
        return (tenths == Math.floor(tenths) ? Long.toString((long) tenths) : String.format(Locale.ROOT, "%.1f", tenths)) + unit;
    }

    /** "12", "3.5". */
    static String xp(float xp) {
        if (xp >= 1000) {
            return count(Math.round(xp));
        }
        return xp >= 100 || xp == Math.floor(xp) ? Integer.toString(Math.round(xp)) : String.format(Locale.ROOT, "%.1f", xp);
    }

    /** "0:45", "12:03", "1h 02m". */
    static String time(int ticks) {
        int seconds = (ticks + 19) / 20;
        int h = seconds / 3600;
        int m = seconds / 60 % 60;
        int s = seconds % 60;
        return h > 0 ? String.format(Locale.ROOT, "%dh %02dm", h, m) : String.format(Locale.ROOT, "%d:%02d", m, s);
    }
}
