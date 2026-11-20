package com.cjlu.hrms.event;

/**
 * Published by the service layer after a successful change. The audit log, the dashboard and every
 * table subscribe to it, so none of them has to be called by the service directly.
 */
public final class DataChangedEvent {

    private final DataKind kind;
    private final String action;
    private final String entityId;
    private final String detail;
    private final String actor;

    public DataChangedEvent(DataKind kind, String action, String entityId, String detail, String actor) {
        this.kind = kind;
        this.action = action;
        this.entityId = entityId;
        this.detail = detail;
        this.actor = actor;
    }

    public DataKind getKind() {
        return kind;
    }

    public String getAction() {
        return action;
    }

    public String getEntityId() {
        return entityId;
    }

    public String getDetail() {
        return detail;
    }

    public String getActor() {
        return actor;
    }

    @Override
    public String toString() {
        return action + " " + kind + " " + entityId;
    }
}