package task.Hotel;


import javax.persistence.*;

@Entity
@Table(name = "services")
public class ServiceOfHotel {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private long id;

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    private int cost;
    private String name;

    public ServiceOfHotel(){}

    public ServiceOfHotel(String name, int cost){
        this.name = name;
        this.cost = cost;
    }

    public String getName() {
        return name;
    }

    public int getCost() {
        return cost;
    }

    public void setCost(int cost) {
        this.cost = cost;
    }

    public String toString() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }
}
