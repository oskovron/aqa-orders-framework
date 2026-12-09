package com.example.autotests.liquibase;

import com.example.autotests.db.DBChangelogRow;
import com.example.autotests.db.LiquibaseDBRepository;
import com.example.autotests.db.OrderRow;
import com.example.autotests.db.OrdersDBRepository;
import com.example.autotests.model.OrderStatus;
import org.assertj.core.api.SoftAssertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

import static java.lang.String.format;
import static org.assertj.core.api.Assertions.assertThat;

public class LiquibaseStateTest {

    private final OrdersDBRepository ordersDBRepository = new OrdersDBRepository();
    private final LiquibaseDBRepository liquibaseDBRepository = new LiquibaseDBRepository();

    @ParameterizedTest(name = "seed order {0} is {3}")
    @CsvSource({
            "00000000-0000-0000-0000-000000000001, seed-customer-1, 10.00, NEW",
            "00000000-0000-0000-0000-000000000002, seed-customer-2, 25.50, PAID"
    })
    void seedOrderIsPresent(UUID id, String customerId, BigDecimal total, OrderStatus status) {
        OrderRow orderRow = ordersDBRepository.findById(id)
                .orElseThrow(() -> new AssertionError(
                        format("Seed order %s not found. Did Liquibase run the 'test' context?", id)));

        SoftAssertions.assertSoftly(softly -> {
            softly.assertThat(orderRow.customerId()).isEqualTo(customerId);
            softly.assertThat(orderRow.total()).isEqualByComparingTo(total);
            softly.assertThat(orderRow.status()).isEqualTo(status);
        });
    }

    @Test
    void allChangeSetsAreAppliedInOrder() {
        List<DBChangelogRow> changesets = liquibaseDBRepository.findAppliedChangesets();

        assertThat(changesets)
                .extracting(DBChangelogRow::id)
                .containsExactly("001-create-orders", "002-seed-reference-orders");
        assertThat(changesets)
                .allSatisfy(row -> assertThat(row.exectype()).isEqualTo("EXECUTED"));
    }
}
