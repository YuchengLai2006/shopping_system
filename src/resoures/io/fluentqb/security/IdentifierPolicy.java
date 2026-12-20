package io.fluentqb.security;

/**
 * 識別字政策。表名與欄位名無法用 JDBC 佔位符綁定，
 * 因此在寫入 SQL 之前必須通過此政策（或由實作端接上可信的 schema metadata）。
 */
public interface IdentifierPolicy {

    /**
     * 驗證識別字。
     *
     * @return 通過驗證的原始識別字
     * @throws InvalidIdentifierException 不合法時
     */
    String validate(String identifier);
}
