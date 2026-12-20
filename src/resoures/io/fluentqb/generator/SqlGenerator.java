package io.fluentqb.generator;

import io.fluentqb.model.Query;

/** 將 Query Model 轉成執行計畫。實作不得依賴 JDBC。 */
public interface SqlGenerator {

    SqlExecutionPlan generate(Query query);
}
