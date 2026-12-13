
package com.codegnan.app.javaapp.dao;

import java.sql.*;
import java.util.Scanner;

import com.codegnan.app.javaapp.util.DBConnection;

public class ApplicationDao {

    public void applyForJob(int studentId, Scanner sc) {

        System.out.print("Enter Job ID: ");

        if (!sc.hasNextInt()) {
            System.out.println("Invalid Job ID!");
            sc.nextLine();
            return;
        }

        int jobId = sc.nextInt();
        sc.nextLine();

        String studentSql =
                "SELECT AVG(percentage) FROM student_semester_marks WHERE student_id = ?";

        String jobSql =
                "SELECT min_percentage FROM jobs WHERE job_id = ?";

        String insertSql =
                "INSERT INTO job_applications(student_id, job_id, application_status) VALUES (?, ?, 'PENDING')";

        try (Connection con = DBConnection.getConnection()) {

            double average;

            try (PreparedStatement ps = con.prepareStatement(studentSql)) {
                ps.setInt(1, studentId);

                try (ResultSet rs = ps.executeQuery()) {
                    if (!rs.next() || rs.getObject(1) == null) {
                        System.out.println("Student Marks Not Found!");
                        return;
                    }
                    average = rs.getDouble(1);
                }
            }

            double minimum;

            try (PreparedStatement ps = con.prepareStatement(jobSql)) {
                ps.setInt(1, jobId);

                try (ResultSet rs = ps.executeQuery()) {
                    if (!rs.next()) {
                        System.out.println("Job Not Found!");
                        return;
                    }
                    minimum = rs.getDouble("min_percentage");
                }
            }

            if (average < minimum) {
                System.out.println("You are not eligible for this job!");
                System.out.println("Your Average: " + average);
                System.out.println("Required Percentage: " + minimum);
                return;
            }

            try (PreparedStatement ps = con.prepareStatement(insertSql)) {
                ps.setInt(1, studentId);
                ps.setInt(2, jobId);

                ps.executeUpdate();

                System.out.println("Job Applied Successfully!");
                System.out.println("Application Status: PENDING");
            }

        } catch (SQLIntegrityConstraintViolationException e) {
            System.out.println("You have already applied for this job!");
        } catch (SQLException e) {
            System.out.println("Application Error: " + e.getMessage());
        }
    }

    public void viewAllApplications() {

        String sql =
                "SELECT a.application_id, a.student_id, s.student_name, " +
                        "a.job_id, j.company_name, j.job_title, a.application_status " +
                        "FROM job_applications a " +
                        "JOIN students s ON a.student_id = s.student_id " +
                        "JOIN jobs j ON a.job_id = j.job_id " +
                        "ORDER BY a.application_id";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            System.out.println("\n===== ALL APPLICATIONS =====");

            boolean found = false;

            while (rs.next()) {
                found = true;

                System.out.println("Application ID: " + rs.getInt("application_id"));
                System.out.println("Student ID: " + rs.getInt("student_id"));
                System.out.println("Student Name: " + rs.getString("student_name"));
                System.out.println("Company: " + rs.getString("company_name"));
                System.out.println("Job: " + rs.getString("job_title"));
                System.out.println("Status: " + rs.getString("application_status"));
                System.out.println("----------------------------");
            }

            if (!found) {
                System.out.println("No Applications Found!");
            }

        } catch (SQLException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    public void viewStudentApplications(int studentId) {

        String sql =
                "SELECT a.application_id, j.company_name, j.job_title, " +
                        "a.application_status " +
                        "FROM job_applications a " +
                        "JOIN jobs j ON a.job_id = j.job_id " +
                        "WHERE a.student_id = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, studentId);

            try (ResultSet rs = ps.executeQuery()) {

                System.out.println("\n===== MY APPLICATIONS =====");

                boolean found = false;

                while (rs.next()) {
                    found = true;

                    System.out.println("Application ID: "
                            + rs.getInt("application_id"));
                    System.out.println("Company: " + rs.getString("company_name"));
                    System.out.println("Job: " + rs.getString("job_title"));
                    System.out.println("Status: "
                            + rs.getString("application_status"));
                    System.out.println("----------------------------");
                }

                if (!found) {
                    System.out.println("No Applications Found!");
                }
            }

        } catch (SQLException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    public void updateApplicationStatus(Scanner sc) {

        System.out.print("Enter Application ID: ");

        if (!sc.hasNextInt()) {
            System.out.println("Invalid Application ID!");
            sc.nextLine();
            return;
        }

        int applicationId = sc.nextInt();
        sc.nextLine();

        System.out.print("Enter New Status (SELECTED/REJECTED): ");
        String status = sc.nextLine().trim().toUpperCase();

        if (!status.equals("SELECTED") && !status.equals("REJECTED")) {
            System.out.println("Invalid Status!");
            return;
        }

        String sql =
                "UPDATE job_applications SET application_status = ? " +
                        "WHERE application_id = ? AND application_status = 'PENDING'";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, status);
            ps.setInt(2, applicationId);

            int rows = ps.executeUpdate();

            if (rows == 1) {
                System.out.println("Application Status Updated Successfully!");
            } else {
                System.out.println(
                        "Application Not Found or Already Decided!");
            }

        } catch (SQLException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    public void viewReports() {

        String totalSql =
                "SELECT (SELECT COUNT(*) FROM students) AS total_students, " +
                        "(SELECT COUNT(*) FROM jobs) AS total_jobs, " +
                        "(SELECT COUNT(*) FROM job_applications) AS total_applications";

        String statusSql =
                "SELECT application_status, COUNT(*) AS application_count " +
                        "FROM job_applications GROUP BY application_status";

        try (Connection con = DBConnection.getConnection()) {

            try (PreparedStatement ps = con.prepareStatement(totalSql);
                 ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {
                    System.out.println("\n===== PLACEMENT REPORTS =====");
                    System.out.println("Total Students: "
                            + rs.getInt("total_students"));
                    System.out.println("Total Jobs: "
                            + rs.getInt("total_jobs"));
                    System.out.println("Total Applications: "
                            + rs.getInt("total_applications"));
                }
            }

            int pending = 0;
            int selected = 0;
            int rejected = 0;

            try (PreparedStatement ps = con.prepareStatement(statusSql);
                 ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {
                    String status = rs.getString("application_status");
                    int count = rs.getInt("application_count");

                    if ("PENDING".equals(status)) {
                        pending = count;
                    } else if ("SELECTED".equals(status)) {
                        selected = count;
                    } else if ("REJECTED".equals(status)) {
                        rejected = count;
                    }
                }
            }

            System.out.println("Pending Applications: " + pending);
            System.out.println("Selected Applications: " + selected);
            System.out.println("Rejected Applications: " + rejected);

        } catch (SQLException e) {
            System.out.println("Report Error: " + e.getMessage());
        }
    }
}
