package io.fluentqb.builder;

import io.fluentqb.generator.SqlExecutionPlan;
import io.fluentqb.model.Query;

import java.util.List;
import java.util.Map;

/**
 * Builder 與「產生 SQL / 執行 JDBC」之間的唯一接點。
 * Builder 只依賴這個介面，因此不含任何 JDBC 或 SQL 產生邏輯。
 */
public interface QueryDispatcher {

    SqlExecutionPlan plan(Query query);

    List<Map<String, Object>> fetch(Query query);
}
