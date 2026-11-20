package com.cjlu.hrms.dao;

import com.cjlu.hrms.model.AuditEntry;

import java.util.List;

/** Data-access contract for the audit trail. */
public interface AuditDao {

    void insert(String actor, String action, String entity, String entityId, String detail);

    List<AuditEntry> findRecent(int limit);

    int count();
}