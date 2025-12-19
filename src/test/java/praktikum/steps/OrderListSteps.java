package praktikum.steps;

import io.qameta.allure.Step;
import io.restassured.response.ValidatableResponse;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.notNullValue;

public class OrderListSteps {

    @Step("Получить список заказов")
    public ValidatableResponse getOrders() {
        return given()
                .when()
                .get("/api/v1/orders")
                .then();
    }

    @Step("Проверить, что список заказов не пустой")
    public void assertOrdersListNotEmpty(ValidatableResponse response) {
        response
                .statusCode(200)
                .body("orders", notNullValue());
    }
}

