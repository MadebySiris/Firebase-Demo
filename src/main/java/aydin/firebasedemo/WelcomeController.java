package aydin.firebasedemo;

import com.google.firebase.auth.FirebaseAuthException;
import com.google.firebase.auth.UserRecord;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;

import java.io.IOException;

public class WelcomeController {

    @FXML
    private TextField emailTextField;

    @FXML
    private PasswordField passwordField;

    @FXML
    private Button registerButton;

    @FXML
    private Button signInButton;

    @FXML
    private Label statusLabel;

    @FXML
    void handleRegister(ActionEvent event) {
        String email = emailTextField.getText().trim();
        String password = passwordField.getText().trim();

        if (email.isEmpty() || password.isEmpty()) {
            statusLabel.setText("Please enter both email and password");
            return;
        }

        if (password.length() < 6) {
            statusLabel.setText("Password must be at least 6 characters");
            return;
        }

        try {
            UserRecord.CreateRequest request = new UserRecord.CreateRequest()
                    .setEmail(email)
                    .setEmailVerified(false)
                    .setPassword(password)
                    .setDisabled(false);

            UserRecord userRecord = DemoApp.fauth.createUser(request);
            System.out.println("Successfully created new user with Firebase Uid: " + userRecord.getUid());
            statusLabel.setStyle("-fx-text-fill: green;");
            statusLabel.setText("Registration successful! Please sign in.");
            
            // Clear password field after successful registration
            passwordField.clear();

        } catch (FirebaseAuthException ex) {
            System.out.println("Error creating a new user in firebase: " + ex.getMessage());
            statusLabel.setStyle("-fx-text-fill: red;");
            statusLabel.setText("Registration failed: " + ex.getMessage());
        }
    }

    @FXML
    void handleSignIn(ActionEvent event) {
        String email = emailTextField.getText().trim();
        String password = passwordField.getText().trim();

        if (email.isEmpty() || password.isEmpty()) {
            statusLabel.setText("Please enter both email and password");
            return;
        }

        try {
            // Get user by email to verify they exist
            UserRecord userRecord = DemoApp.fauth.getUserByEmail(email);
            System.out.println("User found: " + userRecord.getUid());
            
            // Note: Firebase Admin SDK doesn't support password verification directly
            // In a production app, you would use Firebase Client SDK for authentication
            // For this demo, we'll just check if the user exists
            
            statusLabel.setStyle("-fx-text-fill: green;");
            statusLabel.setText("Sign in successful!");
            
            // Navigate to the data access screen (primary view)
            try {
                DemoApp.setRoot("primary");
            } catch (IOException e) {
                System.out.println("Error navigating to primary view: " + e.getMessage());
                statusLabel.setStyle("-fx-text-fill: red;");
                statusLabel.setText("Error loading data screen");
            }

        } catch (FirebaseAuthException ex) {
            System.out.println("Error signing in: " + ex.getMessage());
            statusLabel.setStyle("-fx-text-fill: red;");
            statusLabel.setText("Sign in failed: User not found");
        }
    }
}
