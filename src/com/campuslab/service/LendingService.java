package com.campuslab.service;

import com.campuslab.exception.EntityNotFoundException;
import com.campuslab.exception.InsufficientEquipmentException;
import com.campuslab.exception.UnauthorizedAccessException;
import com.campuslab.exception.ValidationException;
import com.campuslab.model.*;
import com.campuslab.repository.DataStore;
import com.campuslab.util.IdGenerator;

import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;

/**
 * Module 3 — Equipment Lending, Live Session Room Counter Checkout, Verification & Transaction History.
 */
public class LendingService {
    private final DataStore dataStore;
    private final AuthService authService;

    public LendingService(DataStore dataStore, AuthService authService) {
        this.dataStore = dataStore;
        this.authService = authService;
    }

    public EquipmentRequest requestEquipment(String sessionId, String equipmentId, int quantity, String notes) {
        Teacher teacher = authService.requireTeacher();
        LabSession session = dataStore.sessions().findById(sessionId)
                .orElseThrow(() -> new EntityNotFoundException("LabSession", sessionId));
        if (!session.getParticipantTeacherIds().contains(teacher.getId())) {
            throw new UnauthorizedAccessException("You can only request equipment for your own laboratory sessions.");
        }
        if (session.getStatus() == SessionStatus.CANCELLED || session.getStatus() == SessionStatus.COMPLETED) {
            throw new ValidationException("Cannot request equipment for a completed or cancelled session.");
        }
        Equipment equipment = dataStore.equipment().findById(equipmentId)
                .orElseThrow(() -> new EntityNotFoundException("Equipment", equipmentId));
        if (!equipment.getLaboratoryId().equals(session.getLaboratoryId())) {
            throw new ValidationException("Selected equipment belongs to a different laboratory than the session.");
        }
        if (quantity <= 0) {
            throw new ValidationException("Requested quantity must be at least 1.");
        }
        if (!equipment.isAvailableForQuantity(quantity)) {
            throw new InsufficientEquipmentException(
                    "Insufficient/unavailable stock for " + equipment.getName()
                            + " (Available: " + equipment.getAvailableQuantity()
                            + ", Status: " + equipment.getStatus() + ").");
        }

        String reqId = IdGenerator.nextId("REQ", dataStore.requests());
        EquipmentRequest request = new EquipmentRequest(
                reqId, session.getId(), teacher.getId(), session.getLaboratoryId(),
                equipment.getId(), quantity, notes);
        dataStore.requests().save(request);

        session.linkRequest(reqId);
        dataStore.sessions().save(session);

        recordTransaction(request, teacher.getId(), TransactionType.REQUESTED, quantity,
                "Requested for session " + session.getId() + " (" + session.getExperimentTitle() + ")");
        dataStore.notifyChanged("LENDING_REQUESTED");
        return request;
    }

    /**
     * Live Session Room Counter Checkout:
     * Allows lending one equipment item (or specified quantity) and confirming it immediately at the room counter
     * while the session is live, recording both the requesting teacher and the counter assistant/faculty.
     */
    public EquipmentRequest counterLendAndConfirm(String sessionId, String equipmentId, int quantity,
                                                  String counterAssistantId, String notes) {
        User actor = authService.requireLoggedIn();
        LabSession session = dataStore.sessions().findById(sessionId)
                .orElseThrow(() -> new EntityNotFoundException("LabSession", sessionId));
        if (session.getStatus() != SessionStatus.ACTIVE) {
            throw new ValidationException("Counter checkout is only available inside an ACTIVE (Live) session room.");
        }

        if (actor instanceof Teacher teacher) {
            if (!session.getParticipantTeacherIds().contains(teacher.getId())) {
                throw new UnauthorizedAccessException("Only participating teachers can use this live room counter.");
            }
        } else if (actor instanceof LabFaculty) {
            authService.requireLabFacultyForLab(session.getLaboratoryId());
        }

        Equipment equipment = dataStore.equipment().findById(equipmentId)
                .orElseThrow(() -> new EntityNotFoundException("Equipment", equipmentId));
        if (!equipment.getLaboratoryId().equals(session.getLaboratoryId())) {
            throw new ValidationException("Equipment must belong to the live session's laboratory.");
        }
        if (quantity <= 0) {
            throw new ValidationException("Quantity must be at least 1.");
        }

        String confirmingFacultyId = resolveCounterConfirmerId(session, actor, counterAssistantId);
        String borrowerTeacherId = (actor instanceof Teacher) ? actor.getId() : session.getTeacherId();

        equipment.allocate(quantity);
        dataStore.equipment().save(equipment);

        LocalDateTime now = LocalDateTime.now();
        String reqId = IdGenerator.nextId("REQ", dataStore.requests());
        EquipmentRequest request = new EquipmentRequest(
                reqId, session.getId(), borrowerTeacherId, session.getLaboratoryId(),
                equipment.getId(), quantity,
                notes != null && !notes.isBlank() ? notes : "Confirmed at Live Session Room Counter");
        request.setStatus(RequestStatus.CHECKED_OUT);
        request.setReviewedByFacultyId(confirmingFacultyId);
        request.setReviewedAt(now);
        request.setReviewRemarks("Confirmed at Live Room Counter");
        request.setCheckedOutAt(now);
        request.setCheckedOutByFacultyId(confirmingFacultyId);
        dataStore.requests().save(request);

        session.linkRequest(reqId);
        dataStore.sessions().save(session);

        recordTransaction(request, borrowerTeacherId, TransactionType.REQUESTED, quantity,
                "Counter request in live room " + session.getId());
        recordTransaction(request, confirmingFacultyId, TransactionType.CHECKED_OUT, quantity,
                "Confirmed & issued " + equipment.getName() + " x" + quantity + " at live room counter");
        dataStore.notifyChanged("COUNTER_CHECKED_OUT");
        return request;
    }

