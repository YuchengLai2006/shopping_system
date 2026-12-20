package io.fluentqb.generator;

import io.fluentqb.dialect.DatabaseDialect;
import io.fluentqb.model.ColumnExpression;
import io.fluentqb.model.Expression;
import io.fluentqb.model.Query;
import io.fluentqb.model.SelectQuery;
import io.fluentqb.security.IdentifierPolicy;

import java.util.Objects;

/** 預設 SQL 產生器：只依 Query Model 與方言產生 SQL，完全不接觸 JDBC。 */
public final class DefaultSqlGenerator implements SqlGenerator {

    private final DatabaseDialect dialect;
    private final IdentifierPolicy identifierPolicy;

    public DefaultSqlGenerator(DatabaseDialect dialect, IdentifierPolicy identifierPolicy) {
        this.dialect = Objects.requireNonNull(dialect, "dialect");
        this.identifierPolicy = Objects.requireNonNull(identifierPolicy, "identifierPolicy");
    }

    @Override
    public SqlExecutionPlan generate(Query query) {
        Objects.requireNonNull(query, "query");
        if (query instanceof SelectQuery select) {
            return generateSelect(select);
        }
        throw new UnsupportedOperationException("Unsupported query type: " + query.getClass().getName());
    }

    private SqlExecutionPlan generateSelect(SelectQuery query) {
        SqlBuilder sql = new SqlBuilder(dialect, identifierPolicy);
        sql.keyword("SELECT ");
        if (query.isSelectAll()) {
            sql.keyword("*");
        } else {
            boolean first = true;
            for (Expression column : query.columns()) {
                if (!first) {
                    sql.keyword(", ");
                }
                first = false;
                writeExpression(sql, column);
            }
        }
        sql.keyword(" FROM ").identifier(query.table());
        return sql.build();
    }

    private void writeExpression(SqlBuilder sql, Expression expression) {
        if (expression instanceof ColumnExpression column) {
            sql.identifier(column.name());
            return;
        }
        throw new UnsupportedOperationException("Unsupported expression type: " + expression.getClass().getName());
    }
}
