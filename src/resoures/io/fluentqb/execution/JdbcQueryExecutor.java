package io.fluentqb.execution;

import io.fluentqb.generator.SqlExecutionPlan;
import io.fluentqb.generator.SqlParameter;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.SQLException;
import java.sql.Types;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/** 以 PreparedStatement 執行計畫；所有執行期的值都透過參數綁定傳入。 */
public final class JdbcQueryExecutor implements QueryExecutor {

    private final ConnectionProvider connections;

    public JdbcQueryExecutor(ConnectionProvider connections) {
        this.connections = Objects.requireNonNull(connections, "connections");
    }

    @Override
    public QueryResult execute(SqlExecutionPlan plan) {
        return run(plan, statement -> new QueryResult(statement.executeUpdate()));
    }

    @Override
    public List<Map<String, Object>> fetch(SqlExecutionPlan plan) {
        return run(plan, statement -> {
            try (ResultSet rs = statement.executeQuery()) {
                return readRows(rs);
            }
        });
    }

    @FunctionalInterface
    private interface StatementAction<R> {
        R apply(PreparedStatement statement) throws SQLException;
    }

    private <R> R run(SqlExecutionPlan plan, StatementAction<R> action) {
        Objects.requireNonNull(plan, "plan");
        Connection connection;
        try {
            connection = connections.acquire();
        } catch (SQLException e) {
            throw DataAccessException.connectionFailure(e);
        }
        DataAccessException failure = null;
        try (PreparedStatement statement = connection.prepareStatement(plan.sql())) {
            bind(statement, plan.parameters());
            return action.apply(statement);
        } catch (SQLException e) {
            failure = DataAccessException.executionFailure(plan.sql(), e);
            throw failure;
        } finally {
            try {
                connections.release(connection);
            } catch (SQLException e) {
                if (failure != null) {
                    failure.addSuppressed(e);
                } else {
                    throw DataAccessException.connectionFailure(e);
                }
            }
        }
    }

    private static void bind(PreparedStatement statement, List<SqlParameter> parameters) throws SQLException {
        for (int i = 0; i < parameters.size(); i++) {
            Object value = parameters.get(i).value();
            if (value == null) {
                statement.setNull(i + 1, Types.NULL);
            } else {
                statement.setObject(i + 1, value);
            }
        }
    }

    private static List<Map<String, Object>> readRows(ResultSet rs) throws SQLException {
        ResultSetMetaData meta = rs.getMetaData();
        int columns = meta.getColumnCount();
        List<Map<String, Object>> rows = new ArrayList<>();
        while (rs.next()) {
            Map<String, Object> row = new LinkedHashMap<>();
            for (int i = 1; i <= columns; i++) {
                row.put(meta.getColumnLabel(i), rs.getObject(i));
            }
            rows.add(row);
        }
        return rows;
    }
}
