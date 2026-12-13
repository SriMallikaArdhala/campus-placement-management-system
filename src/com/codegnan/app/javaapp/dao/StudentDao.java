package com.codegnan.app.javaapp.dao;

import java.sql.*;
import java.util.*;

import com.codegnan.app.javaapp.util.DBConnection;

public class StudentDao {

    // 1. Register Student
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
        int total = 0;

        for (int i = 0; i < 6; i++) {

            System.out.print("Enter Semester " + (i + 1) + " Percentage: ");

            try {
                marks[i] = Integer.parseInt(sc.nextLine().trim());
            } catch (NumberFormatException e) {
                System.out.println("Invalid input! Enter an integer mark.");
                return;
            }

            if (marks[i] < 0 || marks[i] > 100) {
                System.out.println("Marks must be between 0 and 100!");
                return;
            }

            total += marks[i];
        }

        double average = total / 6.0;

        System.out.print("Enter Skills (comma separated): ");
        String skillInput = sc.nextLine();

        Set<String> skills = new HashSet<>();

        for (String skill : skillInput.split(",")) {
            String formattedSkill =
                    skill.trim().toUpperCase(Locale.ROOT);

            if (!formattedSkill.isEmpty()) {
                skills.add(formattedSkill);
            }
        }

        String studentSql =
                "INSERT INTO students(student_name, department) VALUES (?, ?)";

        String marksSql =
                "INSERT INTO student_semester_marks " +
                        "(student_id, semester_no, percentage) VALUES (?, ?, ?)";

        String skillsSql =
                "INSERT INTO student_skills(student_id, skill_name) VALUES (?, ?)";

        try (Connection con = DBConnection.getConnection()) {

            con.setAutoCommit(false);

            try {

                int studentId;

                // Insert student and get generated ID
                try (PreparedStatement ps = con.prepareStatement(
                        studentSql, Statement.RETURN_GENERATED_KEYS)) {

                    ps.setString(1, name);
                    ps.setString(2, department);
                    ps.executeUpdate();

                    try (ResultSet rs = ps.getGeneratedKeys()) {
                        if (!rs.next()) {
                            throw new SQLException("Student ID was not generated!");
                        }

                        studentId = rs.getInt(1);
                    }
                }

                // Batch insert six semester marks
                try (PreparedStatement ps = con.prepareStatement(marksSql)) {

                    for (int i = 0; i < 6; i++) {
                        ps.setInt(1, studentId);
                        ps.setInt(2, i + 1);
                        ps.setInt(3, marks[i]);
                        ps.addBatch();
                    }

                    ps.executeBatch();
                }

                // Batch insert unique skills
                if (!skills.isEmpty()) {

                    try (PreparedStatement ps = con.prepareStatement(skillsSql)) {

                        for (String skill : skills) {
                            ps.setInt(1, studentId);
                            ps.setString(2, skill);
                            ps.addBatch();
                        }

                        ps.executeBatch();
                    }
                }

                con.commit();

                System.out.println("\nStudent Registered Successfully!");
                System.out.println("Student ID: " + studentId);
                System.out.printf("Average Percentage: %.2f%%%n", average);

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

    // 2. View All Students with Marks and Skills
    public void viewAllStudents() {

        String sql =
                "SELECT student_id, student_name, department " +
                        "FROM students ORDER BY student_id";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            System.out.println("\n===== ALL STUDENTS =====");

            boolean found = false;

            while (rs.next()) {

                found = true;

                int studentId = rs.getInt("student_id");

                System.out.println("\nStudent ID: " + studentId);
                System.out.println("Name: " + rs.getString("student_name"));
                System.out.println("Department: " + rs.getString("department"));

                displayMarksAndSkills(con, studentId);
                System.out.println("--------------------------------");
            }

            if (!found) {
                System.out.println("No Students Found!");
            }

        } catch (SQLException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    // 3. View Student Profile
    public void viewStudentProfile(int studentId) {

        String sql =
                "SELECT student_id, student_name, department " +
                        "FROM students WHERE student_id = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, studentId);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {

                    System.out.println("\n===== STUDENT PROFILE =====");
                    System.out.println("Student ID: " + rs.getInt("student_id"));
                    System.out.println("Name: " + rs.getString("student_name"));
                    System.out.println("Department: " + rs.getString("department"));

                    displayMarksAndSkills(con, studentId);

                } else {
                    System.out.println("Student Not Found!");
                }
            }

        } catch (SQLException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    // 4. Display Semester Marks and Skills
    private void displayMarksAndSkills(Connection con, int studentId)
            throws SQLException {

        String marksSql =
                "SELECT semester_no, percentage " +
                        "FROM student_semester_marks " +
                        "WHERE student_id = ? ORDER BY semester_no";

        String skillsSql =
                "SELECT skill_name FROM student_skills " +
                        "WHERE student_id = ? ORDER BY skill_name";

        double total = 0;
        int count = 0;

        System.out.println("Semester Marks:");

        try (PreparedStatement ps = con.prepareStatement(marksSql)) {

            ps.setInt(1, studentId);

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {

                    System.out.println(
                            "Semester " + rs.getInt("semester_no") +
                                    ": " + rs.getDouble("percentage") + "%"
                    );

                    total += rs.getDouble("percentage");
                    count++;
                }
            }
        }

        if (count == 6) {
            System.out.printf("Average: %.2f%%%n", total / count);
        } else {
            System.out.println("Warning: Expected 6 semester marks, found " + count);
        }

        System.out.print("Skills: ");

        boolean hasSkills = false;

        try (PreparedStatement ps = con.prepareStatement(skillsSql)) {

            ps.setInt(1, studentId);

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {

                    if (hasSkills) {
                        System.out.print(", ");
                    }

                    System.out.print(rs.getString("skill_name"));
                    hasSkills = true;
                }
            }
        }

        if (!hasSkills) {
            System.out.print("No skills added");
        }

        System.out.println();
    }
}