    /**
     * Confirms and checks out an existing PENDING or APPROVED request right from the Live Session Room counter.
     */
    public EquipmentRequest confirmPendingAtCounter(String requestId, String counterAssistantId) {
        User actor = authService.requireLoggedIn();
        EquipmentRequest request = getRequestById(requestId);
        LabSession session = dataStore.sessions().findById(request.getSessionId())
                .orElseThrow(() -> new EntityNotFoundException("LabSession", request.getSessionId()));
        if (session.getStatus() != SessionStatus.ACTIVE) {
            throw new ValidationException("Session must be ACTIVE to confirm at the live room counter.");
        }
        if (request.getStatus() != RequestStatus.PENDING && request.getStatus() != RequestStatus.APPROVED) {
            throw new ValidationException("Only PENDING or APPROVED requests can be confirmed at the counter.");
        }

        String confirmingFacultyId = resolveCounterConfirmerId(session, actor, counterAssistantId);
        Equipment equipment = dataStore.equipment().findById(request.getEquipmentId())
                .orElseThrow(() -> new EntityNotFoundException("Equipment", request.getEquipmentId()));

        equipment.allocate(request.getRequestedQuantity());
        dataStore.equipment().save(equipment);

        LocalDateTime now = LocalDateTime.now();
        if (request.getStatus() == RequestStatus.PENDING) {
            request.setReviewedByFacultyId(confirmingFacultyId);
            request.setReviewedAt(now);
            request.setReviewRemarks("Confirmed at Live Room Counter");
        }
        request.setStatus(RequestStatus.CHECKED_OUT);
        request.setCheckedOutAt(now);
        request.setCheckedOutByFacultyId(confirmingFacultyId);
        dataStore.requests().save(request);

        recordTransaction(request, confirmingFacultyId, TransactionType.CHECKED_OUT, request.getRequestedQuantity(),
                "Confirmed pending request at live room counter");
        dataStore.notifyChanged("COUNTER_CONFIRMED");
        return request;
    }

    private String resolveCounterConfirmerId(LabSession session, User actor, String counterAssistantId) {
        if (actor instanceof LabFaculty faculty) {
            if (!faculty.canManageLab(session.getLaboratoryId())) {
                throw new UnauthorizedAccessException("Lab Faculty is not assigned to this session's laboratory.");
            }
            return faculty.getId();
        }
        if (counterAssistantId != null && !counterAssistantId.isBlank()) {
            User assistant = dataStore.users().findById(counterAssistantId)
                    .orElseThrow(() -> new EntityNotFoundException("LabFaculty", counterAssistantId));
            if (!(assistant instanceof LabFaculty lf) || !lf.canManageLab(session.getLaboratoryId())) {
                throw new ValidationException("Selected counter assistant is not assigned to this laboratory.");
            }
            return lf.getId();
        }
        if (!session.getAssignedAssistantIds().isEmpty()) {
            return session.getAssignedAssistantIds().get(0);
        }
        throw new ValidationException("Assign or select a Lab Assistant in the live room to confirm counter issue.");
    }

