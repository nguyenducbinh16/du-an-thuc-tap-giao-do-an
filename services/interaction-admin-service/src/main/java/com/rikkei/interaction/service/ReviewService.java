package com.rikkei.interaction.service;

import com.rikkei.interaction.dto.request.CreateReviewRequest;
import com.rikkei.interaction.dto.request.HandleReviewReportRequest;
import com.rikkei.interaction.dto.request.ReplyReviewRequest;
import com.rikkei.interaction.dto.request.ReportReviewRequest;
import com.rikkei.interaction.dto.request.UpdateReviewRequest;
import com.rikkei.interaction.entity.AdminAuditLog;
import com.rikkei.interaction.entity.DriverReview;
import com.rikkei.interaction.entity.ProductReview;
import com.rikkei.interaction.entity.RestaurantReview;
import com.rikkei.interaction.entity.ReviewReport;
import com.rikkei.interaction.enums.ReviewStatus;
import com.rikkei.interaction.repository.AdminAuditLogRepository;
import com.rikkei.interaction.repository.DriverReviewRepository;
import com.rikkei.interaction.repository.ProductReviewRepository;
import com.rikkei.interaction.repository.RestaurantReviewRepository;
import com.rikkei.interaction.repository.ReviewReportRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

@Service
public class ReviewService {

    private final RestaurantReviewRepository restaurantReviewRepo;
    private final ProductReviewRepository productReviewRepo;
    private final DriverReviewRepository driverReviewRepo;
    private final ReviewReportRepository reviewReportRepo;
    private final AdminAuditLogRepository auditLogRepo;

    public ReviewService(RestaurantReviewRepository restaurantReviewRepo,
                         ProductReviewRepository productReviewRepo,
                         DriverReviewRepository driverReviewRepo,
                         ReviewReportRepository reviewReportRepo,
                         AdminAuditLogRepository auditLogRepo) {
        this.restaurantReviewRepo = restaurantReviewRepo;
        this.productReviewRepo = productReviewRepo;
        this.driverReviewRepo = driverReviewRepo;
        this.reviewReportRepo = reviewReportRepo;
        this.auditLogRepo = auditLogRepo;
    }

    @Transactional
    public RestaurantReview createRestaurantReview(Long userId, CreateReviewRequest req) {
        RestaurantReview review = new RestaurantReview();
        review.setUserId(userId);
        review.setRestaurantId(req.targetId());
        review.setOrderId(req.orderId());
        review.setRating(req.rating());
        review.setComment(req.comment());
        review.setImageUrl(req.imageUrl());
        review.setStatus(ReviewStatus.VISIBLE);
        return restaurantReviewRepo.save(review);
    }

    public Map<String, Object> getRestaurantReviews(Long restaurantId) {
        List<RestaurantReview> items = restaurantReviewRepo.findAll().stream()
                .filter(r -> Objects.equals(r.getRestaurantId(), restaurantId))
                .filter(r -> r.getStatus() == ReviewStatus.VISIBLE)
                .sorted(Comparator.comparing(RestaurantReview::getCreatedAt, Comparator.nullsLast(Comparator.reverseOrder())))
                .toList();
        return buildReviewResponse("RESTAURANT", restaurantId, items);
    }

    @Transactional
    public ProductReview createProductReview(Long userId, CreateReviewRequest req) {
        ProductReview review = new ProductReview();
        review.setUserId(userId);
        review.setProductId(req.targetId());
        review.setOrderId(req.orderId());
        review.setRating(req.rating());
        review.setComment(req.comment());
        review.setImageUrl(req.imageUrl());
        review.setStatus(ReviewStatus.VISIBLE);
        return productReviewRepo.save(review);
    }

    public Map<String, Object> getProductReviews(Long productId) {
        List<ProductReview> items = productReviewRepo.findAll().stream()
                .filter(r -> Objects.equals(r.getProductId(), productId))
                .filter(r -> r.getStatus() == ReviewStatus.VISIBLE)
                .sorted(Comparator.comparing(ProductReview::getCreatedAt, Comparator.nullsLast(Comparator.reverseOrder())))
                .toList();
        return buildReviewResponse("PRODUCT", productId, items);
    }

