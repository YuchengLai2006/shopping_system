package io.fluentqb.builder;

import io.fluentqb.api.SelectBuilder;
import io.fluentqb.generator.SqlExecutionPlan;
import io.fluentqb.model.ColumnExpression;
import io.fluentqb.model.Query;
import io.fluentqb.model.SelectQuery;
import io.fluentqb.security.InvalidIdentifierException;
import io.fluentqb.security.PatternIdentifierPolicy;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Builder 只負責組裝 Query Model：這裡用假的 dispatcher，完全不涉及 SQL 與 JDBC。 */
class SelectBuilderTest {

    private final List<Query> fetched = new ArrayList<>();
    private final QueryDispatcher dispatcher = new QueryDispatcher() {
        @Override
        public SqlExecutionPlan plan(Query query) {
            return new SqlExecutionPlan("PLAN", List.of());
        }

        @Override
        public List<Map<String, Object>> fetch(Query query) {
            fetched.add(query);
            return List.of(Map.of("k", "v"));
        }
    };

    private SelectBuilder select(String table) {
        return new DefaultSelectBuilder(table, PatternIdentifierPolicy.standard(), dispatcher);
    }

    @Test
    void defaultsToSelectAll() {
        SelectQuery query = select("ORDERS").build();
        assertEquals("ORDERS", query.table());
        assertTrue(query.isSelectAll());
    }

    @Test
    void chainAccumulatesColumnsIntoModel() {
        SelectQuery query = select("ORDERS").select("order_id", "user_id").select("total_amount").build();
        assertEquals(List.of(new ColumnExpression("order_id"), new ColumnExpression("user_id"),
                new ColumnExpression("total_amount")), query.columns());
    }

    @Test
    void buildReturnsSnapshotNotAffectedByLaterCalls() {
        SelectBuilder builder = select("ORDERS").select("a");
        SelectQuery snapshot = builder.build();
        builder.select("b");
        assertEquals(1, snapshot.columns().size());
    }

    @Test
    void invalidTableOrColumnFailsImmediately() {
        assertThrows(InvalidIdentifierException.class, () -> select("ORDERS; DROP TABLE x"));
        assertThrows(InvalidIdentifierException.class, () -> select("ORDERS").select("a", "b c"));
    }

    @Test
    void failedSelectDoesNotPartiallyAddColumns() {
        SelectBuilder builder = select("ORDERS");
        assertThrows(InvalidIdentifierException.class, () -> builder.select("ok_col", "bad col"));
        assertTrue(builder.build().isSelectAll());
    }

    @Test
    void emptyColumnListIsRejected() {
        assertThrows(IllegalArgumentException.class, () -> select("ORDERS").select());
    }

    @Test
    void executeAndFetchDelegateTheModelToTheDispatcher() {
        List<Map<String, Object>> rows = select("ORDERS").select("a").execute();
        assertEquals(List.of(Map.of("k", "v")), rows);
        assertEquals(new SelectQuery("ORDERS", List.of(new ColumnExpression("a"))), fetched.get(0));
        assertEquals("PLAN", select("ORDERS").toPlan().sql());
    }
}
