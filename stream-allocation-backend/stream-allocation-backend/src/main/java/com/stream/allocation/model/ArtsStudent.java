package com.stream.allocation.model;

import lombok.Data;
import lombok.EqualsAndHashCode;
import org.springframework.data.mongodb.core.mapping.Document;

@Data
@EqualsAndHashCode(callSuper = true)
@Document(collection = "arts_students")
public class ArtsStudent extends StudentBase {
    private String originalStudentId;
}
