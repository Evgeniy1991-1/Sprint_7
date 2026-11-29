package tests;

import client.CourierClient;
import io.qameta.allure.junit4.DisplayName;
import model.Courier;
import model.CourierCredentials;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.util.UUID;

import static org.hamcrest.CoreMatchers.equalTo;

public class CreateCourierTest {
    private CourierClient courierClient;
    private Courier courier;
    private Integer courierId;

    @Before
    public void setUp() {
        courierClient = new CourierClient();
        String uniqueLogin = "courier_" + UUID.randomUUID();
        courier = new Courier(uniqueLogin, "1234", "Иван");
    }

    @After
    public void tearDown() {
        if (courierId != null) {
            courierClient.delete(courierId);
        }
    }

    @Test
    @DisplayName("Успешное создание курьера")
    public void courierCanBeCreated() {
        courierClient.create(courier)
                .statusCode(201)
                .body("ok", equalTo(true));

        courierId = courierClient.login(CourierCredentials.from(courier))
                .extract().path("id");
    }

    @Test
    @DisplayName("Нельзя создать двух одинаковых курьеров")
    public void cannotCreateDuplicateCourier() {
        courierClient.create(courier).statusCode(201);
        courierId = courierClient.login(CourierCredentials.from(courier))
                .extract().path("id");

        courierClient.create(courier)
                .statusCode(409)
                .body("message", equalTo("Этот логин уже используется. Попробуйте другой."));
    }

    @Test
    @DisplayName("Ошибка при создании курьера с уже существующим логином")
    public void cannotCreateCourierWithExistingLogin() {
        courierClient.create(courier).statusCode(201);
        courierId = courierClient.login(CourierCredentials.from(courier))
                .extract().path("id");

        Courier anotherCourier = new Courier(courier.getLogin(), "9999", "Петр");
        courierClient.create(anotherCourier)
                .statusCode(409)
                .body("message", equalTo("Этот логин уже используется. Попробуйте другой."));
    }

    @Test
    @DisplayName("Ошибка при создании курьера без логина")
    public void cannotCreateCourierWithoutLogin() {
        courier.setLogin(null);
        courierClient.create(courier)
                .statusCode(400)
                .body("message", equalTo("Недостаточно данных для создания учетной записи"));
    }

    @Test
    @DisplayName("Ошибка при создании курьера без пароля")
    public void cannotCreateCourierWithoutPassword() {
        courier.setPassword(null);
        courierClient.create(courier)
                .statusCode(400)
                .body("message", equalTo("Недостаточно данных для создания учетной записи"));
    }
}
