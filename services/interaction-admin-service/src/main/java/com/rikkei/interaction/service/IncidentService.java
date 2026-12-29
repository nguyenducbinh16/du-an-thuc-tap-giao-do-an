package com.rikkei.interaction.service;

import com.rikkei.interaction.dto.request.AssignIncidentRequest;
import com.rikkei.interaction.dto.request.CreateIncidentRequest;
import com.rikkei.interaction.dto.request.IncidentMessageRequest;
import com.rikkei.interaction.entity.AdminAuditLog;
import com.rikkei.interaction.entity.IncidentEntity;
import com.rikkei.interaction.entity.IncidentHistory;
import com.rikkei.interaction.entity.IncidentMessage;
import com.rikkei.interaction.repository.AdminAuditLogRepository;
import com.rikkei.interaction.repository.IncidentHistoryRepository;
import com.rikkei.interaction.repository.IncidentMessageRepository;
import com.rikkei.interaction.repository.IncidentRepository;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.OffsetDateTime;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

@Service
public class IncidentService {

    private static final Set<String> ALLOWED_STATUSES = Set.of(
            "OPEN", "IN_PROGRESS", "RESOLVED", "REJECTED", "CLOSED"
    );

    private static final List<String> STATUS_ORDER = List.of(
            "OPEN", "IN_PROGRESS", "RESOLVED", "REJECTED", "CLOSED"
    );

    private static final LocalTime END_OF_DAY_PG = LocalTime.of(23, 59, 59, 999_999_000);

    private final IncidentRepository incidentRepo;
    private final IncidentHistoryRepository historyRepo;
    private final IncidentMessageRepository messageRepo;
    private final AdminAuditLogRepository auditRepo;

    public IncidentService(IncidentRepository incidentRepo,
                           IncidentHistoryRepository historyRepo,
                           IncidentMessageRepository messageRepo,
                           AdminAuditLogRepository auditRepo) {
        this.incidentRepo = incidentRepo;
        this.historyRepo = historyRepo;
        this.messageRepo = messageRepo;
        this.auditRepo = auditRepo;
    }

    @Transactional
    public IncidentEntity create(Long userId, CreateIncidentRequest req) {
        IncidentEntity entity = new IncidentEntity();
        entity.setUserId(userId);
        entity.setOrderId(req.orderId());
        entity.setTargetId(req.targetId());
        entity.setTargetType(normalizeUpper(req.targetType()));
        entity.setIncidentType("GENERAL");
        entity.setTitle(req.title().trim());
        entity.setDescription(req.description().trim());
        entity.setImageUrl(truncate(req.imageUrl(), 500));
        entity.setStatus("OPEN");
        IncidentEntity saved = incidentRepo.save(entity);

        saveHistory(saved.getId(), userId, "CREATED", null, "OPEN", "Incident created");
        return saved;
    }

    public List<IncidentEntity> getByUser(Long userId) {
        return incidentRepo.findByUserIdOrderByCreatedAtDesc(userId);
    }

    public List<IncidentEntity> listAll(String status) {
        String normalized = normalizeUpper(status);
        if (normalized != null) {
            return incidentRepo.findByStatusOrderByCreatedAtDesc(normalized);
        }
        return incidentRepo.findAllByOrderByCreatedAtDesc();
    }

    public Page<IncidentEntity> search(String status,
                                       String type,
                                       String incidentType,
                                       String targetType,
                                       Long assignedTo,
                                       Long userId,
                                       String keyword,
                                       String fromDate,
                                       String toDate,
                                       int page,
                                       int size) {
        LocalDateTime from = parseDateStart(fromDate);
        LocalDateTime to = parseDateEnd(toDate);
        if (from != null && to != null && from.isAfter(to)) {
            throw new IllegalArgumentException("fromDate must be before or equal to toDate");
        }

        Specification<IncidentEntity> spec = buildSpec(
                status, type, incidentType, targetType, assignedTo, userId, keyword, from, to
        );
        int safePage = Math.max(0, page);
        int safeSize = Math.min(Math.max(1, size), 100);
        Pageable pageable = PageRequest.of(safePage, safeSize, Sort.by(Sort.Direction.DESC, "createdAt"));
        return incidentRepo.findAll(spec, pageable);
    }

    public IncidentEntity getById(Long id, Long requesterId, boolean isAdmin) {
        IncidentEntity entity = findIncidentOrThrow(id);
        if (!canAccess(entity, requesterId, isAdmin)) {
            throw new SecurityException("Only incident owner, assignee, or admin can view this incident");
        }
        return entity;
    }