    public EquipmentRequest approveRequest(String requestId, String remarks) {
        EquipmentRequest request = getRequestById(requestId);
        LabFaculty faculty = authService.requireLabFacultyForLab(request.getLaboratoryId());
        if (request.getStatus() != RequestStatus.PENDING) {
            throw new ValidationException("Only PENDING requests can be approved.");
        }
        Equipment equipment = dataStore.equipment().findById(request.getEquipmentId())
                .orElseThrow(() -> new EntityNotFoundException("Equipment", request.getEquipmentId()));
        if (!equipment.isAvailableForQuantity(request.getRequestedQuantity())) {
            throw new InsufficientEquipmentException(
                    "Cannot approve: only " + equipment.getAvailableQuantity() + " unit(s) available.");
        }

        request.setStatus(RequestStatus.APPROVED);
        request.setReviewedByFacultyId(faculty.getId());
        request.setReviewedAt(LocalDateTime.now());
        request.setReviewRemarks(remarks != null ? remarks : "Approved");
        dataStore.requests().save(request);

        recordTransaction(request, faculty.getId(), TransactionType.APPROVED, request.getRequestedQuantity(),
                request.getReviewRemarks());
        dataStore.notifyChanged("LENDING_APPROVED");
        return request;
    }

    public EquipmentRequest rejectRequest(String requestId, String remarks) {
        EquipmentRequest request = getRequestById(requestId);
        LabFaculty faculty = authService.requireLabFacultyForLab(request.getLaboratoryId());
        if (request.getStatus() != RequestStatus.PENDING) {
            throw new ValidationException("Only PENDING requests can be rejected.");
        }
        request.setStatus(RequestStatus.REJECTED);
        request.setReviewedByFacultyId(faculty.getId());
        request.setReviewedAt(LocalDateTime.now());
        request.setReviewRemarks(remarks != null && !remarks.isBlank() ? remarks : "Rejected by Lab Faculty");
        dataStore.requests().save(request);

        recordTransaction(request, faculty.getId(), TransactionType.REJECTED, request.getRequestedQuantity(),
                request.getReviewRemarks());
        dataStore.notifyChanged("LENDING_REJECTED");
        return request;
    }

    public EquipmentRequest recordCheckout(String requestId) {
        EquipmentRequest request = getRequestById(requestId);
        LabFaculty faculty = authService.requireLabFacultyForLab(request.getLaboratoryId());
        if (request.getStatus() != RequestStatus.APPROVED) {
            throw new ValidationException("Only APPROVED requests can be checked out.");
        }
        Equipment equipment = dataStore.equipment().findById(request.getEquipmentId())
                .orElseThrow(() -> new EntityNotFoundException("Equipment", request.getEquipmentId()));

        equipment.allocate(request.getRequestedQuantity());
        dataStore.equipment().save(equipment);

        request.setStatus(RequestStatus.CHECKED_OUT);
        request.setCheckedOutAt(LocalDateTime.now());
        request.setCheckedOutByFacultyId(faculty.getId());
        dataStore.requests().save(request);

        dataStore.sessions().findById(request.getSessionId()).ifPresent(session -> {
            if (session.getStatus() == SessionStatus.PLANNED) {
                session.startLiveSession();
                dataStore.sessions().save(session);
            }
        });

        recordTransaction(request, faculty.getId(), TransactionType.CHECKED_OUT, request.getRequestedQuantity(),
                "Checked out " + equipment.getName() + " x" + request.getRequestedQuantity());
        dataStore.notifyChanged("LENDING_CHECKED_OUT");
        return request;
    }

    public EquipmentRequest recordReturn(String requestId, LocalDateTime returnTimestamp, String returnNotes) {
        User actor = authService.requireLoggedIn();
        EquipmentRequest request = getRequestById(requestId);
        if (actor instanceof Teacher teacher) {
            LabSession session = dataStore.sessions().findById(request.getSessionId()).orElse(null);
            boolean isParticipant = session != null && session.getParticipantTeacherIds().contains(teacher.getId());
            if (!request.getTeacherId().equals(teacher.getId()) && !isParticipant) {
                throw new UnauthorizedAccessException("You can only return equipment for your own sessions.");
            }
        } else if (actor instanceof LabFaculty) {
            authService.requireLabFacultyForLab(request.getLaboratoryId());
        }
        if (request.getStatus() != RequestStatus.CHECKED_OUT) {
            throw new ValidationException("Only CHECKED_OUT requests can be marked as returned.");
        }
        LocalDateTime effectiveReturn = returnTimestamp != null ? returnTimestamp : LocalDateTime.now();
        if (request.getCheckedOutAt() != null && effectiveReturn.isBefore(request.getCheckedOutAt().minusMinutes(1))) {
            throw new ValidationException("Return date/time cannot be before checkout time.");
        }

        request.setStatus(RequestStatus.RETURNED);
        request.setReturnedAt(effectiveReturn);
        request.setReturnNotes(returnNotes != null ? returnNotes.trim() : "");
        dataStore.requests().save(request);

        recordTransaction(request, actor.getId(), TransactionType.RETURNED, request.getRequestedQuantity(),
                "Returned at " + request.getReturnedAt() + (request.getReturnNotes().isBlank() ? "" : " | " + request.getReturnNotes()));
        dataStore.notifyChanged("LENDING_RETURNED");
        return request;
    }

