package com.stream.allocation.dto;

import com.stream.allocation.model.Stream;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.Map;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class EligibilityResponse {
    private int age;
    private double totalMarks;

    /** Sum of best 5 out of 6 marks - only meaningful for CBSE/ICSE, null for WBBSE. */
    private Double bestFiveTotal;

    private double percentage;

    /** The best stream the student is eligible for based purely on percentage (null only if <=60, forced MANAGEMENT). */
    private Stream primaryStream;

    /** Streams the student may pick instead, if they decline the primaryStream. */
    private List<Stream> fallbackOptions;

    /** Full set of stream values the final "chosenStream" is allowed to be. */
    private List<Stream> allowedChoices;

    /**
     * If the student ends up going through Management Quota, these are the
     * streams ranked ABOVE what they were naturally eligible for - they may
     * request one of these instead, for an additional fee (see upgradeFees).
     * Empty if the student's natural eligibility is already the top stream (CS).
     */
    private List<Stream> managementQuotaUpperStreamOptions;

    /** Fee payable for each stream if requested as a Management Quota upgrade. */
    private Map<Stream, Double> upgradeFees;
}
