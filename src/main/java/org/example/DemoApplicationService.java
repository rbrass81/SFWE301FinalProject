package org.example;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

final class DemoApplicationService {
    record ApplicationSummary(String id, String scholarshipName, String status) {}

    // The demo service represents one student for the lifetime of the window.
    private final List<ApplicationSummary> submittedApplications = new ArrayList<>();

    String submit(String scholarshipName, String statement) {
        if (statement.isBlank()) {
            throw new IllegalArgumentException("Enter a personal statement before submitting.");
        }

        String id = "DEMO-" + UUID.randomUUID();
        submittedApplications.add(new ApplicationSummary(id, scholarshipName, "Submitted"));
        return id;
    }

    List<ApplicationSummary> listSubmittedApplications() {
        return List.copyOf(submittedApplications);
    }
}
