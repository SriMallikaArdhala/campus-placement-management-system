
package com.codegnan.app.javaapp.program;

import java.util.Scanner;

import com.codegnan.app.javaapp.service.StudentService;
import com.codegnan.app.javaapp.service.JobService;
import com.codegnan.app.javaapp.service.ApplicationService;
import com.codegnan.app.javaapp.service.ReportService;

public class Main {

    public static void main(String[] args) {

        Scanner sc = new Scanner(System.in);

        StudentService studentService = new StudentService();
        JobService jobService = new JobService();
        ApplicationService applicationService = new ApplicationService();
        ReportService reportService = new ReportService();

        int choice = -1;

        do {
            System.out.println("\n==========================================");
            System.out.println("     CAMPUS PLACEMENT MANAGEMENT SYSTEM");
            System.out.println("==========================================");
            System.out.println("1. Register Student");
            System.out.println("2. Admin Menu");
            System.out.println("3. Student Menu");
            System.out.println("0. Exit");
            System.out.print("Enter your choice: ");

            try {
                choice = Integer.parseInt(sc.nextLine().trim());
            } catch (NumberFormatException e) {
                System.out.println("Please enter a valid number!");
                continue;
            }

            switch (choice) {

                case 1:
                    studentService.registerStudent(sc);
                    break;

                case 2:

                    int adminChoice = -1;

                    do {
                        System.out.println("\n========== ADMIN MENU ==========");
                        System.out.println("1. View All Students");
                        System.out.println("2. Add a Job");
                        System.out.println("3. View All Jobs");
                        System.out.println("4. View All Applications");
                        System.out.println("5. Update Application Status");
                        System.out.println("6. View Reports");
                        System.out.println("0. Back to Main Menu");
                        System.out.print("Enter your choice: ");

                        try {
                            adminChoice = Integer.parseInt(sc.nextLine().trim());
                        } catch (NumberFormatException e) {
                            System.out.println("Please enter a valid number!");
                            continue;
                        }

                        switch (adminChoice) {

                            case 1:
                                studentService.viewAllStudents();
                                break;

                            case 2:
                                jobService.addJob(sc);
                                break;

                            case 3:
                                jobService.viewAllJobs();
                                break;

                            case 4:
                                applicationService.viewAllApplications();
                                break;

                            case 5:
                                applicationService.updateApplicationStatus(sc);
                                break;

                            case 6:
                                reportService.viewReports();
                                break;

                            case 0:
                                System.out.println("Returning to Main Menu...");
                                break;

                            default:
                                System.out.println("Invalid Admin Choice!");
                        }

                    } while (adminChoice != 0);

                    break;

                case 3:

                    System.out.print("Enter Student ID: ");

                    int studentId;

                    try {
                        studentId = Integer.parseInt(sc.nextLine().trim());
                    } catch (NumberFormatException e) {
                        System.out.println("Invalid Student ID!");
                        break;
                    }

                    int studentChoice = -1;

                    do {
                        System.out.println("\n========== STUDENT MENU ==========");
                        System.out.println("1. View My Profile");
                        System.out.println("2. View Available Jobs");
                        System.out.println("3. Apply for a Job");
                        System.out.println("4. View My Applications");
                        System.out.println("0. Back to Main Menu");
                        System.out.print("Enter your choice: ");

                        try {
                            studentChoice = Integer.parseInt(sc.nextLine().trim());
                        } catch (NumberFormatException e) {
                            System.out.println("Please enter a valid number!");
                            continue;
                        }

                        switch (studentChoice) {

                            case 1:
                                studentService.viewStudentProfile(studentId);
                                break;

                            case 2:
                                jobService.viewAllJobs();
                                break;

                            case 3:
                                applicationService.applyForJob(studentId, sc);
                                break;

                            case 4:
                                applicationService.viewStudentApplications(studentId);
                                break;

                            case 0:
                                System.out.println("Returning to Main Menu...");
                                break;

                            default:
                                System.out.println("Invalid Student Choice!");
                        }

                    } while (studentChoice != 0);

                    break;

                case 0:
                    System.out.println("\nThank You!");
                    System.out.println("Campus Placement Management System Closed.");
                    break;

                default:
                    System.out.println("Invalid Choice! Please Try Again.");
            }

        } while (choice != 0);

        sc.close();
    }
}
