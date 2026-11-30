package tests;

import client.CourierClient;
import io.qameta.allure.junit4.DisplayName;
import model.Courier;
import model.CourierCredentials;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.util.UUID;

import static org.apache.http.HttpStatus.*;
import static org.hamcrest.CoreMatchers.equalTo;

public class CreateCourierTest {
    private CourierClient courierClient;
    private Courier courier;

    @Before
    public void setUp() {
        courierClient = new CourierClient();
        String uniqueLogin = "courier_" + UUID.randomUUID();
        courier = new Courier(uniqueLogin, "1234", "Ivan");
    }

    @After
    public void tearDown() {
        if (courier.getLogin() != null && courier.getPassword() != null) {
            Integer courierId = courierClient.login(CourierCredentials.from(courier))
                    .extract().path("id");
            if (courierId != null) {
                courierClient.delete(courierId);
            }
        }
    }

    @Test
    @DisplayName("Успешное создание курьера")
    public void courierCanBeCreated() {
        courierClient.create(courier)
                .statusCode(SC_CREATED)
                .body("ok", equalTo(true));
    }

    @Test
    @DisplayName("Нельзя создать двух одинаковых курьеров")
    public void cannotCreateDuplicateCourier() {
        courierClient.create(courier).statusCode(SC_CREATED);

        courierClient.create(courier)
                .statusCode(SC_CONFLICT)
                .body("message", equalTo("Этот логин уже используется. Попробуйте другой."));
    }

    @Test
    @DisplayName("Ошибка при создании курьера с уже существующим логином")
    public void cannotCreateCourierWithExistingLogin() {
        courierClient.create(courier).statusCode(SC_CREATED);

        Courier anotherCourier = new Courier(courier.getLogin(), "9999", "Petr");
        courierClient.create(anotherCourier)
                .statusCode(SC_CONFLICT)
                .body("message", equalTo("Этот логин уже используется. Попробуйте другой."));
    }

    @Test
    @DisplayName("Ошибка при создании курьера без логина")
    public void cannotCreateCourierWithoutLogin() {
        courier.setLogin(null);
        courierClient.create(courier)
                .statusCode(SC_BAD_REQUEST)
                .body("message", equalTo("Недостаточно данных для создания учетной записи"));
    }

    @Test
    @DisplayName("Ошибка при создании курьера без пароля")
    public void cannotCreateCourierWithoutPassword() {
        courier.setPassword(null);
        courierClient.create(courier)
                .statusCode(SC_BAD_REQUEST)
                .body("message", equalTo("Недостаточно данных для создания учетной записи"));
    }
}