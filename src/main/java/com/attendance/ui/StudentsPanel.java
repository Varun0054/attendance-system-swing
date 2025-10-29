package com.attendance.ui;

import com.attendance.dao.StudentDao;
import com.attendance.model.Student;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.SQLException;
import java.util.List;

public class StudentsPanel extends JPanel {
    private final DefaultTableModel tableModel;
    private final JTable table;
    private final JTextField rollField = new JTextField();
    private final JTextField nameField = new JTextField();
    private final JTextField courseField = new JTextField();
    private final JTextField semesterField = new JTextField();
    private final StudentDao dao = new StudentDao();

    public StudentsPanel() {
        setLayout(new BorderLayout(10, 10));

        tableModel = new DefaultTableModel(new Object[]{"ID", "Roll No", "Name", "Course", "Semester"}, 0) {
            public boolean isCellEditable(int row, int column) { return false; }
        };
        table = new JTable(tableModel);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        add(new JScrollPane(table), BorderLayout.CENTER);

        JPanel form = new JPanel(new GridLayout(2, 6, 8, 8));
        form.add(new JLabel("Roll No"));
        form.add(rollField);
        form.add(new JLabel("Name"));
        form.add(nameField);
        form.add(new JLabel("Course"));
        form.add(courseField);
        form.add(new JLabel("Semester"));
        form.add(semesterField);
        JButton addBtn = new JButton("Add");
        JButton updateBtn = new JButton("Update");
        JButton deleteBtn = new JButton("Delete");
        form.add(addBtn);
        form.add(updateBtn);
        form.add(deleteBtn);
        add(form, BorderLayout.SOUTH);

        addBtn.addActionListener(e -> onAdd());
        updateBtn.addActionListener(e -> onUpdate());
        deleteBtn.addActionListener(e -> onDelete());
        table.getSelectionModel().addListSelectionListener(e -> onSelect());

        reload();
    }

    private void reload() {
        try {
            List<Student> list = dao.findAll();
            tableModel.setRowCount(0);
            for (Student s : list) {
                tableModel.addRow(new Object[]{s.getId(), s.getRollNo(), s.getName(), s.getCourse(), s.getSemester()});
            }
        } catch (SQLException ex) { showError(ex); }
    }

    private void onAdd() {
        try {
            Student s = new Student(null, rollField.getText().trim(), nameField.getText().trim(), courseField.getText().trim(), semesterField.getText().trim());
            if (s.getRollNo().isEmpty() || s.getName().isEmpty()) { JOptionPane.showMessageDialog(this, "Roll No and Name required"); return; }
            dao.create(s);
            clearForm();
            reload();
        } catch (SQLException ex) { showError(ex); }
    }

    private void onUpdate() {
        int row = table.getSelectedRow();
        if (row < 0) { JOptionPane.showMessageDialog(this, "Select a row first"); return; }
        Integer id = (Integer) tableModel.getValueAt(row, 0);
        try {
            Student s = new Student(id, rollField.getText().trim(), nameField.getText().trim(), courseField.getText().trim(), semesterField.getText().trim());
            dao.update(s);
            clearForm();
            reload();
        } catch (SQLException ex) { showError(ex); }
    }

    private void onDelete() {
        int row = table.getSelectedRow();
        if (row < 0) { JOptionPane.showMessageDialog(this, "Select a row first"); return; }
        Integer id = (Integer) tableModel.getValueAt(row, 0);
        if (JOptionPane.showConfirmDialog(this, "Delete student #" + id + "?", "Confirm", JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION) return;
        try { dao.delete(id); clearForm(); reload(); } catch (SQLException ex) { showError(ex); }
    }

    private void onSelect() {
        int row = table.getSelectedRow();
        if (row >= 0) {
            rollField.setText(String.valueOf(tableModel.getValueAt(row, 1)));
            nameField.setText(String.valueOf(tableModel.getValueAt(row, 2)));
            courseField.setText(String.valueOf(tableModel.getValueAt(row, 3)));
            semesterField.setText(String.valueOf(tableModel.getValueAt(row, 4)));
        }
    }

    private void clearForm() {
        rollField.setText("");
        nameField.setText("");
        courseField.setText("");
        semesterField.setText("");
        table.clearSelection();
    }

    private void showError(Exception ex) {
        JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        ex.printStackTrace();
    }
}

