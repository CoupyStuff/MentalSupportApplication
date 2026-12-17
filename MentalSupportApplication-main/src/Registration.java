import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.file.*;
import java.util.List;
import java.util.Optional;

import java.util.Map;
import java.util.LinkedHashMap;
import java.util.HashSet;
import java.util.Set;

public class Registration {
    private Stage stage;
    private String TypeRegister; // Determining if the register for signing up admin or client

    //      CONSTRUCTOR
    public Registration(Stage stage, String Type) {
        this.stage = stage;
        this.TypeRegister = Type;
    }

    //      GENERATING AUTOMATIC ID
    private String generateID() throws IOException {
        Path path = Paths.get("src/data.csv");

        int highestID = 0;

        if (Files.exists(path)) {
            List<String> lines = Files .readAllLines(path);

            for (int i = 1; i < lines.size(); i++) {
                String[] values = lines.get(i).split(",");

                if (values.length > 0) {
                    String id = values[0].trim();

                    if (id.startsWith("A")) {
                        try {
                            int number = Integer.parseInt(id.substring(1));
                            highestID = Math.max(highestID, number);
                        } catch (NumberFormatException ignored) {}
                    }
                }
            }
        }
        return String.format("A%03d", highestID+1);
    }

    //      SAVING SECURITY QUESTIONS/ANSWERS
    private void saveSecurityAnswers(String userID, String[] questionIDs, String[] answers) throws IOException {
        Path path = Paths.get("src/valid_db.csv");

        boolean newFile = !Files.exists(path) || Files.size(path) == 0;

        try (BufferedWriter writer = Files.newBufferedWriter(
                path,
                StandardOpenOption.CREATE,
                StandardOpenOption.APPEND)) {

            if (newFile) {
                writer.write(
                        "User_ID,Question_ID_1,Answer_1," +
                                "Question_ID_2,Answer_2," +
                                "Question_ID_3,Answer_3"
                );
                writer.newLine();
            }

            String[] row = {
                    userID,
                    questionIDs[0], answers[0],
                    questionIDs[1], answers[1],
                    questionIDs[2], answers[2]
            };

            // Prevent records from joining together
            if (!newFile) {
                List<String> lines = Files.readAllLines(path);

                if (!lines.isEmpty()) {
                    byte[] content = Files.readAllBytes(path);

                    if (content.length > 0 &&
                            content[content.length - 1] != '\n' &&
                            content[content.length - 1] != '\r') {
                        writer.newLine();
                    }
                }
            }

            writer.write(String.join(",", row));
            writer.newLine();
        }
    }

    //      SAVING ACCOUNTS
    private String registerAccount(String username, String password) {
        Path path = Paths.get("src/data.csv");

        //      [CHECKING FOR DUPLICATE USERNAMES]
        try {
            if (Files.exists(path)) {
                List<String> lines = Files.readAllLines(path);

                for (int i = 1; i < lines.size(); i++) {
                    String[] values = lines.get(i).split(",");
                    if (values.length > 1 && values[1].trim().equalsIgnoreCase(username)) {
                        throw new IOException("Username already exist.");
                    }
                }
            }

            //      <GENERATING ID>
            String userID = generateID();

            //      <CREATING NEW ACCOUNT>
            String[] accountdata = {
                    userID, username,
                    password, TypeRegister
            };


            //      <SAVING TO CSV>
            boolean newFile = !Files.exists(path) || Files.size(path) == 0;

            try (BufferedWriter writer = Files.newBufferedWriter(
                    path,
                    StandardOpenOption.CREATE,
                    StandardOpenOption.APPEND)) {

                if (newFile) {
                    writer.write("ID,Username,Password,Profession");
                    writer.newLine();
                } else if (Files.size(path) > 0) {
                    // CHECK WHETHER THE FILE ENDS WITH A NEWLINE
                    byte[] content = Files.readAllBytes(path);

                    byte lastByte = content[content.length - 1];

                    if (lastByte != '\n' && lastByte != '\r') {
                        writer.newLine();
                    }
                }

                writer.write(String.join(",", accountdata));
                writer.newLine();

                return userID;
            }
            //System.out.println("Account registered successfully!");
        } catch (IOException e) {
            throw new RuntimeException(e.getMessage(), e);
        }
    }

    static boolean containsBracketCharacters(String password) {
        return password.chars().anyMatch(character -> "()[]{}<>".indexOf(character) >= 0);
    }

