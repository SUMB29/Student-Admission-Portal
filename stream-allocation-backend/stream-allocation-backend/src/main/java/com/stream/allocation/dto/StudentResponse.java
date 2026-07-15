package com.stream.allocation.dto;

import com.stream.allocation.model.Stream;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class StudentResponse {
    private String studentId;
    private String name;
    private int age;
    private double percentage;
    private Stream allocatedStream;
    private boolean recheckRequested;
    private String message;
}
