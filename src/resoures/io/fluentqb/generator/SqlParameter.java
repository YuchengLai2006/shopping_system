package io.fluentqb.generator;

import java.util.Objects;

/** SQL 參數綁定值，同時保留值與其 Java 型別。 */
public record SqlParameter(Object value, Class<?> type) {

    public SqlParameter {
        Objects.requireNonNull(type, "type");
    }

    public static SqlParameter of(Object value) {
        return new SqlParameter(value, value == null ? Object.class : value.getClass());
    }
}
