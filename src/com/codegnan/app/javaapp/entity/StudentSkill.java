
package com.codegnan.app.javaapp.entity;

public class StudentSkill {

    private int skillId;
    private int studentId;
    private String skillName;

    public StudentSkill() {
    }

    public StudentSkill(int skillId, int studentId, String skillName) {
        this.skillId = skillId;
        this.studentId = studentId;
        this.skillName = skillName;
    }

    public int getSkillId() {
        return skillId;
    }

    public void setSkillId(int skillId) {
        this.skillId = skillId;
    }

    public int getStudentId() {
        return studentId;
    }

    public void setStudentId(int studentId) {
        this.studentId = studentId;
    }

    public String getSkillName() {
        return skillName;
    }

    public void setSkillName(String skillName) {
        this.skillName = skillName;
    }
}
