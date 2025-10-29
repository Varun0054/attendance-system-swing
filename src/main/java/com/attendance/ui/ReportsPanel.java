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
import java.util.List;

public class ReportsPanel extends JPanel {
    private final JComboBox<StudentItem> studentBox = new JComboBox<>();
    private final JTextField fromField = new JTextField();
    private final JTextField toField = new JTextField();
    private final DefaultTableModel tableModel;
    private final AttendanceDao attendanceDao = new AttendanceDao();
    private final StudentDao studentDao = new StudentDao();

    public ReportsPanel() {
        setLayout(new BorderLayout(10, 10));

        JPanel filters = new JPanel(new GridLayout(1, 6, 8, 8));
        filters.add(new JLabel("Student"));
        filters.add(studentBox);
        filters.add(new JLabel("From (YYYY-MM-DD)"));
        fromField.setText(LocalDate.now().minusDays(7).toString());
        filters.add(fromField);
        filters.add(new JLabel("To (YYYY-MM-DD)"));
        toField.setText(LocalDate.now().toString());
        filters.add(toField);

        JButton filterBtn = new JButton("Filter");
        filters.add(filterBtn);

        add(filters, BorderLayout.NORTH);

        tableModel = new DefaultTableModel(new Object[]{"ID", "EmpID", "Date", "Status", "In", "Out"}, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        JTable table = new JTable(tableModel);
        add(new JScrollPane(table), BorderLayout.CENTER);

        filterBtn.addActionListener(e -> reloadTable());
        reloadStudents();
        reloadTable();
    }

    private void reloadStudents() {
        try {
            studentBox.removeAllItems();
            studentBox.addItem(new StudentItem(-1, "All"));
            List<Student> list = studentDao.findAll();
            for (Student s : list) studentBox.addItem(new StudentItem(s.getId(), s.getRollNo() + " - " + s.getName()));
        } catch (SQLException ex) {
            showError(ex);
        }
    }

    private void reloadTable() {
        try {
            tableModel.setRowCount(0);
            StudentItem selected = (StudentItem) studentBox.getSelectedItem();
            Integer empId = (selected == null || selected.id == -1) ? null : selected.id;
            LocalDate from = fromField.getText().trim().isEmpty() ? null : LocalDate.parse(fromField.getText().trim());
            LocalDate to = toField.getText().trim().isEmpty() ? null : LocalDate.parse(toField.getText().trim());
            for (AttendanceRecord r : attendanceDao.findByFilters(empId, from, to)) {
                tableModel.addRow(new Object[]{r.getId(), r.getStudentId(), r.getDate(), r.getStatus(), r.getCheckIn(), r.getCheckOut()});
            }
        } catch (Exception ex) {
            showError(ex);
        }
    }

    private void showError(Exception ex) {
        JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        ex.printStackTrace();
    }

    private static class StudentItem {
        final int id; final String name;
        StudentItem(int id, String name) { this.id = id; this.name = name; }
        public String toString() { return name; }
    }
}

