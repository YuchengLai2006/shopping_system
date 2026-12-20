package io.fluentqb.dialect;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class MySqlDialectTest {

    private final DatabaseDialect dialect = new MySqlDialect();

    @Test
    void quotesWithBackticks() {
        assertEquals("`ORDERS`", dialect.quoteIdentifier("ORDERS"));
    }

    @Test
    void escapesEmbeddedBackticks() {
        assertEquals("`a``b`", dialect.quoteIdentifier("a`b"));
    }

    @Test
    void quotesEachSegmentOfQualifiedName() {
        assertEquals("`ORDERS`.`order_id`", dialect.quoteQualifiedIdentifier("ORDERS.order_id"));
        assertEquals("`db`.`t`.`c`", dialect.quoteQualifiedIdentifier("db.t.c"));
    }
}
