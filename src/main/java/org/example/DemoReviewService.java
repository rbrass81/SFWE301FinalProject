package org.example;

import java.util.Optional;

final class DemoReviewService {
    record AssignedApplication(String id, String scholarshipName, String statement) {}
    record Review(int score, String comments) {}

    private final AssignedApplication assignment = new AssignedApplication(
            "DEMO-REVIEW-001",
            "Engineering Scholarship",
            "I plan to study civil engineering and design accessible public infrastructure.");
    private Review savedReview;

    // This demo session represents one reviewer with one assigned sample application.
    AssignedApplication getAssignedApplication() {
        return assignment;
    }

    Optional<Review> findSavedReview() {
        return Optional.ofNullable(savedReview);
    }

    void saveReview(String applicationId, int score, String comments) {
        if (!assignment.id().equals(applicationId)) {
            throw new IllegalArgumentException("This application is not assigned to you.");
        }
        if (score < 0 || score > 100) {
            throw new IllegalArgumentException("Enter a whole-number score from 0 to 100.");
        }

        savedReview = new Review(score, comments);
    }
}