    //      LOADING QUESTIONS
    private Map<String, String>loadQuestions() {
        Map<String, String> questions = new LinkedHashMap<>();

        Path path = Paths.get("src/question.csv");

        try {
            List<String> lines = Files.readAllLines(path);

            for (int i = 1; i < lines.size(); i++) {
                String[] values = lines.get(i).split(",", 2);
                if (values.length == 2) {questions.put(values[0].trim(), values[1].trim());}
            }
        } catch (IOException e) {
            e.printStackTrace();
        }

        return questions;
    }

    //      DISPLAY SCREEN
    public void Show_Screen() {
        VBox Layout = new VBox(12);
        Layout.setPadding(new Insets(28));
        Layout.setMaxWidth(560);
        Layout.setStyle(
                "-fx-background-color: white;" +
                        "-fx-background-radius: 16;" +
                        "-fx-border-color: #E2E8F0;" +
                        "-fx-border-radius: 16;"
        );

        Label RegisterLabel = new Label("Register an account with us");
        RegisterLabel.setStyle("-fx-font-size: 23px; -fx-font-weight: bold; -fx-text-fill: #1E293B;");

        //      [INPUT FIELDS]
        //      <USERNAME FIELD>
        Label Username_lbL = new Label("Enter a username"); // Label
        TextField Username_Field = new TextField();            // Field
        Username_Field.setPrefHeight(38);

        //      <PASSWORD FIELD>
        Label Password_lbL = new Label("Enter Password"); // Label
        TextField Password_Field = new TextField();          // Field
        Password_Field.setPrefHeight(38);

        //      <CONFIRM PASSWORD FIELD>
        Label CONPassword_lbL = new Label("Confirm Password"); // Label
        TextField CONPassword_Field = new TextField();            // Field
        CONPassword_Field.setPrefHeight(38);

        //       LOADING QUESTIONS DROP DOWN MENU
        Map<String, String> questions = loadQuestions();

        //      [QUESTION 1]
        Label Q1Lbl = new Label("Choose security Question 1");
        ComboBox<String> Q1Combo = new ComboBox<>();
        Q1Combo.getItems().addAll(questions.values());
        Q1Combo.setPromptText("Select question");
        Q1Combo.setMaxWidth(Double.MAX_VALUE);
        Q1Combo.setPrefHeight(38);

        //      <ANSWER 1>
        TextField A1Field = new TextField();
        A1Field.setPromptText("Enter your answer");
        A1Field.setPrefHeight(38);

        //      [QUESTION 2]
        Label Q2Lbl = new Label("Choose security Question 2");
        ComboBox<String> Q2Combo = new ComboBox<>();
        Q2Combo.getItems().addAll(questions.values());
        Q2Combo.setPromptText("Select question");
        Q2Combo.setMaxWidth(Double.MAX_VALUE);
        Q2Combo.setPrefHeight(38);

        //      <ANSWER 2>
        TextField A2Field = new TextField();
        A2Field.setPromptText("Enter your answer");
        A2Field.setPrefHeight(38);

        //      [QUESTION 3]
        Label Q3Lbl = new Label("Choose security Question 2");
        ComboBox<String> Q3Combo = new ComboBox<>();
        Q3Combo.getItems().addAll(questions.values());
        Q3Combo.setPromptText("Select question");
        Q3Combo.setMaxWidth(Double.MAX_VALUE);
        Q3Combo.setPrefHeight(38);

        //      <ANSWER 3>
        TextField A3Field = new TextField();
        A3Field.setPromptText("Enter your answer");
        A3Field.setPrefHeight(38);

        //      REGISTER BUTTON
        Button Registerbtn = new Button("CREATE");
        Registerbtn.setStyle("-fx-background-color: #3478D4; -fx-text-fill: white; -fx-font-weight: bold; -fx-background-radius: 8; -fx-padding: 10 20;");
        Label StatusLabel = new Label();
        StatusLabel.setStyle("-fx-text-fill: #B42318;");

        Registerbtn.setOnAction(e -> {

            String username = Username_Field.getText().trim();
            String password = Password_Field.getText();
            String confirmPassword = CONPassword_Field.getText();

            // CHECK EMPTY ACCOUNT FIELDS
            if (username.isEmpty() ||
                    password.isEmpty() ||
                    confirmPassword.isEmpty()) {

                StatusLabel.setText("Please complete all fields.");
                return;
            }
            // MAKES SURE USERNAME IS BELOW 20 CHARACTERS
            if (username.length() >= 20) {
                StatusLabel.setText("Username must be below 20 characters.");
                return;
            }
            // MAKES SURE A PASSWORD IS BETWEEN 8 AND 15 LETTERS
            if (password.length() < 8 || password.length() > 15) {
                StatusLabel.setText("Password must be between 8 and 15 characters.");
                return;
            }

            if (containsBracketCharacters(password)) {
                StatusLabel.setText("Password cannot contain brackets.");
                return;
            }

            // MAKES SURE THE PASSWORD CONTAINS A CAPITAL LETTER
            if (!password.matches(".*[A-Z].*")) {
                StatusLabel.setText("Password must contain at least one capital letter.");
                return;
            }

            // MAKES SURE THE PASSWORD CONTAINS A NUMBER
            if (!password.matches(".*[0-9].*")) {
                StatusLabel.setText("Password must contain at least one number.");
                return;
            }

            if (!password.equals(confirmPassword)) {
                StatusLabel.setText("Passwords do not match!");
                return;
            }

            // GET SELECTED QUESTIONS
            String[] selectedQuestions = {
                    Q1Combo.getValue(),
                    Q2Combo.getValue(),
                    Q3Combo.getValue()
            };

            String[] answers = {
                    A1Field.getText().trim(),
                    A2Field.getText().trim(),
                    A3Field.getText().trim()
            };

            // CHECK THAT AT LEAST ONE QUESTION IS SELECTED
            if (selectedQuestions[0] == null && selectedQuestions[1] == null && selectedQuestions[2] == null) {
                StatusLabel.setText("Select at least one security question.");
                return;
            }

            // CHECK THAT SELECTED QUESTIONS HAVE ANSWERS
            for (int i = 0; i < 3; i++) {
                if (selectedQuestions[i] != null && answers[i].isEmpty()) {
                    StatusLabel.setText("Please answer all selected questions.");
                    return;
                }
            }

            // CHECK FOR DUPLICATE QUESTIONS
            Set<String> uniqueQuestions = new HashSet<>();

            for (String question : selectedQuestions) {
                if (question != null && !uniqueQuestions.add(question)) {
                    StatusLabel.setText("You cannot select the same question twice.");
                    return;
                }
            }

            try {
                String[] questionIDs = new String[3];

                for (int i = 0; i < 3; i++) {
                    questionIDs[i] = "";

                    if (selectedQuestions[i] != null) {

                        for (Map.Entry<String, String> entry : questions.entrySet()) {

                            if (entry.getValue().equals(selectedQuestions[i])) {
                                questionIDs[i] = entry.getKey();
                                break;
                            }
                        }
                    }
                }

                // CREATE ACCOUNT AND GENERATE ID
                String userID = registerAccount(username, password);

                // SAVE SECURITY QUESTIONS AND ANSWERS
                saveSecurityAnswers(userID, questionIDs, answers);

                // RETURN TO MAIN PAGE
                Main main = new Main();
                main.Show_HomePage(stage);

                Username_Field.clear();
                Password_Field.clear();
                CONPassword_Field.clear();

                Q1Combo.setValue(null);
                Q2Combo.setValue(null);
                Q3Combo.setValue(null);

                A1Field.clear();
                A2Field.clear();
                A3Field.clear();

            } catch (Exception ex) {
                StatusLabel.setText(ex.getMessage());
            }
        });

        //      [ADDING ELEMENTS]
        Layout.getChildren().addAll(
                RegisterLabel,
                Username_lbL, Username_Field,
                Password_lbL, Password_Field,
                CONPassword_lbL, CONPassword_Field,
                Q1Lbl, Q1Combo, A1Field,
                Q2Lbl, Q2Combo, A2Field,
                Q3Lbl, Q3Combo, A3Field,
                Registerbtn,
                StatusLabel
        );                                                     // Adding all UI elements
        StackPane registrationContent = new StackPane(Layout);
        registrationContent.setPadding(new Insets(24));
        registrationContent.setStyle("-fx-background-color: #F4F7FB; -fx-font-family: 'Segoe UI'; -fx-font-size: 13px;");

        ScrollPane registrationScroll = new ScrollPane(registrationContent);
        registrationScroll.setFitToWidth(true);
        registrationScroll.setStyle("-fx-background: #F4F7FB; -fx-background-color: #F4F7FB; -fx-border-color: transparent;");

        Scene RegisterScene = new Scene(registrationScroll, 800, 650);

        stage.setScene(RegisterScene);
    }
}
