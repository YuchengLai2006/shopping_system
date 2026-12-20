package io.fluentqb.model;

import java.util.Objects;

/** 欄位參照，名稱可帶表名前綴，例如 {@code ORDERS.order_id}。識別字的合法性由 security 層與 SQL 產生器檢查。 */
public record ColumnExpression(String name) implements Expression {

    public ColumnExpression {
        Objects.requireNonNull(name, "name");
        if (name.isBlank()) {
            throw new IllegalArgumentException("column name must not be blank");
        }
    }
}
