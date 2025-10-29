package com.attendance.dao;

import com.attendance.Db;
import com.attendance.model.AttendanceRecord;

import java.sql.*;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

public class AttendanceDao {
    public AttendanceRecord upsert(AttendanceRecord record) throws SQLException {
        String sql = "INSERT INTO attendance(student_id, att_date, status, check_in, check_out) VALUES(?,?,?,?,?) " +
                "ON DUPLICATE KEY UPDATE status=VALUES(status), check_in=VALUES(check_in), check_out=VALUES(check_out)";
        try (Connection c = Db.getConnection();
             PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, record.getStudentId());
            ps.setDate(2, Date.valueOf(record.getDate()));
            ps.setString(3, record.getStatus());
            if (record.getCheckIn() != null) ps.setTime(4, Time.valueOf(record.getCheckIn())); else ps.setNull(4, Types.TIME);
            if (record.getCheckOut() != null) ps.setTime(5, Time.valueOf(record.getCheckOut())); else ps.setNull(5, Types.TIME);
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) record.setId(rs.getInt(1));
            }
        }
        return record;
    }

    public void checkIn(int studentId, LocalDate date, LocalTime time) throws SQLException {
        AttendanceRecord r = findByStudentAndDate(studentId, date);
        if (r == null) {
            r = new AttendanceRecord(null, studentId, date, "PRESENT", time, null);
        } else {
            if (r.getCheckIn() != null) {
                throw new SQLException("Already checked-in for this date.");
            }
            r.setStatus("PRESENT");
            r.setCheckIn(time);
        }
        upsert(r);
    }

    public void checkOut(int studentId, LocalDate date, LocalTime time) throws SQLException {
        AttendanceRecord r = findByStudentAndDate(studentId, date);
        if (r == null || r.getCheckIn() == null) {
            throw new SQLException("Cannot check-out before check-in for this date.");
        }
        if (r.getCheckOut() != null) {
            throw new SQLException("Already checked-out for this date.");
        }
        r.setStatus("PRESENT");
        r.setCheckOut(time);
        upsert(r);
    }

    public AttendanceRecord findByStudentAndDate(int studentId, LocalDate date) throws SQLException {
        String sql = "SELECT id, student_id, att_date, status, check_in, check_out FROM attendance WHERE student_id=? AND att_date=?";
        try (Connection c = Db.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, studentId);
            ps.setDate(2, Date.valueOf(date));
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return map(rs);
            }
        }
        return null;
    }

    public List<AttendanceRecord> findByFilters(Integer employeeId, LocalDate from, LocalDate to) throws SQLException {
        StringBuilder sb = new StringBuilder("SELECT id, student_id, att_date, status, check_in, check_out FROM attendance WHERE 1=1");
        List<Object> params = new ArrayList<>();
        if (employeeId != null) { sb.append(" AND student_id=?"); params.add(employeeId); }
        if (from != null) { sb.append(" AND att_date>=?"); params.add(Date.valueOf(from)); }
        if (to != null) { sb.append(" AND att_date<=?"); params.add(Date.valueOf(to)); }
        sb.append(" ORDER BY att_date DESC, id DESC");
        try (Connection c = Db.getConnection(); PreparedStatement ps = c.prepareStatement(sb.toString())) {
            for (int i = 0; i < params.size(); i++) ps.setObject(i + 1, params.get(i));
            try (ResultSet rs = ps.executeQuery()) {
                List<AttendanceRecord> list = new ArrayList<>();
                while (rs.next()) list.add(map(rs));
                return list;
            }
        }
    }

    private AttendanceRecord map(ResultSet rs) throws SQLException {
        Time in = rs.getTime("check_in");
        Time out = rs.getTime("check_out");
        return new AttendanceRecord(
                rs.getInt("id"),
                rs.getInt("student_id"),
                rs.getDate("att_date").toLocalDate(),
                rs.getString("status"),
                in == null ? null : in.toLocalTime(),
                out == null ? null : out.toLocalTime()
        );
    }
}

