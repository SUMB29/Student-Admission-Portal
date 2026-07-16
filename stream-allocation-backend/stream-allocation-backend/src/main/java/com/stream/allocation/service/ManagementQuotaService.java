package com.stream.allocation.service;

import com.stream.allocation.dto.ApproveRequest;
import com.stream.allocation.dto.StudentResponse;
import com.stream.allocation.exception.InvalidStreamChoiceException;
import com.stream.allocation.exception.ResourceNotFoundException;
import com.stream.allocation.model.*;
import com.stream.allocation.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ManagementQuotaService {

    private final ManagementQuotaRepository managementQuotaRepository;
    private final RecheckRepository recheckRepository;
    private final StudentRepository studentRepository;
    private final CsStudentRepository csStudentRepository;
    private final BioScienceStudentRepository bioScienceStudentRepository;
    private final CommerceStudentRepository commerceStudentRepository;
    private final ArtsStudentRepository artsStudentRepository;

    public List<ManagementQuotaStudent> listAll() {
        return managementQuotaRepository.findAll();
    }

    /** "See" button - view full details of one management-quota applicant. */
    public ManagementQuotaStudent see(String id) {
        return managementQuotaRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Management quota entry not found: " + id));
    }

    /**
     * "Approve" button - admin picks a target stream (CS/BIOSCIENCE/COMMERCE/ARTS).
     * The record is copied into that stream's table, the user table is updated,
     * and the record is removed from management_quota (and from the recheck
     * table too, if a pending recheck exists for the same student).
     */
    public StudentResponse approve(String id, ApproveRequest approveRequest) {
        ManagementQuotaStudent mq = see(id);

        Stream target = approveRequest.getStream();
        if (target == null || target == Stream.MANAGEMENT) {
            throw new InvalidStreamChoiceException(
                    "A concrete stream (CS, BIOSCIENCE, COMMERCE or ARTS) must be supplied for approval.");
        }

        String originalId = mq.getOriginalStudentId();

        // 1) save into target stream table
        switch (target) {
            case CS -> {
                CsStudent doc = new CsStudent();
                copyFields(mq, doc);
                doc.setOriginalStudentId(originalId);
                doc.setAllocatedStream(Stream.CS);
                csStudentRepository.save(doc);
            }
            case BIOSCIENCE -> {
                BioScienceStudent doc = new BioScienceStudent();
                copyFields(mq, doc);
                doc.setOriginalStudentId(originalId);
                doc.setAllocatedStream(Stream.BIOSCIENCE);
                bioScienceStudentRepository.save(doc);
            }
            case COMMERCE -> {
                CommerceStudent doc = new CommerceStudent();
                copyFields(mq, doc);
                doc.setOriginalStudentId(originalId);
                doc.setAllocatedStream(Stream.COMMERCE);
                commerceStudentRepository.save(doc);
            }
            case ARTS -> {
                ArtsStudent doc = new ArtsStudent();
                copyFields(mq, doc);
                doc.setOriginalStudentId(originalId);
                doc.setAllocatedStream(Stream.ARTS);
                artsStudentRepository.save(doc);
            }
            default -> throw new InvalidStreamChoiceException("Unsupported target stream: " + target);
        }

        // 2) update the master users table
        Student student = studentRepository.findById(originalId)
                .orElseThrow(() -> new ResourceNotFoundException("Linked user record not found: " + originalId));
        student.setAllocatedStream(target);
        studentRepository.save(student);

        // 3) remove from management_quota
        managementQuotaRepository.deleteById(id);

        // 4) remove from recheck table too, if present
        recheckRepository.findByOriginalStudentId(originalId)
                .ifPresent(r -> recheckRepository.deleteById(r.getId()));

        return new StudentResponse(student.getId(), student.getName(), student.getAge(), student.getPercentage(),
                target, false, null, null, "Management quota applicant approved into " + target + ".");
    }

    private void copyFields(StudentBase source, StudentBase target) {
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
        target.setRecheckRequested(source.isRecheckRequested());
        target.setSubmittedAt(source.getSubmittedAt());
    }
}
