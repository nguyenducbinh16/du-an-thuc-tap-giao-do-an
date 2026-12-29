package com.rikkei.interaction.entity;

import com.rikkei.interaction.enums.ComplaintStatus;
import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "complaints")
public class Complaint {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(name = "user_id", nullable = false) private Long userId;
    @Column(name = "order_id", nullable = false) private Long orderId;
    @Column(nullable = false, length = 50) private String type;
    @Column(nullable = false, columnDefinition = "TEXT") private String description;
    @Column(name = "evidence_url", columnDefinition = "TEXT") private String evidenceUrl;
    @Enumerated(EnumType.STRING) @Column(nullable = false, length = 30) private ComplaintStatus status = ComplaintStatus.PENDING;
    @Column(name = "handled_by") private Long handledBy;
    @Column(name = "admin_response", columnDefinition = "TEXT") private String adminResponse;
    @Column(name = "created_at", nullable = false) private LocalDateTime createdAt;
    @Column(name = "resolved_at") private LocalDateTime resolvedAt;

    @PrePersist void onCreate() { createdAt = LocalDateTime.now(); if (status == null) status = ComplaintStatus.PENDING; }

    public Long getId() { return id; }
    public Long getUserId() { return userId; } public void setUserId(Long v) { userId = v; }
    public Long getOrderId() { return orderId; } public void setOrderId(Long v) { orderId = v; }
    public String getType() { return type; } public void setType(String v) { type = v; }
    public String getDescription() { return description; } public void setDescription(String v) { description = v; }
    public String getEvidenceUrl() { return evidenceUrl; } public void setEvidenceUrl(String v) { evidenceUrl = v; }
    public ComplaintStatus getStatus() { return status; } public void setStatus(ComplaintStatus v) { status = v; }
    public Long getHandledBy() { return handledBy; } public void setHandledBy(Long v) { handledBy = v; }
    public String getAdminResponse() { return adminResponse; } public void setAdminResponse(String v) { adminResponse = v; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public LocalDateTime getResolvedAt() { return resolvedAt; } public void setResolvedAt(LocalDateTime v) { resolvedAt = v; }
}