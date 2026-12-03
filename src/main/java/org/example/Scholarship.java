package org.example;

import java.time.LocalDate;
import java.util.Objects;

/** Data returned by the scholarship service for Requirements 3-5. */
public record Scholarship(String name, String description, String eligibilityCriteria,
                          int awardAmount, LocalDate applicationDeadline) {
    public Scholarship {
        Objects.requireNonNull(name);
        Objects.requireNonNull(description);
        Objects.requireNonNull(eligibilityCriteria);
        Objects.requireNonNull(applicationDeadline);
        if (awardAmount < 0) throw new IllegalArgumentException("Award cannot be negative.");
    }
}
