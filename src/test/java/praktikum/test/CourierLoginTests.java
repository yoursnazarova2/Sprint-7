package praktikum.test;

import io.qameta.allure.*;
import io.restassured.RestAssured;
import io.restassured.response.Response;
import praktikum.models.CourierModel;
import org.junit.jupiter.api.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import com.google.gson.Gson;

import java.util.Random;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.*;

public class CourierLoginTests {

    private final Gson gson = new Gson();
    private static final String BASE_URL = "https://qa-scooter.praktikum-services.ru";
    private static final String CREATE_COURIER = "/api/v1/courier";
    private static final String LOGIN_COURIER = "/api/v1/courier/login";
    private static final String DELETE_COURIER = "/api/v1/courier/{id}";
    private Integer courierId;

    @BeforeAll
    public static void setup() {
        RestAssured.baseURI = BASE_URL;
    }

    @AfterEach
    public void tearDown() {
        if (courierId != null) {
            given()
                    .when()
                    .delete(DELETE_COURIER, courierId)
                    .then()
                    .statusCode(anyOf(is(200), is(404)));

            courierId = null;
        }
    }

    @Step("Генерируем курьера со случайным логином")
    private CourierModel generateCourier() {
        int random = new Random().nextInt(100000);

        return new CourierModel(
                "test_login_" + random,
                "test_password",
                "TestName"
        );
    }

    private Response createCourier(Object courierBody) {
        return given()
                .header("Content-type", "application/json")
                .body(gson.toJson(courierBody))
                .when()
                .post(CREATE_COURIER);
    }

    @Step("Создаём курьера и возвращаем его данные")
    private CourierModel createNewCourierInSystem() {
        CourierModel courier = generateCourier();
        createCourier(courier)
                .then()
                .statusCode(201);
        return courier;
    }

    @Step("Отправляем запрос на создание курьера")
    private Response createCourier(CourierModel courier) {
        return given()
                .header("Content-type", "application/json")
                .body(gson.toJson(courier))
                .when()
                .post("/api/v1/courier")
                .then()
                .log().all()
                .extract().response();
    }

    @Step("Отправляем запрос на логин курьера")
    private Response loginCourier(CourierModel loginRequest) {
        return given()
                .header("Content-type", "application/json")
                .body(gson.toJson(loginRequest))
                .when()
                .post("/api/v1/courier/login")
                .then()
                .log().all()
                .extract().response();
    }

    @Step("Логинимся и сохраняем id курьера")
    private void loginAndSaveCourierId(CourierModel courier) {
        Response response = given()
                .header("Content-type", "application/json")
                .body(gson.toJson(courier))
                .when()
                .post(LOGIN_COURIER);

        if (response.statusCode() == 200) {
            courierId = response.then().extract().path("id");
        }
    }


    @Step("Создаём курьера и сохраняем его id")
    private CourierModel createCourierAndLogin() {
        CourierModel courier = generateCourier();
        createCourier(courier);
        loginAndSaveCourierId(courier);
        return courier;
    }

    @Description("Курьер может авторизоваться при корректных логине и пароле")
    @Test
    public void courierLoginSuccess() {
        CourierModel courier = createCourierAndLogin();

        CourierModel login = new CourierModel(courier.getLogin(), courier.getPassword(), courier.getFirstName());

        loginCourier(login)
                .then()
                .statusCode(200);
    }

    @Description("При успешном логине возвращается id курьера")
    @Test
    public void courierLoginReturnsId() {
        CourierModel courier = createCourierAndLogin();

        CourierModel login = new CourierModel(courier.getLogin(), courier.getPassword(), courier.getFirstName());

        loginCourier(login)
                .then()
                .statusCode(200)
                .body("id", notNullValue());
    }

    @Story("Ошибка при неправильном логине/пароле")
    @Description("Если указать неверный пароль — сервер должен вернуть 404")
    @Test
    public void testWrongLoginOrPassword() {
        CourierModel courier = createCourierAndLogin();

        CourierModel wrong = new CourierModel(courier.getLogin(), "WRONG", courier.getFirstName());

        loginCourier(wrong)
                .then()
                .statusCode(404)
                .body("message", containsString("Учетная запись не найдена"));
    }


    @Story("Логин несуществующего пользователя")
    @Description("Если указать неверный логин — сервер должен вернуть 404")
    @Test
    public void testLoginNonExistingCourier() {

        CourierModel login = new CourierModel("no_such_user_5555", "password", "Иван");

        loginCourier(login)
                .then()
                .statusCode(404)
                .body("message", containsString("Учетная запись не найдена"));
    }

    @Story("Проверка обязательных полей")
    @Description("Если отсутствует обязательное поле логина или пароля — 400 ошибка")
    @ParameterizedTest
    @ValueSource(strings = {"login", "password"})
    public void testMissingRequiredField(String missingField) {
        CourierModel courier = createCourierAndLogin();

        CourierModel login = new CourierModel(
                courier.getLogin(),
                courier.getPassword(),
                courier.getFirstName()
        );

        switch (missingField) {
            case "login":
                login.setLogin(null);
                break;
            case "password":
                login.setPassword(null);
                break;
        }

        loginCourier(login)
                .then()
                .statusCode(400)
                .body("message", containsString("Недостаточно данных"));
    }


    @Description("Проверяем, что при успешной авторизации приходит id")
    @Test
    public void testLoginReturnsId() {
        CourierModel courier = createCourierAndLogin();

        CourierModel login = new CourierModel(courier.getLogin(), courier.getPassword(), courier.getFirstName());

        loginCourier(login)
                .then()
                .statusCode(200)
                .body("id", notNullValue());
    }
}


