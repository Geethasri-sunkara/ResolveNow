
package com.klu.complaint.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.web.bind.annotation.*;

import com.klu.complaint.entity.Complaint;
import com.klu.complaint.service.ComplaintService;

@RestController
@RequestMapping("/complaints")
public class ComplaintController {

    private final ComplaintService complaintService;

    public ComplaintController(ComplaintService complaintService) {
        this.complaintService = complaintService;
    }

    // Get authenticated user's ID from JWT filter
    private Long getUserId(Authentication authentication) {
        Object userId = authentication.getCredentials();

        if (!(userId instanceof Number)) {
            throw new IllegalStateException("User ID missing from JWT");
        }

        return ((Number) userId).longValue();
    }

    // Check ADMIN role
    private boolean isAdmin(Authentication authentication) {
        return authentication.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .anyMatch("ROLE_ADMIN"::equals);
    }

    // CREATE
    @PostMapping
    public ResponseEntity<Complaint> createComplaint(
            @RequestBody Complaint complaint,
            Authentication authentication) {

        Long userId = getUserId(authentication);

        return ResponseEntity.ok(
                complaintService.createComplaint(complaint, userId));
    }

    // READ ALL
    @GetMapping
    public ResponseEntity<List<Complaint>> getAllComplaints(
            Authentication authentication) {

        Long userId = getUserId(authentication);
        boolean admin = isAdmin(authentication);

        return ResponseEntity.ok(
                complaintService.getAllComplaints(userId, admin));
    }

    // READ ONE
    @GetMapping("/{id}")
    public ResponseEntity<Complaint> getComplaintById(
            @PathVariable Long id,
            Authentication authentication) {

        Long userId = getUserId(authentication);
        boolean admin = isAdmin(authentication);

        return ResponseEntity.ok(
                complaintService.getComplaintById(id, userId, admin));
    }

    // UPDATE STATUS - ADMIN ONLY
    @PutMapping("/{id}/status")
    public ResponseEntity<?> updateStatus(
            @PathVariable Long id,
            @RequestParam String status,
            Authentication authentication) {

        if (!isAdmin(authentication)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body("Only ADMIN can update complaint status");
        }

        return ResponseEntity.ok(
                complaintService.updateStatus(id, status));
    }

    // DELETE - ADMIN ONLY
    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteComplaint(
            @PathVariable Long id,
            Authentication authentication) {

        if (!isAdmin(authentication)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body("Only ADMIN can delete complaints");
        }

        complaintService.deleteComplaint(id);

        return ResponseEntity.ok("Complaint deleted successfully");
    }
}
