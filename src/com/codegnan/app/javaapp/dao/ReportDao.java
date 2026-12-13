package com.codegnan.app.javaapp.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import com.codegnan.app.javaapp.util.DBConnection;

public class ReportDao{

    public void viewReports() {

        String totalSql =
                "SELECT " +
                        "(SELECT COUNT(*) FROM students) AS total_students, " +
                        "(SELECT COUNT(*) FROM jobs) AS total_jobs, " +
                        "(SELECT COUNT(*) FROM job_applications) AS total_applications";

        String statusSql =
                "SELECT application_status, COUNT(*) AS total " +
                        "FROM job_applications " +
                        "GROUP BY application_status";

        int totalStudents = 0;
        int totalJobs = 0;
        int totalApplications = 0;

        int pending = 0;
        int selected = 0;
        int rejected = 0;

        try (Connection con = DBConnection.getConnection()) {

            try (PreparedStatement ps = con.prepareStatement(totalSql);
                 ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {
                    totalStudents = rs.getInt("total_students");
                    totalJobs = rs.getInt("total_jobs");
                    totalApplications = rs.getInt("total_applications");
                }
            }

            try (PreparedStatement ps = con.prepareStatement(statusSql);
                 ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {

                    String status = rs.getString("application_status");
                    int count = rs.getInt("total");

                    if ("PENDING".equals(status)) {
                        pending = count;
                    } else if ("SELECTED".equals(status)) {
                        selected = count;
                    } else if ("REJECTED".equals(status)) {
                        rejected = count;
                    }
                }
            }

            System.out.println("\n========== PLACEMENT REPORT ==========");
            System.out.println("Total Students     : " + totalStudents);
            System.out.println("Total Jobs         : " + totalJobs);
            System.out.println("Total Applications : " + totalApplications);

            System.out.println("--------------------------------------");
            System.out.println("Pending Applications  : " + pending);
            System.out.println("Selected Applications : " + selected);
            System.out.println("Rejected Applications : " + rejected);

            System.out.println("--------------------------------------");

            int statusTotal = pending + selected + rejected;

            System.out.println("Status Count Total : " + statusTotal);

            if (statusTotal == totalApplications) {
                System.out.println("Report Verification: PASSED");
            } else {
                System.out.println("Report Verification: FAILED");
            }

            System.out.println("======================================");

        } catch (SQLException e) {
            System.out.println("Report Error: " + e.getMessage());
        }
    }
}