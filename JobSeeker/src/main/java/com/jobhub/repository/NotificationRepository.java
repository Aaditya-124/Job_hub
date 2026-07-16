package com.jobhub.repository;

import com.jobhub.model.Notification;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface NotificationRepository extends JpaRepository<Notification, Long> {
    List<Notification> findByUserIdOrderBySentAtDesc(Long userId);
    List<Notification> findByUserIdAndReadStatusFalseOrderBySentAtDesc(Long userId);
    long countByUserIdAndReadStatusFalse(Long userId);
}
