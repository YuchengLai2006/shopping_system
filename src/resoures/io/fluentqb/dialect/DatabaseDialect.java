package io.fluentqb.dialect;

/**
 * 資料庫方言：只負責「語法策略」（識別字引號、之後的分頁等），不負責組裝整句 SQL，
 * 也不持有參數。整句 SQL 與參數順序由 SqlGenerator 搭配 SqlBuilder 統一處理。
 * 新增資料庫時只需新增實作，不需修改 Fluent API 或 Query Model。
 */
public interface DatabaseDialect {

    String name();

    /** 為單一識別字片段加上引號（呼叫端必須已通過識別字政策）。 */
    String quoteIdentifier(String segment);

    /** 為以 '.' 分隔的限定名稱（例如 ORDERS.order_id）逐段加上引號。 */
    default String quoteQualifiedIdentifier(String identifier) {
        StringBuilder out = new StringBuilder();
        int start = 0;
        while (true) {
            int dot = identifier.indexOf('.', start);
            String segment = dot < 0 ? identifier.substring(start) : identifier.substring(start, dot);
            out.append(quoteIdentifier(segment));
            if (dot < 0) {
                return out.toString();
            }
            out.append('.');
            start = dot + 1;
        }
    }
}
