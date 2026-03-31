package com.sis.studentinformationsystem.controllers;

import com.sis.studentinformationsystem.dao.CourseDAO;
import com.sis.studentinformationsystem.dao.StudentDAO;
import com.sis.studentinformationsystem.dao.UserDAO;
import com.sis.studentinformationsystem.db.DatabaseConnection;
import com.sis.studentinformationsystem.models.Course;
import com.sis.studentinformationsystem.models.Student;
import com.sis.studentinformationsystem.models.User;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.*;

import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

public class AdminController {
    private StudentDAO studentDAO = new StudentDAO();
    private CourseDAO courseDAO = new CourseDAO();
    private UserDAO userDAO = new UserDAO();

    public void showEnrollStudentScreen(BorderPane root) {
        GridPane grid = new GridPane();
        grid.setPadding(new Insets(20));
        grid.setHgap(10);
        grid.setVgap(10);

        TextField studentNumberField = new TextField();
        TextField fullNameField = new TextField();
        TextField departmentField = new TextField();
        TextField yearField = new TextField();
        TextField emailField = new TextField();
        TextField phoneField = new TextField();
        TextField usernameField = new TextField();
        PasswordField passwordField = new PasswordField();
        Button enrollButton = new Button("Enroll Student");
        Label messageLabel = new Label();

        grid.add(new Label("Student Number:"), 0,0); grid.add(studentNumberField,1,0);
        grid.add(new Label("Full Name:"), 0,1); grid.add(fullNameField,1,1);
        grid.add(new Label("Department:"), 0,2); grid.add(departmentField,1,2);
        grid.add(new Label("Year of Study:"), 0,3); grid.add(yearField,1,3);
        grid.add(new Label("Email:"), 0,4); grid.add(emailField,1,4);
        grid.add(new Label("Phone:"), 0,5); grid.add(phoneField,1,5);
        grid.add(new Label("Username:"), 0,6); grid.add(usernameField,1,6);
        grid.add(new Label("Password:"), 0,7); grid.add(passwordField,1,7);
        grid.add(enrollButton, 1,8); grid.add(messageLabel,1,9);

        enrollButton.setOnAction(e -> {
            try {
                User user = new User();
                user.setUsername(usernameField.getText());
                user.setPassword(passwordField.getText());
                user.setRole("student");
                user.setFullName(fullNameField.getText());
                user.setEmail(emailField.getText());
                if (userDAO.registerUser(user)) {
                    User newUser = userDAO.authenticate(usernameField.getText(), passwordField.getText());
                    Student student = new Student();
                    student.setUserId(newUser.getUserId());
                    student.setStudentNumber(studentNumberField.getText());
                    student.setFullName(fullNameField.getText());
                    student.setDepartment(departmentField.getText());
                    student.setYearOfStudy(Integer.parseInt(yearField.getText()));
                    student.setEmail(emailField.getText());
                    student.setPhone(phoneField.getText());
                    student.setEnrollmentDate(LocalDate.now());
                    if (studentDAO.enrollStudent(student)) {
                        messageLabel.setText("Student enrolled successfully!");
                        messageLabel.setStyle("-fx-text-fill: green;");
                        clearFields(studentNumberField, fullNameField, departmentField, yearField, emailField, phoneField, usernameField, passwordField);
                    } else messageLabel.setText("Failed to enroll student!");
                } else messageLabel.setText("Failed to create user account!");
            } catch (Exception ex) { messageLabel.setText("Error: "+ex.getMessage()); messageLabel.setStyle("-fx-text-fill: red;"); }
        });
        root.setCenter(new ScrollPane(grid));
    }

