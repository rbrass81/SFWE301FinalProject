package org.example;

import java.time.LocalDate;
import java.util.List;
import java.util.Locale;

/** Canned test data and simulated system responses; no actual back end is required. */
public class MockScholarshipFrontEndService implements ScholarshipFrontEndService {
    private final List<Scholarship> scholarships = List.of(
            new Scholarship("Engineering Excellence Scholarship",
                    "Supports outstanding undergraduate engineering students.",
                    "Engineering major; minimum GPA 3.50.", 5000, LocalDate.of(2027, 2, 15)),
            new Scholarship("Women in Engineering Scholarship",
                    "Supports women pursuing undergraduate engineering degrees.",
                    "Engineering major; minimum GPA 3.00; essay required.", 3000, LocalDate.of(2027, 3, 1)),
            new Scholarship("Computer Science Innovation Scholarship",
                    "Recognizes innovation in computer science and software projects.",
                    "Computer science or engineering major; project portfolio required.", 2500, LocalDate.of(2027, 3, 15)),
            new Scholarship("Community Leadership Scholarship",
                    "Recognizes community service and leadership experience.",
                    "Undergraduate student; documented volunteer or leadership experience.", 1000, LocalDate.of(2027, 4, 1)),
            new Scholarship("STEM Research Scholarship",
                    "Supports undergraduate students participating in STEM research.",
                    "STEM major; faculty research mentor required.", 7500, LocalDate.of(2027, 4, 15)),
            new Scholarship("First Generation Student Scholarship",
                    "Provides support to first-generation college students.",
                    "First-generation undergraduate student; financial need.", 2000, LocalDate.of(2027, 5, 1))
    );

    @Override
    public List<Scholarship> searchScholarships(String name, LocalDate earliestDeadline,
                                                LocalDate latestDeadline, Integer minimumAward,
                                                Integer maximumAward) {
        String query = name == null ? "" : name.trim().toLowerCase(Locale.ROOT);

        // Requirement 3: Find scholarships by name (case-insensitive partial match).
        // Requirement 4: Apply inclusive deadline and award filters together.
        return scholarships.stream()
                .filter(s -> s.name().toLowerCase(Locale.ROOT).contains(query))
                .filter(s -> earliestDeadline == null || !s.applicationDeadline().isBefore(earliestDeadline))
                .filter(s -> latestDeadline == null || !s.applicationDeadline().isAfter(latestDeadline))
                .filter(s -> minimumAward == null || s.awardAmount() >= minimumAward)
                .filter(s -> maximumAward == null || s.awardAmount() <= maximumAward)
                .toList();
    }
}
