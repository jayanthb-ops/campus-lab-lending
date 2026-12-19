package com.campuslab.model;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.Objects;

/**
 * Represents a Teacher's request to borrow equipment for a specific laboratory session.
 */
public class EquipmentRequest implements Identifiable, Serializable {
    private static final long serialVersionUID = 1L;

    private final String id;
    private final String sessionId;
    private final String teacherId;
    private final String laboratoryId;
    private final String equipmentId;
    private final int requestedQuantity;
    private final LocalDateTime requestedAt;
    private String requestNotes;

    private RequestStatus status;
    private String reviewedByFacultyId;
    private LocalDateTime reviewedAt;
    private String reviewRemarks;

    private LocalDateTime checkedOutAt;
    private String checkedOutByFacultyId;

    private LocalDateTime returnedAt;
    private String returnNotes;

    private String verifiedByFacultyId;
    private LocalDateTime verifiedAt;
    private EquipmentCondition returnedCondition;
    private int damagedOrMissingCount;
    private String verificationNotes;

    public EquipmentRequest(String id, String sessionId, String teacherId, String laboratoryId,
                            String equipmentId, int requestedQuantity, String requestNotes) {
        this.id = Objects.requireNonNull(id, "id must not be null");
        this.sessionId = Objects.requireNonNull(sessionId, "sessionId must not be null");
        this.teacherId = Objects.requireNonNull(teacherId, "teacherId must not be null");
        this.laboratoryId = Objects.requireNonNull(laboratoryId, "laboratoryId must not be null");
        this.equipmentId = Objects.requireNonNull(equipmentId, "equipmentId must not be null");
        this.requestedQuantity = requestedQuantity;
        this.requestNotes = requestNotes != null ? requestNotes : "";
        this.requestedAt = LocalDateTime.now();
        this.status = RequestStatus.PENDING;
    }

    @Override
    public String getId() {
        return id;
    }

    public String getSessionId() {
        return sessionId;
    }

    public String getTeacherId() {
        return teacherId;
    }

    public String getLaboratoryId() {
        return laboratoryId;
    }

    public String getEquipmentId() {
        return equipmentId;
    }

    public int getRequestedQuantity() {
        return requestedQuantity;
    }

    public LocalDateTime getRequestedAt() {
        return requestedAt;
    }

    public String getRequestNotes() {
        return requestNotes;
    }

    public void setRequestNotes(String requestNotes) {
        this.requestNotes = requestNotes;
    }

    public RequestStatus getStatus() {
        return status;
    }

    public void setStatus(RequestStatus status) {
        this.status = status;
    }

    public String getReviewedByFacultyId() {
        return reviewedByFacultyId;
    }

    public void setReviewedByFacultyId(String reviewedByFacultyId) {
        this.reviewedByFacultyId = reviewedByFacultyId;
    }

    public LocalDateTime getReviewedAt() {
        return reviewedAt;
    }

    public void setReviewedAt(LocalDateTime reviewedAt) {
        this.reviewedAt = reviewedAt;
    }

    public String getReviewRemarks() {
        return reviewRemarks;
    }

    public void setReviewRemarks(String reviewRemarks) {
        this.reviewRemarks = reviewRemarks;
    }

    public LocalDateTime getCheckedOutAt() {
        return checkedOutAt;
    }

    public void setCheckedOutAt(LocalDateTime checkedOutAt) {
        this.checkedOutAt = checkedOutAt;
    }

    public String getCheckedOutByFacultyId() {
        return checkedOutByFacultyId;
    }

    public void setCheckedOutByFacultyId(String checkedOutByFacultyId) {
        this.checkedOutByFacultyId = checkedOutByFacultyId;
    }

    public LocalDateTime getReturnedAt() {
        return returnedAt;
    }

    public void setReturnedAt(LocalDateTime returnedAt) {
        this.returnedAt = returnedAt;
    }

    public String getReturnNotes() {
        return returnNotes;
    }

    public void setReturnNotes(String returnNotes) {
        this.returnNotes = returnNotes;
    }

    public String getVerifiedByFacultyId() {
        return verifiedByFacultyId;
    }

    public void setVerifiedByFacultyId(String verifiedByFacultyId) {
        this.verifiedByFacultyId = verifiedByFacultyId;
    }

    public LocalDateTime getVerifiedAt() {
        return verifiedAt;
    }

    public void setVerifiedAt(LocalDateTime verifiedAt) {
        this.verifiedAt = verifiedAt;
    }

    public EquipmentCondition getReturnedCondition() {
        return returnedCondition;
    }

    public void setReturnedCondition(EquipmentCondition returnedCondition) {
        this.returnedCondition = returnedCondition;
    }

    public int getDamagedOrMissingCount() {
        return damagedOrMissingCount;
    }

    public void setDamagedOrMissingCount(int damagedOrMissingCount) {
        this.damagedOrMissingCount = damagedOrMissingCount;
    }

    public String getVerificationNotes() {
        return verificationNotes;
    }

    public void setVerificationNotes(String verificationNotes) {
        this.verificationNotes = verificationNotes;
    }
}
