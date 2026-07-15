package com.stream.allocation.dto;

import com.stream.allocation.model.Board;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Past;
import lombok.Data;

import java.time.LocalDate;
import java.util.List;

/** Sent by the frontend to preview age/percentage/eligible streams before final submit. */
@Data
public class EligibilityRequest {

    @NotNull
    private Board board;

    @NotNull
    @Past
    private LocalDate dateOfBirth;

    /**
     * WBBSE -> exactly 7 marks. CBSE / ICSE -> exactly 6 marks
     * (best 5 of the 6 are used for percentage). Each mark 0-100.
     */
    @NotEmpty
    private List<@NotNull @Min(0) @Max(100) Integer> subjectMarks;
}
