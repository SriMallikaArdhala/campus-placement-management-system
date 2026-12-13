package com.codegnan.app.javaapp.dao;

import java.sql.*;
import java.util.Scanner;

import com.codegnan.app.javaapp.util.DBConnection;

public class JobDao
{

    public void addJob(Scanner sc) {

        System.out.print("Enter Company Name: ");
        String company = sc.nextLine().trim();

        System.out.print("Enter Job Title: ");
        String title = sc.nextLine().trim();

        System.out.print("Enter Minimum Percentage: ");

        if (!sc.hasNextDouble()) {            System.out.println("Enter a valid percentage!");
            sc.nextLine();
            return;
        }

        double minPercentage = sc.nextDouble();
        sc.nextLine();

        if (company.isEmpty() || title.isEmpty()
                || minPercentage < 0 || minPercentage > 100) {
            System.out.println("Invalid Job Details!");
            return;
        }

        String sql = "INSERT INTO jobs(company_name, job_title, min_percentage) VALUES (?, ?, ?)";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(
                     sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, company);
            ps.setString(2, title);
            ps.setDouble(3, minPercentage);

            ps.executeUpdate();

            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    System.out.println("Job Added Successfully!");
                    System.out.println("Generated Job ID: " + rs.getInt(1));
                }
            }

        } catch (SQLException e) {
            System.out.println("Error Adding Job: " + e.getMessage());
        }
    }

    public void viewAllJobs() {

        String sql = "SELECT * FROM jobs ORDER BY job_id";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            System.out.println("\n===== AVAILABLE JOBS =====");

            boolean found = false;

            while (rs.next()) {
                found = true;

                System.out.println("Job ID: " + rs.getInt("job_id"));
                System.out.println("Company: " + rs.getString("company_name"));
                System.out.println("Job Title: " + rs.getString("job_title"));
                System.out.println("Minimum Percentage: "
                        + rs.getDouble("min_percentage") + "%");
                System.out.println("--------------------------");
            }

            if (!found) {
                System.out.println("No Jobs Available!");
            }

        } catch (SQLException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }
}
