package task.Hotel;


import task.Annotations.ConfigProperty;
import task.Displayable;

import javax.persistence.*;
import java.util.*;

import static task.Main.*;

/*
TODO:
    - прописать возможность статус repair
    + удалить guestsHistory -> историю читать из таблицы guests через метод в hotel и GuestDAO
*/

@Entity
@Table(name = "rooms")
public class Room implements Displayable {

    @Transient
    @ConfigProperty(configFileName = "config.properties", propertyName = "guestsHistoryLong")
    private int guestsHistoryLong;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private long id;

    private int cost;
    private int capacity;
    private int stars;

    @Enumerated(EnumType.STRING)
    @Column(name = "status")
    private Statuses status;

    public enum Statuses {
        empty, repair, service, occupied
    }

    private int updateDay = 0;

    @OneToOne(
            cascade = CascadeType.MERGE,
            fetch = FetchType.LAZY
    )
    @JoinColumn(name = "guest_id")
    private Guest guest;

    public Room() {}

    public Room(int cost) {
        this.cost = cost;
        status = Statuses.empty;
        capacity = random.nextInt(1,5);
        stars = random.nextInt(2,5);
    }

    public void setStatusEmpty(){
        status = Statuses.empty;
        updateDay = 0;
    }


    public void setStatusOccupied(int day) {
        this.status = Statuses.occupied;
        updateDay = day;
    }

    public void setCost(int cost) {
        this.cost = cost;
    }

    public int getCost() {
        return cost;
    }

    public String getStatus() {
        return status.toString();
    }

    @Override
    public String toString() {
        return "Комната №" + getId();
    }

    @Override
    public String display() {
        return  "Комната №" + getId() + " {\n" +
                "\tGuest = " + getGuest() + "\n" +
                "\tCost = " + getCost() + "$\n" +
                "\tStatus = " + getStatus() + "\n" +
                "\tUpdateDay = " + getUpdateDay() + "\n" +
                "\tCapacity = " + getCapacity() + "\n" +
                "\tStars = " + getStars() + "\n}";
    }

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        Room room = (Room) o;
        return id == room.id && cost == room.cost && capacity == room.capacity && stars == room.stars && updateDay == room.updateDay && status == room.status && Objects.equals(guest, room.guest);
    }

    public int getUpdateDay() {
        return updateDay;
    }

    public void update() {
        if (guest == null) {
            status = Statuses.empty;
        } else if (guest.getMoveOutDay() == hotel.getDAY()) {
            status = Statuses.service;
            guest = null;
        } else if (guest.getMoveOutDay() > hotel.getDAY() && guest.getMoveIntoDay() < hotel.getDAY()){
            status = Statuses.occupied;
        } else {
            status = Statuses.empty;
            guest = null;
        }
    }

    public int getCapacity() {
        return capacity;
    }

    public int getStars() {
        return stars;
    }

    public Guest getGuest() {
        return guest;
    }

    public void setCapacity(int capacity) {
        this.capacity = capacity;
    }

    public void setStars(int stars) {
        this.stars = stars;
    }

    public void setStatus(Statuses status) {
        this.status = status;
    }

    public void setUpdateDay(int updateDay) {
        this.updateDay = updateDay;
    }

    public void setGuest(Guest guest) {
        if (this.guest == null){
            this.guest = guest;
            setStatusOccupied(guest.getMoveOutDay());
        } else {
            System.out.println("Комната занята");
        }
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }
}
