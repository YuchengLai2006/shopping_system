package io.fluentqb.api;

import io.fluentqb.generator.SqlExecutionPlan;
import io.fluentqb.model.SelectQuery;

import java.util.List;
import java.util.Map;

/**
 * SELECT 的 Fluent API。{@code Database.select("ORDERS")} 的參數是來源表，
 * 欄位投影由 {@link #select(String...)} 另行指定；未指定時選取全部欄位。
 */
public interface SelectBuilder extends QueryBuilder<SelectQuery> {

    /** 追加要選取的欄位；至少需要一個欄位，可重複呼叫。 */
    SelectBuilder select(String... columns);

    /** 只產生 SQL 與參數，不執行。 */
    SqlExecutionPlan toPlan();

    /** 執行並回傳所有資料列，等同 {@link #fetch()}。 */
    List<Map<String, Object>> execute();

    List<Map<String, Object>> fetch();
}
