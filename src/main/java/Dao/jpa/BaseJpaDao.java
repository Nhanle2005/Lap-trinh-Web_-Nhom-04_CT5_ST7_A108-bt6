package Dao.jpa;

import Config.JpaUtil;
import jakarta.persistence.EntityManager;

public abstract class BaseJpaDao {

    protected EntityManager em() {
        return JpaUtil.getEntityManager();
    }
}
