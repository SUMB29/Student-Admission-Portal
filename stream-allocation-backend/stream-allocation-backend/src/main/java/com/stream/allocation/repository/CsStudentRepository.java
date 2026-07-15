package com.stream.allocation.repository;

import com.stream.allocation.model.CsStudent;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.Optional;

public interface CsStudentRepository extends MongoRepository<CsStudent, String> {
    Optional<CsStudent> findByOriginalStudentId(String originalStudentId);
}
