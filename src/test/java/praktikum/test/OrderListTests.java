package praktikum.test;

import io.qameta.allure.*;
import io.restassured.RestAssured;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import praktikum.steps.OrderListSteps;

public class OrderListTests {

        private final OrderListSteps steps = new OrderListSteps();
        private static final String BASE_URL = "https://qa-scooter.praktikum-services.ru";

        @BeforeAll
        public static void setup() {
            RestAssured.baseURI = BASE_URL;
        }

        @Test
        @Description("Ручка /api/v1/orders возвращает список заказов")
        void getOrdersList() {
            var response = steps.getOrders();
            steps.assertOrdersListNotEmpty(response);
        }
    }
