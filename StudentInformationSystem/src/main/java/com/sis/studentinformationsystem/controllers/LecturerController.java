package com.sis.studentinformationsystem.controllers;

import com.sis.studentinformationsystem.dao.*;
import com.sis.studentinformationsystem.models.*;
import javafx.geometry.Insets;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.layout.*;

import java.time.LocalDate;
import java.util.List;

public class LecturerController {

    private final CourseDAO courseDAO = new CourseDAO();
    private final AttendanceDAO attendanceDAO = new AttendanceDAO();
    private final AssessmentDAO assessmentDAO = new AssessmentDAO();
    private final User currentUser;

    public LecturerController(User currentUser) {
        this.currentUser = currentUser;
    }

    public void showTakeAttendanceScreen(BorderPane root) {
        VBox vbox = new VBox(10);
        vbox.setPadding(new Insets(20));

        Label title = new Label("Take Attendance");
        title.setStyle("-fx-font-size: 16px; -fx-font-weight: bold;");

        ComboBox<Course> courseCombo = new ComboBox<>();
        courseCombo.getItems().addAll(courseDAO.getCoursesByLecturer(currentUser.getUserId()));
        courseCombo.setPromptText("Select Course");

        DatePicker datePicker = new DatePicker(LocalDate.now());
        Button loadBtn = new Button("Load Students");
        VBox attendanceBox = new VBox(5);

        Button saveBtn = new Button("Save Attendance");

        loadBtn.setOnAction(e -> {
            Course selected = courseCombo.getValue();
            if (selected == null) return;

            List<Student> students = courseDAO.getStudentsByCourse(selected.getCourseId());
            attendanceBox.getChildren().clear();

            for (Student s : students) {
                HBox row = new HBox(10);
                Label nameLabel = new Label(s.getFullName());
                nameLabel.setPrefWidth(200);

                ComboBox<String> statusCombo = new ComboBox<>();
                statusCombo.getItems().addAll("present", "absent", "late");
                statusCombo.setValue("present");

                row.getChildren().addAll(nameLabel, statusCombo);
                attendanceBox.getChildren().add(row);
            }
        });

        saveBtn.setOnAction(e -> {
            Course selected = courseCombo.getValue();
            if (selected == null) return;

            int count = 0;
            List<Student> students = courseDAO.getStudentsByCourse(selected.getCourseId());

            for (int i = 0; i < attendanceBox.getChildren().size(); i++) {
                if (!(attendanceBox.getChildren().get(i) instanceof HBox)) continue;

                HBox row = (HBox) attendanceBox.getChildren().get(i);
                if (row.getChildren().size() < 2) continue;

                Node node = row.getChildren().get(1);
                if (!(node instanceof ComboBox<?> statusCombo)) continue;

                Student student = students.get(i);
                Attendance att = new Attendance();
                att.setStudentId(student.getStudentId());
                att.setCourseId(selected.getCourseId());
                att.setAttendanceDate(datePicker.getValue());
                att.setStatus((String) statusCombo.getValue());

                if (attendanceDAO.takeAttendance(att)) count++;
            }

            Alert alert = new Alert(Alert.AlertType.INFORMATION, "Saved for " + count + " students.");
            alert.showAndWait();
        });

        vbox.getChildren().addAll(title, courseCombo, datePicker, loadBtn, attendanceBox, saveBtn);
        root.setCenter(new ScrollPane(vbox));
    }

