package tests;

import client.OrderClient;
import io.qameta.allure.junit4.DisplayName;
import org.junit.Test;

import static org.apache.http.HttpStatus.SC_OK;
import static org.hamcrest.CoreMatchers.notNullValue;
import static org.hamcrest.Matchers.empty;
import static org.hamcrest.Matchers.not;

public class GetOrderListTest {

    @Test
    @DisplayName("Получение списка заказов возвращает непустой массив orders")
    public void getOrdersListReturnsOrdersArray() {
        OrderClient orderClient = new OrderClient();
        orderClient.getOrdersList()
                .statusCode(SC_OK)
                .body("orders", notNullValue())
                .body("orders", not(empty()));
    }
}