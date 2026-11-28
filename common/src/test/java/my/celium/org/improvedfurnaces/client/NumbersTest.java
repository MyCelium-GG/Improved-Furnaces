package my.celium.org.improvedfurnaces.client;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class NumbersTest {
    @Test
    void shortNumbers() {
        assertEquals("0", Numbers.count(0));
        assertEquals("999", Numbers.count(999));
        assertEquals("1k", Numbers.count(1000));
        assertEquals("1.2k", Numbers.count(1250));
        assertEquals("9.9k", Numbers.count(9999));
        assertEquals("12k", Numbers.count(12_345));
        assertEquals("999k", Numbers.count(999_999));
        assertEquals("1.5M", Numbers.count(1_500_000));
    }

    @Test
    void times() {
        assertEquals("0:01", Numbers.time(1));
        assertEquals("0:10", Numbers.time(200));
        assertEquals("12:03", Numbers.time((12 * 60 + 3) * 20));
        assertEquals("1h 05m", Numbers.time((3600 + 5 * 60) * 20));
    }

    @Test
    void xp() {
        assertEquals("0", Numbers.xp(0f));
        assertEquals("3.5", Numbers.xp(3.5f));
        assertEquals("120", Numbers.xp(120.4f));
        assertEquals("1.5k", Numbers.xp(1500f));
    }
}
