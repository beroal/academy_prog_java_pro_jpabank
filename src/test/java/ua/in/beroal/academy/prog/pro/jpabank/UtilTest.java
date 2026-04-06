package ua.in.beroal.academy.prog.pro.jpabank;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.Test;

public class UtilTest {

    @Test
    public void testParseFixedPointN_0() {
        assertThrows(IllegalArgumentException.class, () -> Util.parseFixedPointN("38", -1));
    }

    @Test
    public void testParseFixedPointN_1() {
        assertEquals(0, Util.parseFixedPointN("0", 3));
    }

    @Test
    public void testParseFixedPointN_2() {
        assertThrows(NumberFormatException.class, () -> Util.parseFixedPointN("", 2));
    }

    @Test
    public void testParseFixedPointN_3() {
        assertEquals(725, Util.parseFixedPointN("725.", 0));
    }

    @Test
    public void testParseFixedPointN_4() {
        assertEquals(72500, Util.parseFixedPointN("725.", 2));
    }

    @Test
    public void testParseFixedPointN_5() {
        assertEquals(-356, Util.parseFixedPointN("-356", 0));
    }

    @Test
    public void testParseFixedPointN_6() {
        assertThrows(NumberFormatException.class, () -> Util.parseFixedPointN("76.54321", 4));
    }

    @Test
    public void testParseFixedPointN_7() {
        assertEquals(3818943, Util.parseFixedPointN("38.18943", 5));
    }

    @Test
    public void testParseFixedPointN_8() {
        assertEquals(-92370, Util.parseFixedPointN("-92.37", 3));
    }

    @Test
    public void testParseFixedPointN_9() {
        assertEquals(-92370, Util.parseFixedPointN("-92.370", 3));
    }

    @Test
    public void testParseFixedPointN_10() {
        assertEquals(6370, Util.parseFixedPointN("6.3700", 3));
    }

    @Test
    public void testPower10Zero() {
        assertEquals(1, Util.power10(0));
    }

    @Test
    public void testPower10Pos() {
        assertEquals(100000, Util.power10(5));
    }

    @Test
    public void testPower10Neg() {
        assertThrows(IllegalArgumentException.class, () -> Util.power10(-1));
    }

    @Test
    public void testInBoundsLower() {
        assertEquals(false, Util.inBounds(3).test(-1));
    }

    @Test
    public void testInBoundsIn0() {
        assertEquals(true, Util.inBounds(3).test(0));
    }

    @Test
    public void testInBoundsIn1() {
        assertEquals(true, Util.inBounds(3).test(2));
    }

    @Test
    public void testInBoundsHigher() {
        assertEquals(false, Util.inBounds(3).test(3));
    }

    @Test
    public void testFormatAmount_0() {
        assertEquals("-1563.289", Util.formatAmount(-1563289, 3));
    }

    @Test
    public void testFormatAmount_1() {
        assertEquals("4729.10", Util.formatAmount(472910, 2));
    }

    @Test
    public void testFormatAmount_2() {
        assertEquals("4729", Util.formatAmount(4729, 0));
    }

    @Test
    public void testFormatAmount_3() {
        assertEquals("-482", Util.formatAmount(-482, 0));
    }

    @Test
    public void testFormatAmount_4() {
        assertEquals("20.00", Util.formatAmount(2000, 2));
    }
}