    @Transactional
    public IncidentEntity assign(Long id, Long adminId, AssignIncidentRequest req) {
        IncidentEntity entity = findIncidentOrThrow(id);

        String oldAssignee = entity.getAssignedTo() != null ? String.valueOf(entity.getAssignedTo()) : null;
        String oldStatus = entity.getStatus();
        String note = truncate(req.note(), 500);

        entity.setAssignedTo(req.assigneeId());
        entity.setAssignedAt(LocalDateTime.now());
        boolean statusAutoChanged = "OPEN".equalsIgnoreCase(oldStatus);
        if (statusAutoChanged) {
            entity.setStatus("IN_PROGRESS");
        }
        IncidentEntity saved = incidentRepo.save(entity);

        saveHistory(id, adminId, "ASSIGNED", oldAssignee, String.valueOf(req.assigneeId()), note);
        if (statusAutoChanged) {
            saveHistory(id, adminId, "STATUS_CHANGED", oldStatus, "IN_PROGRESS", "Auto-updated on assignment");
        }

        String shortNote = truncate(note, 200);
        String details = "assigneeId=" + req.assigneeId() + (shortNote != null ? ", note=" + shortNote : "");
        saveAudit(adminId, "ASSIGN_INCIDENT", id, details);
        return saved;
    }

    @Transactional
    public IncidentMessage addMessage(Long id, Long senderId, boolean isAdmin, IncidentMessageRequest req) {
        IncidentEntity entity = findIncidentOrThrow(id);
        if (!canAccess(entity, senderId, isAdmin)) {
            throw new SecurityException("Only incident owner, assignee, or admin can send messages");
        }

        String senderRole;
        if (isAdmin) {
            senderRole = "ADMIN";
        } else if (senderId.equals(entity.getUserId())) {
            senderRole = "USER";
        } else {
            senderRole = "ASSIGNEE";
        }

        String text = req.message().trim();
        IncidentMessage msg = new IncidentMessage();
        msg.setIncidentId(id);
        msg.setSenderId(senderId);
        msg.setSenderRole(senderRole);
        msg.setMessage(text);
        IncidentMessage saved = messageRepo.save(msg);

        saveHistory(id, senderId, "MESSAGE_ADDED", null, senderRole, truncate(text, 500));
        return saved;
    }

    public List<IncidentMessage> getMessages(Long id, Long requesterId, boolean isAdmin) {
        IncidentEntity entity = findIncidentOrThrow(id);
        if (!canAccess(entity, requesterId, isAdmin)) {
            throw new SecurityException("Only incident owner, assignee, or admin can view messages");
        }
        return messageRepo.findByIncidentIdOrderByCreatedAtAsc(id);
    }

    public List<IncidentHistory> getHistory(Long id, Long requesterId, boolean isAdmin) {
        IncidentEntity entity = findIncidentOrThrow(id);
        if (!canAccess(entity, requesterId, isAdmin)) {
            throw new SecurityException("Only incident owner, assignee, or admin can view history");
        }
        return historyRepo.findByIncidentIdOrderByCreatedAtDesc(id);
    }

    @Transactional
    public IncidentEntity updateStatus(Long id, String status, String resolutionNote, Long adminId) {
        String normalized = normalizeUpper(status);
        if (normalized == null) {
            throw new IllegalArgumentException("Status is required");
        }
        if (!ALLOWED_STATUSES.contains(normalized)) {
            throw new IllegalArgumentException("Unsupported incident status: " + status);
        }

        IncidentEntity entity = findIncidentOrThrow(id);
        String oldStatus = entity.getStatus();

        entity.setStatus(normalized);
        if (resolutionNote != null) {
            entity.setResolutionNote(truncate(resolutionNote, 1000));
        }
        entity.setResolvedBy(adminId);
        IncidentEntity saved = incidentRepo.save(entity);

        saveHistory(id, adminId, "STATUS_CHANGED", oldStatus, normalized, truncate(resolutionNote, 500));
        saveAudit(adminId, "UPDATE_INCIDENT_STATUS", id, oldStatus + " -> " + normalized);
        return saved;
    }

    public Map<String, Object> getStatistics(String fromDate, String toDate) {
        LocalDateTime from = parseDateStart(fromDate);
        LocalDateTime to = parseDateEnd(toDate);
        if (from != null && to != null && from.isAfter(to)) {
            throw new IllegalArgumentException("fromDate must be before or equal to toDate");
        }

        Specification<IncidentEntity> spec = buildSpec(
                null, null, null, null, null, null, null, from, to
        );
        List<IncidentEntity> incidents = incidentRepo.findAll(spec);

        Map<String, Long> byStatus = new LinkedHashMap<>();
        for (String s : STATUS_ORDER) {
            byStatus.put(s, 0L);
        }
        Map<String, Long> byType = new LinkedHashMap<>();
        long assignedCount = 0L;
        long unassignedCount = 0L;

        for (IncidentEntity incident : incidents) {
            String st = incident.getStatus() != null ? incident.getStatus().toUpperCase() : "UNKNOWN";
            byStatus.merge(st, 1L, Long::sum);

            String tp = incident.getIncidentType() != null ? incident.getIncidentType().toUpperCase() : "GENERAL";
            byType.merge(tp, 1L, Long::sum);

            if (incident.getAssignedTo() != null) {
                assignedCount++;
            } else {
                unassignedCount++;
            }
        }

        Map<String, Object> stats = new LinkedHashMap<>();
        stats.put("totalIncidents", (long) incidents.size());
        stats.put("assignedCount", assignedCount);
        stats.put("unassignedCount", unassignedCount);
        stats.put("byStatus", byStatus);
        stats.put("byType", byType);
        if (fromDate != null && !fromDate.isBlank()) {
            stats.put("fromDate", fromDate.trim());
        }
        if (toDate != null && !toDate.isBlank()) {
            stats.put("toDate", toDate.trim());
        }
        return stats;
    }

