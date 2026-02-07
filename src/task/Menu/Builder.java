package task.Menu;

import org.springframework.stereotype.Component;
import task.*;
import task.Hotel.Guest;
import task.Hotel.Room;

import java.util.Arrays;
import java.util.Scanner;
import java.util.stream.Stream;

import static task.Main.hotel;


/*
TODO:
    + переписать команду roomHistory
    + добавить команду бронирования
    + добавить просмотр бронирований
    + добавить использование услуг гостем с комментарием
    - автоматизировать формирование меню, переходов и тд
*/

@Component
public class Builder {
    Scanner scanner = Navigator.scanner;

    public Builder(){}

    private Menu rootMenu;

    public void buildMenu() {

        //все элементы меню
        MenuItem nextDay = new MenuItem("Следующий день", new IAction() {
            @Override
            public void execute() {
                hotel.nextDAY();
            }
        }, null);

        MenuItem roomCosts = new MenuItem("Цены на комнаты", new IAction() {
            @Override
            public void execute() {
                System.out.println(hotel.getRoomCosts());
            }
        }, null);

        MenuItem serviceCosts = new MenuItem("Цены на услуги", new IAction() {
            @Override
            public void execute() {
                System.out.println(hotel.getServiceCosts());
            }
        }, null);


        MenuItem addRoom = new MenuItem("Добавить комнату", new IAction() {
            @Override
            public void execute() {
                System.out.print("Цена: ");
                int number = scanner.nextInt();
                hotel.addRoom(number);
                System.out.println("Комната добавлена");
            }
        }, null);

        MenuItem room = new MenuItem("Комната", new IAction() {
            @Override
            public void execute() {
                System.out.print("Введите номер комнаты: ");
                int number = scanner.nextInt();
                Room room = hotel.getRoom(number);
                if (room != null) {
                    System.out.println(room);
                }
            }
        }, null);

        MenuItem roomHistory = new MenuItem("История постояльцев номера", new IAction() {
            @Override
            public void execute() {
                System.out.print("Введите номер комнаты: ");
                int number = scanner.nextInt();
                Room room = hotel.getRoom(number);
                if (room != null) {
                    System.out.print("История: " + hotel.getRoomHistory(number));
                } else {
                    System.out.println("Не корректный номер комнаты");
                }
            }
        }, null);

        MenuItem roomBookings = new MenuItem("Предстоящие бронирования номера", new IAction() {
            @Override
            public void execute() {
                System.out.print("Введите номер комнаты: ");
                int number = scanner.nextInt();
                Room room = hotel.getRoom(number);
                if (room != null) {
                    System.out.print("Бронирования: " + hotel.getRoomBookings(number));
                } else {
                    System.out.println("Не корректный номер комнаты");
                }
            }
        }, null);

        MenuItem rooms = new MenuItem("Все комнаты", new IAction() {
            @Override
            public void execute() {
                for (Room room : hotel.getRooms()) {
                    System.out.printf("Комната №%-2d | status: %s\n", room.getId(), room.getStatus());
                }
            }
        }, null);


        MenuItem moveInto = new MenuItem("Заселение", new IAction() {
            @Override
            public void execute() {
                System.out.print("Введите номер комнаты: ");
                int number = scanner.nextInt();

                scanner.nextLine();

                System.out.print("Введите имя гостя (для случайного имени оставить пустым): ");
                String name = scanner.nextLine();

                System.out.print("Введите длительность приезда: ");
                int time = scanner.nextInt();

                hotel.moveIntoRoom(number, name, time);
            }
        }, null);

        MenuItem book = new MenuItem("Забронировать", new IAction() {
            @Override
            public void execute() {
                System.out.print("Введите номер комнаты: ");
                int number = scanner.nextInt();

                scanner.nextLine(); // сброс буфера

                System.out.print("Введите имя гостя (для случайного имени оставить пустым): ");
                String name = scanner.nextLine();

                System.out.print("Введите дату приезда: ");
                int inDay = scanner.nextInt();

                System.out.print("Введите дату отъезда: ");
                int outDay = scanner.nextInt();

                hotel.book(number, name, inDay, outDay);
            }
        }, null);

        MenuItem emptyRooms = new MenuItem("Все пустые комнаты", new IAction() {
            @Override
            public void execute() {
                System.out.println("Список пустых комнат: ");
                for (Room room : hotel.getEmptyRooms()) {
                    System.out.printf("Комната №%-2d | Cost = %-5s | Вместимость = %-1d | Stars = %d\n" , room.getId(), room.getCost() + "$", room.getCapacity(), room.getStars());
                }
            }
        }, null);

        MenuItem emptyRoomsAmount = new MenuItem("Количество пустых комнат", new IAction() {
            @Override
            public void execute() {
                System.out.println("Количество пустых комнат: " + hotel.getEmptyRoomsAmount());
            }
        }, null);

        MenuItem guest = new MenuItem("Гость", new IAction() {
            @Override
            public void execute() {
                try {
                    System.out.print("Введите id гостя: ");
                    int id = scanner.nextInt();
                    Guest guest = hotel.getGuest(id);
                    if (guest != null) {
                        System.out.println(guest);
                    }
                } catch (NullPointerException e) {
                    System.out.println("Неверный id");
                }
            }
        }, null);

        MenuItem guestPay = new MenuItem("Плата гостя", new IAction() {
            @Override
            public void execute() {
                System.out.print("Введите id гостя: ");
                int id = scanner.nextInt();
                Guest guest = hotel.getGuest(id);
                if (guest != null) {
                    System.out.println(guest.getName() + " должен заплатить " + guest.getPay() + "$");
                }
            }
        }, null);

        MenuItem guestServices = new MenuItem("История услуг гостя", new IAction() {
            @Override
            public void execute() {
                System.out.print("Введите id гостя: ");
                int id = scanner.nextInt();
                Guest guest = hotel.getGuestWithHistory(id);
                if (guest != null) {
                    System.out.println(guest.getServices());
                }
            }
        }, null);

        MenuItem guestUseService = new MenuItem("Использование сервиса гостем", new IAction() {
            @Override
            public void execute() {
                System.out.print("Введите id гостя: ");
                int guestId = scanner.nextInt();
                scanner.nextLine(); //сброс буфера
                System.out.print("Введите id услуги: ");
                long serviceId = scanner.nextInt();
                hotel.useService(guestId, serviceId);
            }
        }, null);

        MenuItem guestUseServiceWithComm = new MenuItem("Использование сервиса гостем с комментарием", new IAction() {
            @Override
            public void execute() {
                System.out.print("Введите id гостя: ");
                int guestId = scanner.nextInt();

                scanner.nextLine(); //сброс буфера

                System.out.print("Введите id услуги: ");
                long serviceId = scanner.nextInt();

                System.out.println("Комментарий: ");
                String comm = scanner.nextLine();

                hotel.useService(guestId, serviceId, comm);
            }
        }, null);

        MenuItem guests = new MenuItem("Все гости", new IAction() {
            @Override
            public void execute() {
                for (Guest guest : hotel.getGuests()) {
                    System.out.printf("%-23s | id: %d\n", guest.getName(), guest.getId());
                }
            }
        }, null);

        MenuItem guestsAmount = new MenuItem("Количество гостей", new IAction() {
            @Override
            public void execute() {
                System.out.println("Количество гостей в отеле: " + hotel.getGuestsAmount());
            }
        }, null);

        MenuItem services = new MenuItem("Все услуги", new IAction() {
            @Override
            public void execute() {
                System.out.println(hotel.displayServices());
            }
        }, null);

        //все варианты MenuItem[] для разных меню
        MenuItem[] roomItems = {addRoom, room, roomHistory, rooms, moveInto, emptyRooms, emptyRoomsAmount};
        MenuItem[] guestItems = {moveInto, book, guest, guestPay, guestServices, guestUseService, guestUseServiceWithComm, guests, guestsAmount};
        MenuItem[] mainItems = {nextDay, services, roomCosts, serviceCosts};
        MenuItem[] fullItems = Stream.of(mainItems, roomItems, guestItems).flatMap(Arrays::stream).toArray(MenuItem[]::new);

        //команды переходов в подменю
        MenuItem guestMenu = new MenuItem("Управление гостями".toUpperCase(), new IAction() {
            @Override
            public void execute() {
            }
        }, new Menu("Управление гостями", guestItems));

        MenuItem roomMenu = new MenuItem("Управление комнатами".toUpperCase(), new IAction() {
            @Override
            public void execute() {
            }
        }, new Menu("Управление комнатами", roomItems));

        MenuItem fullMenu = new MenuItem("Полное меню".toUpperCase(), new IAction() {
            @Override
            public void execute() {
            }
        }, new Menu("Полное меню", fullItems));

        MenuItem[] nextMenuItems = {guestMenu, roomMenu, fullMenu};

        //MenuItem[] для главного меню
        MenuItem[] startItems = Stream.of(mainItems, nextMenuItems)
                .flatMap(Arrays::stream)
                .toArray(MenuItem[]::new);

        this.rootMenu = new Menu("Главное меню", startItems);
    }

    public Menu getRootMenu() {
        return rootMenu;
    }
}
