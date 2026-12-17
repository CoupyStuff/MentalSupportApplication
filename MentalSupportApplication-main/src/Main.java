import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.file.*;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class Main extends Application {
    // Helper method to read vertical "Key, Value" CSVs into a Map
    public static Map<String, String> readKeyValueCsv(String fileName, String username, String password) {
        Path path = Paths.get(fileName);

        try {
            List<String> lines = Files.readAllLines(path);

            if (lines.size() < 2) return null;

            String[] headers = lines.get(0).split(",");

            // LOOP THROUGH EVERY ACCOUNT
            for (int row = 1; row < lines.size(); row++) {
                String[] values = lines.get(row).split(",");
                Map<String, String> data = new HashMap<>();

                for (int i = 0; i < headers.length && i < values.length; i++) {
                    data.put(headers[i].trim(), values[i].trim());
                }

                // CHECK USERNAME AND PASSWORD
                if (username.equals(data.get("Username")) &&
                        password.equals(data.get("Password"))) {
                    return data;
                }
            }

        } catch (IOException e) {
            e.printStackTrace();
        }

        return null;
    }

    //      FIND SECURITY ANSWERS USING USER ID
    public static Map<String, String> findAnswers(String fileName, String userId) {
        Path path = Paths.get(fileName);

        try {
            List<String> lines = Files.readAllLines(path);

            if (lines.size() < 2) return null;

            String[] headers = lines.get(0).split(",");

            for (int row = 1; row < lines.size(); row++) {
                String[] values = lines.get(row).split(",");
                Map<String, String> data = new HashMap<>();

                for (int i = 0; i < headers.length && i < values.length; i++) {
                    data.put(headers[i].trim(), values[i].trim());
                }

                if (userId.equals(data.get("User_ID"))) {
                    return data;
                }
            }

        } catch (IOException e) {
            e.printStackTrace();
        }

        return null;
    }

    public static void saveToCsv(String fileName, String[] rowData) {
        Path path = Paths.get(fileName);
        String line = String.join(",", rowData);

        try (BufferedWriter writer = Files.newBufferedWriter(
                path,
                StandardOpenOption.CREATE,
                StandardOpenOption.APPEND)) {
            writer.write(line);
            writer.newLine();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    //      FINDING QUESTIONS TEXT
    public static String findQuestion(String fileName, String questionID) {
        Path path = Paths.get(fileName);

        try {
            List<String> lines = Files.readAllLines(path);

            for (int i = 1; i < lines.size(); i++) {
                String[] values = lines.get(i).split(",", 2);

                if (values.length == 2 && values[0].trim().equals(questionID)) {
                    return values[1].trim();
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
        return null;
    }


    @Override
    public void start(Stage stage) {
        stage.setTitle("Account Login");

        //      LOGIN SCREEN
        VBox loginLayout = new VBox(12);
        loginLayout.setPadding(new Insets(30));
        loginLayout.setMaxWidth(420);
        loginLayout.setStyle(
                "-fx-background-color: white;" +
                        "-fx-background-radius: 16;" +
                        "-fx-border-color: #E2E8F0;" +
                        "-fx-border-radius: 16;"
        );

        Label headingLabel = new Label("Welcome to MyForum");
        headingLabel.setStyle("-fx-font-size: 24px; -fx-font-weight: bold; -fx-text-fill: #1E293B;");
        Label subtitleLabel = new Label("Sign in to connect with the community");
        subtitleLabel.setStyle("-fx-text-fill: #64748B;");

        Label userLabel = new Label("Username:");
        TextField userField = new TextField();
        userField.setPromptText("Enter your username");
        userField.setPrefHeight(40);

        Label passLabel = new Label("Password:");
        PasswordField passField = new PasswordField();
        passField.setPromptText("Enter your password");
        passField.setPrefHeight(40);

        Button loginBtn = new Button("Login");
        Button registerBTN = new Button("Register");
        Label statusLabel = new Label();
        Button logoutBTN = new Button("Log Out");

        loginBtn.setStyle("-fx-background-color: #3478D4; -fx-text-fill: white; -fx-font-weight: bold; -fx-background-radius: 8; -fx-padding: 10 18;");
        registerBTN.setStyle("-fx-background-color: #F8FAFC; -fx-text-fill: #334155; -fx-border-color: #CBD5E1; -fx-border-radius: 8; -fx-background-radius: 8; -fx-padding: 10 18;");
        logoutBTN.setStyle("-fx-background-color: transparent; -fx-text-fill: #64748B; -fx-padding: 8 12;");
        statusLabel.setStyle("-fx-text-fill: #B42318;");
        HBox actionButtons = new HBox(10, loginBtn, registerBTN, logoutBTN);
        actionButtons.setAlignment(javafx.geometry.Pos.CENTER_LEFT);
        loginLayout.getChildren().addAll(headingLabel, subtitleLabel, userLabel, userField, passLabel, passField, actionButtons, statusLabel);

        StackPane loginRoot = new StackPane(loginLayout);
        loginRoot.setPadding(new Insets(24));
        loginRoot.setStyle("-fx-background-color: #F4F7FB; -fx-font-family: 'Segoe UI'; -fx-font-size: 13px;");
        Scene loginScene = new Scene(loginRoot, 800, 500);

        //      LOGIN BUTTON LOGIC
        loginBtn.setOnAction(e -> {
            Map<String, String> userData = readKeyValueCsv("src/data.csv", userField.getText(), passField.getText());

            if (userData != null) {
                String savedUser = userData.get("Username");
                String userId = userData.get("ID");
                String profession = userData.get("Profession");

                // Move to security questions screen
                showSecurityQuestions(stage, userId, profession, savedUser);
            } else {
                statusLabel.setText("Invalid username or password.");
            }
        });

        //      REGISTER BUTTON
        registerBTN.setOnAction(e -> {
            Registration RegisterSCRN = new Registration(stage, "Client");
            RegisterSCRN.Show_Screen();
        });

        stage.setScene(loginScene);
        stage.show();

        // LOG OUT BUTTON
        logoutBTN.setOnAction(e -> {
            stage.close();
        });
    }

    //      SECURITY QUESTIONS SCREEN
    private void showSecurityQuestions(Stage stage, String userId, String profession, String username) {
        VBox questionLayout = new VBox(10);
        questionLayout.setPadding(new Insets(28));
        questionLayout.setMaxWidth(600);
        questionLayout.setStyle(
                "-fx-background-color: white;" +
                        "-fx-background-radius: 16;" +
                        "-fx-border-color: #E2E8F0;" +
                        "-fx-border-radius: 16;"
        );

        StackPane questionRoot = new StackPane(questionLayout);
        questionRoot.setPadding(new Insets(24));
        questionRoot.setStyle("-fx-background-color: #F4F7FB; -fx-font-family: 'Segoe UI'; -fx-font-size: 13px;");

        Label welcomeLabel = new Label("Welcome! ID: " + userId + " (" + profession + ")");
        welcomeLabel.setStyle("-fx-font-size: 20px; -fx-font-weight: bold; -fx-text-fill: #1E293B;");

        // LOADS THE USER'S SECURITY ANSWERS
        Map<String, String> answerData = findAnswers("src/valid_db.csv", userId);

        if (answerData == null) {
            Label missingAnswersLabel = new Label("No security questions found for this account.");
            missingAnswersLabel.setWrapText(true);
            questionLayout.getChildren().add(missingAnswersLabel);
            stage.setScene(new Scene(questionRoot, 800, 500));
            return;
        }

        // STORE QUESTION IDs
        String[] questionIDs = {
                answerData.get("Question_ID_1"),
                answerData.get("Question_ID_2"),
                answerData.get("Question_ID_3")
        };

        // STORE CORRECT ANSWERS
        String[] correctAnswers = {
                answerData.get("Answer_1"),
                answerData.get("Answer_2"),
                answerData.get("Answer_3")
        };

        // STORE USER INPUT FIELDS
        TextField[] answerFields = new TextField[3];
        questionLayout.getChildren().add(welcomeLabel);

        // DISPLAY ONLY THE QUESTIONS SELECTED BY THE USER
        for (int i = 0; i < 3; i++) {

            if (questionIDs[i] != null && !questionIDs[i].trim().isEmpty()) {
                // FIND QUESTION TEXT USING ITS ID
                String questionText = findQuestion(
                        "src/question.csv",
                        questionIDs[i]
                );

                if (questionText == null) {
                    questionLayout.getChildren().add(new Label("Question could not be found: " + questionIDs[i]));
                    continue;
                }

                Label questionLabel = new Label(questionText);
                questionLabel.setWrapText(true);
                questionLabel.setStyle("-fx-font-weight: bold; -fx-text-fill: #334155;");
                TextField answerField = new TextField();
                answerField.setPromptText("Enter your answer");
                answerField.setPrefHeight(38);

                answerFields[i] = answerField;
                questionLayout.getChildren().addAll(questionLabel, answerField);
            }
        }

        // VERIFY BUTTON
        Button verifyBtn = new Button("VERIFY");
        verifyBtn.setStyle("-fx-background-color: #3478D4; -fx-text-fill: white; -fx-font-weight: bold; -fx-background-radius: 8; -fx-padding: 10 20;");
        Label resultLabel = new Label();
        resultLabel.setStyle("-fx-text-fill: #B42318;");

        verifyBtn.setOnAction(e -> {

            boolean allCorrect = true;

            for (int i = 0; i < 3; i++) {

                // IGNORE QUESTIONS THAT WERE NOT SELECTED
                if (questionIDs[i] == null ||
                        questionIDs[i].trim().isEmpty()) {
                    continue;
                }

                // CHECK ANSWERS
                if (answerFields[i] == null || correctAnswers[i] == null || !answerFields[i].getText().trim().equalsIgnoreCase(correctAnswers[i].trim())) {
                    allCorrect = false;
                    break;
                }
            }

            if (allCorrect) {
                ForumScreen forum = new ForumScreen(stage, userId, username, profession);
                forum.Show_Forum();
            } else {
                resultLabel.setText("One or more answers are incorrect.");
            }
        });

        questionLayout.getChildren().addAll(
                verifyBtn,
                resultLabel
        );

        Scene questionScene = new Scene(questionRoot, 800, 500);
        stage.setScene(questionScene);
    }
    public void Show_HomePage(Stage stage) {start(stage);}
    public static void main(String[] args) {
        launch(args);
    }
}