    public void showEnterScoresScreen(BorderPane root) {
        VBox vbox = new VBox(10);
        vbox.setPadding(new Insets(20));

        Label title = new Label("Enter Student Scores");
        title.setStyle("-fx-font-size: 16px; -fx-font-weight: bold;");

        ComboBox<Course> courseCombo = new ComboBox<>();
        courseCombo.getItems().addAll(courseDAO.getCoursesByLecturer(currentUser.getUserId()));
        courseCombo.setPromptText("Select Course");

        ComboBox<String> semesterCombo = new ComboBox<>();
        semesterCombo.getItems().addAll("First Semester", "Second Semester");
        semesterCombo.setValue("First Semester");

        TextField academicYearField = new TextField();
        academicYearField.setPromptText("e.g., 2024/2025");

        Button loadBtn = new Button("Load Students");
        VBox scoresBox = new VBox(5);

        Button saveBtn = new Button("Save Scores");

        loadBtn.setOnAction(e -> {
            Course selected = courseCombo.getValue();
            if (selected == null) return;

            List<Student> students = courseDAO.getStudentsByCourse(selected.getCourseId());
            scoresBox.getChildren().clear();

            for (Student s : students) {
                GridPane row = new GridPane();
                row.setHgap(10);
                row.setVgap(5);

                Label nameLabel = new Label(s.getFullName());
                nameLabel.setPrefWidth(200);

                TextField caField = new TextField();
                caField.setPromptText("CA (0-40)");
                TextField examField = new TextField();
                examField.setPromptText("Exam (0-60)");

                row.add(nameLabel, 0, 0);
                row.add(new Label("CA:"), 1, 0);
                row.add(caField, 2, 0);
                row.add(new Label("Exam:"), 3, 0);
                row.add(examField, 4, 0);

                scoresBox.getChildren().add(row);
            }
        });

        saveBtn.setOnAction(e -> {
            Course selected = courseCombo.getValue();
            if (selected == null) return;

            int count = 0;
            List<Student> students = courseDAO.getStudentsByCourse(selected.getCourseId());

            for (int i = 0; i < scoresBox.getChildren().size(); i++) {
                if (!(scoresBox.getChildren().get(i) instanceof GridPane)) continue;

                GridPane row = (GridPane) scoresBox.getChildren().get(i);

                Node caNode = row.getChildren().get(2);
                Node examNode = row.getChildren().get(4);

                if (!(caNode instanceof TextField caField) || !(examNode instanceof TextField examField)) continue;

                try {
                    double caScore = Double.parseDouble(caField.getText());
                    double examScore = Double.parseDouble(examField.getText());

                    Assessment ass = new Assessment();
                    ass.setStudentId(students.get(i).getStudentId());
                    ass.setCourseId(selected.getCourseId());
                    ass.setContinuousAssessment(caScore);
                    ass.setExamScore(examScore);
                    ass.setSemester(semesterCombo.getValue());
                    ass.setAcademicYear(academicYearField.getText());

                    if (assessmentDAO.saveOrUpdateAssessment(ass)) count++;
                } catch (NumberFormatException ignored) {}
            }

            Alert alert = new Alert(Alert.AlertType.INFORMATION, "Scores saved for " + count + " students.");
            alert.showAndWait();
        });

        vbox.getChildren().addAll(title, courseCombo, semesterCombo, academicYearField, loadBtn, scoresBox, saveBtn);
        root.setCenter(new ScrollPane(vbox));
    }

    public void showViewAttendanceScreen(BorderPane root) {
        VBox vbox = new VBox(10);
        vbox.setPadding(new Insets(20));

        Label title = new Label("View Attendance");
        title.setStyle("-fx-font-size: 16px; -fx-font-weight: bold;");

        ComboBox<Course> courseCombo = new ComboBox<>();
        courseCombo.getItems().addAll(courseDAO.getCoursesByLecturer(currentUser.getUserId()));
        courseCombo.setPromptText("Select Course");

        DatePicker datePicker = new DatePicker(LocalDate.now());
        Button viewBtn = new Button("View");

        TableView<Attendance> tableView = new TableView<>();
        TableColumn<Attendance, String> studentCol = new TableColumn<>("Student");
        studentCol.setCellValueFactory(c -> new javafx.beans.property.SimpleStringProperty(c.getValue().getStudentName()));

        TableColumn<Attendance, String> statusCol = new TableColumn<>("Status");
        statusCol.setCellValueFactory(c -> new javafx.beans.property.SimpleStringProperty(c.getValue().getStatus()));

        tableView.getColumns().addAll(studentCol, statusCol);

        viewBtn.setOnAction(e -> {
            Course c = courseCombo.getValue();
            if (c != null) {
                tableView.getItems().clear();
                tableView.getItems().addAll(attendanceDAO.getAttendanceByCourseAndDate(c.getCourseId(), datePicker.getValue()));
            }
        });

        vbox.getChildren().addAll(title, courseCombo, datePicker, viewBtn, tableView);
        root.setCenter(vbox);
    }
}