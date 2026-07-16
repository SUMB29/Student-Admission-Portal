package com.stream.allocation.service;

import com.stream.allocation.model.Stream;
import org.springframework.stereotype.Component;

import java.util.EnumSet;
import java.util.List;
import java.util.Set;

/**
 * Pure rule engine for the percentage cascade described in the spec.
 * Management Quota is available as an opt-out fallback in every band EXCEPT
 * the top one (CS) - a student already eligible for the highest stream has
 * nowhere "up" to request via Management Quota, so it isn't offered there.
 * Everywhere else, a student who doesn't want any of the streams they're
 * offered can fall back to Management Quota instead of being forced into a
 * lower stream (and may then request a paid upgrade - see ManagementQuotaFees).
 *
 *  > 90  -> primary CS,          fallback [BIOSCIENCE, COMMERCE, ARTS]
 *  > 80  -> primary BIOSCIENCE,  fallback [COMMERCE, ARTS, MANAGEMENT]
 *  > 70  -> primary COMMERCE,    fallback [ARTS, MANAGEMENT]
 *  > 60  -> primary ARTS,        fallback [MANAGEMENT]
 * <= 60  -> primary MANAGEMENT,  fallback [] (forced, no choice - not eligible for any stream at all)
 */
@Component
public class StreamEligibilityCalculator {

    /** Highest to lowest. Management Quota (no natural eligibility) ranks below all of these. */
    private static final List<Stream> RANK_ORDER =
            List.of(Stream.CS, Stream.BIOSCIENCE, Stream.COMMERCE, Stream.ARTS);

    public record Window(Stream primaryStream, List<Stream> fallbackOptions) {
        public Set<Stream> allowedChoices() {
            Set<Stream> allowed = EnumSet.noneOf(Stream.class);
            if (primaryStream != null) {
                allowed.add(primaryStream);
            }
            allowed.addAll(fallbackOptions);
            return allowed;
        }
    }

    public Window windowFor(double percentage) {
        if (percentage > 90) {
            // CS is the top stream - no Management Quota option here, nothing to "upgrade" into.
            return new Window(Stream.CS,
                    List.of(Stream.BIOSCIENCE, Stream.COMMERCE, Stream.ARTS));
        }
        if (percentage > 80) {
            return new Window(Stream.BIOSCIENCE,
                    List.of(Stream.COMMERCE, Stream.ARTS, Stream.MANAGEMENT));
        }
        if (percentage > 70) {
            return new Window(Stream.COMMERCE,
                    List.of(Stream.ARTS, Stream.MANAGEMENT));
        }
        if (percentage > 60) {
            return new Window(Stream.ARTS, List.of(Stream.MANAGEMENT));
        }
        // <= 60: no stream eligibility at all, straight to management quota
        return new Window(Stream.MANAGEMENT, List.of());
    }

    /**
     * Streams ranked ABOVE the given reference stream, in rank order
     * (highest first). Used so a Management Quota applicant can only pay to
     * "upgrade" into a stream better than the one they were naturally
     * eligible for - never sideways or down.
     *
     * A null / MANAGEMENT reference (no natural eligibility at all, i.e.
     * percentage <= 60) ranks below everything, so all four streams count
     * as "upper" options.
     */
    public List<Stream> upperStreamsFor(Stream referenceStream) {
        int refRank = referenceStream == null ? -1 : RANK_ORDER.indexOf(referenceStream);
        if (refRank < 0) {
            refRank = RANK_ORDER.size(); // MANAGEMENT or unranked -> everything is "upper"
        }
        return RANK_ORDER.subList(0, Math.min(refRank, RANK_ORDER.size()));
    }
}
