package com.stream.allocation.controller;

import com.stream.allocation.model.ArtsStudent;
import com.stream.allocation.model.BioScienceStudent;
import com.stream.allocation.model.CommerceStudent;
import com.stream.allocation.model.CsStudent;
import com.stream.allocation.repository.ArtsStudentRepository;
import com.stream.allocation.repository.BioScienceStudentRepository;
import com.stream.allocation.repository.CommerceStudentRepository;
import com.stream.allocation.repository.CsStudentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * Read-only endpoints to list students already allocated into each stream
 * table - used to power the frontend navbar (CS / Bio Science / Commerce / Arts).
 * Recheck and Management Quota already have their own controllers.
 */
@RestController
@RequestMapping("/api/streams")
@RequiredArgsConstructor
public class StreamListController {

    private final CsStudentRepository csStudentRepository;
    private final BioScienceStudentRepository bioScienceStudentRepository;
    private final CommerceStudentRepository commerceStudentRepository;
    private final ArtsStudentRepository artsStudentRepository;

    @GetMapping("/cs")
    public ResponseEntity<List<CsStudent>> listCs() {
        return ResponseEntity.ok(csStudentRepository.findAll());
    }

    @GetMapping("/bioscience")
    public ResponseEntity<List<BioScienceStudent>> listBioScience() {
        return ResponseEntity.ok(bioScienceStudentRepository.findAll());
    }

    @GetMapping("/commerce")
    public ResponseEntity<List<CommerceStudent>> listCommerce() {
        return ResponseEntity.ok(commerceStudentRepository.findAll());
    }

    @GetMapping("/arts")
    public ResponseEntity<List<ArtsStudent>> listArts() {
        return ResponseEntity.ok(artsStudentRepository.findAll());
    }
}
