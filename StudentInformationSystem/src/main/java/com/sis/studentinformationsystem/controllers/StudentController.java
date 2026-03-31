package com.sis.studentinformationsystem.controllers;


import com.sis.studentinformationsystem.dao.*;
import com.sis.studentinformationsystem.models.*;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import java.time.LocalDate;

import java.util.List;

public class StudentController {
    private StudentDAO studentDAO = new StudentDAO();
    private CourseDAO courseDAO = new CourseDAO();
    private AssessmentDAO assessmentDAO = new AssessmentDAO();
    private AttendanceDAO attendanceDAO = new AttendanceDAO();
    private User currentUser;

    public StudentController(User currentUser) { this.currentUser = currentUser; }

    public void showGradesScreen(BorderPane root) {
        Student student = studentDAO.getStudentByUserId(currentUser.getUserId());
        if (student == null) { root.setCenter(new Label("Student record not found")); return; }
        List<Assessment> assessments = assessmentDAO.getAssessmentsByStudent(student.getStudentId());
        VBox vbox = new VBox(10);
        vbox.setPadding(new Insets(20));
        Label title = new Label("My Grades");
        title.setStyle("-fx-font-size: 16px; -fx-font-weight: bold;");
        TableView<Assessment> table = new TableView<>();
        TableColumn<Assessment, String> courseCol = new TableColumn<>("Course");
        courseCol.setCellValueFactory(c -> new javafx.beans.property.SimpleStringProperty(c.getValue().getCourseName()));
        TableColumn<Assessment, Double> caCol = new TableColumn<>("CA");
        caCol.setCellValueFactory(c -> new javafx.beans.property.SimpleDoubleProperty(c.getValue().getContinuousAssessment()).asObject());
        TableColumn<Assessment, Double> examCol = new TableColumn<>("Exam");
        examCol.setCellValueFactory(c -> new javafx.beans.property.SimpleDoubleProperty(c.getValue().getExamScore()).asObject());
        TableColumn<Assessment, Double> totalCol = new TableColumn<>("Total");
        totalCol.setCellValueFactory(c -> new javafx.beans.property.SimpleDoubleProperty(c.getValue().getTotalScore()).asObject());
        TableColumn<Assessment, String> gradeCol = new TableColumn<>("Grade");
        gradeCol.setCellValueFactory(c -> new javafx.beans.property.SimpleStringProperty(c.getValue().getGrade()));
        table.getColumns().addAll(courseCol, caCol, examCol, totalCol, gradeCol);
        table.getItems().addAll(assessments);
        vbox.getChildren().addAll(title, table);
        root.setCenter(vbox);
    }

    public void showAttendanceScreen(BorderPane root) {
        Student student = studentDAO.getStudentByUserId(currentUser.getUserId());
        if (student == null) { root.setCenter(new Label("Student record not found")); return; }
        List<Attendance> attendance = attendanceDAO.getAttendanceByStudent(student.getStudentId());
        VBox vbox = new VBox(10);
        vbox.setPadding(new Insets(20));
        Label title = new Label("My Attendance");
        title.setStyle("-fx-font-size: 16px; -fx-font-weight: bold;");
        TableView<Attendance> table = new TableView<>();
        TableColumn<Attendance, String> courseCol = new TableColumn<>("Course");
        courseCol.setCellValueFactory(c -> new javafx.beans.property.SimpleStringProperty(c.getValue().getCourseName()));
        TableColumn<Attendance, LocalDate> dateCol = new TableColumn<>("Date");
        dateCol.setCellValueFactory(c -> new javafx.beans.property.SimpleObjectProperty<>(c.getValue().getAttendanceDate()));
        TableColumn<Attendance, String> statusCol = new TableColumn<>("Status");
        statusCol.setCellValueFactory(c -> new javafx.beans.property.SimpleStringProperty(c.getValue().getStatus()));
        table.getColumns().addAll(courseCol, dateCol, statusCol);
        table.getItems().addAll(attendance);
        vbox.getChildren().addAll(title, table);
        root.setCenter(vbox);
    }

    public void showCoursesScreen(BorderPane root) {
        Student student = studentDAO.getStudentByUserId(currentUser.getUserId());
        if (student == null) { root.setCenter(new Label("Student record not found")); return; }
        List<Course> courses = courseDAO.getCoursesByStudent(student.getStudentId());
        VBox vbox = new VBox(10);
        vbox.setPadding(new Insets(20));
        Label title = new Label("My Courses");
        title.setStyle("-fx-font-size: 16px; -fx-font-weight: bold;");
        TableView<Course> table = new TableView<>();
        TableColumn<Course, String> codeCol = new TableColumn<>("Code");
        codeCol.setCellValueFactory(c -> new javafx.beans.property.SimpleStringProperty(c.getValue().getCourseCode()));
        TableColumn<Course, String> nameCol = new TableColumn<>("Name");
        nameCol.setCellValueFactory(c -> new javafx.beans.property.SimpleStringProperty(c.getValue().getCourseName()));
        TableColumn<Course, Integer> credCol = new TableColumn<>("Credits");
        credCol.setCellValueFactory(c -> new javafx.beans.property.SimpleIntegerProperty(c.getValue().getCreditHours()).asObject());
        table.getColumns().addAll(codeCol, nameCol, credCol);
        table.getItems().addAll(courses);
        vbox.getChildren().addAll(title, table);
        root.setCenter(vbox);
    }
}
