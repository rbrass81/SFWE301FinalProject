package org.example;

import java.time.LocalDate;
import java.util.List;

/** Front-end boundary: null filter values represent no restriction. */
public interface ScholarshipFrontEndService {
    List<Scholarship> searchScholarships(String name, LocalDate earliestDeadline,
                                         LocalDate latestDeadline, Integer minimumAward,
                                         Integer maximumAward);
}
