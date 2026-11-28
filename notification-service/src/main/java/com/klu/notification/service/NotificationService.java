
package com.klu.notification.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.klu.notification.entity.Notification;
import com.klu.notification.repository.NotificationRepository;

@Service
public class NotificationService {

    private final NotificationRepository notificationRepository;

    public NotificationService(
            NotificationRepository notificationRepository) {
        this.notificationRepository = notificationRepository;
    }

    // CREATE
    public Notification createNotification(Notification notification) {
        if (notification.getStatus() == null
                || notification.getStatus().isBlank()) {
            notification.setStatus("UNREAD");
        }

        return notificationRepository.save(notification);
    }

    // READ ALL
    public List<Notification> getAllNotifications() {
        return notificationRepository.findAll();
    }

    // READ ONE
    public Notification getNotificationById(Long id) {
        return notificationRepository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException("Notification not found"));
    }

    // UPDATE STATUS
    public Notification updateStatus(Long id, String status) {
        Notification notification = getNotificationById(id);
        notification.setStatus(status);
        return notificationRepository.save(notification);
    }

    // DELETE
    public void deleteNotification(Long id) {
        Notification notification = getNotificationById(id);
        notificationRepository.delete(notification);
    }
}
