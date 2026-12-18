package com.rikkei.restaurant.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.Instant;

@Entity
@Table(name = "restaurant_status_history")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class RestaurantStatusHistory {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "restaurant_id", nullable = false)
    private Long restaurantId;

    @Column(name = "old_status", length = 20)
    private String oldStatus;

    @Column(name = "new_status", nullable = false, length = 20)
    private String newStatus;

    @Column(name = "changed_by", nullable = false)
    private Long changedBy;

    private String reason;

    @Column(name = "changed_at", nullable = false)
    private Instant changedAt;
}