    @Transactional
    public DriverReview createDriverReview(Long userId, CreateReviewRequest req) {
        DriverReview review = new DriverReview();
        review.setUserId(userId);
        review.setDriverId(req.targetId());
        review.setOrderId(req.orderId());
        review.setRating(req.rating());
        review.setComment(req.comment());
        review.setStatus(ReviewStatus.VISIBLE);
        return driverReviewRepo.save(review);
    }

    public Map<String, Object> getDriverReviews(Long driverId) {
        List<DriverReview> items = driverReviewRepo.findAll().stream()
                .filter(r -> Objects.equals(r.getDriverId(), driverId))
                .filter(r -> r.getStatus() == ReviewStatus.VISIBLE)
                .sorted(Comparator.comparing(DriverReview::getCreatedAt, Comparator.nullsLast(Comparator.reverseOrder())))
                .toList();
        return buildReviewResponse("DRIVER", driverId, items);
    }

    public Map<String, Object> getMyReviews(Long userId) {
        List<RestaurantReview> restaurants = restaurantReviewRepo.findAll().stream()
                .filter(r -> Objects.equals(r.getUserId(), userId))
                .toList();
        List<ProductReview> products = productReviewRepo.findAll().stream()
                .filter(r -> Objects.equals(r.getUserId(), userId))
                .toList();
        List<DriverReview> drivers = driverReviewRepo.findAll().stream()
                .filter(r -> Objects.equals(r.getUserId(), userId))
                .toList();

        Map<String, Object> res = new LinkedHashMap<>();
        res.put("userId", userId);
        res.put("restaurants", restaurants);
        res.put("products", products);
        res.put("drivers", drivers);
        return res;
    }

    public Map<String, Object> searchReviews(String targetType,
                                             Long targetId,
                                             Integer rating,
                                             Boolean hasImages,
                                             String sort,
                                             int page,
                                             int size) {
        String normalizedType = normalizeType(targetType);
        Sort sortSpec = resolveSort(sort);
        Pageable pageable = PageRequest.of(Math.max(page, 0), Math.min(Math.max(size, 1), 50), sortSpec);

        List<Object> filtered = new ArrayList<>();
        switch (normalizedType) {
            case "RESTAURANT" -> {
                Comparator<RestaurantReview> comp = resolveRestaurantComparator(sort);
                restaurantReviewRepo.findAll().stream()
                        .filter(r -> Objects.equals(r.getRestaurantId(), targetId))
                        .filter(r -> r.getStatus() == ReviewStatus.VISIBLE)
                        .filter(r -> rating == null || Objects.equals(r.getRating(), rating))
                        .filter(r -> hasImages == null || hasImages == hasImageUrl(r.getImageUrl()))
                        .sorted(comp)
                        .forEach(r -> filtered.add(mapRestaurantReview(r)));
            }
            case "PRODUCT" -> {
                Comparator<ProductReview> comp = resolveProductComparator(sort);
                productReviewRepo.findAll().stream()
                        .filter(r -> Objects.equals(r.getProductId(), targetId))
                        .filter(r -> r.getStatus() == ReviewStatus.VISIBLE)
                        .filter(r -> rating == null || Objects.equals(r.getRating(), rating))
                        .filter(r -> hasImages == null || hasImages == hasImageUrl(r.getImageUrl()))
                        .sorted(comp)
                        .forEach(r -> filtered.add(mapProductReview(r)));
            }
            case "DRIVER" -> {
                Comparator<DriverReview> comp = resolveDriverComparator(sort);
                driverReviewRepo.findAll().stream()
                        .filter(r -> Objects.equals(r.getDriverId(), targetId))
                        .filter(r -> r.getStatus() == ReviewStatus.VISIBLE)
                        .filter(r -> rating == null || Objects.equals(r.getRating(), rating))
                        .filter(r -> hasImages == null || !hasImages)
                        .sorted(comp)
                        .forEach(r -> filtered.add(mapDriverReview(r)));
            }
            default -> throw new IllegalArgumentException("Unsupported targetType: " + targetType);
        }

        int from = Math.min(pageable.getPageNumber() * pageable.getPageSize(), filtered.size());
        int to = Math.min(from + pageable.getPageSize(), filtered.size());

        Map<String, Object> res = new LinkedHashMap<>();
        res.put("targetType", normalizedType);
        res.put("targetId", targetId);
        res.put("page", pageable.getPageNumber());
        res.put("size", pageable.getPageSize());
        res.put("totalElements", filtered.size());
        res.put("content", filtered.subList(from, to));
        return res;
    }

