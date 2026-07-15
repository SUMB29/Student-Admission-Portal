package com.stream.allocation.model;

import lombok.Data;
import lombok.EqualsAndHashCode;
import org.springframework.data.mongodb.core.mapping.Document;

@Data
@EqualsAndHashCode(callSuper = true)
@Document(collection = "cs_students")
public class CsStudent extends StudentBase {
    /** id of the corresponding record in the "users" collection */
    private String originalStudentId;
}
