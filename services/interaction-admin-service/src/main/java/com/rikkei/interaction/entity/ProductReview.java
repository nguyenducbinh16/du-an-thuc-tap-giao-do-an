package com.rikkei.interaction.entity;

import com.rikkei.interaction.enums.ReviewStatus;
import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "product_reviews")
public class ProductReview {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(name = "user_id", nullable = false) private Long userId;
    @Column(name = "product_id", nullable = false) private Long productId;
    @Column(name = "order_id", nullable = false) private Long orderId;
    @Column(nullable = false) private Integer rating;
    @Column(columnDefinition = "TEXT") private String comment;
    @Column(name = "image_url", columnDefinition = "TEXT") private String imageUrl;
    @Enumerated(EnumType.STRING) @Column(nullable = false, length = 30) private ReviewStatus status = ReviewStatus.VISIBLE;
    @Column(name = "created_at", nullable = false) private LocalDateTime createdAt;
    @Column(name = "updated_at", nullable = false) private LocalDateTime updatedAt;

    @PrePersist void onCreate() { createdAt = updatedAt = LocalDateTime.now(); if (status == null) status = ReviewStatus.VISIBLE; }
    @PreUpdate void onUpdate() { updatedAt = LocalDateTime.now(); }

    public Long getId() { return id; }
    public Long getUserId() { return userId; } public void setUserId(Long v) { userId = v; }
    public Long getProductId() { return productId; } public void setProductId(Long v) { productId = v; }
    public Long getOrderId() { return orderId; } public void setOrderId(Long v) { orderId = v; }
    public Integer getRating() { return rating; } public void setRating(Integer v) { rating = v; }
    public String getComment() { return comment; } public void setComment(String v) { comment = v; }
    public String getImageUrl() { return imageUrl; } public void setImageUrl(String v) { imageUrl = v; }
    public ReviewStatus getStatus() { return status; } public void setStatus(ReviewStatus v) { status = v; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }
}