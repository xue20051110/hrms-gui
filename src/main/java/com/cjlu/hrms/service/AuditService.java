package com.cjlu.hrms.service;

import com.cjlu.hrms.dao.AuditDao;
import com.cjlu.hrms.event.DataChangedEvent;
import com.cjlu.hrms.event.EventBus;
import com.cjlu.hrms.model.AuditEntry;

import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Observer that writes every {@link DataChangedEvent} into AUDIT_LOG.
 *
 * <p>The services do not know that auditing exists; this class subscribes to the bus at start-up.
 * A failure to audit is logged but never breaks the user's action.</p>
 */
public class AuditService {

    private static final Logger LOGGER = Logger.getLogger(AuditService.class.getName());

    private final AuditDao auditDao;

    public AuditService(AuditDao auditDao, EventBus eventBus) {
        this.auditDao = auditDao;
        eventBus.subscribe(DataChangedEvent.class, this::record);
    }

    private void record(DataChangedEvent event) {
        try {
            auditDao.insert(event.getActor(), event.getAction(),
                    event.getKind().name(), event.getEntityId(), event.getDetail());
        } catch (RuntimeException e) {
            LOGGER.log(Level.WARNING, "Could not write audit entry for " + event, e);
        }
    }

    public List<AuditEntry> recent(int limit) {
        return auditDao.findRecent(limit);
    }

    public int count() {
        return auditDao.count();
    }
}