package dao;

import entity.LogFile;
import util.JPAUtil;

import javax.persistence.EntityManager;

public class LogFileDAO {

    public LogFile save(LogFile logFile) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            em.getTransaction().begin();
            em.persist(logFile);
            em.getTransaction().commit();
            return logFile;
        } finally {
            em.close();
        }
    }

    public void update(LogFile logFile) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            em.getTransaction().begin();
            em.merge(logFile);
            em.getTransaction().commit();
        } finally {
            em.close();
        }
    }

    public long countAll() {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            return em.createQuery("SELECT COUNT(f) FROM LogFile f", Long.class).getSingleResult();
        } finally {
            em.close();
        }
    }
}
