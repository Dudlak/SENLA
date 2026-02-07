package task.Hotel;

import org.springframework.beans.factory.annotation.Value;


import org.springframework.stereotype.Service;
import task.Annotations.ConfigProperty;
import task.DAO.DAO;
import task.DAO.GuestDAO;
import task.DAO.RoomDAO;
import task.Properties.AppConfig;

import java.io.IOException;
import java.util.*;

@Service
public class HotelService {

    @Value("${hotel.DAY}")
    private int DAY;

    private final DAO<ServiceOfHotel> ServiceDAO;
    private final GuestDAO GuestDAO;
    private final RoomDAO RoomDAO;
    private final DAO<ServiceCase> ServiceCaseDAO;

    @Value("${hotel.guestsHistoryLong}")
    private int guestsHistoryLong;

    /*
    TODO:
        + добавить сохранение текущего дня в properties (при выходе и NextDAY())
    */

    public HotelService() {
        ServiceDAO = new DAO<>() {};
        GuestDAO = new GuestDAO();
        RoomDAO = new RoomDAO();
        ServiceCaseDAO = new DAO<>() {};
    }

    public HotelService(String persistence_name) {
        ServiceDAO = new DAO<>(persistence_name){};
        GuestDAO = new GuestDAO(persistence_name);
        RoomDAO = new RoomDAO(persistence_name);
        ServiceCaseDAO = new DAO<>(persistence_name) {};
    }

    public String getRoomCosts() {
        
        String data = "";
        List<Room> rooms = RoomDAO.findAll();
        for (Room room : rooms) {
            data += String.format("\tКомната №%-2s | Cost: %d\n", room.getId(), room.getCost());
        }
        
        return data;
    }

    public String getServiceCosts() {
        
        String data = "";
        List<ServiceOfHotel> services = ServiceDAO.findAll();
        for (ServiceOfHotel serviceOfHotel : services) {
            data += String.format("\t%-25s | Cost: %d\n", serviceOfHotel.getName(), serviceOfHotel.getCost());
        }
        
        return data;
    }

// === Работа с комнатами ===
    public void addRoom(int cost) {
        Room room = new Room(cost);
        if (RoomDAO.save(room)) {
            System.out.println("Комната №" + room.getId() + " успешно добавлена.");
        }
    }

    public void deleteRoom(long id) {
        
        if (RoomDAO.findById(id) == null) {
            System.out.println("Такой комнаты не существует");
        } else {
            RoomDAO.delete(id);
        }
        
    }

    public List<Room> getRooms() {
        return RoomDAO.findAll();
    }

    public Room getRoom(int id) {
        return RoomDAO.findById(id);
    }

    public void moveIntoRoom(int roomNumber, String guestName, int time) {
        Room room = getRoom(roomNumber);
        if (room.getStatus().equals("empty") && GuestDAO.checkInDates(roomNumber, DAY, DAY + time)) {
            Guest guest = new Guest(guestName, DAY, DAY + time, room);
            room.setGuest(guest);

            RoomDAO.update(room);
            System.out.println("Успешное заселение в комнату №" + room.getId() + ".");
        } else {
            System.err.println("Ошибка при заселении в комнату");
        }
    }

    public void book(int roomNumber, String guestName, int moveIntoDay, int moveOutDay) {
        Room room = getRoom(roomNumber);
        if (GuestDAO.checkInDates(roomNumber, moveIntoDay, moveOutDay)
                && moveIntoDay > DAY
                && moveIntoDay < moveOutDay) {
            Guest guest = new Guest(guestName, moveIntoDay, moveOutDay, room);
            GuestDAO.save(guest);
            System.out.println("Успешное бронирование комнаты №" + room.getId() + ".");
        } else {
            System.err.println("Ошибка при бронировании комнаты");
        }
    }

    public List<Guest> getRoomBookings(long room_id) {
        return GuestDAO.getRoomBookings(room_id);
    }

    public List<Guest> getGuests() {
        return GuestDAO.findAll();
    }

    public Guest getGuest(long id) {
        return GuestDAO.findById(id);
    }

    public Guest getGuestWithHistory(long id) {
        return GuestDAO.findByIdWithHistory(id);
    }



// === Работа с услугами ===
    public void addService(String name, int cost) {
        ServiceOfHotel serviceOfHotel = new ServiceOfHotel(name, cost);
        ServiceDAO.save(serviceOfHotel);
        System.out.println("Услуга \"" + serviceOfHotel.getName() + "\" успешно добавлена.");
        
    }

    public void useService(long guest_id, long service_id, String comment) {
        Guest guest = getGuestWithHistory(guest_id);
        ServiceOfHotel serviceOfHotel = getService(service_id);
        if (ServiceCaseDAO.save(guest.useService(serviceOfHotel, comment))) {
            System.out.println("Использование услуги '" + serviceOfHotel.getName() + "' гостем '" + guest.getName() + "' зарегистрировано.");
        }
    }

    public void useService(long guest_id, long service_id) {
        useService(guest_id, service_id, null);
    }

    public String displayServices() {
        
        String data = "";
        List<ServiceOfHotel> services = ServiceDAO.findAll();
        for (ServiceOfHotel el : services){
            data += String.format("Услуга №%-2d — %-15s | Цена = $ %-3d\n", services.indexOf(el) + 1, el, el.getCost());
        }
        
        return data;
    }

    public ServiceOfHotel getService(long id) {
        return ServiceDAO.findById(id);
    }

// === Синхронизация данных ===

    public void update() {
        List<Room> rooms = RoomDAO.findAllWithGuest();
        for (Room room : rooms) {
            room.update();
            RoomDAO.update(room);
        }
    }

    public int getDAY() {
        return DAY;
    }

    public void nextDAY() {
        setDAY(DAY+1);
    }

    public void setDAY(int day) {
        DAY = day;
        try {
            AppConfig.updateProperty("config.properties", "hotel.DAY", String.valueOf(DAY));
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
        update();
        System.out.println("ТЕКУЩИЙ ДЕНЬ: " + day);
    }

    public List<Room> getEmptyRooms() {
        
        List<Room> emptyRooms = new ArrayList<>();
        for (Room room: getRooms()) {
            if (room.getStatus().equals("empty")){
                emptyRooms.add(room);
            }
        }
        
        return emptyRooms;
    }

    public List<Room> getEmptyRooms(String value /* номер/цена/вместимость/звёзды */) {
        
        List<Room> sorted = getEmptyRooms();
        switch (value) {
            case "номер":
                sorted.sort(Comparator.comparing(Room::getId));
                break;

            case "вместимость":
                sorted.sort(Comparator.comparing(Room::getCapacity));
                break;

            case "цена":
                sorted.sort(Comparator.comparing(Room::getCost));
                break;

            case "звёзды":
                sorted.sort(Comparator.comparing(Room::getStars));
                break;

            default:
                System.out.println("Некорректное значение сортировки комнат");
        }
        
        return sorted;
    }

    public int getEmptyRoomsAmount() {
        int counter = 0;
        for (Room room: getRooms()) {
            if (room.getStatus().equals("empty")){
                counter++;
            }
        }
        return counter;
    }

    public int getGuestsAmount() {
        return getGuests().size();
    }


    public long getGuestsHistoryLong() {
        return guestsHistoryLong;
    }

    public void setGuestsHistoryLong(int guestsHistoryLong) {
        this.guestsHistoryLong = guestsHistoryLong;
    }

    public List<Guest> getRoomHistory(int room_id) {
        return GuestDAO.getRoomHistory(room_id, guestsHistoryLong);
    }
}
