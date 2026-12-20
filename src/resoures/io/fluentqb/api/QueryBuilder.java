package io.fluentqb.api;

import io.fluentqb.model.Query;

/** 所有 Fluent Builder 的共同介面：每次呼叫都在累積結構化的 Query Model。 */
public interface QueryBuilder<T extends Query> {

    /** 取得目前累積的 Query Model（不可變快照）。 */
    T build();
}
