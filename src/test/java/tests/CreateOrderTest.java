
package tests;

import client.OrderClient;
import io.qameta.allure.junit4.DisplayName;
import model.Order;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.junit.runners.Parameterized;

import static org.hamcrest.CoreMatchers.notNullValue;

@RunWith(Parameterized.class)
public class CreateOrderTest {
    private final String[] color;
    private OrderClient orderClient;
    private Integer track;

    public CreateOrderTest(String[] color) {
        this.color = color;
    }

    @Parameterized.Parameters(name = "Цвет самоката: {0}")
    public static Object[][] getTestData() {
        return new Object[][]{
                {new String[]{"BLACK"}},
                {new String[]{"GREY"}},
                {new String[]{"BLACK", "GREY"}},
                {new String[]{}},
                {null}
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
        Order order = new Order(
                "Евгений",
                "Агафонов",
                "Тверская, 178",
                "43",
                "+7 800 555 35 35",
                5,
                "2026-06-06",
                "Позвонить за час",
                color
        );

        track = orderClient.create(order)
                .statusCode(201)
                .body("track", notNullValue())
                .extract().path("track");
    }
}
