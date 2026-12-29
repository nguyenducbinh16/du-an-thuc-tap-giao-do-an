package com.rikkei.interaction.service;

import com.rikkei.interaction.client.*;
import com.rikkei.interaction.enums.ComplaintStatus;
import com.rikkei.interaction.repository.ComplaintRepository;
import org.springframework.stereotype.Service;

import java.util.LinkedHashMap;
import java.util.Map;

@Service
public class AdminDashboardService {
    private final ComplaintRepository complaintRepo;
    private final AuthUserClient authClient;
    private final RestaurantClient restaurantClient;
    private final OrderPaymentClient orderClient;
    private final DispatchTrackingClient dispatchClient;

    public AdminDashboardService(ComplaintRepository complaintRepo, AuthUserClient authClient,
                                 RestaurantClient restaurantClient, OrderPaymentClient orderClient,
                                 DispatchTrackingClient dispatchClient) {
        this.complaintRepo = complaintRepo; this.authClient = authClient;
        this.restaurantClient = restaurantClient; this.orderClient = orderClient; this.dispatchClient = dispatchClient;
    }

    public Map<String, Object> overview() {
        Map<String, Object> res = new LinkedHashMap<>();
        res.put("pendingComplaints", complaintRepo.countByStatus(ComplaintStatus.PENDING));
        res.put("users", safeMap(() -> authClient.getSummary()));
        res.put("restaurants", safeMap(() -> restaurantClient.getSummary()));
        res.put("revenue", safeMap(() -> orderClient.getRevenueStats("ALL")));
        res.put("drivers", safeMap(() -> dispatchClient.getDriversStats()));
        return res;
    }

    public Object revenue(String period) { return safeMap(() -> orderClient.getRevenueStats(period)); }
    public Object orders() { return safeMap(() -> orderClient.getOrders()); }
    public Object users() { return safeMap(() -> authClient.getUsers()); }
    public Object drivers() { return safeMap(() -> dispatchClient.getDriversStats()); }

    private Object safeMap(java.util.function.Supplier<Object> supplier) {
        try { return supplier.get(); } catch (Exception ex) { return Map.of("unavailable", ex.getMessage()); }
    }
}