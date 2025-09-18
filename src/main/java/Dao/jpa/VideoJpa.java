package Dao.jpa;

import Entity.Video;
import jakarta.persistence.EntityManager;
import java.util.List;

public class VideoJpa extends BaseJpaDao {

  public List<Video> search(String q, int page, int size) {
    try (EntityManager em = em()) {
      String jpql = "SELECT v FROM Video v WHERE (:q IS NULL OR LOWER(v.title) LIKE LOWER(:q) OR LOWER(v.description) LIKE LOWER(:q)) ORDER BY v.id DESC";
      return em.createQuery(jpql, Video.class)
          .setParameter("q", (q == null || q.isBlank()) ? null : "%" + q.trim() + "%")
          .setFirstResult(Math.max(0, (page - 1)) * size)
          .setMaxResults(size)
          .getResultList();
    }
  }

  public long count(String q) {
    try (EntityManager em = em()) {
      String jpql = "SELECT COUNT(v) FROM Video v WHERE (:q IS NULL OR LOWER(v.title) LIKE LOWER(:q) OR LOWER(v.description) LIKE LOWER(:q))";
      return em.createQuery(jpql, Long.class)
          .setParameter("q", (q == null || q.isBlank()) ? null : "%" + q.trim() + "%")
          .getSingleResult();
    }
  }

  public Video find(Long id) {
    try (EntityManager em = em()) {
      return em.find(Video.class, id);
    }
  }

  public void create(Video v) {
    try (EntityManager em = em()) {
      em.getTransaction().begin();
      em.persist(v);
      em.getTransaction().commit();
    }
  }

  public void update(Video v) {
    try (EntityManager em = em()) {
      em.getTransaction().begin();
      em.merge(v);
      em.getTransaction().commit();
    }
  }

  public void delete(Long id) {
    try (EntityManager em = em()) {
      em.getTransaction().begin();
      Video f = em.find(Video.class, id);
      if (f != null) em.remove(f);
      em.getTransaction().commit();
    }
  }
}
