package com.klu.assignment.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.klu.assignment.entity.Assignment;
import com.klu.assignment.repository.AssignmentRepository;

@Service
public class AssignmentService {

    private final AssignmentRepository assignmentRepository;

    public AssignmentService(AssignmentRepository assignmentRepository) {
        this.assignmentRepository = assignmentRepository;
    }

    public Assignment createAssignment(Assignment assignment) {
        if (assignment.getStatus() == null || assignment.getStatus().isBlank()) {
            assignment.setStatus("ASSIGNED");
        }
        return assignmentRepository.save(assignment);
    }

    public List<Assignment> getAllAssignments() {
        return assignmentRepository.findAll();
    }

    public Assignment getAssignmentById(Long id) {
        return assignmentRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Assignment not found"));
    }

    public Assignment updateStatus(Long id, String status) {
        Assignment assignment = getAssignmentById(id);
        assignment.setStatus(status);
        return assignmentRepository.save(assignment);
    }
}