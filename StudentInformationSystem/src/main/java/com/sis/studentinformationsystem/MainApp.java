package com.sis.studentinformationsystem;

import com.sis.studentinformationsystem.controllers.*;
import com.sis.studentinformationsystem.dao.UserDAO;
import com.sis.studentinformationsystem.models.User;
import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;

public class MainApp extends Application {
    private Stage primaryStage;
    private User currentUser;
    private UserDAO userDAO = new UserDAO();
    private BorderPane rootPane;

    @Override
    public void start(Stage primaryStage) {
        this.primaryStage = primaryStage;
        showLoginScreen();
    }

    private void showLoginScreen() {
        // Create the login form grid
        GridPane grid = new GridPane();
        grid.setAlignment(Pos.CENTER);
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(25, 25, 25, 25));
        grid.getStyleClass().add("login-grid");   // <-- apply CSS class

        TextField username = new TextField();
        PasswordField password = new PasswordField();
        Button loginBtn = new Button("Login");
        loginBtn.getStyleClass().add("login-button");   // <-- apply CSS class
        Label message = new Label();

        grid.add(new Label("Username:"), 0, 0);
        grid.add(username, 1, 0);
        grid.add(new Label("Password:"), 0, 1);
        grid.add(password, 1, 1);
        grid.add(loginBtn, 1, 2);
        grid.add(message, 1, 3);

        loginBtn.setOnAction(e -> {
            User user = userDAO.authenticate(username.getText(), password.getText());
            if (user != null) {
                currentUser = user;
                showDashboard();
            } else {
                message.setText("Invalid credentials");
                message.setStyle("-fx-text-fill: red;");
            }
        });

        // Wrap grid in a BorderPane so we can set a background image via CSS
        BorderPane loginRoot = new BorderPane();
        loginRoot.setCenter(grid);
        loginRoot.getStyleClass().add("login-pane");   // <-- this will have the background image

        Scene scene = new Scene(loginRoot, 400, 300);
        // Load the CSS file
        scene.getStylesheets().add(getClass().getResource("/com/sis/studentinformationsystem/css/style.css").toExternalForm());

        primaryStage.setTitle("SIS - Login");
        primaryStage.setScene(scene);
        primaryStage.show();
    }

    private void showDashboard() {
        rootPane = new BorderPane();
        rootPane.getStyleClass().add("dashboard-root");

        // Menu bar
        MenuBar menuBar = new MenuBar();
        Menu fileMenu = new Menu("File");
        MenuItem logout = new MenuItem("Logout");
        MenuItem exit = new MenuItem("Exit");
        fileMenu.getItems().addAll(logout, exit);
        menuBar.getMenus().add(fileMenu);
        logout.setOnAction(e -> { currentUser = null; showLoginScreen(); });
        exit.setOnAction(e -> System.exit(0));
        rootPane.setTop(menuBar);

        // Welcome label
        Label welcome = new Label("Welcome, " + currentUser.getFullName() + " (" + currentUser.getRole().toUpperCase() + ")");
        welcome.getStyleClass().add("welcome-label");
        VBox topBox = new VBox(welcome);
        topBox.setAlignment(Pos.CENTER);
        topBox.setPadding(new Insets(20));
        rootPane.setCenter(topBox);

        // Sidebar
        VBox sidebar = new VBox(10);
        sidebar.setPadding(new Insets(10));
        sidebar.getStyleClass().add("sidebar");
        sidebar.setPrefWidth(200);

        // Role-specific buttons
        switch (currentUser.getRole()) {
            case "admin":
                AdminController admin = new AdminController();
                Button enroll = new Button("Enroll Student");
                Button viewStudents = new Button("View Students");
                Button manageCourses = new Button("Manage Courses");
                setSidebarButtonStyle(enroll, viewStudents, manageCourses);
                enroll.setOnAction(e -> admin.showEnrollStudentScreen(rootPane));
                viewStudents.setOnAction(e -> admin.showViewStudentsScreen(rootPane));
                manageCourses.setOnAction(e -> admin.showManageCoursesScreen(rootPane));
                sidebar.getChildren().addAll(enroll, viewStudents, manageCourses);
                break;
            case "lecturer":
                LecturerController lecturer = new LecturerController(currentUser);
                Button takeAtt = new Button("Take Attendance");
                Button enterScores = new Button("Enter Scores");
                Button viewAtt = new Button("View Attendance");
                setSidebarButtonStyle(takeAtt, enterScores, viewAtt);
                takeAtt.setOnAction(e -> lecturer.showTakeAttendanceScreen(rootPane));
                enterScores.setOnAction(e -> lecturer.showEnterScoresScreen(rootPane));
                viewAtt.setOnAction(e -> lecturer.showViewAttendanceScreen(rootPane));
                sidebar.getChildren().addAll(takeAtt, enterScores, viewAtt);
                break;
            case "student":
                StudentController student = new StudentController(currentUser);
                Button grades = new Button("View Grades");
                Button attendance = new Button("View Attendance");
                Button courses = new Button("View Courses");
                setSidebarButtonStyle(grades, attendance, courses);
                grades.setOnAction(e -> student.showGradesScreen(rootPane));
                attendance.setOnAction(e -> student.showAttendanceScreen(rootPane));
                courses.setOnAction(e -> student.showCoursesScreen(rootPane));
                sidebar.getChildren().addAll(grades, attendance, courses);
                break;
        }
        rootPane.setLeft(sidebar);

        Scene scene = new Scene(rootPane, 1024, 768);
        scene.getStylesheets().add(getClass().getResource("/com/sis/studentinformationsystem/css/style.css").toExternalForm());
        primaryStage.setTitle("Student Information System");
        primaryStage.setScene(scene);
        primaryStage.show();
    }

    // Helper to apply CSS class to multiple buttons
    private void setSidebarButtonStyle(Button... buttons) {
        for (Button btn : buttons) {
            btn.setMaxWidth(Double.MAX_VALUE);
            btn.getStyleClass().add("sidebar-button");
        }
    }

    public static void main(String[] args) {
        launch(args);
    }
}