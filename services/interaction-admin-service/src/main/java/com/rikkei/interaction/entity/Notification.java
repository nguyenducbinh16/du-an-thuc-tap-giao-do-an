package com.rikkei.interaction.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "notifications")
public class Notification {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(name = "user_id", nullable = false) private Long userId;
    @Column(nullable = false) private String title;
    @Column(nullable = false, columnDefinition = "TEXT") private String message;
    @Column(nullable = false, length = 50) private String type;
    @Column(name = "reference_id") private Long referenceId;
    @Column(name = "is_read", nullable = false) private Boolean isRead = false;
    @Column(name = "created_at", nullable = false) private LocalDateTime createdAt;
    @Column(name = "read_at") private LocalDateTime readAt;

    @PrePersist void onCreate() { createdAt = LocalDateTime.now(); if (isRead == null) isRead = false; }

    public Long getId() { return id; }
    public Long getUserId() { return userId; } public void setUserId(Long v) { userId = v; }
    public String getTitle() { return title; } public void setTitle(String v) { title = v; }
    public String getMessage() { return message; } public void setMessage(String v) { message = v; }
    public String getType() { return type; } public void setType(String v) { type = v; }
    public Long getReferenceId() { return referenceId; } public void setReferenceId(Long v) { referenceId = v; }
    public Boolean getIsRead() { return isRead; } public void setIsRead(Boolean v) { isRead = v; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public LocalDateTime getReadAt() { return readAt; } public void setReadAt(LocalDateTime v) { readAt = v; }
}