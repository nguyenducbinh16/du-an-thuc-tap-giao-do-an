package com.rikkei.interaction.entity;

import com.rikkei.interaction.enums.FavoriteTargetType;
import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "favorites")
public class Favorite {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(name = "user_id", nullable = false) private Long userId;
    @Enumerated(EnumType.STRING) @Column(name = "target_type", nullable = false, length = 30) private FavoriteTargetType targetType;
    @Column(name = "target_id", nullable = false) private Long targetId;
    @Column(name = "created_at", nullable = false) private LocalDateTime createdAt;

    @PrePersist void onCreate() { createdAt = LocalDateTime.now(); }

    public Long getId() { return id; }
    public Long getUserId() { return userId; } public void setUserId(Long v) { userId = v; }
    public FavoriteTargetType getTargetType() { return targetType; } public void setTargetType(FavoriteTargetType v) { targetType = v; }
    public Long getTargetId() { return targetId; } public void setTargetId(Long v) { targetId = v; }
    public LocalDateTime getCreatedAt() { return createdAt; }
}