package com.example.autotests.db;

import com.example.autotests.env.TestEnvironment;
import io.qameta.allure.Step;
import org.jdbi.v3.core.Jdbi;
import org.jdbi.v3.core.mapper.reflect.ConstructorMapper;

import java.util.Optional;
import java.util.UUID;

public final class OrdersDBRepository {

    private final Jdbi jdbi;

    public OrdersDBRepository() {
        this.jdbi = Jdbi.create(TestEnvironment.dbJdbcUrl(), TestEnvironment.dbUser(), TestEnvironment.dbPassword());
    }

    @Step("DB: select order {id}")
    public Optional<OrderRow> findById(UUID id) {
        return jdbi.withHandle(handle -> handle
                .createQuery("""
                        SELECT id, customer_id, total, status, created_at
                        FROM orders
                        WHERE id = :id
                        """)
                .bind("id", id)
                .map(ConstructorMapper.of(OrderRow.class))
                .findOne());
    }
}
//:id + .bind("id", id) — іменований параметр. Він захищає від SQL injection так само, як ? у JDBC.
