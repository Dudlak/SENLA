package task;


import task.Hotel.HotelService;
import java.sql.SQLException;

import static task.Main.hotel;


public class testDataScript {

    public static void main(String[] args) throws SQLException {
        System.out.println("===TEST DataBase===");

        Main.setTestHotel(new HotelService("createPU"));

        split("Сброс даты");

        hotel.setDAY(0);

        split("Добавление услуг");

        hotel.addService("уборка номера",10);
        hotel.addService("такси",20);
        hotel.addService("вечеринка",100);
        hotel.addService("индивидуальная экскурсия",50);

        split("Добавление комнат");

        hotel.addRoom(100);
        hotel.addRoom(40);
        hotel.addRoom(29);
        hotel.addRoom(15);
        hotel.addRoom(23);
        hotel.addRoom(5);
        hotel.addRoom(11);
        hotel.addRoom(41);
        hotel.addRoom(22);
        hotel.addRoom(99);

        split("Добавление тестовых гостей");

        hotel.moveIntoRoom(1, "SERGEY",5);
        hotel.moveIntoRoom(2, "DIMA",1);
        hotel.moveIntoRoom(10, "NIKOLAY",100);

        hotel.nextDAY();
        hotel.nextDAY();

        hotel.moveIntoRoom(2, "GRIGORIY",1);

        hotel.nextDAY();
        hotel.nextDAY();

        hotel.moveIntoRoom(2, "SAM",1);

        hotel.nextDAY();
        hotel.nextDAY();

        hotel.moveIntoRoom(2, "SLAVIC",1);

        split("Тестовые использования услуг");

        hotel.nextDAY();
        hotel.nextDAY();

        hotel.useService(3, 1, "БЫСТРО!! ПЛАЧУ X3!!");
        hotel.useService(3, 2);
        hotel.nextDAY();
        hotel.useService(3, 3);

        split("Тесты истории комнаты 2 [длина 1;5]");

        hotel.setGuestsHistoryLong(1);
        System.out.println("История: " + hotel.getRoomHistory(2));

        hotel.setGuestsHistoryLong(5);
        System.out.println("История: " + hotel.getRoomHistory(2));

        split("Бронирование номеров");

        hotel.book(5, "BORODACH", 20, 30);
        hotel.book(3, "VITALIA", 15, 22);


//        System.out.println("\nтесты на ошибки:");
//        hotel.book(4, "BORODACH", 1, 30);
//        hotel.book(5, "BORODACH", 25, 27);
//        hotel.book(5, "BORODACH", 15, 21);
    }

    private static void split() {
        split("");
    }

    private static void split(String text) {
        System.out.printf("\n--- Split (%s) ---\n\n", text);
    }
}
