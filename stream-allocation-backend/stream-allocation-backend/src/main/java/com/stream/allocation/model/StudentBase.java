package com.stream.allocation.model;

import lombok.Data;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Field;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Common fields shared across users / stream / recheck / management-quota
 * collections. Not itself a @Document - only concrete subclasses are.
 *
 * Subject marks vary by board:
 *  - WBBSE: exactly 7 subject marks, percentage = sum(7) / 7
 *  - CBSE / ICSE: exactly 6 subject marks entered, percentage = sum(best 5 of 6) / 5
 */
@Data
public abstract class StudentBase {

    @Id
    private String id;

    private String name;
    private String address;
    private String school;
    private Board board;

    private LocalDate dateOfBirth;
    private int age;

    /** Raw marks as entered - 7 values for WBBSE, 6 values for CBSE/ICSE. Each out of 100. */
    private List<Integer> subjectMarks;

    /** Sum of ALL entered subject marks (kept for reference, regardless of board). */
    private double totalMarks;

    /**
     * For CBSE/ICSE only: sum of the best 5 marks out of the 6 entered
     * (the figure percentage is actually derived from). Null/unused for WBBSE,
     * where percentage is derived directly from totalMarks / 7.
     */
    private Double bestFiveTotal;

    private double percentage;

    private boolean recheckRequested;

    @Field("allocated_stream")
    private Stream allocatedStream;

    private LocalDateTime submittedAt;
}
