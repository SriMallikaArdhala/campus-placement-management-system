
package com.codegnan.app.javaapp.service;

import java.util.Scanner;
import com.codegnan.app.javaapp.dao.StudentDao;

public class StudentService {

    private StudentDao studentDAO = new StudentDao();

    public void registerStudent(Scanner sc) {
        studentDAO.registerStudent(sc);
    }

    public void viewAllStudents() {
        studentDAO.viewAllStudents();
    }

    public void viewStudentProfile(int studentId) {
        studentDAO.viewStudentProfile(studentId);
    }
}
