package io.fluentqb.execution;

import io.fluentqb.generator.SqlExecutionPlan;

import java.util.List;
import java.util.Map;

/** 只負責執行已產生好的計畫，不知道 Query Model 或方言。 */
public interface QueryExecutor {

    QueryResult execute(SqlExecutionPlan plan);

    List<Map<String, Object>> fetch(SqlExecutionPlan plan);
}
