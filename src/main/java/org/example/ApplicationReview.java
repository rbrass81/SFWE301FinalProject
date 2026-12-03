package org.example;

import javafx.geometry.Insets;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;

final class ApplicationReview {
    private final DemoReviewService service;

    ApplicationReview(DemoReviewService service) {
        this.service = service;
    }

    Parent createView() {
        var application = service.getAssignedApplication();
        Label title = new Label(application.scholarshipName());
        Label applicationId = new Label("Application ID: " + application.id());
        Label statementLabel = new Label("Personal statement");
        Label statement = new Label(application.statement());
        statement.setWrapText(true);

        Label scoreLabel = new Label("Score (0 to 100)");
        TextField score = new TextField();
        scoreLabel.setLabelFor(score);

        Label commentsLabel = new Label("Comments");
        TextArea comments = new TextArea();
        comments.setPrefRowCount(4);
        commentsLabel.setLabelFor(comments);

        service.findSavedReview().ifPresent(review -> {
            score.setText(Integer.toString(review.score()));
            comments.setText(review.comments());
        });

        Label feedback = new Label();
        feedback.setWrapText(true);
        score.textProperty().addListener(observable -> feedback.setText(""));
        comments.textProperty().addListener(observable -> feedback.setText(""));

        Button save = new Button("Save review");
        save.setOnAction(event -> {
            try {
                int enteredScore = Integer.parseInt(score.getText().strip());
                service.saveReview(application.id(), enteredScore, comments.getText());
                feedback.setText("Review saved.");
            } catch (NumberFormatException exception) {
                feedback.setText("Enter a whole-number score from 0 to 100.");
            } catch (IllegalArgumentException exception) {
                feedback.setText(exception.getMessage());
            }
        });

        VBox view = new VBox(10, title, applicationId, statementLabel, statement,
                scoreLabel, score, commentsLabel, comments, save, feedback);
        view.setPadding(new Insets(24));
        return view;
    }
}
