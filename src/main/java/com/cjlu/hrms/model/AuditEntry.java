package com.cjlu.hrms.model;

import java.time.LocalDateTime;

/** One row of the AUDIT_LOG table: who changed what, and when. */
public class AuditEntry {

    private final int id;
    private final LocalDateTime happenedAt;
    private final String actor;
    private final String action;
    private final String entity;
    private final String entityId;
    private final String detail;

    public AuditEntry(int id, LocalDateTime happenedAt, String actor, String action,
                      String entity, String entityId, String detail) {
        this.id = id;
        this.happenedAt = happenedAt;
        this.actor = actor;
        this.action = action;
        this.entity = entity;
        this.entityId = entityId;
        this.detail = detail;
    }

    public int getId() {
        return id;
    }

    public LocalDateTime getHappenedAt() {
        return happenedAt;
    }

    public String getActor() {
        return actor;
    }

    public String getAction() {
        return action;
    }

    public String getEntity() {
        return entity;
    }

    public String getEntityId() {
        return entityId;
    }

    public String getDetail() {
        return detail;
    }
}