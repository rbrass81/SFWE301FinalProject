package org.example;

import javafx.geometry.Insets;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.layout.VBox;

public final class SubmitApplication {
    private static final String SCHOLARSHIP_NAME = "Engineering Scholarship";
    private final DemoApplicationService service;

    SubmitApplication(DemoApplicationService service) {
        this.service = service;
    }

    public Parent createView() {
        Label title = new Label(SCHOLARSHIP_NAME);
        Label demoNotice = new Label("Submission demo. Use sample information.");
        Label statementLabel = new Label("Personal statement (required)");
        TextArea statement = new TextArea();
        statementLabel.setLabelFor(statement);
        statement.setPrefRowCount(5);

        Button submit = new Button("Submit application");
        submit.setDefaultButton(true);
        submit.disableProperty().bind(statement.textProperty().map(String::isBlank));

        Label feedback = new Label();
        feedback.setWrapText(true);

        submit.setOnAction(event -> {
            String applicationId;
            try {
                applicationId = service.submit(SCHOLARSHIP_NAME, statement.getText());
            } catch (IllegalArgumentException exception) {
                feedback.setText(exception.getMessage());
                return;
            }

            statement.setEditable(false);
            submit.disableProperty().unbind();
            submit.setDisable(true);
            feedback.setText("Application submitted. Application ID: " + applicationId);
        });

        VBox form = new VBox(12, title, demoNotice, statementLabel, statement, submit, feedback);
        form.setPadding(new Insets(24));
        return form;
    }
}

