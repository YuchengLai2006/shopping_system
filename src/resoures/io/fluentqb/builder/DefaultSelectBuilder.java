package io.fluentqb.builder;

import io.fluentqb.api.SelectBuilder;
import io.fluentqb.generator.SqlExecutionPlan;
import io.fluentqb.model.ColumnExpression;
import io.fluentqb.model.Expression;
import io.fluentqb.model.SelectQuery;
import io.fluentqb.security.IdentifierPolicy;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/** SelectBuilder 的實作：只組裝 SelectQuery，不產生 SQL、不碰 JDBC。 */
public final class DefaultSelectBuilder implements SelectBuilder {

    private final String table;
    private final List<Expression> columns = new ArrayList<>();
    private final IdentifierPolicy identifierPolicy;
    private final QueryDispatcher dispatcher;

    public DefaultSelectBuilder(String table, IdentifierPolicy identifierPolicy, QueryDispatcher dispatcher) {
        this.identifierPolicy = Objects.requireNonNull(identifierPolicy, "identifierPolicy");
        this.dispatcher = Objects.requireNonNull(dispatcher, "dispatcher");
        this.table = identifierPolicy.validate(table);
    }

    @Override
    public SelectBuilder select(String... names) {
        Objects.requireNonNull(names, "columns");
        if (names.length == 0) {
            throw new IllegalArgumentException("select(...) requires at least one column");
        }
        // 先全部驗證通過才寫入，避免部分欄位已加入後才失敗
        List<Expression> validated = new ArrayList<>(names.length);
        for (String name : names) {
            validated.add(new ColumnExpression(identifierPolicy.validate(name)));
        }
        columns.addAll(validated);
        return this;
    }

    @Override
    public SelectQuery build() {
        return new SelectQuery(table, columns);
    }

    @Override
    public SqlExecutionPlan toPlan() {
        return dispatcher.plan(build());
    }

    @Override
    public List<Map<String, Object>> execute() {
        return fetch();
    }

    @Override
    public List<Map<String, Object>> fetch() {
        return dispatcher.fetch(build());
    }
}
