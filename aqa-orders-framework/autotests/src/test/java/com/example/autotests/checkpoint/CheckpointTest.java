package com.example.autotests.checkpoint;

import com.example.autotests.client.OrdersClient;
import com.example.autotests.data.OrderRequestBuilder;
import com.example.autotests.db.OrderRow;
import com.example.autotests.db.OrdersDBRepository;
import com.example.autotests.model.OrderResponse;
import com.example.autotests.model.OrderStatus;
import io.restassured.response.Response;
import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.Test;

import java.util.UUID;

import static java.lang.String.format;
import static org.assertj.core.api.Assertions.assertThat;

public class CheckpointTest {

    @Test
    void getUnknownOrderReturns404() {
        Response response = new OrdersClient().get(UUID.randomUUID());
        assertThat(response.getStatusCode())
                .isEqualTo(404);
    }

    @Test
    void createdOrderHasStatusNewInDb() {
        OrderResponse orderResponse = new OrdersClient().createOrder(OrderRequestBuilder.anOrder().build());
        OrderRow orderRow = new OrdersDBRepository().findById(orderResponse.id())
                .orElseThrow(() -> new AssertionError(format("Order with id %s not found in DB.", orderResponse.id())));
        assertThat(orderRow.status())
                .isEqualTo(OrderStatus.NEW);

    }
}
