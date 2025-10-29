package com.attendance.ui;

import com.attendance.dao.AttendanceDao;
import com.attendance.dao.StudentDao;
import com.attendance.model.AttendanceRecord;
import com.attendance.model.Student;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

public class AttendancePanel extends JPanel {
    private final JComboBox<StudentItem> studentBox = new JComboBox<>();
    private final JTextField dateField = new JTextField();
    private final JComboBox<String> statusBox = new JComboBox<>(new String[]{"PRESENT", "ABSENT", "LEAVE"});
    private final JTextField inField = new JTextField();
    private final JTextField outField = new JTextField();
    private final DefaultTableModel tableModel;
    private final AttendanceDao attendanceDao = new AttendanceDao();
    private final StudentDao studentDao = new StudentDao();

    public AttendancePanel() {
        setLayout(new BorderLayout(10, 10));

        JPanel form = new JPanel(new GridLayout(2, 6, 8, 8));
        form.add(new JLabel("Student"));
        studentBox.setPrototypeDisplayValue(new StudentItem(0, "XXXXXXXXXXXXXX - Sample Student Name XXXXX"));
        studentBox.setPreferredSize(new Dimension(300, 26));
        form.add(studentBox);
        form.add(new JLabel("Date (YYYY-MM-DD)"));
        dateField.setText(LocalDate.now().toString());
        form.add(dateField);
        form.add(new JLabel("Status"));
        form.add(statusBox);
        form.add(new JLabel("Check-In (auto)"));
        inField.setEditable(false);
        inField.setToolTipText("Automatically set when saving or using Check-In Now");
        form.add(inField);
        form.add(new JLabel("Check-Out (auto)"));
        outField.setEditable(false);
        outField.setToolTipText("Automatically set when saving or using Check-Out Now");
        form.add(outField);
        JButton saveBtn = new JButton("Save");
        JButton nowInBtn = new JButton("Check-In Now");
        JButton nowOutBtn = new JButton("Check-Out Now");
        form.add(saveBtn);
        form.add(nowInBtn);
        form.add(nowOutBtn);
        add(form, BorderLayout.NORTH);

        tableModel = new DefaultTableModel(new Object[]{"ID", "EmpID", "Date", "Status", "In", "Out"}, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        JTable table = new JTable(tableModel);
        add(new JScrollPane(table), BorderLayout.CENTER);

        saveBtn.addActionListener(e -> onSave());
        nowInBtn.addActionListener(e -> onNowIn());
        nowOutBtn.addActionListener(e -> onNowOut());

        // React to student/date changes without clearing the list
        studentBox.addActionListener(e -> refreshCurrentFields());
        dateField.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
            public void insertUpdate(javax.swing.event.DocumentEvent e) { onDateChange(); }
            public void removeUpdate(javax.swing.event.DocumentEvent e) { onDateChange(); }
            public void changedUpdate(javax.swing.event.DocumentEvent e) { onDateChange(); }
        });

