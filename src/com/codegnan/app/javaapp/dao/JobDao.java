
package com.codegnan.app.javaapp.dao;

import java.sql.*;
import java.util.Scanner;

import com.codegnan.app.javaapp.util.DBConnection;

public class JobDao {

    // 1. Add Job
    public void addJob(Scanner sc) {

        System.out.print("Enter Company Name: ");
        String company = sc.nextLine().trim();

        if (company.isEmpty()) {
            System.out.println("Company Name cannot be empty!");
            return;
        }

        System.out.print("Enter Job Title: ");
        String title = sc.nextLine().trim();

        if (title.isEmpty()) {
            System.out.println("Job Title cannot be empty!");
            return;
        }

        double minPercentage;

        System.out.print("Enter Minimum Percentage: ");

        try {
            minPercentage = Double.parseDouble(sc.nextLine().trim());
        } catch (NumberFormatException e) {
            System.out.println("Please enter a valid percentage!");
            return;
        }

        if (minPercentage < 0 || minPercentage > 100) {
            System.out.println("Minimum Percentage must be between 0 and 100!");
            return;
        }

        String sql =
                "INSERT INTO jobs(company_name, job_title, min_percentage) " +
                        "VALUES (?, ?, ?)";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(
                     sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, company);
            ps.setString(2, title);
            ps.setDouble(3, minPercentage);

            int rows = ps.executeUpdate();

            if (rows == 1) {

                try (ResultSet rs = ps.getGeneratedKeys()) {

                    if (rs.next()) {
                        System.out.println("\nJob Added Successfully!");
                        System.out.println("Generated Job ID: " + rs.getInt(1));
                    } else {
                        System.out.println("Job saved, but Job ID could not be retrieved.");
                    }
                }
            }

        } catch (SQLException e) {
            System.out.println("Error Adding Job: " + e.getMessage());
        }
    }

    // 2. View All Jobs
    public void viewAllJobs() {

        String sql =
                "SELECT job_id, company_name, job_title, min_percentage " +
                        "FROM jobs ORDER BY job_id";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            System.out.println("\n========== AVAILABLE JOBS ==========");

            boolean found = false;

            while (rs.next()) {

                found = true;

                System.out.println("\nJob ID: " + rs.getInt("job_id"));
                System.out.println("Company: " + rs.getString("company_name"));
                System.out.println("Job Title: " + rs.getString("job_title"));

                System.out.printf(
                        "Minimum Percentage: %.2f%%%n",
                        rs.getDouble("min_percentage")
                );

                System.out.println("------------------------------------");
            }

            if (!found) {
                System.out.println("No Jobs Found!");
            }

        } catch (SQLException e) {
            System.out.println("Error Fetching Jobs: " + e.getMessage());
        }
    }
}
