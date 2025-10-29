package com.attendance.dao;

import com.attendance.Db;
import com.attendance.model.Student;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class StudentDao {
    public Student create(Student student) throws SQLException {
        String sql = "INSERT INTO students(roll_no, name, course, semester) VALUES(?,?,?,?)";
        try (Connection c = Db.getConnection(); PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, student.getRollNo());
            ps.setString(2, student.getName());
            ps.setString(3, student.getCourse());
            ps.setString(4, student.getSemester());
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) { if (rs.next()) student.setId(rs.getInt(1)); }
        }
        return student;
    }

    public void update(Student student) throws SQLException {
        String sql = "UPDATE students SET roll_no=?, name=?, course=?, semester=? WHERE id=?";
        try (Connection c = Db.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, student.getRollNo());
            ps.setString(2, student.getName());
            ps.setString(3, student.getCourse());
            ps.setString(4, student.getSemester());
            ps.setInt(5, student.getId());
            ps.executeUpdate();
        }
    }

    public void delete(int id) throws SQLException {
        String sql = "DELETE FROM students WHERE id=?";
        try (Connection c = Db.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }

    public Student findByRollNo(String rollNo) throws SQLException {
        String sql = "SELECT id, roll_no, name, course, semester FROM students WHERE roll_no=?";
        try (Connection c = Db.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, rollNo);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return map(rs);
            }
        }
        return null;
    }

    public Student upsertUnique(Student student) throws SQLException {
        Student existing = findByRollNo(student.getRollNo());
        if (existing == null) return create(student);
        student.setId(existing.getId());
        update(student);
        return student;
    }

    public List<Student> findAll() throws SQLException {
        String sql = "SELECT id, roll_no, name, course, semester FROM students ORDER BY id ASC";
        List<Student> list = new ArrayList<>();
        try (Connection c = Db.getConnection(); Statement st = c.createStatement(); ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) list.add(map(rs));
        }
        return list;
    }

    private Student map(ResultSet rs) throws SQLException {
        return new Student(
                rs.getInt("id"),
                rs.getString("roll_no"),
                rs.getString("name"),
                rs.getString("course"),
                rs.getString("semester")
        );
    }
}

