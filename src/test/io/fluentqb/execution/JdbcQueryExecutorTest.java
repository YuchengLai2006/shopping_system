package io.fluentqb.execution;

import io.fluentqb.generator.SqlExecutionPlan;
import io.fluentqb.generator.SqlParameter;
import org.h2.jdbcx.JdbcDataSource;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class JdbcQueryExecutorTest {

    private JdbcDataSource dataSource;
    private CountingProvider provider;
    private JdbcQueryExecutor executor;

    /** 記錄 acquire / release 次數，用來驗證資源一定會被釋放。 */
    private static final class CountingProvider implements ConnectionProvider {
        private final ConnectionProvider delegate;
        final AtomicInteger acquired = new AtomicInteger();
        final AtomicInteger released = new AtomicInteger();

        CountingProvider(ConnectionProvider delegate) {
            this.delegate = delegate;
        }

        @Override
        public Connection acquire() throws SQLException {
            acquired.incrementAndGet();
            return delegate.acquire();
        }

        @Override
        public void release(Connection connection) throws SQLException {
            released.incrementAndGet();
            delegate.release(connection);
        }
    }

    @BeforeEach
    void setUp() throws SQLException {
        dataSource = new JdbcDataSource();
        dataSource.setURL("jdbc:h2:mem:" + UUID.randomUUID() + ";DB_CLOSE_DELAY=-1");
        try (Connection c = dataSource.getConnection(); Statement s = c.createStatement()) {
            s.execute("CREATE TABLE t (id BIGINT PRIMARY KEY, name VARCHAR(100), note VARCHAR(100))");
        }
        provider = new CountingProvider(new DataSourceConnectionProvider(dataSource));
        executor = new JdbcQueryExecutor(provider);
    }

    private static SqlExecutionPlan plan(String sql, Object... values) {
        return new SqlExecutionPlan(sql, Arrays.stream(values).map(SqlParameter::of).toList());
    }

    @Test
    void bindsParametersInOrderAndMapsRows() {
        executor.execute(plan("INSERT INTO t (id, name) VALUES (?, ?)", 1L, "alice"));
        executor.execute(plan("INSERT INTO t (id, name) VALUES (?, ?)", 2L, "bob"));

        List<Map<String, Object>> rows =
                executor.fetch(plan("SELECT id, name FROM t WHERE id = ? AND name = ?", 2L, "bob"));

        assertEquals(1, rows.size());
        assertEquals(2L, ((Number) rows.get(0).get("ID")).longValue());
        assertEquals("bob", rows.get(0).get("NAME"));
        assertEquals(List.of("ID", "NAME"), List.copyOf(rows.get(0).keySet()));
    }

    @Test
    void executeReportsAffectedRows() {
        executor.execute(plan("INSERT INTO t (id, name) VALUES (?, ?)", 1L, "a"));
        executor.execute(plan("INSERT INTO t (id, name) VALUES (?, ?)", 2L, "a"));
        QueryResult result = executor.execute(plan("UPDATE t SET note = ? WHERE name = ?", "n", "a"));
        assertEquals(2, result.affectedRows());
    }

    @Test
    void nullParametersAreBoundAsSqlNull() {
        executor.execute(plan("INSERT INTO t (id, name, note) VALUES (?, ?, ?)", 1L, "a", null));
        assertNull(executor.fetch(plan("SELECT note FROM t WHERE id = ?", 1L)).get(0).get("NOTE"));
    }

    @Test
    void sqlInjectionThroughValuesIsStoredLiterally() {
        String evil = "x'); DROP TABLE t; --";
        executor.execute(plan("INSERT INTO t (id, name) VALUES (?, ?)", 1L, evil));

        assertEquals(evil, executor.fetch(plan("SELECT name FROM t WHERE id = ?", 1L)).get(0).get("NAME"));
        assertEquals(1, executor.fetch(plan("SELECT * FROM t")).size()); // 表仍存在
        assertTrue(executor.fetch(plan("SELECT * FROM t WHERE name = ?", "' OR '1'='1")).isEmpty());
    }

    @Test
    void connectionIsReleasedAfterSuccessAndAfterFailure() {
        executor.fetch(plan("SELECT * FROM t"));
        assertEquals(1, provider.released.get());

        assertThrows(DataAccessException.class, () -> executor.fetch(plan("SELECT * FROM no_such_table")));
        assertEquals(2, provider.acquired.get());
        assertEquals(2, provider.released.get());
    }

    @Test
    void failureExposesSqlStateButNotParameterValues() {
        // 欄位數與參數數不符 → 驅動程式丟出錯誤
        DataAccessException e = assertThrows(DataAccessException.class,
                () -> executor.execute(plan("INSERT INTO t (id, name) VALUES (?, ?)", 1L, "super-secret-value", "extra")));
        assertFalse(e.getMessage().contains("super-secret-value"));
        assertTrue(e.getMessage().contains("SQLState="));
        assertTrue(e.getMessage().contains("INSERT INTO t"));
    }

    @Test
    void duplicateKeyIsReportedAsDataAccessException() {
        executor.execute(plan("INSERT INTO t (id, name) VALUES (?, ?)", 1L, "a"));
        DataAccessException e = assertThrows(DataAccessException.class,
                () -> executor.execute(plan("INSERT INTO t (id, name) VALUES (?, ?)", 1L, "b")));
        assertEquals("23505", e.getSqlState());
    }

    @Test
    void connectionFailureDoesNotLeakCredentialsOrAttachDriverCause() {
        ConnectionProvider failing = new ConnectionProvider() {
            @Override
            public Connection acquire() throws SQLException {
                throw new SQLException("cannot connect jdbc:mysql://host/db?user=root&password=hunter2", "08001", 1045);
            }

            @Override
            public void release(Connection connection) {
            }
        };
        DataAccessException e = assertThrows(DataAccessException.class,
                () -> new JdbcQueryExecutor(failing).fetch(plan("SELECT 1")));
        assertFalse(e.getMessage().contains("hunter2"));
        assertNull(e.getCause());
        assertEquals("08001", e.getSqlState());
        assertEquals(1045, e.getVendorCode());
    }

    @Test
    void externalConnectionIsNotClosedAndSupportsTransactions() throws SQLException {
        try (Connection connection = dataSource.getConnection()) {
            connection.setAutoCommit(false);
            JdbcQueryExecutor tx = new JdbcQueryExecutor(new ExternalConnectionProvider(connection));

            tx.execute(plan("INSERT INTO t (id, name) VALUES (?, ?)", 1L, "a"));
            assertFalse(connection.isClosed());
            assertEquals(1, tx.fetch(plan("SELECT * FROM t")).size());

            connection.rollback();
            assertEquals(0, tx.fetch(plan("SELECT * FROM t")).size());
        }
    }
}
