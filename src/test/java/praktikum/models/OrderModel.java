package praktikum.models;

public class OrderModel {

        String firstName;
        String lastName;
        String address;
        String metroStation;
        String phone;
        int rentTime;
        String deliveryDate;
        String comment;
        String[] color;

        public OrderModel(String[] color) {
            this.firstName = "Test";
            this.lastName = "Tester";
            this.address = "Moscow";
            this.metroStation = "4";
            this.phone = "+79999999999";
            this.rentTime = 3;
            this.deliveryDate = "2024-01-01";
            this.comment = "Test order";
            this.color = color;
        }
    }
