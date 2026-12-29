package com.rikkei.interaction.service;

import com.rikkei.interaction.dto.request.ComplaintRequest;
import com.rikkei.interaction.dto.request.ComplaintStatusRequest;
import com.rikkei.interaction.entity.AdminAuditLog;
import com.rikkei.interaction.entity.Complaint;
import com.rikkei.interaction.enums.ComplaintStatus;
import com.rikkei.interaction.repository.AdminAuditLogRepository;
import com.rikkei.interaction.repository.ComplaintRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class ComplaintService {
    private final ComplaintRepository repo;
    private final NotificationService notificationService;
    private final AdminAuditLogRepository auditRepo;

    public ComplaintService(ComplaintRepository repo, NotificationService notificationService, AdminAuditLogRepository auditRepo) {
        this.repo = repo; this.notificationService = notificationService; this.auditRepo = auditRepo;
    }

    @Transactional
    public Complaint create(Long userId, ComplaintRequest req) {
        Complaint c = new Complaint();
        c.setUserId(userId); c.setOrderId(req.orderId()); c.setType(req.type());
        c.setDescription(req.description()); c.setEvidenceUrl(req.evidenceUrl());
        return repo.save(c);
    }

    public List<Complaint> listMine(Long userId) { return repo.findByUserIdOrderByCreatedAtDesc(userId); }
    public List<Complaint> listAll() { return repo.findAllByOrderByCreatedAtDesc(); }
    public Complaint getById(Long id) { return repo.findById(id).orElseThrow(); }

    @Transactional
    public Complaint updateStatus(Long id, Long adminId, ComplaintStatusRequest req) {
        Complaint c = repo.findById(id).orElseThrow();
        c.setStatus(req.status());
        c.setHandledBy(adminId);
        c.setAdminResponse(req.adminResponse());
        if (req.status() == ComplaintStatus.RESOLVED || req.status() == ComplaintStatus.REJECTED) {
            c.setResolvedAt(LocalDateTime.now());
            notificationService.create(c.getUserId(), "Cập nhật khiếu nại #" + c.getId(),
                    "Trạng thái: " + req.status() + (req.adminResponse() != null ? " - " + req.adminResponse() : ""),
                    "COMPLAINT_UPDATED", c.getId());
        }
        AdminAuditLog log = new AdminAuditLog();
        log.setAdminId(adminId); log.setAction("UPDATE_COMPLAINT_STATUS");
        log.setTargetType("COMPLAINT"); log.setTargetId(String.valueOf(id));
        log.setDetails("status=" + req.status());
        auditRepo.save(log);
        return repo.save(c);
    }
}