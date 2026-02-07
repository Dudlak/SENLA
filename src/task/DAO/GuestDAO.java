package task.DAO;

import task.Hotel.Guest;

import javax.persistence.EntityManager;
import javax.persistence.NoResultException;
import javax.persistence.criteria.*;
import java.util.List;

import static task.Main.hotel;

public class GuestDAO extends DAO<Guest>{

    public GuestDAO() {
        super();
    }

    public GuestDAO(String name) {
        super(name);
    }

    public Guest findByIdWithHistory(long id) {
        EntityManager em = getEntityManager();

        try {
            CriteriaBuilder cb = em.getCriteriaBuilder();
            CriteriaQuery<Guest> query = cb.createQuery(entityClass);
            Root<Guest> root = query.from(entityClass);

            root.fetch("history", JoinType.LEFT)
                    .fetch("serviceOfHotel", JoinType.LEFT);


            Predicate idPredicate = cb.equal(root.get("id"), id);
            query.select(root).where(idPredicate);

            return em.createQuery(query).getSingleResult();

        } catch (NoResultException _) {
            System.err.println("Сущность 'гость' по id = " + id + " не найдена");
            return null;
        } finally {
            em.close();
        }
    }

    public Boolean checkInDates(long room_id, int inDate, int outDate) {
        EntityManager em = getEntityManager();

        try {
            CriteriaBuilder cb = em.getCriteriaBuilder();
            CriteriaQuery<Guest> query = cb.createQuery(entityClass);
            Root<Guest> root = query.from(entityClass);

            Predicate idPredicate = cb.equal(root.get("room"), room_id);

            Predicate dateConflict = cb.or(
                    // Гость заезжает в проверяемый период
                    cb.between(root.get("moveIntoDay"), inDate, outDate),
                    // Гость выезжает в проверяемый период
                    cb.between(root.get("moveOutDay"), inDate, outDate),
                    // Гость живет весь проверяемый период
                    cb.and(
                            cb.lessThanOrEqualTo(root.get("moveIntoDay"), inDate),
                            cb.greaterThanOrEqualTo(root.get("moveOutDay"), outDate)
                    )
            );

            query.select(root).where(cb.and(idPredicate, dateConflict));

            List<Guest> list = em.createQuery(query).getResultList();
            return list.isEmpty();

        } finally {
            em.close();
        }
    }

    public List<Guest> getRoomHistory(long room_id, int historyLong) {
        EntityManager em = getEntityManager();

        try {
            CriteriaBuilder cb = em.getCriteriaBuilder();
            CriteriaQuery<Guest> query = cb.createQuery(entityClass);
            Root<Guest> root = query.from(entityClass);


            Predicate idPredicate = cb.equal(root.get("room"), room_id);
            Predicate datePredicate = cb.lessThan(root.get("moveOutDay"), hotel.getDAY());

            query.select(root).where(cb.and(idPredicate, datePredicate)).orderBy(cb.desc(root.get("moveOutDay")));

            return em.createQuery(query).setMaxResults(historyLong).getResultList();

        } catch (NoResultException _) {
            System.err.println("Ошибка определения истории");
            return null;
        } finally {
            em.close();
        }
    }

    public List<Guest> getRoomBookings(long room_id) {
        EntityManager em = getEntityManager();

        try {
            CriteriaBuilder cb = em.getCriteriaBuilder();
            CriteriaQuery<Guest> query = cb.createQuery(entityClass);
            Root<Guest> root = query.from(entityClass);


            Predicate idPredicate = cb.equal(root.get("room"), room_id);
            Predicate datePredicate = cb.greaterThan(root.get("moveIntoDay"), hotel.getDAY());

            query.select(root).where(cb.and(idPredicate, datePredicate)).orderBy(cb.desc(root.get("moveIntoDay")));

            return em.createQuery(query).getResultList();

        } catch (NoResultException _) {
            System.err.println("Ошибка определения бронирований");
            return null;
        } finally {
            em.close();
        }
    }
}
