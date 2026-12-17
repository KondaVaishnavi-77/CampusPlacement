package com.example.CampusPlacement.repository;

import com.example.CampusPlacement.entity.Notification;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface NotificationRepository extends JpaRepository<Notification, Long> {

    @Query("""
        SELECT n FROM Notification n
        WHERE n.targetUser.id = :userId
           OR (n.targetUser IS NULL AND (n.targetRole = 'ALL' OR n.targetRole = :role))
        ORDER BY n.createdAt DESC
    """)
    List<Notification> findVisibleForUser(@Param("userId") Long userId, @Param("role") String role);

    List<Notification> findAllByOrderByCreatedAtDesc();
}
