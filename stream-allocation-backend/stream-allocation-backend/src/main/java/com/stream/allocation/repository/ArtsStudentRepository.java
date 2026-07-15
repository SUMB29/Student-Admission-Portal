package com.stream.allocation.repository;

import com.stream.allocation.model.ArtsStudent;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.Optional;

public interface ArtsStudentRepository extends MongoRepository<ArtsStudent, String> {
    Optional<ArtsStudent> findByOriginalStudentId(String originalStudentId);
}
