import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.file.*;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Optional;

public class ForumScreen {

    private Stage stage;
    private String username;
    private String userID;
    private String profession;

    private VBox postsContainer;

    public ForumScreen(Stage stage, String userID, String username, String profession) {
        this.stage = stage;
        this.userID = userID;
        this.username = username;
        this.profession = profession;
    }

    //      CHECKING MODERATOR PERMISSIONS
    private boolean isModerator() {
        return "Moderator".equalsIgnoreCase(profession);
    }

    //      CHECKING IF POST IS HIDDEN
    private boolean isPostHiiden(String postID) {
        Path path = Paths.get("");
        return false;
    }

    //      SAVING COMMUNITY NOTE
    private void saveCommunityNote(String postID, String note) {
        if (!isModerator()) {return;}
        Path path = Paths.get("src/community_notes.csv");

        try {
            boolean newFile = Files.notExists(path) || Files.size(path) == 0;

            try (BufferedWriter writer = Files.newBufferedWriter(path, StandardOpenOption.CREATE, StandardOpenOption.APPEND)) {
                if (newFile) {
                    writer.write("PostID,Moderator,Note");
                    writer.newLine();
                }

                // CLEAN NOTE
                note = note.replace(",", ";")
                        .replace("\n", " ")
                        .replace("\r", " ");

                String line = postID + "," +
                        username + "," +
                        note;

                writer.write(line);
                writer.newLine();
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    //      LOAD COMMUNITY NOTES
    private VBox loadCommunityNotes(String postID) {
        VBox notesContainer = new VBox(8);
        Path path = Paths.get("src/community_notes.csv");

        if (Files.notExists(path)) {
            return notesContainer;
        }

        try {
            List<String> lines = Files.readAllLines(path);

            for (int i = 1; i < lines.size(); i++) {
                String[] parts = lines.get(i).split(",", 3);

                if (parts.length == 3 && parts[0].trim().equals(postID)) {
                    VBox noteBox = new VBox(5);

                    noteBox.setPadding(new Insets(10));

                    noteBox.setStyle(
                            "-fx-background-color: #e8f1ff;" +
                                    "-fx-background-radius: 8;" +
                                    "-fx-border-color: #3478D4;" +
                                    "-fx-border-radius: 8;"
                    );

                    Label heading = new Label("Community Note - Moderator: " + parts[1].trim());
                    heading.setStyle("-fx-font-weight: bold;" + "-fx-text-fill: #3478D4;");
                    Label noteLabel = new Label(parts[2].trim());

                    noteLabel.setWrapText(true);

                    noteBox.getChildren().addAll(
                            heading,
                            noteLabel
                    );

                    notesContainer.getChildren().add(noteBox);
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
        }

        return notesContainer;
    }

    //      DISPLAY FORUM
    public void Show_Forum() {
        VBox forumLayout = new VBox(15);
        forumLayout.setPadding(new Insets(20));

        // Forum title
        Label titleLabel = new Label("MyForum");
        titleLabel.setStyle("-fx-font-size: 26px;" + "-fx-font-weight: bold;");

        Label welcomeLabel = new Label("Welcome, " + username + "!");

        // CREATE POST BUTTON
        Button createPostBtn = new Button("+ Create Post");

        createPostBtn.setStyle(
                "-fx-background-color: #3478D4;" +
                        "-fx-text-fill: white;" +
                        "-fx-font-weight: bold;"
        );

        createPostBtn.setOnAction(e -> showCreatePost());

        // LOG OUT BUTTON
        Button logoutBtn = new Button("Log Out");

        logoutBtn.setStyle( "-fx-background-color: #3478D4;" +
                "-fx-text-fill: white;" +
                "-fx-font-weight: bold;"
        );

        logoutBtn.setOnAction(e -> {
            Main main = new Main();
            main.Show_HomePage(stage);
        });

        // Top right layout
        HBox topBar = new HBox(10);
        topBar.setAlignment(Pos.CENTER_LEFT);

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        topBar.getChildren().addAll(
                titleLabel,
                spacer,
                createPostBtn,
                logoutBtn
        );

        // Posts heading
        Label postsHeading = new Label("Recent Posts");

        postsHeading.setStyle(
                "-fx-font-size: 18px;" +
                        "-fx-font-weight: bold;"
        );

        // Container for posts
        postsContainer = new VBox(15);

        loadPosts();

        // Scroll pane
        ScrollPane scrollPane = new ScrollPane(postsContainer);

        scrollPane.setFitToWidth(true);
        scrollPane.setPrefHeight(400);

        forumLayout.getChildren().addAll(
                topBar,
                welcomeLabel,
                postsHeading,
                scrollPane
        );

        Scene forumScene = new Scene(forumLayout, 800, 500);

        stage.setScene(forumScene);
    }

    //      LOAD POSTS FROM CSV
    private void loadPosts() {
        postsContainer.getChildren().clear();
        Path path = Paths.get("src/post.csv");

        try {
            List<String> lines = Files.readAllLines(path);

            for (int i = 1; i < lines.size(); i++) {
                String[] parts = lines.get(i).split(",", 7);

                if (parts.length == 7) {
                    String postID = parts[0].trim();
                    String postUserId = parts[1].trim();
                    String postUsername = parts[2].trim();
                    String category = parts[3].trim();
                    String title = parts[4].trim();
                    String post = parts[5].trim();
                    String time = parts[6].trim();

                    // Individual post layout
                    VBox postBox = new VBox(8);
                    postBox.setPadding(new Insets(15));
                    postBox.setStyle(
                            "-fx-background-color: #eeeeee;" +
                                    "-fx-background-radius: 10;"
                    );

                    // Category
                    Label categoryLabel = new Label(category);

                    categoryLabel.setStyle(
                            "-fx-font-size: 11px;" +
                                    "-fx-text-fill: #3478D4;" +
                                    "-fx-font-weight: bold;"
                    );

                    // Post title (main heading)
                    Label titleLabel = new Label(title);

                    titleLabel.setStyle(
                            "-fx-font-size: 20px;" +
                                    "-fx-font-weight: bold;"
                    );

                    titleLabel.setWrapText(true);

                    // Username
                    Label usernameLabel = new Label("Posted by " + postUsername);
                    usernameLabel.setStyle("-fx-font-size: 12px;"+"-fx-text-fill: grey;");

                    // Post preview
                    String preview;
                    if (post.length() > 150) {
                        preview = post.substring(0, 150) + "...";
                    } else {
                        preview = post;
                    }
                    Label postLabel = new Label(preview);
                    postLabel.setWrapText(true);

                    //      FIRST COMMENT PREVIEW
                    String firstComment = getFirstComment(postID);

                    //      COMMUNITY NOTES PREVIEW
                    VBox communityNotesPreview = loadCommunityNotes(postID);

                    Label commentPreview;
                    if (firstComment != null) {
                        commentPreview = new Label("💬 " + firstComment);
                    } else {
                        commentPreview = new Label("💬 No comments yet.");
                    }

                    commentPreview.setWrapText(true);
                    commentPreview.setStyle(
                            "-fx-font-size: 12px;" +
                            "-fx-text-fill: #666666;" +
                            "-fx-padding: 5 0 0 0;"
                    );

                    // Time
                    Label timeLabel = new Label("Posted at: " + time);

                    timeLabel.setStyle(
                            "-fx-font-size: 11px;" +
                            "-fx-text-fill: grey;"
                    );

                    // Add everything to post
                    postBox.getChildren().addAll(
                            categoryLabel,
                            titleLabel,
                            usernameLabel,
                            postLabel,
                            communityNotesPreview,
                            commentPreview,
                            timeLabel
                    );

                    // Make post clickable
                    postBox.setOnMouseClicked(e -> {

                        showFullPost(
                                postID,
                                postUsername,
                                category,
                                title,
                                post,
                                time
                        );

                    });

                    // Change cursor to indicate clickable post
                    postBox.setStyle(
                            "-fx-background-color: #eeeeee;" +
                            "-fx-background-radius: 10;" +
                            "-fx-cursor: hand;"
                    );

                    postsContainer.getChildren().add(postBox);
                }
            }

        } catch (IOException e) {
            postsContainer.getChildren().add(new Label("Could not load posts."));

            e.printStackTrace();
        }
    }

    //      LOAD COMMENTS
    private VBox loadComments(String postID) {
        VBox commentsContainer = new VBox(10);
        Path path = Paths.get("src/comment.csv");

        if (Files.notExists(path)) {return commentsContainer;}

        try {
            List<String> lines = Files.readAllLines(path);

            for (int i = 1; i < lines.size(); i++) {
                String[] parts = lines.get(i).split(",", 6);

                if (parts.length == 6) {
                    String commentID = parts[0].trim();
                    String commentPostID = parts[1].trim();
                    String commentUserID = parts[2].trim();
                    String commentUsername = parts[3].trim();
                    String comment = parts[4].trim();
                    String time = parts[5].trim();

                    // Match comments to the correct post
                    if (commentPostID.equalsIgnoreCase(postID.trim())) {
                        VBox commentBox = new VBox(5);
                        commentBox.setPadding(new Insets(10));

                        commentBox.setStyle("-fx-background-color: #f4f4f4;" + "-fx-background-radius: 8;");

                        Label usernameLabel = new Label(commentUsername);
                        usernameLabel.setStyle("-fx-font-weight: bold;");

                        Label commentLabel = new Label(comment);
                        commentLabel.setWrapText(true);
                        Label timeLabel = new Label("Posted at: " + time);

                        timeLabel.setStyle(
                                "-fx-font-size: 11px;" +
                                        "-fx-text-fill: grey;"
                        );

                        commentBox.getChildren().addAll(
                                usernameLabel,
                                commentLabel,
                                timeLabel
                        );

                        commentsContainer.getChildren().add(commentBox);
                    }
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
        return commentsContainer;
    }

    //      PREVIEW COMMENT FOR PREVIEW POST
    private String getFirstComment(String postID) {
        Path path = Paths.get("src/comment.csv");
        if (Files.notExists(path)) {return null;}

        try {
            List<String> lines = Files.readAllLines(path);

            for (int i = 1; i < lines.size(); i++) {
                String[] parts = lines.get(i).split(",", 6);

                if (parts.length == 6) {
                    String commentPostID = parts[1].trim();

                    if (commentPostID.equalsIgnoreCase(postID.trim())) {
                        String commentUsername = parts[3].trim();
                        String comment = parts[4].trim();

                        // Limit comment preview to 100 characters
                        String preview;
                        if (comment.length() > 100) {
                            preview = comment.substring(0, 100) + "...";
                        } else {
                            preview = comment;
                        }

                        return commentUsername + ": " + preview;
                    }
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
        }

        return null;
    }

    //      GENERATING UNIQUE POST ID
    private String generatePostID() {
        Path path = Paths.get("src/post.csv");
        int nextID = 1;

        try {
            if (Files.exists(path)) {
                List<String> lines = Files.readAllLines(path);

                for (int i = 1; i < lines.size(); i++) {
                    String[] parts = lines.get(i).split(",", 2);

                    if (parts.length > 0 && parts[0].trim().startsWith("P")) {
                        int currentID = Integer.parseInt(
                                parts[0].trim().substring(1)
                        );
                        if (currentID >= nextID) {
                            nextID = currentID + 1;
                        }
                    }
                }
            }
        } catch (IOException | NumberFormatException e) {
            e.printStackTrace();
        }

        return String.format("P%03d", nextID);
    }

    //      GENERATING UNIQUE ID FOR COMMENTS
    private String generateCommentID() {
        Path path = Paths.get("src/comment.csv");
        int nextID = 1;

        try {
            if (Files.exists(path)) {
                List<String> lines = Files.readAllLines(path);
                for (int i = 1; i < lines.size(); i++) {

                    String[] parts = lines.get(i).split(",", 2);

                    if (parts.length > 0 &&
                            parts[0].trim().startsWith("C")) {
                        int currentID = Integer.parseInt(
                                parts[0].trim().substring(1)
                        );
                        if (currentID >= nextID) {
                            nextID = currentID + 1;
                        }
                    }
                }
            }
        } catch (IOException | NumberFormatException e) {
            e.printStackTrace();
        }
        return String.format("C%03d", nextID);
    }

    //      CREATE POST FORM
    private void showCreatePost() {
        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle("Create a Post");
        dialog.setHeaderText("Share something with the community!");

        //      [CATEGORY]
        Label categoryLabel = new Label("Select a category:");
        ComboBox<String> categoryBox = new ComboBox<>();
        categoryBox.getItems().addAll(
                "Anxiety & Panic",
                "Depression & Low Mood",
                "Trauma & PTSD",
                "Neurodivergence",
                "OCD & Intrusive Thoughts",
                "Bipolar & Mood Swings",
                "Eating & Body Image",
                "Addiction & Sobriety",
                "Grief & Loss",
                "Work, Study & Burnout",
                "Relationships & Family",
                "Chronic Illness & Pain",
                "Parenting & Caregiving",
                "LGBTQ+ & Identity",
                "Small Wins & Milestones",
                "Coping Tools & Routines",
                "Therapy & Medication Chat",
                "Creative Outlets & Distractions"
        );
        categoryBox.setPromptText("Choose a category");

        //      [POST: TITLE]
        Label titleLabel = new Label("Enter a title:");
        TextField titleField = new TextField();
        titleField.setPromptText("Give your post a title");

        // Post text area
        Label postLabel = new Label("Write your post:");
        TextArea postField = new TextArea();

        postField.setPromptText("What's on your mind?");
        postField.setWrapText(true);
        postField.setPrefRowCount(5);

        // Form layout
        VBox formLayout = new VBox(10);
        formLayout.setPadding(new Insets(15));
        formLayout.getChildren().addAll(
                categoryLabel,
                categoryBox,
                titleLabel,
                titleField,
                postLabel,
                postField
        );

        dialog.getDialogPane().setContent(formLayout);

        // Dialog buttons
        ButtonType publishButton = new ButtonType(
                "Publish",
                ButtonBar.ButtonData.OK_DONE
        );

        ButtonType cancelButton = new ButtonType(
                "Cancel",
                ButtonBar.ButtonData.CANCEL_CLOSE
        );

        dialog.getDialogPane().getButtonTypes().addAll(
                publishButton,
                cancelButton
        );

        Optional<ButtonType> result = dialog.showAndWait();

        if (result.isPresent() && result.get() == publishButton) {
            String category = categoryBox.getValue();
            String post = postField.getText().trim();
            String title = titleField.getText().trim();

            // Check inputs
            if (category == null || title.isEmpty() || post.isEmpty()) {
                Alert alert = new Alert(Alert.AlertType.WARNING);

                alert.setTitle("Missing Information");
                alert.setHeaderText("Post not published");
                alert.setContentText("Please select a category/enter title and write a post.");
                alert.showAndWait();

                return;
            }

            // Get current time
            String time = LocalTime.now().format(
                    DateTimeFormatter.ofPattern("HH:mm")
            );

            // Save post
            savePost(category, title, post, time);
        }
    }

    //      SAVE POST TO CSV
    private void savePost(
            String category,
            String title,
            String post,
            String time) {

        Path path = Paths.get("src/post.csv");
        String postID = generatePostID();

        try {

            // Create CSV if it does not exist
            if (Files.notExists(path)) {
                Files.writeString(
                        path,
                        "PostID,UserID,Username,Category,Title,Post,Time" +
                                System.lineSeparator(),
                        StandardOpenOption.CREATE
                );
            }

            // Clean title
            title = title.replace(",", ";")
                    .replace("\n", " ")
                    .replace("\r", " ");

            // Clean post
            post = post.replace(",", ";")
                    .replace("\n", " ")
                    .replace("\r", " ");

            // Create CSV line
            String line = postID + "," +
                    userID + "," +
                    username + "," +
                    category + "," +
                    title + "," +
                    post + "," +
                    time;

            // Append new post
            try (BufferedWriter writer =
                         Files.newBufferedWriter(
                                 path,
                                 StandardOpenOption.CREATE,
                                 StandardOpenOption.APPEND)) {

                // Ensure the previous post ends on a new line
                if (Files.size(path) > 0) {

                    byte lastByte = Files.readAllBytes(path)[
                            (int) Files.size(path) - 1
                            ];

                    if (lastByte != '\n' && lastByte != '\r') {
                        writer.newLine();
                    }
                }

                writer.write(line);
                writer.newLine();
            }

            // Refresh forum
            loadPosts();

            Alert successAlert = new Alert(
                    Alert.AlertType.INFORMATION
            );

            successAlert.setTitle("Post Published");
            successAlert.setHeaderText("Success!");

            successAlert.setContentText(
                    "Your post has been published successfully."
            );

            successAlert.showAndWait();

        } catch (IOException e) {

            e.printStackTrace();

            Alert errorAlert = new Alert(
                    Alert.AlertType.ERROR
            );

            errorAlert.setContentText(
                    "There was a problem saving your post."
            );

            errorAlert.showAndWait();
        }
    }

    //      SAVING COMMENTS
    private void saveComment(String postID, String comment) {
        Path path = Paths.get("src/comment.csv");
        String commentID = generateCommentID();
        String time = LocalTime.now().format(
                DateTimeFormatter.ofPattern("HH:mm")
        );

        try {
            // CREATE CSV IF IT DOES NOT EXIST
            if (Files.notExists(path)) {

                Files.writeString(
                        path,
                        "CommentID,PostID,UserID,Username,Comment,Time"
                                + System.lineSeparator(),
                        StandardOpenOption.CREATE
                );
            }

            // CLEAN COMMENT
            comment = comment.replace(",", ";")
                    .replace("\n", " ")
                    .replace("\r", " ");

            // CREATE CSV LINE
            String line = commentID + "," +
                    postID + "," +
                    userID + "," +
                    username + "," +
                    comment + "," +
                    time;

            // APPEND COMMENT
            try (BufferedWriter writer =
                         Files.newBufferedWriter(
                                 path,
                                 StandardOpenOption.CREATE,
                                 StandardOpenOption.APPEND
                         )) {

                // CHECK IF PREVIOUS LINE ENDS CORRECTLY
                if (Files.size(path) > 0) {
                    byte lastByte = Files.readAllBytes(path)[
                            (int) Files.size(path) - 1
                            ];

                    if (lastByte != '\n' && lastByte != '\r') {
                        writer.newLine();
                    }
                }

                writer.write(line);
                writer.newLine();
            }
        } catch (IOException e) {
            e.printStackTrace();

            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setContentText("Could not save comment.");
            alert.showAndWait();
        }
    }

    //      DISPLAYING FULL POST
    private void showFullPost(
            String postID,
            String postUsername,
            String category,
            String title,
            String post,
            String time
    ) {
        //      [DIALOG]
        Dialog<Void> dialog = new Dialog<>();
        dialog.setTitle(title);
        dialog.setHeaderText(title);

        //      [POST INFORMATION]
        VBox postLayout = new VBox(12);
        postLayout.setPadding(new Insets(15));

        //      <POST: CATEGORY>
        Label categoryLabel = new Label(category);
        categoryLabel.setStyle(
                "-fx-font-size: 12px;" +
                "-fx-text-fill: #3478D4;" +
                "-fx-font-weight: bold;"
        );

        //      <POST: USERNAME>
        Label usernameLabel = new Label("Posted by "+postUsername);
        usernameLabel.setStyle(
                "-fx-font-size: 12px;" +
                "-fx-text-fill: grey;"
        );

        //      <POST: FULL CONTENT>
        Label postLabel = new Label(post);
        postLabel.setWrapText(true);
        postLabel.setStyle("-fx-font-size: 14px;");

        //      <POST: POSTING TIME>
        Label timeLabel = new Label("Posted at: "+time);
        timeLabel.setStyle(
                "-fx-font-size: 11px;" +
                "-fx-text-fill: grey;"
        );

        //      <COMMENTS: HEADING>
        Label commentsHeading = new Label("Comments");
        commentsHeading.setStyle(
                "-fx-font-size: 18px;" +
                "-fx-font-weight: bold;"
        );

        //      <COMMENTS: LOADING EXISTING COMMENTS>
        VBox commentsContainer = loadComments(postID);

        //      <COMMUNITY NOTES>
        // COMMUNITY NOTES HEADING
        Label communityHeading = new Label("Community Notes");
        communityHeading.setStyle(
                "-fx-font-size: 18px;" +
                "-fx-font-weight: bold;"
        );
        VBox communityNotesContainer = loadCommunityNotes(postID);

        //      <MODERATOR COMMUNITY NOTE INPUT>
        TextArea communityNoteField = new TextArea();
        communityNoteField.setPromptText("Write a community note...");
        communityNoteField.setWrapText(true);
        communityNoteField.setPrefRowCount(3);

        Button addNoteButton = new Button("Add Community Note");

        addNoteButton.setStyle(
                "-fx-background-color: #3478D4;" +
                        "-fx-text-fill: white;" +
                        "-fx-font-weight: bold;"
        );

        // ADD COMMUNITY NOTE BUTTON LOGIC
        addNoteButton.setOnAction(e -> {
            if (!isModerator()) {return;}

            String note = communityNoteField.getText().trim();

            if (note.isEmpty()) {
                Alert alert = new Alert(Alert.AlertType.WARNING);
                alert.setContentText("Please write a community note first.");
                alert.showAndWait();

                return;
            }

            // SAVE NOTE
            saveCommunityNote(postID, note);

            // CLEAR INPUT
            communityNoteField.clear();

            // REFRESH NOTES
            communityNotesContainer.getChildren().setAll(loadCommunityNotes(postID).getChildren());

            Alert alert = new Alert(Alert.AlertType.INFORMATION);
            alert.setContentText("Community note added successfully.");

            alert.showAndWait();
        });

        //      <COMMENT: INPUT>
        TextArea commentField = new TextArea();
        commentField.setPromptText("Write a comment...");
        commentField.setWrapText(true);
        commentField.setPrefRowCount(3);

        //      <COMMENT: SUBMIT BUTTON>
        Button commentButton = new Button("Post");
        commentButton.setStyle(
            "-fx-background-color: #3478D4;" +
            "-fx-text-fill: white;" +
            "-fx-font-weight: bold;"
        );

        commentButton.setOnAction(e -> {
            String comment = commentField.getText().trim();

            if (comment.isEmpty()) {
                Alert alert = new Alert(Alert.AlertType.WARNING);
                alert.setContentText("Please write a comment first.");
                alert.showAndWait();
                return;
            }

            // SAVE COMMENT WITH THIS POST ID
            saveComment(postID, comment);

            // Clear comment field
            commentField.clear();

            // Refresh comments
            commentsContainer.getChildren().setAll(loadComments(postID).getChildren());
        });

        //      <ADDING ALL INFORMATION>
        /*postLayout.getChildren().addAll(
                categoryLabel,
                usernameLabel,
                postLabel,
                timeLabel,
                new Separator(),
                commentsHeading,
                commentsContainer,
                commentField,
                commentButton
        );*/
        // DISPLAY POST INFORMATION
        postLayout.getChildren().addAll(
                categoryLabel,
                usernameLabel,
                postLabel,
                timeLabel,

                new Separator(),

                // COMMUNITY NOTES
                communityHeading,
                communityNotesContainer
        );

        // ONLY MODERATORS CAN ADD COMMUNITY NOTES
        if (isModerator()) {

            postLayout.getChildren().addAll(
                    communityNoteField,
                    addNoteButton
            );
        }

        // COMMENTS (AVAILABLE TO EVERYONE)
        postLayout.getChildren().addAll(
                new Separator(),
                commentsHeading,
                commentsContainer,
                commentField,
                commentButton
        );

        //      <SCROLL PANE>
        ScrollPane scrollPane = new ScrollPane(postLayout);
        scrollPane.setFitToWidth(true);
        scrollPane.setPrefHeight(300);
        scrollPane.setPrefWidth(450);

        //      <DIALOG>
        dialog.getDialogPane().setContent(scrollPane);
        dialog.getDialogPane().getButtonTypes().add(new ButtonType("Close", ButtonBar.ButtonData.CANCEL_CLOSE));
        dialog.showAndWait();
    }
}