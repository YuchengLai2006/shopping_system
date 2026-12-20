package io.fluentqb.generator;

import io.fluentqb.dialect.MySqlDialect;
import io.fluentqb.model.ColumnExpression;
import io.fluentqb.model.Expression;
import io.fluentqb.model.Query;
import io.fluentqb.model.SelectQuery;
import io.fluentqb.security.InvalidIdentifierException;
import io.fluentqb.security.PatternIdentifierPolicy;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class DefaultSqlGeneratorTest {

    private final SqlGenerator generator =
            new DefaultSqlGenerator(new MySqlDialect(), PatternIdentifierPolicy.standard());

    @Test
    void selectAll() {
        SqlExecutionPlan plan = generator.generate(new SelectQuery("ORDERS", List.of()));
        assertEquals("SELECT * FROM `ORDERS`", plan.sql());
        assertTrue(plan.parameters().isEmpty());
    }

    @Test
    void selectExplicitAndQualifiedColumns() {
        SqlExecutionPlan plan = generator.generate(new SelectQuery("ORDERS",
                List.of(new ColumnExpression("order_id"), new ColumnExpression("ORDERS.user_id"))));
        assertEquals("SELECT `order_id`, `ORDERS`.`user_id` FROM `ORDERS`", plan.sql());
    }

    @Test
    void generatorRejectsInvalidIdentifiersEvenWhenModelIsBuiltDirectly() {
        assertThrows(InvalidIdentifierException.class,
                () -> generator.generate(new SelectQuery("ORDERS; DROP TABLE x", List.of())));
        assertThrows(InvalidIdentifierException.class,
                () -> generator.generate(new SelectQuery("ORDERS", List.of(new ColumnExpression("a, b")))));
    }

    @Test
    void unsupportedQueryAndExpressionTypesFailLoudly() {
        assertThrows(UnsupportedOperationException.class, () -> generator.generate(new Query() { }));
        Expression unknown = new Expression() { };
        assertThrows(UnsupportedOperationException.class,
                () -> generator.generate(new SelectQuery("ORDERS", List.of(unknown))));
    }

    @Test
    void modelIsImmutable() {
        List<Expression> source = new ArrayList<>(List.of(new ColumnExpression("a")));
        SelectQuery query = new SelectQuery("ORDERS", source);
        source.add(new ColumnExpression("b"));
        assertEquals(1, query.columns().size());
        assertThrows(UnsupportedOperationException.class, () -> query.columns().add(new ColumnExpression("c")));
    }
}
