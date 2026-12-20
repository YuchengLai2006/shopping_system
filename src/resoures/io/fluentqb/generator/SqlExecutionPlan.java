package io.fluentqb.generator;

import java.util.List;
import java.util.Objects;

/** 可執行的 SQL 計畫：SQL 字串（只含佔位符，不含執行期的值）與有序參數清單。 */
public record SqlExecutionPlan(String sql, List<SqlParameter> parameters) {

    public SqlExecutionPlan {
        Objects.requireNonNull(sql, "sql");
        if (sql.isBlank()) {
            throw new IllegalArgumentException("sql must not be blank");
        }
        parameters = List.copyOf(Objects.requireNonNull(parameters, "parameters"));
    }
}
