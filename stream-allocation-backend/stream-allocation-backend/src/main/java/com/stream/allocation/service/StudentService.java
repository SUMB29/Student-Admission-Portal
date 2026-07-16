package com.stream.allocation.service;

import com.stream.allocation.dto.*;
import com.stream.allocation.exception.InvalidStreamChoiceException;
import com.stream.allocation.model.*;
import com.stream.allocation.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.Period;
import java.util.List;

@Service
@RequiredArgsConstructor
public class StudentService {

    private final StudentRepository studentRepository;
    private final CsStudentRepository csStudentRepository;
    private final BioScienceStudentRepository bioScienceStudentRepository;
    private final CommerceStudentRepository commerceStudentRepository;
    private final ArtsStudentRepository artsStudentRepository;
    private final ManagementQuotaRepository managementQuotaRepository;
    private final RecheckRepository recheckRepository;

    private final StreamEligibilityCalculator eligibilityCalculator;

    // ---------- helpers ----------

    private int calculateAge(LocalDate dob) {
        return Period.between(dob, LocalDate.now()).getYears();
    }

    // ---------- 1) eligibility preview (drives the cascading questions in the UI) ----------

    public EligibilityResponse previewEligibility(EligibilityRequest req) {
        int age = calculateAge(req.getDateOfBirth());
        MarksCalculator.Result result = MarksCalculator.compute(req.getBoard(), req.getSubjectMarks());

        StreamEligibilityCalculator.Window window = eligibilityCalculator.windowFor(result.percentage());
        List<Stream> upperOptions = eligibilityCalculator.upperStreamsFor(window.primaryStream());

        return new EligibilityResponse(
                age,
                result.totalMarks(),
                result.bestFiveTotal(),
                result.percentage(),
                window.primaryStream(),
                window.fallbackOptions(),
                window.allowedChoices().stream().toList(),
                upperOptions,
                ManagementQuotaFees.allFees()
        );
    }

    // ---------- 2) final submit ----------

    public StudentResponse submit(StudentFormRequest req) {
        int age = calculateAge(req.getDateOfBirth());
        MarksCalculator.Result result = MarksCalculator.compute(req.getBoard(), req.getSubjectMarks());
        double percentage = result.percentage();

        StreamEligibilityCalculator.Window window = eligibilityCalculator.windowFor(percentage);

        Stream finalStream;
        if (percentage <= 60) {
            // no eligibility at all - forced management quota, ignore whatever the client sent
            finalStream = Stream.MANAGEMENT;
        } else {
            if (req.getChosenStream() == null) {
                throw new InvalidStreamChoiceException(
                        "chosenStream is required when percentage (" + percentage + "%) is above 60%");
            }
            if (!window.allowedChoices().contains(req.getChosenStream())) {
                throw new InvalidStreamChoiceException(
                        "chosenStream " + req.getChosenStream() + " is not a valid option for percentage "
                                + percentage + "%. Allowed: " + window.allowedChoices());
            }
            finalStream = req.getChosenStream();
        }

        // ---- validate the optional paid-upgrade request (only meaningful for Management Quota) ----
        Stream requestedUpgradeStream = req.getRequestedUpgradeStream();
        Double upgradeFee = null;
        if (requestedUpgradeStream != null) {
            if (finalStream != Stream.MANAGEMENT) {
                throw new InvalidStreamChoiceException(
                        "requestedUpgradeStream only applies when opting for Management Quota.");
            }
            List<Stream> upperOptions = eligibilityCalculator.upperStreamsFor(window.primaryStream());
            if (!upperOptions.contains(requestedUpgradeStream)) {
                throw new InvalidStreamChoiceException(
                        "requestedUpgradeStream " + requestedUpgradeStream
                                + " is not above this student's natural eligibility. Allowed: " + upperOptions);
            }
            upgradeFee = ManagementQuotaFees.feeFor(requestedUpgradeStream);
        }

        // ---- 2a) always save to the master "users" table ----
        Student student = new Student();
        populateBase(student, req, age, result, finalStream);
        student = studentRepository.save(student);

        // ---- 2b) save into the specific stream table (or management quota table) ----
        switch (finalStream) {
            case CS -> {
                CsStudent doc = new CsStudent();
                populateBase(doc, req, age, result, finalStream);
                doc.setOriginalStudentId(student.getId());
                csStudentRepository.save(doc);
            }
            case BIOSCIENCE -> {
                BioScienceStudent doc = new BioScienceStudent();
                populateBase(doc, req, age, result, finalStream);
                doc.setOriginalStudentId(student.getId());
                bioScienceStudentRepository.save(doc);
            }
            case COMMERCE -> {
                CommerceStudent doc = new CommerceStudent();
                populateBase(doc, req, age, result, finalStream);
                doc.setOriginalStudentId(student.getId());
                commerceStudentRepository.save(doc);
            }
            case ARTS -> {
                ArtsStudent doc = new ArtsStudent();
                populateBase(doc, req, age, result, finalStream);
                doc.setOriginalStudentId(student.getId());
                artsStudentRepository.save(doc);
            }
            case MANAGEMENT -> {
                ManagementQuotaStudent doc = new ManagementQuotaStudent();
                populateBase(doc, req, age, result, finalStream);
                doc.setOriginalStudentId(student.getId());
                doc.setStatus(RequestStatus.PENDING);
                doc.setRequestedUpgradeStream(requestedUpgradeStream);
                doc.setUpgradeFee(upgradeFee);
                managementQuotaRepository.save(doc);
            }
        }

        // ---- 2c) if the "Recheck" checkbox was ticked, ALSO save a copy into the recheck table ----
        if (req.isRecheck()) {
            RecheckStudent recheckDoc = new RecheckStudent();
            populateBase(recheckDoc, req, age, result, finalStream);
            recheckDoc.setOriginalStudentId(student.getId());
            recheckDoc.setStatus(RequestStatus.PENDING);
            recheckRepository.save(recheckDoc);
        }

        String message = finalStream == Stream.MANAGEMENT
                ? "Not eligible for any stream by marks alone - forwarded to Management Quota for review."
                : "Allocated to " + finalStream + ".";
        if (requestedUpgradeStream != null) {
            message += " Requested upgrade to " + requestedUpgradeStream + " - if approved, a fee of "
                    + upgradeFee + " will apply.";
        }
        if (req.isRecheck()) {
            message += " Recheck request also recorded.";
        }

        return new StudentResponse(student.getId(), student.getName(), age, percentage, finalStream,
                req.isRecheck(), requestedUpgradeStream, upgradeFee, message);
    }

    private void populateBase(StudentBase target, StudentFormRequest req, int age,
                               MarksCalculator.Result result, Stream finalStream) {
        target.setName(req.getName());
        target.setAddress(req.getAddress());
        target.setSchool(req.getSchool());
        target.setBoard(req.getBoard());
        target.setDateOfBirth(req.getDateOfBirth());
        target.setAge(age);
        target.setSubjectMarks(req.getSubjectMarks());
        target.setTotalMarks(result.totalMarks());
        target.setBestFiveTotal(result.bestFiveTotal());
        target.setPercentage(result.percentage());
        target.setRecheckRequested(req.isRecheck());
        target.setAllocatedStream(finalStream);
        target.setSubmittedAt(LocalDateTime.now());
    }
}
