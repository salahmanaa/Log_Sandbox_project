package dao;

import entity.LogEntry;
import entity.LogFile;
import util.JPAUtil;

import javax.persistence.EntityManager;
import javax.persistence.TypedQuery;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class LogEntryDAO {

    public void saveBatch(List<LogEntry> entries) {
        if (entries == null || entries.isEmpty()) {
            return;
        }
        EntityManager em = JPAUtil.getEntityManager();
        try {
            em.getTransaction().begin();
            LogFile fileRef = null;
            if (entries.get(0).getLogFile() != null && entries.get(0).getLogFile().getId() != null) {
                fileRef = em.getReference(LogFile.class, entries.get(0).getLogFile().getId());
            }
            for (LogEntry entry : entries) {
                if (fileRef != null) {
                    entry.setLogFile(fileRef);
                }
                em.persist(entry);
            }
            em.getTransaction().commit();
        } finally {
            em.close();
        }
    }

    public long countAll() {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            return em.createQuery("SELECT COUNT(e) FROM LogEntry e", Long.class).getSingleResult();
        } finally {
            em.close();
        }
    }

    public long countByLevel(String level) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            return em.createQuery(
                    "SELECT COUNT(e) FROM LogEntry e WHERE e.level = :level", Long.class)
                    .setParameter("level", level)
                    .getSingleResult();
        } finally {
            em.close();
        }
    }

    public List<LogEntry> search(String keyword, String level,
                                 LocalDateTime start, LocalDateTime end,
                                 int limit, int offset) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            StringBuilder jpql = new StringBuilder(
                    "SELECT e FROM LogEntry e WHERE 1=1");
            Map<String, Object> params = new HashMap<>();

            if (keyword != null && !keyword.trim().isEmpty()) {
                jpql.append(" AND (LOWER(e.message) LIKE :keyword OR LOWER(e.rawLine) LIKE :keyword)");
                params.put("keyword", "%" + keyword.trim().toLowerCase() + "%");
            }
            if (level != null && !level.trim().isEmpty()) {
                jpql.append(" AND e.level = :level");
                params.put("level", level.trim().toUpperCase());
            }
            if (start != null) {
                jpql.append(" AND e.timestamp >= :start");
                params.put("start", start);
            }
            if (end != null) {
                jpql.append(" AND e.timestamp <= :end");
                params.put("end", end);
            }
            jpql.append(" ORDER BY e.timestamp DESC");

            TypedQuery<LogEntry> query = em.createQuery(jpql.toString(), LogEntry.class);
            params.forEach(query::setParameter);
            query.setMaxResults(limit);
            query.setFirstResult(offset);
            return query.getResultList();
        } finally {
            em.close();
        }
    }

    public long countSearch(String keyword, String level,
                            LocalDateTime start, LocalDateTime end) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            StringBuilder jpql = new StringBuilder(
                    "SELECT COUNT(e) FROM LogEntry e WHERE 1=1");
            Map<String, Object> params = new HashMap<>();

            if (keyword != null && !keyword.trim().isEmpty()) {
                jpql.append(" AND (LOWER(e.message) LIKE :keyword OR LOWER(e.rawLine) LIKE :keyword)");
                params.put("keyword", "%" + keyword.trim().toLowerCase() + "%");
            }
            if (level != null && !level.trim().isEmpty()) {
                jpql.append(" AND e.level = :level");
                params.put("level", level.trim().toUpperCase());
            }
            if (start != null) {
                jpql.append(" AND e.timestamp >= :start");
                params.put("start", start);
            }
            if (end != null) {
                jpql.append(" AND e.timestamp <= :end");
                params.put("end", end);
            }

            TypedQuery<Long> query = em.createQuery(jpql.toString(), Long.class);
            params.forEach(query::setParameter);
            return query.getSingleResult();
        } finally {
            em.close();
        }
    }

    @SuppressWarnings("unchecked")
    public Map<String, Long> getLevelDistribution() {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            List<Object[]> rows = em.createQuery(
                    "SELECT e.level, COUNT(e) FROM LogEntry e GROUP BY e.level")
                    .getResultList();
            Map<String, Long> distribution = new HashMap<>();
            for (Object[] row : rows) {
                distribution.put((String) row[0], (Long) row[1]);
            }
            return distribution;
        } finally {
            em.close();
        }
    }

    public List<LogEntry> findAllForExport(String keyword, String level,
                                           LocalDateTime start, LocalDateTime end) {
        return search(keyword, level, start, end, 10000, 0);
    }

    @SuppressWarnings("unchecked")
    public List<Map<String, Object>> getTopErrors(int limit) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            List<Object[]> rows = em.createQuery(
                    "SELECT e.message, e.source, COUNT(e), MAX(e.timestamp) " +
                    "FROM LogEntry e WHERE e.level IN ('ERROR', 'FATAL') " +
                    "GROUP BY e.message, e.source ORDER BY COUNT(e) DESC")
                    .setMaxResults(limit)
                    .getResultList();

            List<Map<String, Object>> topErrors = new ArrayList<>();
            for (Object[] row : rows) {
                Map<String, Object> item = new HashMap<>();
                item.put("message", row[0]);
                item.put("source", row[1] != null ? row[1] : "unknown");
                item.put("count", row[2]);
                item.put("lastOccurrence", row[3]);
                topErrors.add(item);
            }
            return topErrors;
        } finally {
            em.close();
        }
    }
}
