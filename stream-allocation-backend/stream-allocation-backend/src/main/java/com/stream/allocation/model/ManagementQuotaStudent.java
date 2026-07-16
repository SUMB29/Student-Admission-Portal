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

    /**
     * If the student requested a paid upgrade to a stream above their natural
     * eligibility (e.g. eligible for Arts but requesting Commerce), this holds
     * that stream. Null means plain Management Quota - no upgrade requested.
     */
    private Stream requestedUpgradeStream;

    /** Fee corresponding to requestedUpgradeStream, computed server-side. Null if no upgrade requested. */
    private Double upgradeFee;
}
