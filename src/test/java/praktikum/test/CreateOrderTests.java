package praktikum.test;

import com.google.gson.Gson;
import io.restassured.RestAssured;
import io.restassured.http.ContentType;
import io.restassured.response.ValidatableResponse;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import praktikum.models.OrderModel;
import io.qameta.allure.*;
import praktikum.steps.OrderSteps;

import java.util.stream.Stream;

import static org.hamcrest.Matchers.containsString;


public class CreateOrderTests {
    private static final Gson gson = new Gson();
    private static final String BASE_URL = "https://qa-scooter.praktikum-services.ru";

    @BeforeAll
    public static void setup() {
        RestAssured.baseURI = BASE_URL;
    }

    private static Stream<Object[]> colorProvider() {
        return Stream.of(
                new Object[]{new String[]{"BLACK"}},
                new Object[]{new String[]{"GREY"}},
                new Object[]{new String[]{"BLACK", "GREY"}},
                new Object[]{new String[]{}} // без цвета
        );
    }

    @ParameterizedTest(name = "Создание заказа с цветами: {0}")
    @MethodSource("colorProvider")
    @Description("Заказ можно создать с разными вариантами цвета: BLACK, GREY, оба цвета или без цвета")
    void createOrderWithDifferentColors(String[] colors) {
        OrderModel order = new OrderModel(colors);

        var response = OrderSteps.createOrder(order);
        OrderSteps.assertOrderCreated(response);
    }

    @Test
    @Description("После создания заказа в теле ответа присутствует поле track")
    void createOrderResponseContainsTrack() {
        OrderModel order = new OrderModel(new String[]{"BLACK"}); // можно выбрать любой цвет

        ValidatableResponse response = RestAssured.given()
                .contentType(ContentType.JSON)
                .body(gson.toJson(order))
                .when()
                .post("/api/v1/orders")
                .then()
                .statusCode(201);
        response.body(containsString("track"));
    }
}
