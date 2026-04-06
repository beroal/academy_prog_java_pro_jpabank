package ua.in.beroal.academy.prog.pro.jpabank;

import jakarta.persistence.Query;
import java.util.regex.Pattern;

/**
 * Creates an SQL condition for searching text.
 */
public class ContainingIgnoreCaseCond {

    public static final String LIKE_SPECIAL_CHARS = "%_";
    public static final int LIKE_ESCAPE_CHAR = '!';
    public static final Pattern LIKE_SPECIAL_CHAR_PATTERN = Pattern.compile(
            String.format("[%s%c]", LIKE_SPECIAL_CHARS, LIKE_ESCAPE_CHAR)
    );

    public static String prependPattern(Pattern pattern, String with, String a) {
        return pattern.matcher(a).replaceAll(with + "$0");
    }

    public static String escapeForLike(String a) {
        return prependPattern(LIKE_SPECIAL_CHAR_PATTERN, new String(Character.toChars(LIKE_ESCAPE_CHAR)), a);
    }

    private final String parameter;

    /**
     *
     * @param parameter JPQL parameter
     */
    public ContainingIgnoreCaseCond(String parameter) {
        this.parameter = parameter;
    }

    /**
     * See the returned value.
     *
     * The parameter value can be set with {@link #setParameter(jakarta.persistence.Query, java.lang.String)}.
     *
     * @param expr The SQL expression of a character type.
     * @return The condition expected by the SQL "where" clause which means that {@code expr} contains the parameter
     * value, ignoring case.
     */
    public String get(String expr) {
        return String.format("upper(%s) like upper(:%s) escape '%c'", expr, parameter, LIKE_ESCAPE_CHAR);
    }

    /**
     * Sets the parameter value to {@code value} in {@code query}.
     *
     * @param query
     * @param value
     * @return
     */
    public Query setParameter(Query query, String value) {
        return query.setParameter(parameter, String.format("%%%s%%", escapeForLike(value)));
    }
}
