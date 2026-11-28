
package com.klu.assignment.service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Service;

import com.klu.assignment.client.NotificationClient;
import com.klu.assignment.entity.Assignment;
import com.klu.assignment.repository.AssignmentRepository;

@Service
public class AssignmentService {

    private final AssignmentRepository assignmentRepository;
    private final NotificationClient notificationClient;

    public AssignmentService(
            AssignmentRepository assignmentRepository,
            NotificationClient notificationClient) {
        this.assignmentRepository = assignmentRepository;
        this.notificationClient = notificationClient;
    }

    // CREATE
    public Assignment createAssignment(Assignment assignment) {

        if (assignment.getStatus() == null
                || assignment.getStatus().isBlank()) {
            assignment.setStatus("ASSIGNED");
        }

        Assignment savedAssignment =
                assignmentRepository.save(assignment);

        // Automatically create notification
        try {
            Map<String, Object> notification = new HashMap<>();

            notification.put("userId", savedAssignment.getUserId());
            notification.put(
                    "complaintId",
                    savedAssignment.getComplaintId());

            notification.put(
                    "message",
                    "Your complaint has been assigned to "
                            + savedAssignment.getDepartment());

            notification.put("status", "UNREAD");

            notificationClient.createNotification(notification);

        } catch (Exception e) {
            System.out.println(
                    "Notification Service communication failed: "
                            + e.getMessage());
        }

        return savedAssignment;
    }

    // READ ALL
    public List<Assignment> getAllAssignments() {
        return assignmentRepository.findAll();
    }

    // READ ONE
    public Assignment getAssignmentById(Long id) {
        return assignmentRepository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException("Assignment not found"));
    }

    // UPDATE STATUS
    public Assignment updateStatus(Long id, String status) {
        Assignment assignment = getAssignmentById(id);
        assignment.setStatus(status);
        return assignmentRepository.save(assignment);
    }

    // DELETE
    public void deleteAssignment(Long id) {
        Assignment assignment = getAssignmentById(id);
        assignmentRepository.delete(assignment);
    }
}
