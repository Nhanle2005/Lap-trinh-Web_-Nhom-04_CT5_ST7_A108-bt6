package Dao.jpa;

import Entity.User;
import jakarta.persistence.EntityManager;
import java.util.List;

public class UserJpa extends BaseJpaDao {

    public List<User> search(String q, int page, int size) {
        try (EntityManager em = em()) {
            String jpql =
                "SELECT u FROM User u " +
                "WHERE (:kw IS NULL OR " +
                "      LOWER(u.username) LIKE :kw OR " +
                "      LOWER(u.email)    LIKE :kw OR " +
                "      LOWER(u.fullName) LIKE :kw) " +
                "ORDER BY u.id DESC";
            String kw = (q == null || q.isBlank()) ? null : "%" + q.toLowerCase().trim() + "%";
            return em.createQuery(jpql, User.class)
                     .setParameter("kw", kw)
                     .setFirstResult(Math.max(0, (page - 1)) * size)
                     .setMaxResults(size)
                     .getResultList();
        }
    }

    public long count(String q) {
        try (EntityManager em = em()) {
            String jpql =
                "SELECT COUNT(u) FROM User u " +
                "WHERE (:kw IS NULL OR " +
                "      LOWER(u.username) LIKE :kw OR " +
                "      LOWER(u.email)    LIKE :kw OR " +
                "      LOWER(u.fullName) LIKE :kw)";
            String kw = (q == null || q.isBlank()) ? null : "%" + q.toLowerCase().trim() + "%";
            return em.createQuery(jpql, Long.class)
                     .setParameter("kw", kw)
                     .getSingleResult();
        }
    }

    public int totalPages(String q, int size) {
        long total = count(q);
        return (int) Math.max(1, (total + size - 1) / size);
    }

    public User find(Integer id) {
        try (EntityManager em = em()) {
            return em.find(User.class, id);
        }
    }

    public User findByUsername(String username) {
        try (EntityManager em = em()) {
            String jpql = "SELECT u FROM User u WHERE u.username = :username";
            List<User> list = em.createQuery(jpql, User.class)
                                .setParameter("username", username)
                                .setMaxResults(1)
                                .getResultList();
            return list.isEmpty() ? null : list.get(0);
        }
    }

    public User findByEmail(String email) {
        try (EntityManager em = em()) {
            String jpql = "SELECT u FROM User u WHERE u.email = :email";
            List<User> list = em.createQuery(jpql, User.class)
                                .setParameter("email", email)
                                .setMaxResults(1)
                                .getResultList();
            return list.isEmpty() ? null : list.get(0);
        }
    }

    public User findByUsernamePassword(String username, String password) {
        try (EntityManager em = em()) {
            String jpql = "SELECT u FROM User u WHERE u.username = :username AND u.password = :password";
            List<User> list = em.createQuery(jpql, User.class)
                                .setParameter("username", username)
                                .setParameter("password", password)
                                .setMaxResults(1)
                                .getResultList();
            return list.isEmpty() ? null : list.get(0);
        }
    }

    public void create(User u) {
        try (EntityManager em = em()) {
            var tx = em.getTransaction();
            try {
                tx.begin();
                em.persist(u);
                tx.commit();
            } catch (RuntimeException e) {
                if (tx.isActive()) tx.rollback();
                throw e;
            }
        }
    }

    public void update(User u) {
        try (EntityManager em = em()) {
            var tx = em.getTransaction();
            try {
                tx.begin();
                em.merge(u);
                tx.commit();
            } catch (RuntimeException e) {
                if (tx.isActive()) tx.rollback();
                throw e;
            }
        }
    }

    public void delete(Integer id) {
        try (EntityManager em = em()) {
            var tx = em.getTransaction();
            try {
                tx.begin();
                User u = em.find(User.class, id);
                if (u != null) em.remove(u);
                tx.commit();
            } catch (RuntimeException e) {
                if (tx.isActive()) tx.rollback();
                throw e;
            }
        }
    }
}
