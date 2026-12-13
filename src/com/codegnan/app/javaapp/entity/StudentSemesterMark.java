
package com.codegnan.app.javaapp.entity;

public class StudentSemesterMark {

    private int studentId;
    private int semesterNo;
    private double percentage;

    public StudentSemesterMark() {
    }

    public StudentSemesterMark(int studentId, int semesterNo,
                               double percentage) {
        this.studentId = studentId;
        this.semesterNo = semesterNo;
        this.percentage = percentage;
    }

    public int getStudentId() {
        return studentId;
    }

    public void setStudentId(int studentId) {
        this.studentId = studentId;
    }

    public int getSemesterNo() {
        return semesterNo;
    }

    public void setSemesterNo(int semesterNo) {
        this.semesterNo = semesterNo;
    }

    public double getPercentage() {
        return percentage;
    }

    public void setPercentage(double percentage) {
        this.percentage = percentage;
    }
}
