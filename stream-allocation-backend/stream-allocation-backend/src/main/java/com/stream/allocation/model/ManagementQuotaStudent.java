package com.stream.allocation.model;

import lombok.Data;
import lombok.EqualsAndHashCode;
import org.springframework.data.mongodb.core.mapping.Document;

@Data
@EqualsAndHashCode(callSuper = true)
@Document(collection = "management_quota")
public class ManagementQuotaStudent extends StudentBase {
    private String originalStudentId;
    private RequestStatus status; // PENDING -> APPROVED
}
