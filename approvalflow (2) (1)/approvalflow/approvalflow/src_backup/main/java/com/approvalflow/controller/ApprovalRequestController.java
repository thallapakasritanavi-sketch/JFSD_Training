
package com.approvalflow.controller;

import com.approvalflow.entity.ApprovalRequest;
import com.approvalflow.service.ApprovalRequestService;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/requests")
@CrossOrigin(origins = "*")
public class ApprovalRequestController {

    private final ApprovalRequestService requestService;

    public ApprovalRequestController(
            ApprovalRequestService requestService) {
        this.requestService = requestService;
    }

    @PostMapping
    public ResponseEntity<?> createRequest(
            @RequestParam String email,
            @RequestBody Map<String, String> body) {

        try {
            ApprovalRequest request = requestService.createRequest(
                    body.get("title"),
                    body.get("description"),
                    email
            );

            return ResponseEntity.ok(request);

        } catch (IllegalArgumentException ex) {
            return ResponseEntity.badRequest()
                    .body(Map.of("message", ex.getMessage()));
        }
    }

    @GetMapping
    public List<ApprovalRequest> getAllRequests() {
        return requestService.getAllRequests();
    }

    @GetMapping("/my")
    public List<ApprovalRequest> getMyRequests(
            @RequestParam String email) {
        return requestService.getRequestsByUser(email);
    }

    @PutMapping("/{id}/approve")
    public ResponseEntity<?> approveRequest(
            @PathVariable String id,
            @RequestParam String reviewerEmail) {

        try {
            return ResponseEntity.ok(
                    requestService.approveRequest(id, reviewerEmail));

        } catch (IllegalArgumentException ex) {
            return ResponseEntity.badRequest()
                    .body(Map.of("message", ex.getMessage()));
        }
    }

    @PutMapping("/{id}/reject")
    public ResponseEntity<?> rejectRequest(
            @PathVariable String id,
            @RequestParam String reviewerEmail) {

        try {
            return ResponseEntity.ok(
                    requestService.rejectRequest(id, reviewerEmail));

        } catch (IllegalArgumentException ex) {
            return ResponseEntity.badRequest()
                    .body(Map.of("message", ex.getMessage()));
        }
    }
}
