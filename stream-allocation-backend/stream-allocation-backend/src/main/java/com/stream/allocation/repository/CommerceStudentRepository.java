package com.stream.allocation.repository;

import com.stream.allocation.model.CommerceStudent;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.Optional;

public interface CommerceStudentRepository extends MongoRepository<CommerceStudent, String> {
    Optional<CommerceStudent> findByOriginalStudentId(String originalStudentId);
}
