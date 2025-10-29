package com.attendance.model;

public class Student {
    private Integer id;
    private String rollNo;
    private String name;
    private String course;
    private String semester;

    public Student() {}

    public Student(Integer id, String rollNo, String name, String course, String semester) {
        this.id = id;
        this.rollNo = rollNo;
        this.name = name;
        this.course = course;
        this.semester = semester;
    }

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }
    public String getRollNo() { return rollNo; }
    public void setRollNo(String rollNo) { this.rollNo = rollNo; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getCourse() { return course; }
    public void setCourse(String course) { this.course = course; }
    public String getSemester() { return semester; }
    public void setSemester(String semester) { this.semester = semester; }
}

