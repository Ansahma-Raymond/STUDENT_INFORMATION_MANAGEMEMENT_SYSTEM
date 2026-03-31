package com.sis.studentinformationsystem.dao;

import com.sis.studentinformationsystem.db.DatabaseConnection;
import com.sis.studentinformationsystem.models.Student;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class StudentDAO {

    public boolean enrollStudent(Student student) {
        String sql = "INSERT INTO students (user_id, student_number, full_name, department, year_of_study, email, phone, enrollment_date) VALUES (?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, student.getUserId());
            stmt.setString(2, student.getStudentNumber());
            stmt.setString(3, student.getFullName());
            stmt.setString(4, student.getDepartment());
            stmt.setInt(5, student.getYearOfStudy());
            stmt.setString(6, student.getEmail());
            stmt.setString(7, student.getPhone());

            // ✅ Handle null date safely
            if (student.getEnrollmentDate() != null) {
                stmt.setDate(8, Date.valueOf(student.getEnrollmentDate()));
            } else {
                stmt.setNull(8, Types.DATE);
            }

            return stmt.executeUpdate() > 0;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public List<Student> getAllStudents() {
        List<Student> list = new ArrayList<>();
        String sql = "SELECT * FROM students";

        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                Student s = extractStudent(rs);
                list.add(s);
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return list;
    }

    public Student getStudentByUserId(int userId) {
        String sql = "SELECT * FROM students WHERE user_id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, userId);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                return extractStudent(rs);
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return null;
    }

    public Student getStudentById(int studentId) {
        String sql = "SELECT * FROM students WHERE student_id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, studentId);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                return extractStudent(rs);
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return null;
    }

    // ✅ Helper method to avoid repeating code
    private Student extractStudent(ResultSet rs) throws SQLException {
        Student s = new Student();

        s.setStudentId(rs.getInt("student_id"));
        s.setUserId(rs.getInt("user_id"));
        s.setStudentNumber(rs.getString("student_number"));
        s.setFullName(rs.getString("full_name"));
        s.setDepartment(rs.getString("department"));
        s.setYearOfStudy(rs.getInt("year_of_study"));
        s.setEmail(rs.getString("email"));
        s.setPhone(rs.getString("phone"));

        // ✅ Safe date handling (THIS FIXES YOUR ERROR)
        Date sqlDate = rs.getDate("enrollment_date");
        if (sqlDate != null) {
            s.setEnrollmentDate(sqlDate.toLocalDate());
        } else {
            s.setEnrollmentDate(null); // or LocalDate.now() if you prefer
        }

        return s;
    }
}