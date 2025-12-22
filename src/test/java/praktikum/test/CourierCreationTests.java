package praktikum.test;

import com.google.gson.Gson;
import io.qameta.allure.Description;
import io.qameta.allure.Step;
import io.restassured.RestAssured;
import io.restassured.response.Response;
import praktikum.models.CourierModel;
import org.junit.jupiter.api.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import java.util.Random;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.*;


public class CourierCreationTests {

    private static final String BASE_URL = "https://qa-scooter.praktikum-services.ru";
    private static final String CREATE_COURIER = "/api/v1/courier";

    private static final String LOGIN_COURIER = "/api/v1/courier/login";
    private static final String DELETE_COURIER = "/api/v1/courier/{id}";

    private Integer courierId;

    private final Gson gson = new Gson();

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

    // В одном тесте проверки и на успешность создания, и на верный код ответа и тело, и на наличие всех полей (это одни и те же шаги):
    @Description("Курьера можно создать, возвращается код ответа и ok, true в теле")
    @Test
    public void createCourierSuccess() {
        CourierModel courier = generateCourier();

        createCourier(courier)
                .then()
                .statusCode(201)
                .body("ok", equalTo(true));

        loginAndSaveCourierId(courier);

    }

    @Description("Нельзя создать двух одинаковых курьеров")
    @Test
    public void createSameCourierTwiceError() {
        CourierModel courier = generateCourier();

        createCourier(courier)
                .then()
                .statusCode(201);

        createCourier(courier)
                .then()
                .statusCode(409);
    }

    @Description("Нельзя создать курьера с логином, который уже используется")
    @Test
    public void createCourierWithExistingLoginError() {
        CourierModel courier = generateCourier();

        createCourier(courier)
                .then()
                .statusCode(201);
        courier.setPassword("new_password");
        courier.setFirstName("new_Name");
        createCourier(courier)
                .then()
                .statusCode(409)
                .body("message", containsString("Этот логин уже используется"));
    }

    @Description("Если отсутствует одно из обязательных полей (login или password), запрос возвращает ошибку 400")
    @ParameterizedTest(name = "Отсутствует поле: {0}")
    @ValueSource(strings = {"login", "password"})
    public void createCourierMissingRequiredFieldError(String missingField) {

        CourierModel courier = generateCourier();

        switch (missingField) {
            case "login":
                courier.setLogin(null);
                break;
            case "password":
                courier.setPassword(null);
                break;
        }

        createCourier(courier)
                .then()
                .statusCode(400)
                .body("message", containsString("Недостаточно данных для создания учетной записи"));
    }


    @Description("В успешном ответе есть поле ok:true")
    @Test
    public void createCourierReturnsOkField() {
        CourierModel courier = generateCourier();

        createCourier(courier)
                .then()
                .statusCode(201)
                .body("ok", equalTo(true));

        loginAndSaveCourierId(courier);
    }
}