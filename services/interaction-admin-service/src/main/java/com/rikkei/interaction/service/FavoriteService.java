package com.rikkei.interaction.service;

import com.rikkei.interaction.dto.request.FavoriteRequest;
import com.rikkei.interaction.entity.Favorite;
import com.rikkei.interaction.enums.FavoriteTargetType;
import com.rikkei.interaction.repository.FavoriteRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
public class FavoriteService {
    private final FavoriteRepository repo;
    public FavoriteService(FavoriteRepository repo) { this.repo = repo; }

    @Transactional
    public Favorite add(Long userId, FavoriteRequest req) {
        return repo.findByUserIdAndTargetTypeAndTargetId(userId, req.targetType(), req.targetId())
                .orElseGet(() -> {
                    Favorite f = new Favorite();
                    f.setUserId(userId); f.setTargetType(req.targetType()); f.setTargetId(req.targetId());
                    return repo.save(f);
                });
    }

    public List<Favorite> listMine(Long userId) { return repo.findByUserIdOrderByCreatedAtDesc(userId); }

    @Transactional
    public void remove(Long id, Long userId) {
        Favorite f = repo.findById(id).orElseThrow();
        if (!f.getUserId().equals(userId)) throw new SecurityException("Not owner");
        repo.delete(f);
    }

    public boolean check(Long userId, FavoriteTargetType type, Long targetId) {
        return repo.existsByUserIdAndTargetTypeAndTargetId(userId, type, targetId);
    }
}