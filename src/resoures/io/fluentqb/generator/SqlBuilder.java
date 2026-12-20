package io.fluentqb.generator;

import io.fluentqb.dialect.DatabaseDialect;
import io.fluentqb.security.IdentifierPolicy;

import java.util.ArrayList;
import java.util.List;

/**
 * 組裝 SQL 並依出現順序收集參數。
 * 只有三種寫入方式：固定關鍵字（由產生器程式碼提供）、通過政策的識別字、佔位符加參數。
 * 因此執行期的值不可能被串進 SQL 字串。
 */
public final class SqlBuilder {

    private final DatabaseDialect dialect;
    private final IdentifierPolicy identifierPolicy;
    private final StringBuilder sql = new StringBuilder();
    private final List<SqlParameter> parameters = new ArrayList<>();

    public SqlBuilder(DatabaseDialect dialect, IdentifierPolicy identifierPolicy) {
        this.dialect = java.util.Objects.requireNonNull(dialect, "dialect");
        this.identifierPolicy = java.util.Objects.requireNonNull(identifierPolicy, "identifierPolicy");
    }

    /** 只能傳入產生器程式碼內寫死的固定 SQL 片段，絕不可傳入使用者資料。 */
    public SqlBuilder keyword(String fixedFragment) {
        sql.append(fixedFragment);
        return this;
    }

    /** 驗證並加上引號後寫入識別字。 */
    public SqlBuilder identifier(String identifier) {
        sql.append(dialect.quoteQualifiedIdentifier(identifierPolicy.validate(identifier)));
        return this;
    }

    /** 寫入 {@code ?} 並登記參數。 */
    public SqlBuilder parameter(Object value) {
        sql.append('?');
        parameters.add(SqlParameter.of(value));
        return this;
    }

    public SqlExecutionPlan build() {
        return new SqlExecutionPlan(sql.toString(), parameters);
    }
}
