package com.student.service;

import com.student.model.Student;
import java.util.ArrayList;
import java.util.List;

public class StudentService implements StudentOperations {

    private final ArrayList<Student> students = new ArrayList<>();

    @Override
    public void addStudent(Student student) {
        validate(student);

        if (searchStudent(student.getId()) != null) {
            throw new IllegalArgumentException("Student ID already exists");
        }

        students.add(student);
    }

    @Override
    public List<Student> viewStudents() {
        return new ArrayList<>(students);
    }

    @Override
    public Student searchStudent(int id) {
        for (Student student : students) {
            if (student.getId() == id) {
                return student;
            }
        }
        return null;
    }

    @Override
    public boolean updateStudent(Student student) {
        validate(student);

        for (int i = 0; i < students.size(); i++) {
            if (students.get(i).getId() == student.getId()) {
                students.set(i, student);
                return true;
            }
        }
        return false;
    }

    @Override
    public boolean deleteStudent(int id) {
        return students.removeIf(student -> student.getId() == id);
    }

    private void validate(Student student) {
        if (student.getId() <= 0) {
            throw new IllegalArgumentException("Invalid student ID");
        }

        if (student.getName().isBlank() || student.getCourse().isBlank()) {
            throw new IllegalArgumentException("Name and course are required");
        }

        if (!Double.isFinite(student.getMarks()) ||
                student.getMarks() < 0 || student.getMarks() > 100) {
            throw new IllegalArgumentException("Marks must be between 0 and 100");
        }
    }
}