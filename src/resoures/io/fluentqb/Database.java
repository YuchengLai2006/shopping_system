package io.fluentqb;

import io.fluentqb.api.SelectBuilder;
import io.fluentqb.builder.DefaultSelectBuilder;
import io.fluentqb.builder.QueryDispatcher;
import io.fluentqb.dialect.DatabaseDialect;
import io.fluentqb.execution.ConnectionProvider;
import io.fluentqb.execution.DataSourceConnectionProvider;
import io.fluentqb.execution.JdbcQueryExecutor;
import io.fluentqb.execution.QueryExecutor;
import io.fluentqb.generator.DefaultSqlGenerator;
import io.fluentqb.generator.SqlExecutionPlan;
import io.fluentqb.generator.SqlGenerator;
import io.fluentqb.model.Query;
import io.fluentqb.security.IdentifierPolicy;
import io.fluentqb.security.PatternIdentifierPolicy;

import javax.sql.DataSource;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/** 開發者入口（Facade）：建立各類 Fluent Builder，並把 Builder 接到 SQL 產生器與執行器。 */
public final class Database {

    private final IdentifierPolicy identifierPolicy;
    private final QueryDispatcher dispatcher;

    public Database(SqlGenerator generator, QueryExecutor executor, IdentifierPolicy identifierPolicy) {
        Objects.requireNonNull(generator, "generator");
        Objects.requireNonNull(executor, "executor");
        this.identifierPolicy = Objects.requireNonNull(identifierPolicy, "identifierPolicy");
        this.dispatcher = new QueryDispatcher() {
            @Override
            public SqlExecutionPlan plan(Query query) {
                return generator.generate(query);
            }

            @Override
            public List<Map<String, Object>> fetch(Query query) {
                return executor.fetch(generator.generate(query));
            }
        };
    }

    /** 以預設識別字政策、預設產生器與 JDBC 執行器組成 Database。 */
    public static Database create(ConnectionProvider connections, DatabaseDialect dialect) {
        IdentifierPolicy policy = PatternIdentifierPolicy.standard();
        return new Database(new DefaultSqlGenerator(dialect, policy), new JdbcQueryExecutor(connections), policy);
    }

    public static Database create(DataSource dataSource, DatabaseDialect dialect) {
        return create(new DataSourceConnectionProvider(dataSource), dialect);
    }

    /** 以 {@code table} 為來源表開始一個 SELECT。 */
    public SelectBuilder select(String table) {
        return new DefaultSelectBuilder(table, identifierPolicy, dispatcher);
    }
}
