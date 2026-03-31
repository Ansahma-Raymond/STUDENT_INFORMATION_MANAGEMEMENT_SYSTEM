package com.sis.studentinformationsystem.dao;

import com.sis.studentinformationsystem.db.DatabaseConnection;
import com.sis.studentinformationsystem.models.Assessment;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class AssessmentDAO {
    public boolean saveOrUpdateAssessment(Assessment assessment) {
        String sql = "INSERT INTO assessments (student_id, course_id, continuous_assessment, exam_score, semester, academic_year) VALUES (?, ?, ?, ?, ?, ?) ON DUPLICATE KEY UPDATE continuous_assessment = ?, exam_score = ?";
        try (PreparedStatement stmt = DatabaseConnection.getConnection().prepareStatement(sql)) {
            stmt.setInt(1, assessment.getStudentId());
            stmt.setInt(2, assessment.getCourseId());
            stmt.setDouble(3, assessment.getContinuousAssessment());
            stmt.setDouble(4, assessment.getExamScore());
            stmt.setString(5, assessment.getSemester());
            stmt.setString(6, assessment.getAcademicYear());
            stmt.setDouble(7, assessment.getContinuousAssessment());
            stmt.setDouble(8, assessment.getExamScore());
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); return false; }
    }

    public List<Assessment> getAssessmentsByStudent(int studentId) {
        List<Assessment> list = new ArrayList<>();
        String sql = "SELECT a.*, c.course_name FROM assessments a JOIN courses c ON a.course_id = c.course_id WHERE a.student_id = ?";
        try (PreparedStatement stmt = DatabaseConnection.getConnection().prepareStatement(sql)) {
            stmt.setInt(1, studentId);
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                Assessment a = new Assessment();
                a.setAssessmentId(rs.getInt("assessment_id"));
                a.setStudentId(rs.getInt("student_id"));
                a.setCourseId(rs.getInt("course_id"));
                a.setCourseName(rs.getString("course_name"));
                a.setContinuousAssessment(rs.getDouble("continuous_assessment"));
                a.setExamScore(rs.getDouble("exam_score"));
                a.setTotalScore(rs.getDouble("total_score"));
                a.setGrade(rs.getString("grade"));
                a.setSemester(rs.getString("semester"));
                a.setAcademicYear(rs.getString("academic_year"));
                list.add(a);
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }

    public List<Assessment> getAssessmentsByCourse(int courseId) {
        List<Assessment> list = new ArrayList<>();
        String sql = "SELECT a.*, s.full_name as student_name, c.course_name FROM assessments a JOIN students s ON a.student_id = s.student_id JOIN courses c ON a.course_id = c.course_id WHERE a.course_id = ?";
        try (PreparedStatement stmt = DatabaseConnection.getConnection().prepareStatement(sql)) {
            stmt.setInt(1, courseId);
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                Assessment a = new Assessment();
                a.setAssessmentId(rs.getInt("assessment_id"));
                a.setStudentId(rs.getInt("student_id"));
                a.setCourseId(rs.getInt("course_id"));
                a.setStudentName(rs.getString("student_name"));
                a.setCourseName(rs.getString("course_name"));
                a.setContinuousAssessment(rs.getDouble("continuous_assessment"));
                a.setExamScore(rs.getDouble("exam_score"));
                a.setTotalScore(rs.getDouble("total_score"));
                a.setGrade(rs.getString("grade"));
                a.setSemester(rs.getString("semester"));
                a.setAcademicYear(rs.getString("academic_year"));
                list.add(a);
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }
}
