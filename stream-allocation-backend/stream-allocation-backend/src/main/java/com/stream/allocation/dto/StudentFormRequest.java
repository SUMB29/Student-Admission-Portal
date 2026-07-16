package com.stream.allocation.dto;

import com.stream.allocation.model.Board;
import com.stream.allocation.model.Stream;
import jakarta.validation.constraints.*;
import lombok.Data;

import java.time.LocalDate;
import java.util.List;

/** The full form payload submitted from the Next.js form. */
@Data
public class StudentFormRequest {

    @NotBlank
    private String name;

    @NotBlank
    private String address;

    @NotBlank
    private String school;

    @NotNull
    private Board board;

    @NotNull
    @Past
    private LocalDate dateOfBirth;

    /**
     * WBBSE -> exactly 7 marks, percentage = sum/7.
     * CBSE / ICSE -> exactly 6 marks, percentage = sum(best 5 of 6)/5.
     * Each mark 0-100.
     */
    @NotEmpty
    private List<@NotNull @Min(0) @Max(100) Integer> subjectMarks;

    /**
     * The stream the student finally opted for after answering the cascade
     * of "do you want CS/BioScience/Commerce/Arts?" questions on the frontend.
     * Not required when percentage <= 60 - backend forces MANAGEMENT in that case.
     */
    private Stream chosenStream;

    /**
     * ONLY meaningful when chosenStream resolves to MANAGEMENT: the student may
     * request one of the streams ranked above their natural eligibility instead,
     * for an additional fee (see ManagementQuotaFees). Null means "no upgrade
     * requested - plain Management Quota".
     */
    private Stream requestedUpgradeStream;

    /** "Recheck" checkbox on the form. */
    private boolean recheck;
}
