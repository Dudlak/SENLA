package task.Hotel;

import javax.persistence.*;

/*
TODO:
    + добавить поле String comment для комментариев
*/


@Entity
@Table(name = "service_cases")
public class ServiceCase {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    long id;
    int date;

    @OneToOne(
            cascade = CascadeType.MERGE,
            fetch = FetchType.LAZY
    )
    @JoinColumn(
            name = "service_id",
            referencedColumnName = "id"
    )
    protected Service service;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "guest_id", nullable = false)
    private Guest guest;

    private String comment;

    public ServiceCase() {}

    public ServiceCase(Service service, int date, Guest guest) {
        this.service = service;
        this.date = date;
        this.guest = guest;
    }

    public ServiceCase(Service service, int date, Guest guest, String comment) {
        this.service = service;
        this.date = date;
        this.guest = guest;
        this.comment = comment;
    }


    public int getServiceCost() {
        return service.getCost();
    }

    public int getServiceDate() {
        return date;
    }
    public String getServiceName() {
        return service.getName();
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public Service getService() {
        return service;
    }

    public void setService(Service service) {
        this.service = service;
    }

    public int getDate() {
        return date;
    }

    public void setDate(int date) {
        this.date = date;
    }

    @Override
    public String toString() {
        return "'" + service.getName() + "'";
    }

    public Guest getGuest() {
        return guest;
    }

    public void setGuest(Guest guest) {
        this.guest = guest;
    }

    public String getComment() {
        return comment;
    }

    public void setComment(String comment) {
        this.comment = comment;
    }
}
