package ua.in.beroal.academy.prog.pro.jpabank;

import java.util.function.Function;
import java.util.function.Predicate;

public class Util {

    public static int power10(int n) {
        if (n < 0) {
            throw new IllegalArgumentException("The argument must be nonnegative.");
        }
        int r = 1;
        for (; n-- != 0;) {
            r *= 10;
        }
        return r;
    }

    public static Predicate<Integer> inBounds(int size) {
        return i -> 0 <= i && i < size;
    }

    public static Function<String, Integer> parseI(int size) {
        return s -> {
            int r = Integer.parseInt(s);
            if (!inBounds(size).test(r)) {
                throw new IndexOutOfBoundsException();
            }
            return r;
        };
    }

    /**
     * Parses a fixed-point number.
     *
     * @param s
     * @param fracDigitN
     * @return The number represented by {@code s} in the fixed-point decimal notation with at most {@code fracDigitN}
     * non-zero fractional digits.
     */
    public static long parseFixedPointN(String s, int fracDigitN) {
        if (fracDigitN < 0) {
            throw new IllegalArgumentException("the number of fractional digits must be nonnegative");
        }
        int pointI = s.indexOf('.');
        if (pointI < 0) {
            return Long.parseLong(s) * power10(fracDigitN);
        } else {
            int fracPartStart = pointI + 1;
            int actualFracDigitN = s.length() - fracPartStart;
            if (actualFracDigitN > 0 && s.charAt(fracPartStart) == '+') {
                throw new NumberFormatException("the fractional part begins with the illegal character ('+')");
            }
            long fracPart = actualFracDigitN == 0 ? 0 : Long.parseLong(s, fracPartStart, s.length(), 10);
            if (fracPart < 0) {
                throw new NumberFormatException("the fractional part begins with the illegal character ('-')");
            }
            long intPart = pointI == 0 && actualFracDigitN != 0 ? 0 : Long.parseLong(s, 0, pointI, 10);
            long absIntPart = Math.abs(intPart);
            long absR;
            if (actualFracDigitN <= fracDigitN) {
                absR = (absIntPart * power10(actualFracDigitN) + fracPart) * power10(fracDigitN - actualFracDigitN);
            } else {
                int superfluousDigitN = actualFracDigitN - fracDigitN;
                int superfluousDigitFactor = power10(superfluousDigitN);
                if (fracPart % superfluousDigitFactor != 0) {
                    throw new NumberFormatException("the fractional part contains superfluous non-zero digits");
                }
                absR = absIntPart * power10(fracDigitN) + fracPart / superfluousDigitFactor;
            }
            return intPart < 0 ? -absR : absR;
        }
    }

    public static long parseAmount(String s, int fracDigitN) {
        long r = Util.parseFixedPointN(s, fracDigitN);
        if (r < 0) {
            throw new IllegalAmount();
        }
        return r;
    }

    public static String formatAmount(long n, int fracDigitN) {
        if (fracDigitN < 0) {
            throw new IllegalArgumentException("the number of fractional digits must be nonnegative");
        }
        if (fracDigitN == 0) {
            return String.format("%d", n);
        }
        long absN = Math.abs(n);
        int fracFactor = power10(fracDigitN);
        String t = String.format("%%s%%d.%%0%dd", fracDigitN);
        return String.format(t,
                n < 0 ? "-" : "",
                absN / fracFactor,
                absN % fracFactor
        );
    }

    /**
     * @param numerator
     * @param denominator
     * @return The rational number {@code numerator / denominator} rounded to the closest integer. In case of a tie,
     * rounded up.
     */
    static long roundRationalN(long numerator, long denominator) {
        return (numerator + denominator / 2) / denominator;
    }
}
