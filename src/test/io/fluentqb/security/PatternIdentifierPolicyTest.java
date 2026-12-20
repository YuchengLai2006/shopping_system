package io.fluentqb.security;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PatternIdentifierPolicyTest {

    private final IdentifierPolicy policy = PatternIdentifierPolicy.standard();

    @ParameterizedTest
    @ValueSource(strings = {"ORDERS", "order_id", "_x1", "a$b", "ORDERS.order_id", "shop.ORDERS.order_id"})
    void acceptsValidIdentifiers(String identifier) {
        assertEquals(identifier, policy.validate(identifier));
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "", " ", "1abc", "a b", "a;b", "a--b", "a'b", "a\"b", "a`b", "a,b", "a(b)", "*", "ORDERS.*",
            "a..b", ".a", "a.", "a.b.c.d", "COUNT(*)", "a\nb", "名稱",
            "x; DROP TABLE ORDERS", "x' OR '1'='1"})
    void rejectsInvalidIdentifiers(String identifier) {
        assertThrows(InvalidIdentifierException.class, () -> policy.validate(identifier));
    }

    @Test
    void rejectsNullAndOverlongIdentifiers() {
        assertThrows(InvalidIdentifierException.class, () -> policy.validate(null));
        assertThrows(InvalidIdentifierException.class, () -> policy.validate("a".repeat(129)));
    }

    @Test
    void errorMessageDoesNotEchoWholeMaliciousInput() {
        String evil = "x".repeat(100) + "; DROP TABLE t'";
        InvalidIdentifierException e = assertThrows(InvalidIdentifierException.class, () -> policy.validate(evil));
        assertTrue(e.getMessage().length() < 120);
    }
}
