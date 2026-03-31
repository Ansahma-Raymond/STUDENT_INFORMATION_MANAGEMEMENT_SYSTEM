package com.sis.studentinformationsystem.dao;

import com.sis.studentinformationsystem.db.DatabaseConnection;
import com.sis.studentinformationsystem.models.Course;
import com.sis.studentinformationsystem.models.Student;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class CourseDAO {

    public List<Course> getAllCourses() {
        List<Course> list = new ArrayList<>();
        String sql = "SELECT c.*, u.full_name as lecturer_name FROM courses c LEFT JOIN users u ON c.lecturer_id = u.user_id";
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                Course c = new Course();
                c.setCourseId(rs.getInt("course_id"));
                c.setCourseCode(rs.getString("course_code"));
                c.setCourseName(rs.getString("course_name"));
                c.setDepartment(rs.getString("department"));
                c.setCreditHours(rs.getInt("credit_hours"));
                c.setLecturerId(rs.getInt("lecturer_id"));
                c.setLecturerName(rs.getString("lecturer_name"));
                list.add(c);
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    public List<Course> getCoursesByLecturer(int lecturerId) {
        List<Course> list = new ArrayList<>();
        String sql = "SELECT * FROM courses WHERE lecturer_id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, lecturerId);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    Course c = new Course();
                    c.setCourseId(rs.getInt("course_id"));
                    c.setCourseCode(rs.getString("course_code"));
                    c.setCourseName(rs.getString("course_name"));
                    c.setDepartment(rs.getString("department"));
                    c.setCreditHours(rs.getInt("credit_hours"));
                    c.setLecturerId(rs.getInt("lecturer_id"));
                    list.add(c);
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    public List<Course> getCoursesByStudent(int studentId) {
        List<Course> list = new ArrayList<>();
        String sql = "SELECT c.* FROM courses c JOIN enrollments e ON c.course_id = e.course_id WHERE e.student_id = ? AND e.status = 'active'";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, studentId);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    Course c = new Course();
                    c.setCourseId(rs.getInt("course_id"));
                    c.setCourseCode(rs.getString("course_code"));
                    c.setCourseName(rs.getString("course_name"));
                    c.setDepartment(rs.getString("department"));
                    c.setCreditHours(rs.getInt("credit_hours"));
                    c.setLecturerId(rs.getInt("lecturer_id"));
                    list.add(c);
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    public List<Student> getStudentsByCourse(int courseId) {
        List<Student> list = new ArrayList<>();
        String sql = "SELECT s.* FROM students s JOIN enrollments e ON s.student_id = e.student_id WHERE e.course_id = ? AND e.status = 'active'";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, courseId);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    Student s = new Student();
                    s.setStudentId(rs.getInt("student_id"));
                    s.setUserId(rs.getInt("user_id"));
                    s.setStudentNumber(rs.getString("student_number"));
                    s.setFullName(rs.getString("full_name"));
                    s.setDepartment(rs.getString("department"));
                    s.setYearOfStudy(rs.getInt("year_of_study"));
                    s.setEmail(rs.getString("email"));
                    s.setPhone(rs.getString("phone"));

                    // ✅ Handle nullable enrollment_date safely
                    Date enrollmentDate = rs.getDate("enrollment_date");
                    if (enrollmentDate != null) {
                        s.setEnrollmentDate(enrollmentDate.toLocalDate());
                    } else {
                        s.setEnrollmentDate(null); // or LocalDate.now() if you want a default
                    }

                    list.add(s);
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return list;
    }
}