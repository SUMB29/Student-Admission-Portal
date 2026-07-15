package com.stream.allocation.service;

import com.stream.allocation.model.Stream;
import org.springframework.stereotype.Component;

import java.util.EnumSet;
import java.util.List;
import java.util.Set;

/**
 * Pure rule engine for the percentage cascade described in the spec.
 * Management Quota is always available as an opt-out fallback in every band -
 * a student who doesn't want any of the streams they're offered can always
 * fall back to Management Quota instead of being forced into a lower stream.
 *
 *  > 90  -> primary CS,          fallback [BIOSCIENCE, COMMERCE, ARTS, MANAGEMENT]
 *  > 80  -> primary BIOSCIENCE,  fallback [COMMERCE, ARTS, MANAGEMENT]
 *  > 70  -> primary COMMERCE,    fallback [ARTS, MANAGEMENT]
 *  > 60  -> primary ARTS,        fallback [MANAGEMENT]
 * <= 60  -> primary MANAGEMENT,  fallback [] (forced, no choice - not eligible for any stream at all)
 */
@Component
public class StreamEligibilityCalculator {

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
            return new Window(Stream.CS,
                    List.of(Stream.BIOSCIENCE, Stream.COMMERCE, Stream.ARTS, Stream.MANAGEMENT));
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
}
