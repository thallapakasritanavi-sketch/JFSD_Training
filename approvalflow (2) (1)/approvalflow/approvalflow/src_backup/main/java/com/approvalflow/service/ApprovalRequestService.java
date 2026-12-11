
package com.approvalflow.service;

import com.approvalflow.entity.ApprovalRequest;
import com.approvalflow.entity.User;
import com.approvalflow.repository.RequestRepository;
import com.approvalflow.repository.UserRepository;

import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class ApprovalRequestService {

    private final RequestRepository requestRepository;
    private final UserRepository userRepository;

    public ApprovalRequestService(
            RequestRepository requestRepository,
            UserRepository userRepository) {
        this.requestRepository = requestRepository;
        this.userRepository = userRepository;
    }

    public ApprovalRequest createRequest(
            String title, String description, String createdByEmail) {

        User user = userRepository.findByEmail(createdByEmail)
                .orElseThrow(() ->
                        new IllegalArgumentException("User not found"));

        if (!"USER".equalsIgnoreCase(user.getRole())) {
            throw new IllegalArgumentException(
                    "Only users can create approval requests");
        }

        ApprovalRequest request =
                new ApprovalRequest(title, description, user.getEmail());

        return requestRepository.save(request);
    }

    public List<ApprovalRequest> getAllRequests() {
        return requestRepository.findAll();
    }

    public List<ApprovalRequest> getRequestsByUser(String email) {
        return requestRepository.findByCreatedBy(email);
    }

    public ApprovalRequest approveRequest(
            String requestId, String reviewerEmail) {
        return updateRequestStatus(requestId, reviewerEmail, "APPROVED");
    }

    public ApprovalRequest rejectRequest(
            String requestId, String reviewerEmail) {
        return updateRequestStatus(requestId, reviewerEmail, "REJECTED");
    }

    private ApprovalRequest updateRequestStatus(
            String requestId, String reviewerEmail, String newStatus) {

        User reviewer = userRepository.findByEmail(reviewerEmail)
                .orElseThrow(() ->
                        new IllegalArgumentException("Reviewer not found"));

        if (!"REVIEWER".equalsIgnoreCase(reviewer.getRole())
                && !"ADMIN".equalsIgnoreCase(reviewer.getRole())) {
            throw new IllegalArgumentException(
                    "Only reviewers or admins can review requests");
        }

        ApprovalRequest request = requestRepository.findById(requestId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Request not found"));

        if (!"PENDING".equalsIgnoreCase(request.getStatus())) {
            throw new IllegalArgumentException(
                    "Only pending requests can be reviewed");
        }

        request.setStatus(newStatus);
        request.setReviewedBy(reviewer.getEmail());
        request.setUpdatedAt(LocalDateTime.now());

        return requestRepository.save(request);
    }
}
