package task.DAO;


import javax.persistence.*;
import javax.persistence.criteria.*;
import java.lang.reflect.ParameterizedType;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Абстрактный DAO класс с базовыми CRUD операциями
 * @param <T> тип сущности
 */
public abstract class DAO<T> {

    protected final Class<T> entityClass;
    protected final EntityManagerFactory emf;

    // Имя persistence-unit из persistence.xml
    private static final String PERSISTENCE_UNIT_NAME = "updatePU";

    /**
     * Конструктор автоматически определяет класс сущности
     */
    @SuppressWarnings("unchecked")
    public DAO() {
        // Получаем тип сущности из generics (например, AbstractDao<User> -> User.class)
        ParameterizedType type = (ParameterizedType) getClass().getGenericSuperclass();
        this.entityClass = (Class<T>) type.getActualTypeArguments()[0];

        System.out.println("Loading " + entityClass.getSimpleName() + " DAO...");

        // Создаем фабрику EntityManager (один раз на всё приложение)
        this.emf = Persistence.createEntityManagerFactory(PERSISTENCE_UNIT_NAME);
    }

    @SuppressWarnings("unchecked")
    public DAO(String persistence_name) {
        // Получаем тип сущности из generics (например, AbstractDao<User> -> User.class)
        ParameterizedType type = (ParameterizedType) getClass().getGenericSuperclass();
        this.entityClass = (Class<T>) type.getActualTypeArguments()[0];

        System.out.println("Loading " + entityClass.getSimpleName() + " DAO with preset '" + persistence_name + "'...");

        // Создаем фабрику EntityManager (один раз на всё приложение)
        this.emf = Persistence.createEntityManagerFactory(persistence_name);
    }

    /**
     * Получить EntityManager (открывать для каждого запроса)
     */
    protected EntityManager getEntityManager() {
        return emf.createEntityManager();
    }

    /**
     * СОХРАНИТЬ новую сущность (INSERT)
     */
    public Boolean save(T entity) {
        EntityManager em = getEntityManager();
        EntityTransaction tx = em.getTransaction();

        try {
            tx.begin();
            em.persist(entity);
            tx.commit();
            return true;

        } catch (PersistenceException e) {
            if (tx.isActive()) tx.rollback();

            // Получаем корневую причину
            Throwable rootCause = e;
            while (rootCause.getCause() != null) {
                rootCause = rootCause.getCause();
            }

            System.err.println("=== ПОЛНАЯ ЦЕПОЧКА ОШИБОК ===");
            Throwable cause = e;
            int level = 0;
            while (cause != null) {
                System.err.println("Уровень " + level + ": " + cause.getClass().getName() + " - " + cause.getMessage());
                cause = cause.getCause();
                level++;
            }

            // Специфичная обработка для PostgreSQL
            if (rootCause.getMessage().contains("ограничение уникальности") ||
                    rootCause.getMessage().contains("unique constraint") ||
                    rootCause.getMessage().contains("duplicate key")) {
                System.err.println("⚠️ Нарушение UNIQUE ограничения в БД");
            } else if (rootCause.getMessage().contains("значение NULL") ||
                    rootCause.getMessage().contains("null value") ||
                    rootCause.getMessage().contains("NOT NULL")) {
                System.err.println("⚠️ Попытка вставить NULL в NOT NULL колонку");
            }

            throw new RuntimeException("Ошибка БД: " + rootCause.getMessage(), e);

        } finally {
            em.close();
        }
    }

    /**
     * НАЙТИ по ID (SELECT по первичному ключу)
     */
    public T findById(long id) {
        EntityManager em = getEntityManager();

        try {
            return em.find(entityClass, id);
        } finally {
            em.close();
        }
    }

    /**
     * НАЙТИ ВСЕ записи (SELECT * FROM table)
     */
    public List<T> findAll() {
        EntityManager em = getEntityManager();
        try {
            CriteriaBuilder cb = em.getCriteriaBuilder();
            CriteriaQuery<T> query = cb.createQuery(entityClass);
            Root<T> root = query.from(entityClass);

            query.select(root).orderBy(cb.asc(root.get("id")));

            return em.createQuery(query).getResultList();
        } finally {
            em.close();
        }
    }

    /**
     * ОБНОВИТЬ сущность (UPDATE)
     */
    public T update(T entity) {
        EntityManager em = getEntityManager();
        EntityTransaction transaction = null;

        try {
            transaction = em.getTransaction();
            transaction.begin();

            T mergedEntity = em.merge(entity);  // UPDATE в БД

            transaction.commit();
            return mergedEntity;

        } catch (Exception e) {
            if (transaction != null && transaction.isActive()) {
                transaction.rollback();
            }
            throw new RuntimeException("Ошибка при обновлении: " + e.getMessage(), e);
        } finally {
            em.close();
        }
    }