    private IncidentEntity findIncidentOrThrow(Long id) {
        return incidentRepo.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Incident not found: " + id));
    }

    private boolean canAccess(IncidentEntity entity, Long requesterId, boolean isAdmin) {
        if (isAdmin) {
            return true;
        }
        if (requesterId == null) {
            return false;
        }
        return requesterId.equals(entity.getUserId())
                || requesterId.equals(entity.getAssignedTo());
    }

    private void saveHistory(Long incidentId, Long actorId, String action,
                             String oldValue, String newValue, String note) {
        IncidentHistory history = new IncidentHistory();
        history.setIncidentId(incidentId);
        history.setActorId(actorId);
        history.setAction(truncate(action, 64));
        history.setOldValue(truncate(oldValue, 255));
        history.setNewValue(truncate(newValue, 255));
        history.setNote(truncate(note, 500));
        historyRepo.save(history);
    }

    private void saveAudit(Long adminId, String action, Long incidentId, String details) {
        AdminAuditLog log = new AdminAuditLog();
        log.setAdminId(adminId);
        log.setAction(action);
        log.setTargetType("INCIDENT");
        log.setTargetId(String.valueOf(incidentId));
        log.setDetails(details);
        auditRepo.save(log);
    }

    private Specification<IncidentEntity> buildSpec(String status,
                                                    String type,
                                                    String incidentType,
                                                    String targetType,
                                                    Long assignedTo,
                                                    Long userId,
                                                    String keyword,
                                                    LocalDateTime from,
                                                    LocalDateTime to) {
        return (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();

            String normStatus = normalizeUpper(status);
            if (normStatus != null) {
                predicates.add(cb.equal(cb.upper(root.get("status")), normStatus));
            }

            String normType = normalizeUpper(type);
            if (normType != null) {
                predicates.add(cb.or(
                        cb.equal(cb.upper(root.get("incidentType")), normType),
                        cb.equal(cb.upper(root.get("targetType")), normType)
                ));
            }

            String normIncidentType = normalizeUpper(incidentType);
            if (normIncidentType != null) {
                predicates.add(cb.equal(cb.upper(root.get("incidentType")), normIncidentType));
            }

            String normTargetType = normalizeUpper(targetType);
            if (normTargetType != null) {
                predicates.add(cb.equal(cb.upper(root.get("targetType")), normTargetType));
            }

            if (assignedTo != null) {
                predicates.add(cb.equal(root.get("assignedTo"), assignedTo));
            }

            if (userId != null) {
                predicates.add(cb.equal(root.get("userId"), userId));
            }

            if (keyword != null && !keyword.isBlank()) {
                String pattern = "%" + keyword.trim().toLowerCase() + "%";
                predicates.add(cb.or(
                        cb.like(cb.lower(root.get("title")), pattern),
                        cb.like(cb.lower(root.get("description")), pattern)
                ));
            }

            if (from != null) {
                predicates.add(cb.greaterThanOrEqualTo(root.get("createdAt"), from));
            }

            if (to != null) {
                predicates.add(cb.lessThanOrEqualTo(root.get("createdAt"), to));
            }

            return cb.and(predicates.toArray(new Predicate[0]));
        };
    }

    private LocalDateTime parseDateStart(String raw) {
        if (raw == null || raw.isBlank()) {
            return null;
        }
        String s = raw.trim();
        try {
            return LocalDate.parse(s).atStartOfDay();
        } catch (DateTimeParseException ignored) {
        }
        try {
            return LocalDateTime.parse(s);
        } catch (DateTimeParseException ignored) {
        }
        try {
            return OffsetDateTime.parse(s).toLocalDateTime();
        } catch (DateTimeParseException ex) {
            throw new IllegalArgumentException("Invalid fromDate format: " + raw);
        }
    }

    private LocalDateTime parseDateEnd(String raw) {
        if (raw == null || raw.isBlank()) {
            return null;
        }
        String s = raw.trim();
        try {
            return LocalDate.parse(s).atTime(END_OF_DAY_PG);
        } catch (DateTimeParseException ignored) {
        }
        try {
            return LocalDateTime.parse(s);
        } catch (DateTimeParseException ignored) {
        }
        try {
            return OffsetDateTime.parse(s).toLocalDateTime();
        } catch (DateTimeParseException ex) {
            throw new IllegalArgumentException("Invalid toDate format: " + raw);
        }
    }

    private String normalizeUpper(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        return value.trim().toUpperCase();
    }

    private String truncate(String value, int maxLen) {
        if (value == null) {
            return null;
        }
        String trimmed = value.trim();
        if (trimmed.isEmpty()) {
            return null;
        }
        return trimmed.length() <= maxLen ? trimmed : trimmed.substring(0, maxLen);
    }
}
