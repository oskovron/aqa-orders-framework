package com.example.autotests.api;

import com.example.autotests.client.OrdersClient;
import com.example.autotests.data.OrderRequestBuilder;
import com.example.autotests.db.OrderRow;
import com.example.autotests.db.OrdersDBRepository;
import com.example.autotests.model.CreateOrderRequest;
import com.example.autotests.model.OrderResponse;
import com.example.autotests.model.OrderStatus;
import org.assertj.core.api.Assertions;
import org.assertj.core.api.SoftAssertions;
import org.jspecify.annotations.NonNull;
import org.junit.jupiter.api.Test;

import java.time.OffsetDateTime;
import java.time.temporal.ChronoUnit;

import static java.lang.String.format;

public class OrderPersistenceTest {

    private final OrdersClient ordersClient = new OrdersClient();
    private final OrdersDBRepository ordersDBRepository = new OrdersDBRepository();

    @Test
    void createdOrderIsStoredWithAllFields() {
        CreateOrderRequest orderRequest = OrderRequestBuilder.anOrder().build();
        OrderResponse orderResponse = ordersClient.createOrder(orderRequest);
        OrderRow orderRow = findInDB(orderResponse);
        SoftAssertions.assertSoftly(softly -> {
            softly.assertThat(orderRow.customerId()).isEqualTo(orderRequest.customerId());
            softly.assertThat(orderRow.total()).isEqualByComparingTo(orderRequest.total());
            softly.assertThat(orderRow.status()).isEqualTo(OrderStatus.NEW);
            softly.assertThat(orderRow.createdAt())
                    .isCloseTo(OffsetDateTime.now(), Assertions.within(1, ChronoUnit.MINUTES));
        });
    }

    private @NonNull OrderRow findInDB(OrderResponse orderResponse) {
        return ordersDBRepository
                .findById(orderResponse.id())
                .orElseThrow(() -> new AssertionError(format("Order with id %s not found in DB.", orderResponse.id())));
    }
}
