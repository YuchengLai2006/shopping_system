package io.fluentqb.generator;

import io.fluentqb.dialect.MySqlDialect;
import io.fluentqb.security.InvalidIdentifierException;
import io.fluentqb.security.PatternIdentifierPolicy;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class SqlBuilderTest {

    private SqlBuilder builder() {
        return new SqlBuilder(new MySqlDialect(), PatternIdentifierPolicy.standard());
    }

    @Test
    void parametersAreCollectedInOrderAndNeverInlined() {
        SqlExecutionPlan plan = builder()
                .keyword("WHERE ").identifier("a").keyword(" = ").parameter(1L)
                .keyword(" AND ").identifier("b").keyword(" = ").parameter("x'; DROP TABLE t; --")
                .build();

        assertEquals("WHERE `a` = ? AND `b` = ?", plan.sql());
        assertEquals(List.of(SqlParameter.of(1L), SqlParameter.of("x'; DROP TABLE t; --")), plan.parameters());
        assertEquals(Long.class, plan.parameters().get(0).type());
        assertEquals(String.class, plan.parameters().get(1).type());
    }

    @Test
    void identifierIsValidatedBeforeBeingWritten() {
        assertThrows(InvalidIdentifierException.class, () -> builder().identifier("a; DROP TABLE t"));
    }

    @Test
    void planParametersAreImmutable() {
        SqlExecutionPlan plan = builder().keyword("X ").parameter(1).build();
        assertThrows(UnsupportedOperationException.class, () -> plan.parameters().add(SqlParameter.of(2)));
    }

    @Test
    void nullParameterKeepsPlaceholder() {
        SqlExecutionPlan plan = builder().keyword("X ").parameter(null).build();
        assertEquals("X ?", plan.sql());
        assertEquals(1, plan.parameters().size());
    }
}
