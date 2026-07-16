package com.stream.allocation.service;

import com.stream.allocation.model.Stream;

import java.util.Map;

/**
 * Fees payable if a Management Quota applicant requests admission into a
 * stream ABOVE the one they were naturally eligible for by marks.
 * e.g. a student eligible for Arts who wants to try for Commerce via
 * Management Quota must pay the Commerce upgrade fee.
 */
public final class ManagementQuotaFees {

    private ManagementQuotaFees() {
    }

    private static final Map<Stream, Double> FEES = Map.of(
            Stream.CS, 90000.0,
            Stream.BIOSCIENCE, 75000.0,
            Stream.COMMERCE, 50000.0,
            Stream.ARTS, 25000.0
    );

    public static double feeFor(Stream stream) {
        Double fee = FEES.get(stream);
        if (fee == null) {
            throw new IllegalArgumentException("No management-quota upgrade fee defined for " + stream);
        }
        return fee;
    }

    public static Map<Stream, Double> allFees() {
        return FEES;
    }
}
