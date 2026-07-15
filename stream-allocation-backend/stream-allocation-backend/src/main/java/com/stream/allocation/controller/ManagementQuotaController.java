package com.stream.allocation.controller;

import com.stream.allocation.dto.ApproveRequest;
import com.stream.allocation.dto.StudentResponse;
import com.stream.allocation.model.ManagementQuotaStudent;
import com.stream.allocation.service.ManagementQuotaService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/management-quota")
@RequiredArgsConstructor
public class ManagementQuotaController {

    private final ManagementQuotaService managementQuotaService;

    @GetMapping
    public ResponseEntity<List<ManagementQuotaStudent>> listAll() {
        return ResponseEntity.ok(managementQuotaService.listAll());
    }

    /** "See" button */
    @GetMapping("/{id}")
    public ResponseEntity<ManagementQuotaStudent> see(@PathVariable String id) {
        return ResponseEntity.ok(managementQuotaService.see(id));
    }

    /** "Approve" button */
    @PostMapping("/{id}/approve")
    public ResponseEntity<StudentResponse> approve(@PathVariable String id,
                                                    @Valid @RequestBody ApproveRequest request) {
        return ResponseEntity.ok(managementQuotaService.approve(id, request));
    }
}
