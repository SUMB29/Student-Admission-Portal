package com.stream.allocation.model;

import lombok.Data;
import lombok.EqualsAndHashCode;
import org.springframework.data.mongodb.core.mapping.Document;

@Data
@EqualsAndHashCode(callSuper = true)
@Document(collection = "bioscience_students")
public class BioScienceStudent extends StudentBase {
    private String originalStudentId;
}
