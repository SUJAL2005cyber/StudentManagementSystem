package com.student.service;

import com.student.model.Student;
import java.util.List;

public interface StudentOperations {
    void addStudent(Student student);
    List<Student> viewStudents();
    Student searchStudent(int id);
    boolean updateStudent(Student student);
    boolean deleteStudent(int id);
}