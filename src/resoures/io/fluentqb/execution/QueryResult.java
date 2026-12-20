package io.fluentqb.execution;

/** INSERT / UPDATE / DELETE 的執行結果。 */
public record QueryResult(long affectedRows) {
}