    public Map<String, Object> getRatingStatistics(String type, Long targetId) {
        String normalizedType = normalizeType(type);
        List<Integer> ratings = switch (normalizedType) {
            case "RESTAURANT" -> restaurantReviewRepo.findAll().stream()
                    .filter(r -> Objects.equals(r.getRestaurantId(), targetId))
                    .filter(r -> r.getStatus() == ReviewStatus.VISIBLE)
                    .map(RestaurantReview::getRating)
                    .toList();
            case "PRODUCT" -> productReviewRepo.findAll().stream()
                    .filter(r -> Objects.equals(r.getProductId(), targetId))
                    .filter(r -> r.getStatus() == ReviewStatus.VISIBLE)
                    .map(ProductReview::getRating)
                    .toList();
            case "DRIVER" -> driverReviewRepo.findAll().stream()
                    .filter(r -> Objects.equals(r.getDriverId(), targetId))
                    .filter(r -> r.getStatus() == ReviewStatus.VISIBLE)
                    .map(DriverReview::getRating)
                    .toList();
            default -> throw new IllegalArgumentException("Unsupported targetType: " + type);
        };

        Map<Integer, Long> breakdown = new LinkedHashMap<>();
        for (int i = 5; i >= 1; i--) {
            breakdown.put(i, 0L);
        }
        long sum = 0;
        for (Integer rt : ratings) {
            if (rt != null && rt >= 1 && rt <= 5) {
                breakdown.put(rt, breakdown.get(rt) + 1);
                sum += rt;
            }
        }
        double avg = ratings.isEmpty() ? 0.0 : Math.round((sum * 100.0) / ratings.size()) / 100.0;

        Map<String, Object> res = new LinkedHashMap<>();
        res.put("targetType", normalizedType);
        res.put("targetId", targetId);
        res.put("totalCount", ratings.size());
        res.put("averageRating", avg);
        res.put("breakdown", breakdown);
        return res;
    }

