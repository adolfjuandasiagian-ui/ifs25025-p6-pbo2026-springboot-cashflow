package org.delcom.ifs25025springbootcashflow.domain.entity;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class EnumsTest {

    @Test
    void roleMemilikiAdminDanUser() {
        assertArrayEquals(
                new Role[] {Role.ADMIN, Role.USER}, Role.values());
        assertEquals(Role.ADMIN, Role.valueOf("ADMIN"));
    }

    @Test
    void transactionTypeMemilikiIncomeDanExpense() {
        assertArrayEquals(
                new TransactionType[] {
                    TransactionType.INCOME, TransactionType.EXPENSE},
                TransactionType.values());
        assertEquals(TransactionType.EXPENSE, TransactionType.valueOf("EXPENSE"));
    }
}