    /**
     * УДАЛИТЬ по ID (DELETE)
     */
    public void delete(long id) {
        EntityManager em = getEntityManager();
        EntityTransaction transaction = null;

        try {
            transaction = em.getTransaction();
            transaction.begin();

            // Сначала находим, потом удаляем
            T entity = em.find(entityClass, id);
            if (entity != null) {
                em.remove(entity);  // DELETE из БД
            }

            transaction.commit();

        } catch (Exception e) {
            if (transaction != null && transaction.isActive()) {
                transaction.rollback();
            }
            throw new RuntimeException("Ошибка при удалении: " + e.getMessage(), e);
        } finally {
            em.close();
        }
    }

    /**
     * УДАЛИТЬ сущность
     */
    public void delete(T entity) {
        EntityManager em = getEntityManager();
        EntityTransaction transaction = null;

        try {
            transaction = em.getTransaction();
            transaction.begin();

            // Если entity не управляется (detached), сначала merge
            if (!em.contains(entity)) {
                entity = em.merge(entity);
            }

            em.remove(entity);

            transaction.commit();

        } catch (Exception e) {
            if (transaction != null && transaction.isActive()) {
                transaction.rollback();
            }
            throw new RuntimeException("Ошибка при удалении: " + e.getMessage(), e);
        } finally {
            em.close();
        }
    }

    /**
     * ПРОВЕРИТЬ существование по ID
     */
    public boolean existsById(long id) {
        EntityManager em = getEntityManager();

        try {
            return em.find(entityClass, id) != null;
        } finally {
            em.close();
        }
    }

    /**
     * КОЛИЧЕСТВО всех записей (SELECT COUNT(*))
     */
    public long count() {
        EntityManager em = getEntityManager();

        try {
            CriteriaBuilder cb = em.getCriteriaBuilder();
            CriteriaQuery<Long> query = cb.createQuery(Long.class);
            Root<T> root = query.from(entityClass);

            query.select(cb.count(root));

            return em.createQuery(query).getSingleResult();
        } finally {
            em.close();
        }
    }


    /**
     * НАЙТИ ПО КРИТЕРИЯМ (динамический WHERE)
     * Пример: findByCriteria(Map.of("name", "Иван", "age", 25))
     */
    public List<T> findByCriteria(Map<String, Object> criteria) {
        EntityManager em = getEntityManager();

        try {
            CriteriaBuilder cb = em.getCriteriaBuilder();
            CriteriaQuery<T> query = cb.createQuery(entityClass);
            Root<T> root = query.from(entityClass);

            // Собираем условия WHERE
            Predicate[] predicates = criteria.entrySet().stream()
                    .map(entry -> cb.equal(root.get(entry.getKey()), entry.getValue()))
                    .toArray(Predicate[]::new);

            // Если есть условия - добавляем WHERE
            if (predicates.length > 0) {
                query.where(predicates);
            }

            query.select(root);

            return em.createQuery(query).getResultList();
        } finally {
            em.close();
        }
    }

    /**
     * Подсчитать количество записей по критериям
     * @param criteria Map с условиями: ключ - имя поля, значение - значение для поиска
     * @return количество записей, удовлетворяющих критериям
     */
    public Long countByCriteria(Map<String, Object> criteria) {
        EntityManager em = getEntityManager();

        try {
            CriteriaBuilder cb = em.getCriteriaBuilder();
            CriteriaQuery<Long> query = cb.createQuery(Long.class);
            Root<T> root = query.from(entityClass);

            // SELECT COUNT(*)
            query.select(cb.count(root));

            // Добавляем условия WHERE если есть
            if (criteria != null && !criteria.isEmpty()) {
                List<Predicate> predicates = new ArrayList<>();

                for (Map.Entry<String, Object> entry : criteria.entrySet()) {
                    String field = entry.getKey();
                    Object value = entry.getValue();

                    if (value != null) {
                        // Простое равенство
                        predicates.add(cb.equal(root.get(field), value));
                    } else {
                        // IS NULL для null значений
                        predicates.add(cb.isNull(root.get(field)));
                    }
                }

                // Объединяем условия через AND
                query.where(predicates.toArray(new Predicate[0]));
            }

            return em.createQuery(query).getSingleResult();

        } finally {
            em.close();
        }
    }

    /**
     * Очистить EntityManagerFactory при завершении работы
     */
    public void close() {
        if (emf != null && emf.isOpen()) {
            emf.close();
        }
    }
}
