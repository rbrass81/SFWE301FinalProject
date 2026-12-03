package org.example;

import javafx.fxml.FXML;
import javafx.scene.control.TextField;
import javafx.scene.control.PasswordField;
import javafx.scene.control.Label;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.Node;
import javafx.stage.Stage;
import javafx.event.ActionEvent;
import java.io.IOException;
import javax.swing.SwingUtilities;

public class LoginController {

    @FXML
    private TextField usernameField;

    @FXML
    private PasswordField passwordField;

    @FXML
    private Label errorLabel;

    @FXML
    private void handleLogin(ActionEvent event) {

        String username = usernameField.getText();
        String password = passwordField.getText();

        // Check for empty fields
        if (username.isEmpty() || password.isEmpty()) {
            errorLabel.setText("Please fill in all fields.");
            return;
        }
        boolean loginSuccessful = UserDatabase.login(usernameField.getText(),passwordField.getText());

        if (loginSuccessful) {
            SwingUtilities.invokeLater(() -> {
                StudentFrontEndService service = new MockStudentFrontEndService();

                StudentProfile student = new StudentProfile(
                        username,
                        "Undeclared",
                        0.0
                );

                new StudentPortalFrame(service, student).setVisible(true);
            });

            Stage stage = (Stage) ((Node) event.getSource())
                    .getScene().getWindow();

            stage.hide();

        }
        else {
            errorLabel.setText("Incorrect username or password.");
        }
    }

    @FXML
    private void goToRegister(ActionEvent event) throws IOException {
        FXMLLoader loader = new FXMLLoader(
                getClass().getResource("/fxml/Registration.fxml")
        );

        Parent root = loader.load();

        Stage stage = (Stage) ((Node) event.getSource())
                .getScene().getWindow();

        stage.setScene(new Scene(root));
        stage.show();
    }
}