    public void showViewStudentsScreen(BorderPane root) {
        VBox vbox = new VBox(10);
        vbox.setPadding(new Insets(20));
        Label title = new Label("All Students");
        title.setStyle("-fx-font-size: 16px; -fx-font-weight: bold;");
        TableView<Student> tableView = new TableView<>();
        TableColumn<Student, String> numCol = new TableColumn<>("Student Number");
        numCol.setCellValueFactory(c -> new javafx.beans.property.SimpleStringProperty(c.getValue().getStudentNumber()));
        TableColumn<Student, String> nameCol = new TableColumn<>("Full Name");
        nameCol.setCellValueFactory(c -> new javafx.beans.property.SimpleStringProperty(c.getValue().getFullName()));
        TableColumn<Student, String> deptCol = new TableColumn<>("Department");
        deptCol.setCellValueFactory(c -> new javafx.beans.property.SimpleStringProperty(c.getValue().getDepartment()));
        TableColumn<Student, Integer> yearCol = new TableColumn<>("Year");
        yearCol.setCellValueFactory(c -> new javafx.beans.property.SimpleIntegerProperty(c.getValue().getYearOfStudy()).asObject());
        TableColumn<Student, String> emailCol = new TableColumn<>("Email");
        emailCol.setCellValueFactory(c -> new javafx.beans.property.SimpleStringProperty(c.getValue().getEmail()));
        tableView.getColumns().addAll(numCol, nameCol, deptCol, yearCol, emailCol);
        tableView.getItems().addAll(studentDAO.getAllStudents());
        vbox.getChildren().addAll(title, tableView);
        root.setCenter(vbox);
    }

    public void showManageCoursesScreen(BorderPane root) {
        VBox vbox = new VBox(10);
        vbox.setPadding(new Insets(20));
        Label title = new Label("Manage Courses");
        title.setStyle("-fx-font-size: 16px; -fx-font-weight: bold;");

        GridPane form = new GridPane();
        form.setHgap(10); form.setVgap(10); form.setPadding(new Insets(10));
        TextField codeField = new TextField(), nameField = new TextField(), deptField = new TextField(), creditField = new TextField();
        Button addBtn = new Button("Add Course");
        Label msg = new Label();
        form.add(new Label("Course Code:"),0,0); form.add(codeField,1,0);
        form.add(new Label("Course Name:"),0,1); form.add(nameField,1,1);
        form.add(new Label("Department:"),0,2); form.add(deptField,1,2);
        form.add(new Label("Credit Hours:"),0,3); form.add(creditField,1,3);
        form.add(addBtn,1,4); form.add(msg,1,5);

        addBtn.setOnAction(e -> {
            String sql = "INSERT INTO courses (course_code, course_name, department, credit_hours) VALUES (?,?,?,?)";
            try (PreparedStatement ps = DatabaseConnection.getConnection().prepareStatement(sql)) {
                ps.setString(1, codeField.getText());
                ps.setString(2, nameField.getText());
                ps.setString(3, deptField.getText());
                ps.setInt(4, Integer.parseInt(creditField.getText()));
                ps.executeUpdate();
                msg.setText("Course added!");
                msg.setStyle("-fx-text-fill: green;");
                codeField.clear(); nameField.clear(); deptField.clear(); creditField.clear();
                showManageCoursesScreen(root); // refresh
            } catch (SQLException | NumberFormatException ex) { msg.setText("Error: "+ex.getMessage()); msg.setStyle("-fx-text-fill: red;"); }
        });

        TableView<Course> tableView = new TableView<>();
        TableColumn<Course, String> ccode = new TableColumn<>("Code");
        ccode.setCellValueFactory(c -> new javafx.beans.property.SimpleStringProperty(c.getValue().getCourseCode()));
        TableColumn<Course, String> cname = new TableColumn<>("Name");
        cname.setCellValueFactory(c -> new javafx.beans.property.SimpleStringProperty(c.getValue().getCourseName()));
        TableColumn<Course, String> cdept = new TableColumn<>("Dept");
        cdept.setCellValueFactory(c -> new javafx.beans.property.SimpleStringProperty(c.getValue().getDepartment()));
        TableColumn<Course, Integer> cred = new TableColumn<>("Credits");
        cred.setCellValueFactory(c -> new javafx.beans.property.SimpleIntegerProperty(c.getValue().getCreditHours()).asObject());
        tableView.getColumns().addAll(ccode, cname, cdept, cred);
        tableView.getItems().addAll(courseDAO.getAllCourses());

        vbox.getChildren().addAll(title, new Label("Add New Course:"), form, new Label("Existing Courses:"), tableView);
        root.setCenter(new ScrollPane(vbox));
    }

    private void clearFields(TextField... fields) { for (TextField f : fields) f.clear(); }
}
