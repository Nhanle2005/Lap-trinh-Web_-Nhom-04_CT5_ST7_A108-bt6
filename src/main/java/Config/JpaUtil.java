package Config;

import jakarta.persistence.*;

public class JpaUtil {
  private static final EntityManagerFactory EMF;
  static {
    try {
      EMF = Persistence.createEntityManagerFactory("bt4PU");
    } catch (Throwable t) {
      t.printStackTrace();
      throw new ExceptionInInitializerError(t);
    }
  }
  public static EntityManager getEntityManager(){ return EMF.createEntityManager(); }
}
