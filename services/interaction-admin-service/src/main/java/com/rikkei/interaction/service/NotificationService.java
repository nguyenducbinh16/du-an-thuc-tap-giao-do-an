package com.rikkei.interaction.service;

import com.rikkei.interaction.dto.request.NotificationEventRequest;
import com.rikkei.interaction.entity.Notification;
import com.rikkei.interaction.repository.NotificationRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class NotificationService {
    private final NotificationRepository repo;
    public NotificationService(NotificationRepository repo) { this.repo = repo; }

    @Transactional
    public Notification create(Long userId, String title, String message, String type, Long refId) {
        Notification n = new Notification();
        n.setUserId(userId); n.setTitle(title); n.setMessage(message); n.setType(type); n.setReferenceId(refId);
        return repo.save(n);
    }

    @Transactional
    public Notification publishEvent(NotificationEventRequest req) {
        return create(req.userId(), req.title(), req.message(), req.type(), req.referenceId());
    }

    public List<Notification> listMine(Long userId) { return repo.findByUserIdOrderByCreatedAtDesc(userId); }
    public long unreadCount(Long userId) { return repo.countByUserIdAndIsReadFalse(userId); }

    @Transactional
    public void markRead(Long id, Long userId) {
        Notification n = repo.findById(id).orElseThrow();
        if (!n.getUserId().equals(userId)) throw new SecurityException("Not owner");
        n.setIsRead(true); n.setReadAt(LocalDateTime.now());
        repo.save(n);
    }

    @Transactional
    public void markAllRead(Long userId) {
        List<Notification> list = repo.findByUserIdOrderByCreatedAtDesc(userId);
        LocalDateTime now = LocalDateTime.now();
        list.forEach(n -> { if (!Boolean.TRUE.equals(n.getIsRead())) { n.setIsRead(true); n.setReadAt(now); } });
        repo.saveAll(list);
    }
}