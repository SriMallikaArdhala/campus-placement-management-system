package com.codegnan.app.javaapp.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;
import java.util.Scanner;

import com.codegnan.app.javaapp.util.DBConnection;

public class ApplicationDao {

    // Apply for a job
    public void applyForJob(int studentId, Scanner sc) {

        System.out.print("Enter Job ID: ");
        int jobId;

        try {
            jobId = Integer.parseInt(sc.nextLine());

            if (jobId <= 0) {
                System.out.println("Invalid Job ID.");
                return;
            }

        } catch (NumberFormatException e) {
            System.out.println("Please enter a valid numeric Job ID.");
            return;
        }

        try (Connection con = DBConnection.getConnection()) {

            // Check whether student exists
            String studentSql =
                    "SELECT student_id FROM students WHERE student_id = ?";

            try (PreparedStatement ps = con.prepareStatement(studentSql)) {

                ps.setInt(1, studentId);

                try (ResultSet rs = ps.executeQuery()) {

                    if (!rs.next()) {
                        System.out.println("Student not found.");
                        return;
                    }
                }
            }

            // Check six semester marks and calculate average
            String marksSql =
                    "SELECT COUNT(*) AS total_marks, AVG(percentage) AS average " +
                            "FROM student_semester_marks WHERE student_id = ?";

            double average;

            try (PreparedStatement ps = con.prepareStatement(marksSql)) {

                ps.setInt(1, studentId);

                try (ResultSet rs = ps.executeQuery()) {

                    rs.next();

                    int totalMarks = rs.getInt("total_marks");

                    if (totalMarks != 6) {
                        System.out.println(
                                "Student must have exactly 6 semester marks."
                        );
                        return;
                    }

                    average = rs.getDouble("average");
                }
            }

            // Check whether job exists and get minimum percentage
            String jobSql =
                    "SELECT min_percentage FROM jobs WHERE job_id = ?";

            double minPercentage;

            try (PreparedStatement ps = con.prepareStatement(jobSql)) {

                ps.setInt(1, jobId);

                try (ResultSet rs = ps.executeQuery()) {

                    if (!rs.next()) {
                        System.out.println("Job not found.");
                        return;
                    }

                    minPercentage = rs.getDouble("min_percentage");
                }
            }

            // Check eligibility
            if (average < minPercentage) {

                System.out.println("You are not eligible for this job.");
                System.out.printf("Your Average: %.2f%%%n", average);
                System.out.printf("Required Percentage: %.2f%%%n",
                        minPercentage);

                return;
            }

            // Insert application
            String insertSql =
                    "INSERT INTO job_applications " +
                            "(student_id, job_id, application_status) " +
                            "VALUES (?, ?, 'PENDING')";

            try (PreparedStatement ps = con.prepareStatement(insertSql)) {

                ps.setInt(1, studentId);
                ps.setInt(2, jobId);

                int rows = ps.executeUpdate();

                if (rows > 0) {
                    System.out.println("Application submitted successfully!");
                    System.out.println("Application Status: PENDING");
                }
            }

        } catch (SQLIntegrityConstraintViolationException e) {

            System.out.println("You have already applied for this job.");

        } catch (SQLException e) {

            // MySQL duplicate-key error can also arrive as SQLException
            if ("23000".equals(e.getSQLState()) || e.getErrorCode() == 1062) {
                System.out.println("You have already applied for this job.");
            } else {
                System.out.println("Database Error: " + e.getMessage());
            }
        }
    }

    // View all applications (Admin)
    public void viewAllApplications() {

        String sql =
                "SELECT a.application_id, s.student_name, " +
                        "j.company_name, j.job_title, a.application_status " +
                        "FROM job_applications a " +
                        "JOIN students s ON a.student_id = s.student_id " +
                        "JOIN jobs j ON a.job_id = j.job_id " +
                        "ORDER BY a.application_id";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            boolean found = false;

            System.out.println("\n--- ALL APPLICATIONS ---");

            while (rs.next()) {

                found = true;

                System.out.println(
                        "Application ID: " + rs.getInt("application_id")
                );

                System.out.println(
                        "Student Name: " + rs.getString("student_name")
                );

                System.out.println(
                        "Company: " + rs.getString("company_name")
                );

                System.out.println(
                        "Job Title: " + rs.getString("job_title")
                );

                System.out.println(
                        "Status: " + rs.getString("application_status")
                );

                System.out.println("-------------------------");
            }

            if (!found) {
                System.out.println("No applications found.");
            }

        } catch (SQLException e) {
            System.out.println("Database Error: " + e.getMessage());
        }
    }

    // View applications of a particular student
    public void viewStudentApplications(int studentId) {

        String sql =
                "SELECT a.application_id, j.company_name, " +
                        "j.job_title, a.application_status " +
                        "FROM job_applications a " +
                        "JOIN jobs j ON a.job_id = j.job_id " +
                        "WHERE a.student_id = ? " +
                        "ORDER BY a.application_id";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, studentId);

            try (ResultSet rs = ps.executeQuery()) {

                boolean found = false;

                System.out.println("\n--- MY APPLICATIONS ---");

                while (rs.next()) {

                    found = true;

                    System.out.println(
                            "Application ID: " +
                                    rs.getInt("application_id")
                    );

                    System.out.println(
                            "Company: " + rs.getString("company_name")
                    );

                    System.out.println(
                            "Job Title: " + rs.getString("job_title")
                    );

                    System.out.println(
                            "Status: " +
                                    rs.getString("application_status")
                    );

                    System.out.println("-------------------------");
                }

                if (!found) {
                    System.out.println("You have not applied for any jobs.");
                }
            }

        } catch (SQLException e) {
            System.out.println("Database Error: " + e.getMessage());
        }
    }

    // Update application status (Admin)
    public void updateApplicationStatus(Scanner sc) {

        int applicationId;

        System.out.print("Enter Application ID: ");

        try {
            applicationId = Integer.parseInt(sc.nextLine());

            if (applicationId <= 0) {
                System.out.println("Invalid Application ID.");
                return;
            }

        } catch (NumberFormatException e) {
            System.out.println("Enter a valid numeric Application ID.");
            return;
        }

        System.out.print("Enter New Status (SELECTED/REJECTED): ");
        String status = sc.nextLine().trim().toUpperCase();

        if (!status.equals("SELECTED") && !status.equals("REJECTED")) {
            System.out.println("Invalid status. Enter SELECTED or REJECTED.");
            return;
        }

        String sql =
                "UPDATE job_applications " +
                        "SET application_status = ? " +
                        "WHERE application_id = ? " +
                        "AND application_status = 'PENDING'";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, status);
            ps.setInt(2, applicationId);

            int rows = ps.executeUpdate();

            if (rows > 0) {
                System.out.println("Application status updated successfully!");
            } else {
                System.out.println(
                        "Update failed. Application not found or already decided."
                );
            }

        } catch (SQLException e) {
            System.out.println("Database Error: " + e.getMessage());
        }
    }
}