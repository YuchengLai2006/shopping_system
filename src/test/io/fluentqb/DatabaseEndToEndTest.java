package io.fluentqb;

import io.fluentqb.dialect.MySqlDialect;
import io.fluentqb.execution.DataAccessException;
import io.fluentqb.generator.SqlExecutionPlan;
import io.fluentqb.security.InvalidIdentifierException;
import org.h2.jdbcx.JdbcDataSource;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

/** 從 Fluent API 一路到 H2（MySQL 相容模式）的端到端驗證。 */
class DatabaseEndToEndTest {

    private Database database;

    @BeforeEach
    void setUp() throws SQLException {
        JdbcDataSource ds = new JdbcDataSource();
        ds.setURL("jdbc:h2:mem:" + UUID.randomUUID()
                + ";MODE=MySQL;DATABASE_TO_LOWER=TRUE;CASE_INSENSITIVE_IDENTIFIERS=TRUE;DB_CLOSE_DELAY=-1");
        try (Connection c = ds.getConnection(); Statement s = c.createStatement()) {
            s.execute("CREATE TABLE ORDERS (order_id BIGINT PRIMARY KEY, user_id BIGINT, status VARCHAR(20))");
            s.execute("INSERT INTO ORDERS VALUES (1001, 1, 'PAID'), (1002, 2, 'NEW')");
        }
        database = Database.create(ds, new MySqlDialect());
    }

    @Test
    void selectAll() {
        List<Map<String, Object>> rows = database.select("ORDERS").execute();
        assertEquals(2, rows.size());
    }

    @Test
    void selectExplicitColumns() {
        List<Map<String, Object>> rows = database.select("ORDERS").select("order_id", "status").fetch();
        assertEquals(2, rows.size());
        assertEquals(2, rows.get(0).size());
        assertEquals("PAID", rows.get(0).get("status"));
    }

    @Test
    void toPlanBuildsSqlWithoutExecuting() {
        SqlExecutionPlan plan = database.select("ORDERS").select("ORDERS.order_id").toPlan();
        assertEquals("SELECT `ORDERS`.`order_id` FROM `ORDERS`", plan.sql());
    }

    @Test
    void invalidIdentifierNeverReachesTheDatabase() {
        assertThrows(InvalidIdentifierException.class, () -> database.select("ORDERS; DROP TABLE ORDERS"));
        assertEquals(2, database.select("ORDERS").fetch().size());
    }

    @Test
    void unknownTableSurfacesAsDataAccessException() {
        assertThrows(DataAccessException.class, () -> database.select("NO_SUCH_TABLE").fetch());
    }
}
