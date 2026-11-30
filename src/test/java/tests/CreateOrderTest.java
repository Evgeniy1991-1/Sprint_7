package tests;

import client.OrderClient;
import io.qameta.allure.junit4.DisplayName;
import model.Order;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.junit.runners.Parameterized;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.apache.http.HttpStatus.SC_CREATED;
import static org.hamcrest.CoreMatchers.notNullValue;

@RunWith(Parameterized.class)
public class CreateOrderTest {
    private final List<String> color;
    private OrderClient orderClient;
    private Integer track;

    public CreateOrderTest(List<String> color) {
        this.color = color;
    }

    @Parameterized.Parameters(name = "Цвет самоката: {0}")
    public static Object[][] getTestData() {
        return new Object[][]{
                {Collections.singletonList("BLACK")},
                {Collections.singletonList("GREY")},
                {Arrays.asList("BLACK", "GREY")},
                {Collections.emptyList()}
        };
    }

    @Before
    public void setUp() {
        orderClient = new OrderClient();
    }

    @After
    public void tearDown() {
        if (track != null) {
            orderClient.cancel(track);
        }
    }

    @Test
    @DisplayName("Создание заказа с разными вариантами цвета")
    public void orderCanBeCreatedWithDifferentColors() {
        String tomorrow = LocalDate.now().plusDays(1).toString();

        Order order = new Order(
                "Евгений",
                "Агафонов",
                "Тверская, 178",
                "4",
                "+7 800 555 35 35",
                5,
                tomorrow,
                "позвонить за час",
                color
        );

        track = orderClient.create(order)
                .statusCode(SC_CREATED)
                .body("track", notNullValue())
                .extract().path("track");
    }
}