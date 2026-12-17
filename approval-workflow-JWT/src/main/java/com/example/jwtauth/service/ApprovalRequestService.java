package com.example.jwtauth.service;

import com.example.jwtauth.model.ApprovalRequest;
import com.example.jwtauth.repository.ApprovalRequestRepository;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.List;

@Service
public class ApprovalRequestService {

    private final ApprovalRequestRepository repository;

    public ApprovalRequestService(ApprovalRequestRepository repository) {
        this.repository = repository;
    }

    public ApprovalRequest createRequest(ApprovalRequest input, String username) {
        ApprovalRequest req = new ApprovalRequest();
        req.setTitle(input.getTitle());
        req.setDescription(input.getDescription());
        req.setRequestedBy(username != null ? username : input.getRequestedBy());
        req.setStatus(input.getStatus() != null ? input.getStatus() : "PENDING");
        req.setCreatedAt(Instant.now());
        return repository.save(req);
    }

    public List<ApprovalRequest> getAllRequests() {
        return repository.findAll();
    }

    public ApprovalRequest approveRequest(String id) {
        ApprovalRequest req = repository.findById(id)
                .orElseThrow(() -> new RuntimeException("Request not found: " + id));
        req.setStatus("APPROVED");
        return repository.save(req);
    }
}
