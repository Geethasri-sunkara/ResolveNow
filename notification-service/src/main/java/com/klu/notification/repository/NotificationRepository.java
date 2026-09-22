package com.klu.notification.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import com.klu.notification.entity.Notification;

public interface NotificationRepository extends JpaRepository<Notification, Long> {
}