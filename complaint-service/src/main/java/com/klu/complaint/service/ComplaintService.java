
package com.klu.complaint.service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;

import com.klu.complaint.client.AssignmentClient;
import com.klu.complaint.client.NotificationClient;
import com.klu.complaint.entity.Complaint;
import com.klu.complaint.repository.ComplaintRepository;

@Service
public class ComplaintService {

    private final ComplaintRepository complaintRepository;
    private final AssignmentClient assignmentClient;
    private final NotificationClient notificationClient;

    public ComplaintService(
            ComplaintRepository complaintRepository,
            AssignmentClient assignmentClient,
            NotificationClient notificationClient) {

        this.complaintRepository = complaintRepository;
        this.assignmentClient = assignmentClient;
        this.notificationClient = notificationClient;
    }

    // CREATE: Always use authenticated user's ID
    public Complaint createComplaint(Complaint complaint, Long userId) {

        complaint.setUserId(userId);

        if (complaint.getStatus() == null
                || complaint.getStatus().isBlank()) {
            complaint.setStatus("OPEN");
        }

        Complaint savedComplaint = complaintRepository.save(complaint);

        try {
            Map<String, Object> assignment = new HashMap<>();
            assignment.put("complaintId", savedComplaint.getComplaintId());
            assignment.put("userId", savedComplaint.getUserId());
            assignment.put("assignedTo", "Support Team");
            assignment.put("department", "Technical Support");
            assignment.put("status", "ASSIGNED");

            assignmentClient.createAssignment(assignment);

        } catch (Exception e) {
            System.out.println("Assignment Service communication failed: "
                    + e.getMessage());
        }

        return savedComplaint;
    }

    // READ ALL: ADMIN sees all, USER sees own
    public List<Complaint> getAllComplaints(Long userId, boolean isAdmin) {

        if (isAdmin) {
            return complaintRepository.findAll();
        }

        return complaintRepository.findByUserId(userId);
    }

    // READ ONE: Check ownership
    public Complaint getComplaintById(
            Long id, Long userId, boolean isAdmin) {

        Complaint complaint = complaintRepository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException("Complaint not found"));

        if (!isAdmin && !complaint.getUserId().equals(userId)) {
            throw new AccessDeniedException(
                    "You cannot access another user's complaint");
        }

        return complaint;
    }

    // UPDATE STATUS: ADMIN only
    public Complaint updateStatus(Long id, String status) {

        Complaint complaint = complaintRepository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException("Complaint not found"));

        complaint.setStatus(status);

        Complaint updatedComplaint = complaintRepository.save(complaint);

        try {
            Map<String, Object> notification = new HashMap<>();
            notification.put("userId", updatedComplaint.getUserId());
            notification.put("complaintId", updatedComplaint.getComplaintId());
            notification.put("message",
                    "Your complaint status has been updated to "
                            + updatedComplaint.getStatus());
            notification.put("status", "UNREAD");

            notificationClient.createNotification(notification);

        } catch (Exception e) {
            System.out.println("Notification Service communication failed: "
                    + e.getMessage());
        }

        return updatedComplaint;
    }

    // DELETE: ADMIN only
    public void deleteComplaint(Long id) {

        Complaint complaint = complaintRepository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException("Complaint not found"));

        complaintRepository.delete(complaint);
    }
}
