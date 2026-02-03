package task.DAO;

import task.Hotel.Guest;
import task.Hotel.Room;

import javax.persistence.*;
import javax.persistence.criteria.*;
import java.lang.reflect.ParameterizedType;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class RoomDAO extends DAO<Room>{

    public RoomDAO() {
        super();
    }

    public RoomDAO(String name) {
        super(name);
    }

    public List<Room> findAllWithGuest() {
        EntityManager em = getEntityManager();

        try {
            CriteriaBuilder cb = em.getCriteriaBuilder();
            CriteriaQuery<Room> query = cb.createQuery(Room.class);
            Root<Room> root = query.from(Room.class);

            // FETCH для загрузки гостя
            root.fetch("guest", JoinType.LEFT);

            // Сортировка по номеру комнаты
            query.select(root).orderBy(cb.asc(root.get("id")));

            return em.createQuery(query).getResultList();

        } finally {
            em.close();
        }
    }
}
