package com.student.model;

public class Student extends Person {
    private int id;
    private String course;
    private double marks;

    public Student(int id, String name, String course, double marks) {
        super(name);
        this.id = id;
        this.course = course;
        this.marks = marks;
    }

    public int getId() {
        return id;
    }

    public String getCourse() {
        return course;
    }

    public double getMarks() {
        return marks;
    }

    public void setCourse(String course) {
        this.course = course;
    }

    public void setMarks(double marks) {
        this.marks = marks;
    }

    @Override
    public String getRole() {
        return "Student";
    }

    public String getGrade() {
        if (marks >= 90) return "A+";
        if (marks >= 75) return "A";
        if (marks >= 60) return "B";
        if (marks >= 40) return "C";
        return "Fail";
    }
}