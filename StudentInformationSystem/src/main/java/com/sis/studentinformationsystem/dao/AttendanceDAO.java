package com.sis.studentinformationsystem.dao;

import com.sis.studentinformationsystem.db.DatabaseConnection;
import com.sis.studentinformationsystem.models.Attendance;
import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class AttendanceDAO {
    public boolean takeAttendance(Attendance attendance) {
        String sql = "INSERT INTO attendance (student_id, course_id, attendance_date, status) VALUES (?, ?, ?, ?) ON DUPLICATE KEY UPDATE status = ?";
        try (PreparedStatement stmt = DatabaseConnection.getConnection().prepareStatement(sql)) {
            stmt.setInt(1, attendance.getStudentId());
            stmt.setInt(2, attendance.getCourseId());
            stmt.setDate(3, Date.valueOf(attendance.getAttendanceDate()));
            stmt.setString(4, attendance.getStatus());
            stmt.setString(5, attendance.getStatus());
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); return false; }
    }

    public List<Attendance> getAttendanceByCourseAndDate(int courseId, LocalDate date) {
        List<Attendance> list = new ArrayList<>();
        String sql = "SELECT a.*, s.full_name as student_name, c.course_name FROM attendance a JOIN students s ON a.student_id = s.student_id JOIN courses c ON a.course_id = c.course_id WHERE a.course_id = ? AND a.attendance_date = ?";
        try (PreparedStatement stmt = DatabaseConnection.getConnection().prepareStatement(sql)) {
            stmt.setInt(1, courseId);
            stmt.setDate(2, Date.valueOf(date));
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                Attendance a = new Attendance();
                a.setAttendanceId(rs.getInt("attendance_id"));
                a.setStudentId(rs.getInt("student_id"));
                a.setCourseId(rs.getInt("course_id"));
                a.setStudentName(rs.getString("student_name"));
                a.setCourseName(rs.getString("course_name"));
                a.setAttendanceDate(rs.getDate("attendance_date").toLocalDate());
                a.setStatus(rs.getString("status"));
                list.add(a);
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }

    public List<Attendance> getAttendanceByStudent(int studentId) {
        List<Attendance> list = new ArrayList<>();
        String sql = "SELECT a.*, c.course_name FROM attendance a JOIN courses c ON a.course_id = c.course_id WHERE a.student_id = ? ORDER BY a.attendance_date DESC";
        try (PreparedStatement stmt = DatabaseConnection.getConnection().prepareStatement(sql)) {
            stmt.setInt(1, studentId);
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                Attendance a = new Attendance();
                a.setAttendanceId(rs.getInt("attendance_id"));
                a.setStudentId(rs.getInt("student_id"));
                a.setCourseId(rs.getInt("course_id"));
                a.setCourseName(rs.getString("course_name"));
                a.setAttendanceDate(rs.getDate("attendance_date").toLocalDate());
                a.setStatus(rs.getString("status"));
                list.add(a);
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }
}
