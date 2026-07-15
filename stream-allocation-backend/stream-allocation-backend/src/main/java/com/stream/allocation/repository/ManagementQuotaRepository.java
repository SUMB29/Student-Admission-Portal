package com.stream.allocation.repository;

import com.stream.allocation.model.ManagementQuotaStudent;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.Optional;

public interface ManagementQuotaRepository extends MongoRepository<ManagementQuotaStudent, String> {
    Optional<ManagementQuotaStudent> findByOriginalStudentId(String originalStudentId);
}
