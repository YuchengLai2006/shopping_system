package io.fluentqb.model;

import java.util.List;
import java.util.Objects;

/**
 * SELECT 查詢模型（不可變）。
 * columns 為空代表選取全部欄位。
 */
public record SelectQuery(String table, List<Expression> columns) implements Query {

    public SelectQuery {
        Objects.requireNonNull(table, "table");
        if (table.isBlank()) {
            throw new IllegalArgumentException("table must not be blank");
        }
        // List.copyOf 會拒絕 null 元素，並回傳不可變清單，避免外部修改內部狀態
        columns = List.copyOf(Objects.requireNonNull(columns, "columns"));
    }

    public boolean isSelectAll() {
        return columns.isEmpty();
    }
}
