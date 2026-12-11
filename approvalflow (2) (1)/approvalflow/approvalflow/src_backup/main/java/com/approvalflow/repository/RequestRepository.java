
package com.approvalflow.repository;

import com.approvalflow.entity.ApprovalRequest;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;

public interface RequestRepository extends MongoRepository<ApprovalRequest, String> {

    List<ApprovalRequest> findByCreatedBy(String createdBy);

    List<ApprovalRequest> findByStatus(String status);
}