    @Transactional
    public ReviewReport reportReview(Long reporterId, Long reviewId, ReportReviewRequest req) {
        String reviewType = normalizeType(req.reviewType());
        if (reviewReportRepo.existsByReviewTypeAndReviewIdAndReporterId(reviewType, reviewId, reporterId)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "You already reported this review");
        }
        ReviewReport report = new ReviewReport();
        report.setReviewType(reviewType);
        report.setReviewId(reviewId);
        report.setReporterId(reporterId);
        report.setReason(req.reason().trim());
        report.setStatus("PENDING");
        return reviewReportRepo.save(report);
    }

    public Page<ReviewReport> getReviewReports(int page, int size) {
        return getReviewReports(null, page, size);
    }

    public Page<ReviewReport> getReviewReports(String status, int page, int size) {
        Pageable pageable = PageRequest.of(Math.max(page, 0), Math.min(Math.max(size, 1), 50));
        if (status != null && !status.isBlank()) {
            return reviewReportRepo.findByStatusOrderByCreatedAtDesc(status.trim().toUpperCase(), pageable);
        }
        return reviewReportRepo.findAllByOrderByCreatedAtDesc(pageable);
    }

    @Transactional
    public ReviewReport handleReviewReport(Long reportId, Long adminId, HandleReviewReportRequest req) {
        ReviewReport report = reviewReportRepo.findById(reportId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Report not found: " + reportId));

        if (!"PENDING".equalsIgnoreCase(report.getStatus())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Report already handled: " + report.getStatus());
        }

        String targetStatus = req.status() == null ? "" : req.status().trim().toUpperCase();
        if (!"RESOLVED".equals(targetStatus) && !"DISMISSED".equals(targetStatus)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "status must be RESOLVED or DISMISSED");
        }

        if ("RESOLVED".equals(targetStatus) && req.hideReview()) {
            updateVisibility(report.getReviewType(), report.getReviewId(), ReviewStatus.HIDDEN, adminId);
        }

        report.setStatus(targetStatus);
        ReviewReport saved = reviewReportRepo.save(report);

        String notePart = (req.note() != null && !req.note().isBlank()) ? " | note=" + req.note().trim() : "";
        AdminAuditLog log = new AdminAuditLog();
        log.setAdminId(adminId);
        log.setAction("HANDLE_REVIEW_REPORT");
        log.setTargetType("REVIEW_REPORT");
        log.setTargetId(String.valueOf(reportId));
        log.setDetails("status=" + targetStatus + " | hideReview=" + req.hideReview() + notePart);
        auditLogRepo.save(log);

        return saved;
    }

    @Transactional
    public RestaurantReview replyRestaurantReview(Long reviewId,
                                                  Long actorId,
                                                  boolean isOwnerOrAdmin,
                                                  ReplyReviewRequest req) {
        if (!isOwnerOrAdmin) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Only OWNER or ADMIN can reply to reviews");
        }
        RestaurantReview review = restaurantReviewRepo.findById(reviewId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Review not found: " + reviewId));

        review.setOwnerReply(req.reply().trim());
        review.setRepliedBy(actorId);
        review.setRepliedAt(LocalDateTime.now());
        RestaurantReview saved = restaurantReviewRepo.save(review);

        AdminAuditLog log = new AdminAuditLog();
        log.setAdminId(actorId);
        log.setAction("REPLY_RESTAURANT_REVIEW");
        log.setTargetType("RESTAURANT_REVIEW");
        log.setTargetId(String.valueOf(reviewId));
        log.setDetails("Replied to review");
        auditLogRepo.save(log);

        return saved;
    }

    @Transactional
    public Object updateVisibility(String type, Long id, ReviewStatus status, Long adminId) {
        String normalizedType = normalizeType(type);
        if (status == null) {
            throw new IllegalArgumentException("Review status is required");
        }

        Object saved = switch (normalizedType) {
            case "RESTAURANT" -> {
                RestaurantReview r = restaurantReviewRepo.findById(id)
                        .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Review not found: " + id));
                r.setStatus(status);
                yield restaurantReviewRepo.save(r);
            }
            case "PRODUCT" -> {
                ProductReview r = productReviewRepo.findById(id)
                        .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Review not found: " + id));
                r.setStatus(status);
                yield productReviewRepo.save(r);
            }
            case "DRIVER" -> {
                DriverReview r = driverReviewRepo.findById(id)
                        .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Review not found: " + id));
                r.setStatus(status);
                yield driverReviewRepo.save(r);
            }
            default -> throw new IllegalArgumentException("Unsupported review type: " + type);
        };

        AdminAuditLog log = new AdminAuditLog();
        log.setAdminId(adminId);
        log.setAction("UPDATE_REVIEW_VISIBILITY");
        log.setTargetType(normalizedType + "_REVIEW");
        log.setTargetId(String.valueOf(id));
        log.setDetails("status=" + status.name());
        auditLogRepo.save(log);

        return saved;
    }

    @Transactional
    public Object updateReview(String type, Long id, Long userId, UpdateReviewRequest req) {
        String normalizedType = normalizeType(type);
        return switch (normalizedType) {
            case "RESTAURANT" -> {
                RestaurantReview r = restaurantReviewRepo.findById(id)
                        .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Review not found: " + id));
                if (!Objects.equals(r.getUserId(), userId)) {
                    throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Not review owner");
                }
                if (req.rating() != null) r.setRating(req.rating());
                if (req.comment() != null) r.setComment(req.comment());
                if (req.imageUrl() != null) r.setImageUrl(req.imageUrl());
                yield restaurantReviewRepo.save(r);
            }
            case "PRODUCT" -> {
                ProductReview r = productReviewRepo.findById(id)
                        .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Review not found: " + id));
                if (!Objects.equals(r.getUserId(), userId)) {
                    throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Not review owner");
                }
                if (req.rating() != null) r.setRating(req.rating());
                if (req.comment() != null) r.setComment(req.comment());
                if (req.imageUrl() != null) r.setImageUrl(req.imageUrl());
                yield productReviewRepo.save(r);
            }
            case "DRIVER" -> {
                DriverReview r = driverReviewRepo.findById(id)
                        .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Review not found: " + id));
                if (!Objects.equals(r.getUserId(), userId)) {
                    throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Not review owner");
                }
                if (req.rating() != null) r.setRating(req.rating());
                if (req.comment() != null) r.setComment(req.comment());
                yield driverReviewRepo.save(r);
            }
            default -> throw new IllegalArgumentException("Unsupported review type: " + type);
        };
    }

    @Transactional
    public void deleteReview(String type, Long id, Long userId) {
        String normalizedType = normalizeType(type);
        switch (normalizedType) {
            case "RESTAURANT" -> {
                RestaurantReview r = restaurantReviewRepo.findById(id)
                        .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Review not found: " + id));
                if (!Objects.equals(r.getUserId(), userId)) {
                    throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Not review owner");
                }
                restaurantReviewRepo.delete(r);
            }
            case "PRODUCT" -> {
                ProductReview r = productReviewRepo.findById(id)
                        .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Review not found: " + id));
                if (!Objects.equals(r.getUserId(), userId)) {
                    throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Not review owner");
                }
                productReviewRepo.delete(r);
            }
            case "DRIVER" -> {
                DriverReview r = driverReviewRepo.findById(id)
                        .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Review not found: " + id));
                if (!Objects.equals(r.getUserId(), userId)) {
                    throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Not review owner");
                }
                driverReviewRepo.delete(r);
            }
            default -> throw new IllegalArgumentException("Unsupported review type: " + type);
        }
    }

    private String normalizeType(String type) {
        if (type == null || type.isBlank()) {
            throw new IllegalArgumentException("Review type is required");
        }
        return switch (type.trim().toUpperCase()) {
            case "RESTAURANT", "RESTAURANTS" -> "RESTAURANT";
            case "PRODUCT", "PRODUCTS" -> "PRODUCT";
            case "DRIVER", "DRIVERS" -> "DRIVER";
            default -> throw new IllegalArgumentException("Unsupported review type: " + type);
        };
    }

    private Sort resolveSort(String sort) {
        if (sort == null) return Sort.by(Sort.Direction.DESC, "createdAt");
        return switch (sort.trim().toLowerCase()) {
            case "oldest" -> Sort.by(Sort.Direction.ASC, "createdAt");
            case "rating_desc" -> Sort.by(Sort.Direction.DESC, "rating").and(Sort.by(Sort.Direction.DESC, "createdAt"));
            case "rating_asc" -> Sort.by(Sort.Direction.ASC, "rating").and(Sort.by(Sort.Direction.DESC, "createdAt"));
            default -> Sort.by(Sort.Direction.DESC, "createdAt");
        };
    }

    private Comparator<RestaurantReview> resolveRestaurantComparator(String sort) {
        if (sort == null) return Comparator.comparing(RestaurantReview::getCreatedAt, Comparator.nullsLast(Comparator.reverseOrder()));
        return switch (sort.trim().toLowerCase()) {
            case "oldest" -> Comparator.comparing(RestaurantReview::getCreatedAt, Comparator.nullsLast(Comparator.naturalOrder()));
            case "rating_desc" -> Comparator.comparing(RestaurantReview::getRating, Comparator.nullsLast(Comparator.reverseOrder()))
                    .thenComparing(RestaurantReview::getCreatedAt, Comparator.nullsLast(Comparator.reverseOrder()));
            case "rating_asc" -> Comparator.comparing(RestaurantReview::getRating, Comparator.nullsLast(Comparator.naturalOrder()))
                    .thenComparing(RestaurantReview::getCreatedAt, Comparator.nullsLast(Comparator.reverseOrder()));
            default -> Comparator.comparing(RestaurantReview::getCreatedAt, Comparator.nullsLast(Comparator.reverseOrder()));
        };
    }

    private Comparator<ProductReview> resolveProductComparator(String sort) {
        if (sort == null) return Comparator.comparing(ProductReview::getCreatedAt, Comparator.nullsLast(Comparator.reverseOrder()));
        return switch (sort.trim().toLowerCase()) {
            case "oldest" -> Comparator.comparing(ProductReview::getCreatedAt, Comparator.nullsLast(Comparator.naturalOrder()));
            case "rating_desc" -> Comparator.comparing(ProductReview::getRating, Comparator.nullsLast(Comparator.reverseOrder()))
                    .thenComparing(ProductReview::getCreatedAt, Comparator.nullsLast(Comparator.reverseOrder()));
            case "rating_asc" -> Comparator.comparing(ProductReview::getRating, Comparator.nullsLast(Comparator.naturalOrder()))
                    .thenComparing(ProductReview::getCreatedAt, Comparator.nullsLast(Comparator.reverseOrder()));
            default -> Comparator.comparing(ProductReview::getCreatedAt, Comparator.nullsLast(Comparator.reverseOrder()));
        };
    }

    private Comparator<DriverReview> resolveDriverComparator(String sort) {
        if (sort == null) return Comparator.comparing(DriverReview::getCreatedAt, Comparator.nullsLast(Comparator.reverseOrder()));
        return switch (sort.trim().toLowerCase()) {
            case "oldest" -> Comparator.comparing(DriverReview::getCreatedAt, Comparator.nullsLast(Comparator.naturalOrder()));
            case "rating_desc" -> Comparator.comparing(DriverReview::getRating, Comparator.nullsLast(Comparator.reverseOrder()))
                    .thenComparing(DriverReview::getCreatedAt, Comparator.nullsLast(Comparator.reverseOrder()));
            case "rating_asc" -> Comparator.comparing(DriverReview::getRating, Comparator.nullsLast(Comparator.naturalOrder()))
                    .thenComparing(DriverReview::getCreatedAt, Comparator.nullsLast(Comparator.reverseOrder()));
            default -> Comparator.comparing(DriverReview::getCreatedAt, Comparator.nullsLast(Comparator.reverseOrder()));
        };
    }

    private boolean hasImageUrl(String imageUrl) {
        return imageUrl != null && !imageUrl.isBlank();
    }

    private Map<String, Object> mapRestaurantReview(RestaurantReview r) {
        Map<String, Object> item = new LinkedHashMap<>();
        item.put("id", r.getId());
        item.put("targetId", r.getRestaurantId());
        item.put("rating", r.getRating());
        item.put("comment", Optional.ofNullable(r.getComment()).orElse(""));
        item.put("imageUrl", Optional.ofNullable(r.getImageUrl()).orElse(""));
        item.put("ownerReply", Optional.ofNullable(r.getOwnerReply()).orElse(""));
        item.put("createdAt", r.getCreatedAt());
        return item;
    }

    private Map<String, Object> mapProductReview(ProductReview r) {
        Map<String, Object> item = new LinkedHashMap<>();
        item.put("id", r.getId());
        item.put("targetId", r.getProductId());
        item.put("rating", r.getRating());
        item.put("comment", Optional.ofNullable(r.getComment()).orElse(""));
        item.put("imageUrl", Optional.ofNullable(r.getImageUrl()).orElse(""));
        item.put("createdAt", r.getCreatedAt());
        return item;
    }

    private Map<String, Object> mapDriverReview(DriverReview r) {
        Map<String, Object> item = new LinkedHashMap<>();
        item.put("id", r.getId());
        item.put("targetId", r.getDriverId());
        item.put("rating", r.getRating());
        item.put("comment", Optional.ofNullable(r.getComment()).orElse(""));
        item.put("imageUrl", "");
        item.put("createdAt", r.getCreatedAt());
        return item;
    }

    private Map<String, Object> buildReviewResponse(String targetType, Long targetId, List<?> items) {
        Map<String, Object> res = new LinkedHashMap<>();
        res.put("targetType", targetType);
        res.put("targetId", targetId);
        res.put("count", items.size());
        res.put("items", items);
        return res;
    }
}
