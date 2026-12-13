
package com.codegnan.app.javaapp.service;

import com.codegnan.app.javaapp.dao.ApplicationDao;

import java.util.Scanner;

public class ApplicationService {

    private ApplicationDao applicationDAO = new ApplicationDao();

    public void applyForJob(int studentId, Scanner sc) {
        applicationDAO.applyForJob(studentId, sc);
    }

    public void viewAllApplications() {
        applicationDAO.viewAllApplications();
    }

    public void viewStudentApplications(int studentId) {
        applicationDAO.viewStudentApplications(studentId);
    }

    public void updateApplicationStatus(Scanner sc) {
        applicationDAO.updateApplicationStatus(sc);
    }
}
