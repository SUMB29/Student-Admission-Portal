package com.stream.allocation.dto;

import com.stream.allocation.model.Board;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import lombok.Data;

import java.time.LocalDate;
import java.util.List;

/** Fields an admin/teacher can correct while reviewing a recheck request. */
@Data
public class RecheckUpdateRequest {
    private String name;
    private String address;
    private String school;
    private Board board;
    private LocalDate dateOfBirth;

    /**
     * Optional full replacement of subject marks (7 for WBBSE, 6 for CBSE/ICSE).
     * Leave null to keep the marks unchanged and only correct other fields.
     */
    private List<@Min(0) @Max(100) Integer> subjectMarks;
}
