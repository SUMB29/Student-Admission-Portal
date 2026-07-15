package com.stream.allocation.repository;

import com.stream.allocation.model.RecheckStudent;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.Optional;

public interface RecheckRepository extends MongoRepository<RecheckStudent, String> {
    Optional<RecheckStudent> findByOriginalStudentId(String originalStudentId);
}