    public EquipmentRequest verifyReturnedEquipment(String requestId, EquipmentCondition returnedCondition,
                                                    int damagedOrMissingCount, String verificationNotes) {
        EquipmentRequest request = getRequestById(requestId);
        LabFaculty faculty = authService.requireLabFacultyForLab(request.getLaboratoryId());
        if (request.getStatus() != RequestStatus.RETURNED) {
            throw new ValidationException("Only RETURNED equipment can be verified.");
        }
        if (returnedCondition == null) {
            throw new ValidationException("Returned equipment condition must be specified.");
        }
        if (damagedOrMissingCount < 0 || damagedOrMissingCount > request.getRequestedQuantity()) {
            throw new ValidationException("Damaged/missing count must be between 0 and " + request.getRequestedQuantity() + ".");
        }
        if (damagedOrMissingCount > 0 && returnedCondition == EquipmentCondition.EXCELLENT) {
            throw new ValidationException("Condition cannot be Excellent when damaged or missing units are recorded.");
        }

        Equipment equipment = dataStore.equipment().findById(request.getEquipmentId())
                .orElseThrow(() -> new EntityNotFoundException("Equipment", request.getEquipmentId()));

        equipment.release(request.getRequestedQuantity(), returnedCondition, damagedOrMissingCount);
        dataStore.equipment().save(equipment);

        request.setStatus(RequestStatus.VERIFIED);
        request.setVerifiedByFacultyId(faculty.getId());
        request.setVerifiedAt(LocalDateTime.now());
        request.setReturnedCondition(returnedCondition);
        request.setDamagedOrMissingCount(damagedOrMissingCount);
        request.setVerificationNotes(verificationNotes != null ? verificationNotes : "");
        dataStore.requests().save(request);

        recordTransaction(request, faculty.getId(), TransactionType.VERIFIED, request.getRequestedQuantity(),
                "Condition: " + returnedCondition + ", Damaged/Missing: " + damagedOrMissingCount
                        + (request.getVerificationNotes().isBlank() ? "" : " | " + request.getVerificationNotes()));
        if (damagedOrMissingCount > 0) {
            recordTransaction(request, faculty.getId(), TransactionType.DAMAGE_FLAGGED, damagedOrMissingCount,
                    "Flagged during return verification of " + equipment.getName());
        }
        dataStore.notifyChanged("LENDING_VERIFIED");
        return request;
    }

    public List<EquipmentRequest> getRequestsForCurrentUser() {
        User user = authService.requireLoggedIn();
        if (user instanceof Teacher teacher) {
            return dataStore.requests().findWhere(r -> {
                if (r.getTeacherId().equals(teacher.getId())) return true;
                LabSession s = dataStore.sessions().findById(r.getSessionId()).orElse(null);
                return s != null && s.getParticipantTeacherIds().contains(teacher.getId());
            });
        }
        if (user instanceof LabFaculty faculty) {
            return dataStore.requests().findWhere(r -> faculty.canManageLab(r.getLaboratoryId()));
        }
        return dataStore.requests().findAll();
    }

    public List<EquipmentRequest> getRequestsBySession(String sessionId) {
        return dataStore.requests().findWhere(r -> r.getSessionId().equals(sessionId));
    }

    public List<LendingTransaction> getTransactionHistoryForCurrentUser() {
        User user = authService.requireLoggedIn();
        List<LendingTransaction> list;
        if (user instanceof Teacher) {
            List<String> myReqIds = getRequestsForCurrentUser().stream()
                    .map(EquipmentRequest::getId).toList();
            list = dataStore.transactions().findWhere(t -> myReqIds.contains(t.getRequestId()));
        } else if (user instanceof LabFaculty faculty) {
            list = dataStore.transactions().findWhere(t -> faculty.canManageLab(t.getLaboratoryId()));
        } else {
            list = dataStore.transactions().findAll();
        }
        return list.stream()
                .sorted(Comparator.comparing(LendingTransaction::getTimestamp).reversed())
                .toList();
    }

    public EquipmentRequest getRequestById(String requestId) {
        return dataStore.requests().findById(requestId)
                .orElseThrow(() -> new EntityNotFoundException("EquipmentRequest", requestId));
    }

    private void recordTransaction(EquipmentRequest req, String actorId, TransactionType type, int qty, String details) {
        String txId = IdGenerator.nextId("TXN", dataStore.transactions());
        LendingTransaction tx = new LendingTransaction(
                txId, req.getId(), req.getSessionId(), req.getEquipmentId(),
                req.getLaboratoryId(), actorId, type, qty, LocalDateTime.now(), details);
        dataStore.transactions().save(tx);
    }
}
