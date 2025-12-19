package praktikum.steps;

import com.google.gson.Gson;
import io.restassured.http.ContentType;
import io.restassured.response.ValidatableResponse;
import io.qameta.allure.Step;
import praktikum.models.OrderModel;

import static io.restassured.RestAssured.given;

public class OrderSteps {

    private static final Gson gson = new Gson();

    @Step("Отправить запрос на создание заказа")
    public static ValidatableResponse createOrder(OrderModel order) {
        return given()
                .contentType(ContentType.JSON)
                .body(gson.toJson(order))
                .when()
                .post("/api/v1/orders")
                .then();
    }

    @Step("Проверить, что заказ создан и поле track присутствует")
    public static void assertOrderCreated(ValidatableResponse response) {
        response
                .statusCode(201)
                .body("track", org.hamcrest.Matchers.notNullValue());
    }
}

