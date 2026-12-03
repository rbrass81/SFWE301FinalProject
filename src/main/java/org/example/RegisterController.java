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

public class RegisterController {
    @FXML
    private TextField registerEmailField;

    @FXML
    private PasswordField registerPasswordField, confirmPasswordField;

    @FXML
    private Label registerErrorLabel;

    @FXML
    private void handleRegistration(ActionEvent event) throws IOException {
        String username = registerEmailField.getText();
        String password = registerPasswordField.getText();
        String confirmation = confirmPasswordField.getText();

        if (username.isEmpty() || password.isEmpty()) {
            registerErrorLabel.setText("Please fill in all fields.");
            return;
        }

        if (!password.equals(confirmation)) {
            registerErrorLabel.setText("Please enter matching passwords.");
            return;
        }

        boolean registered = UserDatabase.register(
                registerEmailField.getText(),
                registerPasswordField.getText()
        );

        if (registered) {
            Parent root = FXMLLoader.load(
                    getClass().getResource("/fxml/RegistrationSuccess.fxml")
            );

            Stage stage = (Stage) ((Node) event.getSource())
                    .getScene().getWindow();

            stage.setScene(new Scene(root));
            stage.show();

        } else {
            registerErrorLabel.setText("Email already registered.");
        }
    }

    @FXML
    private void goToLogin(ActionEvent event) throws IOException {
        FXMLLoader loader = new FXMLLoader(
                getClass().getResource("/fxml/Login.fxml")
        );

        Parent root = loader.load();

        Stage stage = (Stage) ((Node) event.getSource())
                .getScene().getWindow();

        stage.setScene(new Scene(root));
        stage.show();
    }
}
