package com.cjlu.hrms.dao.derby;

import com.cjlu.hrms.dao.AbstractDerbyDao;
import com.cjlu.hrms.dao.AuditDao;
import com.cjlu.hrms.model.AuditEntry;

import javax.sql.DataSource;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.List;

/** Derby implementation of {@link AuditDao}. */
public class DerbyAuditDao extends AbstractDerbyDao implements AuditDao {

    public DerbyAuditDao(DataSource dataSource) {
        super(dataSource);
    }

    @Override
    public void insert(String actor, String action, String entity, String entityId, String detail) {
        execute("INSERT INTO audit_log (happened_at, actor, action, entity, entity_id, detail) "
                        + "VALUES (?, ?, ?, ?, ?, ?)",
                Timestamp.valueOf(LocalDateTime.now()), actor, action, entity, entityId, detail);
    }

    @Override
    public List<AuditEntry> findRecent(int limit) {
        return query("SELECT id, happened_at, actor, action, entity, entity_id, detail "
                        + "FROM audit_log ORDER BY id DESC",
                resultSet -> new AuditEntry(
                        resultSet.getInt("id"),
                        resultSet.getTimestamp("happened_at").toLocalDateTime(),
                        resultSet.getString("actor"),
                        resultSet.getString("action"),
                        resultSet.getString("entity"),
                        resultSet.getString("entity_id"),
                        resultSet.getString("detail")))
                .stream()
                .limit(limit)
                .toList();
    }

    @Override
    public int count() {
        return queryInt("SELECT COUNT(*) FROM audit_log");
    }
}