package task;


import task.Hotel.Hotel;
import java.sql.SQLException;

import static task.Main.hotel;


public class testDataScript {

    private final String[] names = {
            "ALEXANDER", "MARIA", "DMITRY", "ANNA", "SERGEY",
            "ELENA", "ANDREY", "OLGA", "ALEXEY", "NATALIA",
            "IVAN", "IRINA", "MIKHAIL", "TATYANA", "EVGENY",
            "SVETLANA", "VLADIMIR", "YULIA", "PAVEL", "EKATERINA",
            "ARTEM", "ANASTASIA", "NIKOLAY", "LYUDMILA", "VIKTOR",
            "MARINA", "KONSTANTIN", "VALENTINA", "ROMAN", "GALINA",
            "VYACHESLAV", "LARISA", "GRIGORY", "NADEZHDA", "FEDOR",
            "VERA", "BORIS", "KSENIYA", "DANIIL", "ZOYA",
            "VASILY", "SOFIA", "STANISLAV", "DIANA", "TIMOFEI",
            "ELINA", "GEORGY", "YANA", "SEMEN", "ULYANA"
    };

    public static void main(String[] args) throws SQLException {
        System.out.println("===TEST DataBase===");

        Main.setTestHotel(new Hotel("createPU"));

        hotel.addService("уборка номера",10);
        hotel.addService("такси",20);
        hotel.addService("вечеринка",100);
        hotel.addService("индивидуальная экскурсия",50);

        split();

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

        split();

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

        split();

        hotel.nextDAY();
        hotel.nextDAY();

        hotel.useService(3, 1, "БЫСТРО!! ПЛАЧУ X3!!");
        hotel.useService(3, 2);
        hotel.nextDAY();
        hotel.useService(3, 3);

        split();

        hotel.setGuestsHistoryLong(1);
        System.out.println("История: " + hotel.getRoomHistory(2));

        hotel.setGuestsHistoryLong(5);
        System.out.println("История: " + hotel.getRoomHistory(2));

        split();

        hotel.book(5, "BORODACH", 20, 30);
        hotel.book(3, "VITALIA", 15, 22);


//        System.out.println("\nтесты на ошибки:");
//        hotel.book(4, "BORODACH", 1, 30);
//        hotel.book(5, "BORODACH", 25, 27);
//        hotel.book(5, "BORODACH", 15, 21);
    }

    private static void split() {
        System.out.print("\n--- Split ---\n\n");
    }
}
