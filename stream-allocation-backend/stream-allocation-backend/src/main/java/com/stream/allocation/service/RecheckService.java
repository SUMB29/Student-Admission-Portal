package com.stream.allocation.service;

import com.stream.allocation.dto.RecheckUpdateRequest;
import com.stream.allocation.dto.StudentResponse;
import com.stream.allocation.exception.ResourceNotFoundException;
import com.stream.allocation.model.*;
import com.stream.allocation.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.Period;
import java.util.List;

@Service
@RequiredArgsConstructor
public class RecheckService {

    private final RecheckRepository recheckRepository;
    private final StudentRepository studentRepository;
    private final CsStudentRepository csStudentRepository;
    private final BioScienceStudentRepository bioScienceStudentRepository;
    private final CommerceStudentRepository commerceStudentRepository;
    private final ArtsStudentRepository artsStudentRepository;
    private final ManagementQuotaRepository managementQuotaRepository;

    public List<RecheckStudent> listAll() {
        return recheckRepository.findAll();
    }

    public RecheckStudent getOne(String id) {
        return recheckRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Recheck request not found: " + id));
    }

    /**
     * Admin/teacher corrects marks or details on a recheck request.
     * Recalculates age & percentage (board-aware: WBBSE = sum/7, CBSE/ICSE = best5/5),
     * updates the recheck doc itself, and propagates the correction to the "users"
     * table and to whichever stream (or management-quota) table the student sits in.
     * NOTE: this does NOT automatically re-run the stream cascade / move the
     * student to a different stream - it only corrects the stored data as per spec.
     */
    public StudentResponse applyCorrection(String id, RecheckUpdateRequest update) {
        RecheckStudent recheck = getOne(id);

        if (update.getName() != null) recheck.setName(update.getName());
        if (update.getAddress() != null) recheck.setAddress(update.getAddress());
        if (update.getSchool() != null) recheck.setSchool(update.getSchool());
        if (update.getBoard() != null) recheck.setBoard(update.getBoard());
        if (update.getDateOfBirth() != null) recheck.setDateOfBirth(update.getDateOfBirth());
        if (update.getSubjectMarks() != null) recheck.setSubjectMarks(update.getSubjectMarks());

        // recalculate (board-aware)
        int age = Period.between(recheck.getDateOfBirth(), LocalDate.now()).getYears();
        MarksCalculator.Result result = MarksCalculator.compute(recheck.getBoard(), recheck.getSubjectMarks());

        recheck.setAge(age);
        recheck.setTotalMarks(result.totalMarks());
        recheck.setBestFiveTotal(result.bestFiveTotal());
        recheck.setPercentage(result.percentage());
        recheck.setStatus(RequestStatus.REVIEWED);
        recheckRepository.save(recheck);

        // propagate to the master users table
        Student student = studentRepository.findById(recheck.getOriginalStudentId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Linked user record not found: " + recheck.getOriginalStudentId()));
        copyCorrectedFields(recheck, student);
        studentRepository.save(student);

        // propagate to whichever stream / management-quota table the student is in
        propagateToStreamTable(recheck, student.getAllocatedStream());

        return new StudentResponse(student.getId(), student.getName(), age, result.percentage(),
                student.getAllocatedStream(), true, null, null, "Recheck applied and propagated to user record.");
    }

    private void copyCorrectedFields(StudentBase source, StudentBase target) {
        target.setName(source.getName());
        target.setAddress(source.getAddress());
        target.setSchool(source.getSchool());
        target.setBoard(source.getBoard());
        target.setDateOfBirth(source.getDateOfBirth());
        target.setAge(source.getAge());
        target.setSubjectMarks(source.getSubjectMarks());
        target.setTotalMarks(source.getTotalMarks());
        target.setBestFiveTotal(source.getBestFiveTotal());
        target.setPercentage(source.getPercentage());
    }

    private void propagateToStreamTable(RecheckStudent recheck, Stream allocatedStream) {
        String originalId = recheck.getOriginalStudentId();
        switch (allocatedStream) {
            case CS -> csStudentRepository.findByOriginalStudentId(originalId).ifPresent(doc -> {
                copyCorrectedFields(recheck, doc);
                csStudentRepository.save(doc);
            });
            case BIOSCIENCE -> bioScienceStudentRepository.findByOriginalStudentId(originalId).ifPresent(doc -> {
                copyCorrectedFields(recheck, doc);
                bioScienceStudentRepository.save(doc);
            });
            case COMMERCE -> commerceStudentRepository.findByOriginalStudentId(originalId).ifPresent(doc -> {
                copyCorrectedFields(recheck, doc);
                commerceStudentRepository.save(doc);
            });
            case ARTS -> artsStudentRepository.findByOriginalStudentId(originalId).ifPresent(doc -> {
                copyCorrectedFields(recheck, doc);
                artsStudentRepository.save(doc);
            });
            case MANAGEMENT -> managementQuotaRepository.findByOriginalStudentId(originalId).ifPresent(doc -> {
                copyCorrectedFields(recheck, doc);
                managementQuotaRepository.save(doc);
            });
        }
    }
}
