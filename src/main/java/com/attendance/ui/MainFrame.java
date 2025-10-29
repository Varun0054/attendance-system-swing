package com.attendance.ui;

import javax.swing.*;
import java.awt.*;

public class MainFrame extends JFrame {
    public MainFrame() {
        super("Attendance System");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(900, 600);
        setLocationRelativeTo(null);

        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("Students", new StudentsPanel());
        tabs.addTab("Attendance", new AttendancePanel());
        tabs.addTab("Reports", new ReportsPanel());

        setLayout(new BorderLayout());
        add(tabs, BorderLayout.CENTER);
    }
}

