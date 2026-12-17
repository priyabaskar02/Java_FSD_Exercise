package com.example.jwtauth.repository;

import com.example.jwtauth.model.ApprovalRequest;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface ApprovalRequestRepository extends MongoRepository<ApprovalRequest, String> {
}