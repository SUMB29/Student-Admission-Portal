package com.stream.allocation.repository;

import com.stream.allocation.model.BioScienceStudent;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.Optional;

public interface BioScienceStudentRepository extends MongoRepository<BioScienceStudent, String> {
    Optional<BioScienceStudent> findByOriginalStudentId(String originalStudentId);
}
