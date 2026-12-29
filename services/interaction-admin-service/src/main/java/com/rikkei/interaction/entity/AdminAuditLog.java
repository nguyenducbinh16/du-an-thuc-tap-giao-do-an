package com.rikkei.interaction.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "admin_audit_logs")
public class AdminAuditLog {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(name = "admin_id", nullable = false) private Long adminId;
    @Column(nullable = false, length = 100) private String action;
    @Column(name = "target_type", nullable = false, length = 50) private String targetType;
    @Column(name = "target_id", length = 100) private String targetId;
    @Column(columnDefinition = "TEXT") private String details;
    @Column(name = "created_at", nullable = false) private LocalDateTime createdAt;

    @PrePersist void onCreate() { createdAt = LocalDateTime.now(); }

    public Long getId() { return id; }
    public Long getAdminId() { return adminId; } public void setAdminId(Long v) { adminId = v; }
    public String getAction() { return action; } public void setAction(String v) { action = v; }
    public String getTargetType() { return targetType; } public void setTargetType(String v) { targetType = v; }
    public String getTargetId() { return targetId; } public void setTargetId(String v) { targetId = v; }
    public String getDetails() { return details; } public void setDetails(String v) { details = v; }
    public LocalDateTime getCreatedAt() { return createdAt; }
}