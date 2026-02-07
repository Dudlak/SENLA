package task.Hotel;

import task.Displayable;

import javax.persistence.*;
import java.util.*;

import static task.Main.hotel;

/*
TODO:
    + добавить дату заселения
    + перевести историю и бронирование комнат в эту таблицу
    + добавить возможность бронирования
    + отключить удаление записей в классе Room
*/

@Entity
@Table(name = "guests")
public class Guest  implements Displayable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private long id;

    @Transient
    Random random = new Random();

    private String name;
    private int moveIntoDay, moveOutDay;
    private int pay, roomPay;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(
            name = "room_id"
    )
    private Room room;

    @OneToMany(
            mappedBy = "guest",
            cascade = CascadeType.MERGE,
            orphanRemoval = true,
            fetch = FetchType.LAZY
    )
    private final List<ServiceCase> history = new ArrayList<>();


    public Guest() {}

    public Guest(String name, int moveIntoDay, int moveOutDay, Room room) {
        setName(name);
        this.moveIntoDay = moveIntoDay;
        this.moveOutDay = moveOutDay;
        this.room = room;
        this.roomPay = room.getCost() * (moveOutDay - moveIntoDay);
        this.pay = roomPay;
    }

    @Override
    public String toString() {
        return getName() + " (" + getId() + ")";
    }

    @Override
    public String display() {
        return "Guest{" +
                "\n\tid = " + id +
                "\n\tname = '" + name + '\'' +
                "\n\tmoveIntoDay = " + moveIntoDay +
                "\n\tmoveOutDay = " + moveOutDay +
                "\n\tpay = " + pay +
                "\n\troom = " + room +
                "\n\thistory = " + history +
                '}';
    }

    public String getName() {
        return name;
    }

    public ServiceCase useService(ServiceOfHotel serviceOfHotel, String comment){
        ServiceCase serviceCase = new ServiceCase(serviceOfHotel, hotel.getDAY(), this, comment);
        history.add(serviceCase);
        pay += serviceCase.getServiceCost();
        return serviceCase;
    }

    public ServiceCase useService(ServiceOfHotel serviceOfHotel){
        ServiceCase serviceCase = new ServiceCase(serviceOfHotel, hotel.getDAY(), this);
        history.add(serviceCase);
        pay += serviceCase.getServiceCost();
        return serviceCase;
    }

    public int getMoveOutDay() {
        return moveOutDay;
    }

    public void setRoomPay(int roomPay) {
        this.roomPay = roomPay;
    }

    public int getPay() {
        updatePay();
        return pay;
    }

    private void updatePay() {
        pay = roomPay;
        for (ServiceCase el : history) {
            pay += el.getServiceCost();
        }
    }

    public String getServices() {
        return getServices(history);
    }
    public String getServices(List<ServiceCase> history) {
        String data = "";
        for (ServiceCase serviceCase : history) {
            data += String.format("\t%-15s - Цена: %-2d$ | Дата: %d\n", serviceCase.serviceOfHotel, serviceCase.serviceOfHotel.getCost(), serviceCase.date);
        }
        return data;
    }

    public String getServices(String value) {
        List<ServiceCase> sorted = new ArrayList<>(history);
        switch (value){
            case "цена":
                sorted.sort(Comparator.comparing(ServiceCase::getServiceCost));
                break;

            case "дата":
                sorted.sort(Comparator.comparing(ServiceCase::getServiceDate));
                break;

                default:
                System.out.println("Некорректное значение сортировки услуг");;
        }
        return getServices(sorted);
    }

    public List<ServiceCase> getHistory() {
        return history;
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public Random getRandom() {
        return random;
    }

    public void setRandom() {
        this.random = new Random();
    }

    public void setName(String name) {

        final String[] names = {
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

        if (name.isEmpty()) {
            this.name = names[random.nextInt(names.length)];
        } else {
            this.name = name;
        }
    }

    public void setMoveOutDay(int moveOutDay) {
        this.moveOutDay = moveOutDay;
    }

    public void setPay(int pay) {
        this.pay = pay;
    }

    public Room getRoom() {
        return room;
    }

    public void setRoom_id(Room room) {
        this.room = room;
    }

    public int getRoomPay() {
        return roomPay;
    }

    public int getMoveIntoDay() {
        return moveIntoDay;
    }

    public void setMoveIntoDay(int moveIntoDay) {
        this.moveIntoDay = moveIntoDay;
    }
}
