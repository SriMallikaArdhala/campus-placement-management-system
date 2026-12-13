
package com.codegnan.app.javaapp.dao;

import java.sql.*;
import java.util.*;

import com.codegnan.app.javaapp.util.DBConnection;

public class StudentDao{

    public void registerStudent(Scanner sc) {

        System.out.print("Enter Student Name: ");
        String name = sc.nextLine().trim();

        System.out.print("Enter Department: ");
        String department = sc.nextLine().trim();

        if (name.isEmpty() || department.isEmpty()) {
            System.out.println("Name and Department cannot be empty!");
            return;
        }

        int[] marks = new int[6];
        double total = 0;

        for (int i = 0; i < 6; i++) {
            System.out.print("Enter Semester " + (i + 1) + " Percentage: ");

            if (!sc.hasNextInt()) {
                System.out.println("Enter a valid integer!");
                sc.nextLine();
                return;
            }

            marks[i] = sc.nextInt();
            sc.nextLine();

            if (marks[i] < 0 || marks[i] > 100) {
                System.out.println("Marks must be between 0 and 100!");
                return;
            }

            total += marks[i];
        }

        double average = total / 6;

        System.out.print("Enter Skills (comma separated): ");
        String skillInput = sc.nextLine();

        Set<String> skills = new LinkedHashSet<>();

        for (String skill : skillInput.split(",")) {
            if (!skill.trim().isEmpty()) {
                skills.add(skill.trim().toUpperCase(Locale.ROOT));
            }
        }

        String studentSql =
                "INSERT INTO students(student_name, department) VALUES (?, ?)";

        String marksSql =
                "INSERT INTO student_semester_marks(student_id, semester_no, percentage) VALUES (?, ?, ?)";

        String skillsSql =
                "INSERT INTO student_skills(student_id, skill_name) VALUES (?, ?)";

        try (Connection con = DBConnection.getConnection()) {

            con.setAutoCommit(false);

            try {
                int studentId;

                try (PreparedStatement ps = con.prepareStatement(
                        studentSql, Statement.RETURN_GENERATED_KEYS)) {

                    ps.setString(1, name);
                    ps.setString(2, department);
                    ps.executeUpdate();

                    try (ResultSet rs = ps.getGeneratedKeys()) {
                        if (!rs.next()) {
                            throw new SQLException("Student ID not generated!");
                        }
                        studentId = rs.getInt(1);
                    }
                }

                try (PreparedStatement ps = con.prepareStatement(marksSql)) {

                    for (int i = 0; i < 6; i++) {
                        ps.setInt(1, studentId);
                        ps.setInt(2, i + 1);
                        ps.setInt(3, marks[i]);
                        ps.addBatch();
                    }

                    ps.executeBatch();
                }

                try (PreparedStatement ps = con.prepareStatement(skillsSql)) {

                    for (String skill : skills) {
                        ps.setInt(1, studentId);
                        ps.setString(2, skill);
                        ps.addBatch();
                    }

                    if (!skills.isEmpty()) {
                        ps.executeBatch();
                    }
                }

                con.commit();

                System.out.println("\nStudent Registered Successfully!");
                System.out.println("Student ID: " + studentId);
                System.out.println("Average Percentage: " + average);

            } catch (SQLException e) {
                con.rollback();
                System.out.println("Registration Failed: " + e.getMessage());
            } finally {
                con.setAutoCommit(true);
            }

        } catch (SQLException e) {
            System.out.println("Database Error: " + e.getMessage());
        }
    }

    public void viewAllStudents() {

        String sql = "SELECT student_id, student_name, department FROM students";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            System.out.println("\n===== ALL STUDENTS =====");

            boolean found = false;

            while (rs.next()) {
                found = true;

                System.out.println("ID: " + rs.getInt("student_id"));
                System.out.println("Name: " + rs.getString("student_name"));
                System.out.println("Department: " + rs.getString("department"));
                System.out.println("-----------------------");
            }

            if (!found) {
                System.out.println("No Students Found!");
            }

        } catch (SQLException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    public void viewStudentProfile(int studentId) {

        String sql =
                "SELECT s.student_id, s.student_name, s.department, " +
                        "AVG(m.percentage) AS average_percentage " +
                        "FROM students s " +
                        "LEFT JOIN student_semester_marks m ON s.student_id = m.student_id " +
                        "WHERE s.student_id = ? GROUP BY s.student_id, s.student_name, s.department";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, studentId);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {
                    System.out.println("\n===== STUDENT PROFILE =====");
                    System.out.println("ID: " + rs.getInt("student_id"));
                    System.out.println("Name: " + rs.getString("student_name"));
                    System.out.println("Department: " + rs.getString("department"));
                    System.out.printf("Average: %.2f%%%n",
                            rs.getDouble("average_percentage"));
                } else {
                    System.out.println("Student Not Found!");
                }
            }

        } catch (SQLException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }
}
