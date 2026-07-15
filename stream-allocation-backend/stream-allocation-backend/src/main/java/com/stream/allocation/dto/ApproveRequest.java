package com.stream.allocation.dto;

import com.stream.allocation.model.Stream;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

/** Body for approving a management-quota student into a concrete stream. */
@Data
public class ApproveRequest {
    @NotNull
    private Stream stream; // must be CS / BIOSCIENCE / COMMERCE / ARTS
}
