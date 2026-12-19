package com.campuslab.model;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.Objects;

/**
 * Immutable audit trail record of an equipment lending lifecycle action.
 */
public final class LendingTransaction implements Identifiable, Serializable {
    private static final long serialVersionUID = 1L;

    private final String id;
    private final String requestId;
    private final String sessionId;
    private final String equipmentId;
    private final String laboratoryId;
    private final String actorUserId;
    private final TransactionType type;
    private final int quantity;
    private final LocalDateTime timestamp;
    private final String details;

    public LendingTransaction(String id, String requestId, String sessionId, String equipmentId,
                              String laboratoryId, String actorUserId, TransactionType type,
                              int quantity, LocalDateTime timestamp, String details) {
        this.id = Objects.requireNonNull(id);
        this.requestId = requestId;
        this.sessionId = sessionId;
        this.equipmentId = equipmentId;
        this.laboratoryId = laboratoryId;
        this.actorUserId = actorUserId;
        this.type = Objects.requireNonNull(type);
        this.quantity = quantity;
        this.timestamp = timestamp != null ? timestamp : LocalDateTime.now();
        this.details = details != null ? details : "";
    }

    @Override
    public String getId() {
        return id;
    }

    public String getRequestId() {
        return requestId;
    }

    public String getSessionId() {
        return sessionId;
    }

    public String getEquipmentId() {
        return equipmentId;
    }

    public String getLaboratoryId() {
        return laboratoryId;
    }

    public String getActorUserId() {
        return actorUserId;
    }

    public TransactionType getType() {
        return type;
    }

    public int getQuantity() {
        return quantity;
    }

    public LocalDateTime getTimestamp() {
        return timestamp;
    }

    public String getDetails() {
        return details;
    }
}
