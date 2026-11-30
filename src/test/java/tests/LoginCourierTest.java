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
import static org.hamcrest.CoreMatchers.notNullValue;

public class LoginCourierTest {
    private CourierClient courierClient;
    private Courier courier;
    private Integer courierId;

    @Before
    public void setUp() {
        courierClient = new CourierClient();
        String uniqueLogin = "courier_" + UUID.randomUUID();
        courier = new Courier(uniqueLogin, "1234", "Ivan");
        courierClient.create(courier).statusCode(SC_CREATED);
    }

    @After
    public void tearDown() {
        if (courierId == null) {
            courierId = courierClient.login(CourierCredentials.from(courier))
                    .extract().path("id");
        }
        if (courierId != null) {
            courierClient.delete(courierId);
        }
    }

    @Test
    @DisplayName("Успешная авторизация курьера возвращает id")
    public void courierCanLoginSuccessfully() {
        courierId = courierClient.login(CourierCredentials.from(courier))
                .statusCode(SC_OK)
                .body("id", notNullValue())
                .extract().path("id");
    }

    @Test
    @DisplayName("Ошибка при авторизации с неверным паролем")
    public void loginWithWrongPasswordReturnsError() {
        CourierCredentials wrongPass = new CourierCredentials(courier.getLogin(), "wrong_pass");
        courierClient.login(wrongPass)
                .statusCode(SC_NOT_FOUND)
                .body("message", equalTo("Учетная запись не найдена"));
    }

    @Test
    @DisplayName("Ошибка при авторизации под несуществующим логином")
    public void loginWithNonExistentUserReturnsError() {
        CourierCredentials nonExistent = new CourierCredentials("non_existent_" + UUID.randomUUID(), "1234");
        courierClient.login(nonExistent)
                .statusCode(SC_NOT_FOUND)
                .body("message", equalTo("Учетная запись не найдена"));
    }

    @Test
    @DisplayName("Ошибка при авторизации без логина")
    public void loginWithoutLoginReturnsError() {
        CourierCredentials noLogin = new CourierCredentials(null, courier.getPassword());
        courierClient.login(noLogin)
                .statusCode(SC_BAD_REQUEST)
                .body("message", equalTo("Недостаточно данных для входа"));
    }

    @Test
    @DisplayName("Ошибка при авторизации без пароля")
    public void loginWithoutPasswordReturnsError() {
        CourierCredentials noPassword = new CourierCredentials(courier.getLogin(), "");
        courierClient.login(noPassword)
                .statusCode(SC_BAD_REQUEST)
                .body("message", equalTo("Недостаточно данных для входа"));
    }
}