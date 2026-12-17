package com.example.jwtauth.controller;

import com.example.jwtauth.model.ApprovalRequest;
import com.example.jwtauth.service.ApprovalRequestService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/requests")
public class RequestController {

    private final ApprovalRequestService service;

    public RequestController(ApprovalRequestService service) {
        this.service = service;
    }

    @PostMapping
    public ResponseEntity<ApprovalRequest> create(
            @RequestBody ApprovalRequest body,
            Authentication auth) {
        String user = (auth != null) ? auth.getName() : null;
        return ResponseEntity.status(HttpStatus.CREATED).body(service.createRequest(body, user));
    }

    @GetMapping
    public ResponseEntity<List<ApprovalRequest>> list() {
        return ResponseEntity.ok(service.getAllRequests());
    }

    @PutMapping("/{id}/approve")
    public ResponseEntity<ApprovalRequest> approvePut(@PathVariable String id) {
        return ResponseEntity.ok(service.approveRequest(id));
    }
}
