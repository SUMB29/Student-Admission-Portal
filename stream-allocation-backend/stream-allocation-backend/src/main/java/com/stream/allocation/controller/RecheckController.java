package com.stream.allocation.controller;

import com.stream.allocation.dto.RecheckUpdateRequest;
import com.stream.allocation.dto.StudentResponse;
import com.stream.allocation.model.RecheckStudent;
import com.stream.allocation.service.RecheckService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/recheck")
@RequiredArgsConstructor
public class RecheckController {

    private final RecheckService recheckService;

    @GetMapping
    public ResponseEntity<List<RecheckStudent>> listAll() {
        return ResponseEntity.ok(recheckService.listAll());
    }

    @GetMapping("/{id}")
    public ResponseEntity<RecheckStudent> getOne(@PathVariable String id) {
        return ResponseEntity.ok(recheckService.getOne(id));
    }

    /** Modify marks/details on a recheck request; propagates to user + stream table. */
    @PutMapping("/{id}")
    public ResponseEntity<StudentResponse> update(@PathVariable String id,
                                                   @Valid @RequestBody RecheckUpdateRequest request) {
        return ResponseEntity.ok(recheckService.applyCorrection(id, request));
    }
}