        reloadStudents();
        reloadTable();
    }

    private void reloadStudents() {
        try {
            studentBox.removeAllItems();
            List<Student> list = studentDao.findAll();
            for (Student s : list) studentBox.addItem(new StudentItem(s.getId(), s.getRollNo() + " - " + s.getName()));
        } catch (SQLException ex) {
            showError(ex);
        }
    }

    private void reloadTable() {
        try {
            tableModel.setRowCount(0);
            java.time.LocalDate selectedDate = null;
            try { selectedDate = dateField.getText().trim().isEmpty() ? null : java.time.LocalDate.parse(dateField.getText().trim()); } catch (Exception ignored) {}
            for (AttendanceRecord r : attendanceDao.findByFilters(null, selectedDate, selectedDate)) {
                tableModel.addRow(new Object[]{r.getId(), r.getStudentId(), r.getDate(), r.getStatus(), r.getCheckIn(), r.getCheckOut()});
            }
        } catch (SQLException ex) {
            showError(ex);
        }
    }

    private void onSave() {
        try {
            StudentItem item = (StudentItem) studentBox.getSelectedItem();
            if (item == null) { JOptionPane.showMessageDialog(this, "No students found. Add students first."); return; }
            LocalDate date = LocalDate.parse(dateField.getText().trim());
            String status = (String) statusBox.getSelectedItem();
            // Automated timing: if PRESENT, infer times based on existing record
            LocalTime in = null;
            LocalTime out = null;
            if ("PRESENT".equalsIgnoreCase(status)) {
                AttendanceRecord existing = attendanceDao.findByStudentAndDate(item.id, date);
                LocalTime now = LocalTime.now().withSecond(0).withNano(0);
                if (existing == null || existing.getCheckIn() == null) {
                    in = now; // first save of the day -> check-in now
                } else if (existing.getCheckOut() == null) {
                    in = existing.getCheckIn();
                    out = now; // second save -> check-out now
                } else {
                    // already have both; keep as-is
                    in = existing.getCheckIn();
                    out = existing.getCheckOut();
                }
            }
            AttendanceRecord r = new AttendanceRecord(null, item.id, date, status, in, out);
            attendanceDao.upsert(r);
            reloadTable();
            // Reflect latest values in the disabled fields for visibility
            AttendanceRecord updated = attendanceDao.findByStudentAndDate(item.id, date);
            inField.setText(updated != null && updated.getCheckIn() != null ? updated.getCheckIn().toString() : "");
            outField.setText(updated != null && updated.getCheckOut() != null ? updated.getCheckOut().toString() : "");
        } catch (Exception ex) {
            showError(ex);
        }
    }

    private void onDateChange() {
        reloadTable();
        refreshCurrentFields();
    }

    private void refreshCurrentFields() {
        try {
            StudentItem item = (StudentItem) studentBox.getSelectedItem();
            if (item == null) { inField.setText(""); outField.setText(""); return; }
            java.time.LocalDate date = null;
            try { date = java.time.LocalDate.parse(dateField.getText().trim()); } catch (Exception ignored) {}
            if (date == null) { inField.setText(""); outField.setText(""); return; }
            AttendanceRecord r = attendanceDao.findByStudentAndDate(item.id, date);
            if (r == null) { inField.setText(""); outField.setText(""); return; }
            inField.setText(r.getCheckIn() == null ? "" : r.getCheckIn().toString());
            outField.setText(r.getCheckOut() == null ? "" : r.getCheckOut().toString());
            if (r.getStatus() != null) statusBox.setSelectedItem(r.getStatus());
        } catch (Exception ignored) {}
    }

    private void onNowIn() {
        try {
            StudentItem item = (StudentItem) studentBox.getSelectedItem();
            if (item == null) { JOptionPane.showMessageDialog(this, "No students found."); return; }
            attendanceDao.checkIn(item.id, LocalDate.now(), LocalTime.now().withSecond(0).withNano(0));
            dateField.setText(LocalDate.now().toString());
            inField.setText(LocalTime.now().withSecond(0).withNano(0).toString());
            statusBox.setSelectedItem("PRESENT");
            reloadTable();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Already checked-in for today.", "Check-In Blocked", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void onNowOut() {
        try {
            StudentItem item = (StudentItem) studentBox.getSelectedItem();
            if (item == null) { JOptionPane.showMessageDialog(this, "No students found."); return; }
            attendanceDao.checkOut(item.id, LocalDate.now(), LocalTime.now().withSecond(0).withNano(0));
            dateField.setText(LocalDate.now().toString());
            outField.setText(LocalTime.now().withSecond(0).withNano(0).toString());
            statusBox.setSelectedItem("PRESENT");
            reloadTable();
        } catch (Exception ex) {
            String msg = ex.getMessage() != null && ex.getMessage().toLowerCase().contains("already checked-out")
                    ? "Already checked-out for today."
                    : "Please check-in first for today before checking out.";
            JOptionPane.showMessageDialog(this, msg, "Check-Out Blocked", JOptionPane.WARNING_MESSAGE);
        }
    }

    private LocalTime parseTimeOrNull(String s) {
        if (s == null || s.isEmpty()) return null;
        return LocalTime.parse(s + (s.length() == 5 ? ":00" : ""));
    }

    private void showError(Exception ex) {
        JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        ex.printStackTrace();
    }

    private static class StudentItem {
        final int id; final String name;
        StudentItem(int id, String name) { this.id = id; this.name = name; }
        public String toString() { return name + " (#" + id + ")"; }
    }
}

