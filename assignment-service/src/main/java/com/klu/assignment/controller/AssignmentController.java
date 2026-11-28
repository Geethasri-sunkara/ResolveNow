package com.klu.assignment.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.klu.assignment.entity.Assignment;
import com.klu.assignment.service.AssignmentService;

@RestController
@RequestMapping("/assignments")
public class AssignmentController {

    private final AssignmentService assignmentService;

    public AssignmentController(AssignmentService assignmentService) {
        this.assignmentService = assignmentService;
    }

    // CREATE
    @PostMapping
    public ResponseEntity<Assignment> createAssignment(
            @RequestBody Assignment assignment) {
        return ResponseEntity.ok(
                assignmentService.createAssignment(assignment));
    }

    // READ ALL
    @GetMapping
    public ResponseEntity<List<Assignment>> getAllAssignments() {
        return ResponseEntity.ok(
                assignmentService.getAllAssignments());
    }

    // READ ONE
    @GetMapping("/{id}")
    public ResponseEntity<Assignment> getAssignmentById(
            @PathVariable Long id) {
        return ResponseEntity.ok(
                assignmentService.getAssignmentById(id));
    }

    // UPDATE STATUS
    @PutMapping("/{id}/status")
    public ResponseEntity<Assignment> updateStatus(
            @PathVariable Long id,
            @RequestParam String status) {
        return ResponseEntity.ok(
                assignmentService.updateStatus(id, status));
    }

    // DELETE
    @DeleteMapping("/{id}")
    public ResponseEntity<String> deleteAssignment(
            @PathVariable Long id) {
        assignmentService.deleteAssignment(id);
        return ResponseEntity.ok(
                "Assignment deleted successfully");
    }
}