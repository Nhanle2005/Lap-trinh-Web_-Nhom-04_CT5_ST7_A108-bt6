package Dao.jpa;

import Entity.Category;
import jakarta.persistence.EntityManager;
import java.util.List;

public class CategoryJpa extends BaseJpaDao {

  public List<Category> search(String q, int page, int size) {
    try (EntityManager em = em()) {
      String jpql = "SELECT c FROM Category c WHERE (:q IS NULL OR LOWER(c.name) LIKE LOWER(:q) OR LOWER(c.slug) LIKE LOWER(:q)) ORDER BY c.id DESC";
      return em.createQuery(jpql, Category.class)
          .setParameter("q", (q == null || q.isBlank()) ? null : "%" + q.trim() + "%")
          .setFirstResult(Math.max(0, (page - 1)) * size)
          .setMaxResults(size)
          .getResultList();
    }
  }

  public long count(String q) {
    try (EntityManager em = em()) {
      String jpql = "SELECT COUNT(c) FROM Category c WHERE (:q IS NULL OR LOWER(c.name) LIKE LOWER(:q) OR LOWER(c.slug) LIKE LOWER(:q))";
      return em.createQuery(jpql, Long.class)
          .setParameter("q", (q == null || q.isBlank()) ? null : "%" + q.trim() + "%")
          .getSingleResult();
    }
  }

  public Category find(Long id) {
    try (EntityManager em = em()) {
      return em.find(Category.class, id);
    }
  }

  public void create(Category c) {
    try (EntityManager em = em()) {
      em.getTransaction().begin();
      em.persist(c);
      em.getTransaction().commit();
    }
  }

  public void update(Category c) {
    try (EntityManager em = em()) {
      em.getTransaction().begin();
      em.merge(c);
      em.getTransaction().commit();
    }
  }

  public void delete(Long id) {
    try (EntityManager em = em()) {
      em.getTransaction().begin();
      Category f = em.find(Category.class, id);
      if (f != null) em.remove(f);
      em.getTransaction().commit();
    }
  }
}
