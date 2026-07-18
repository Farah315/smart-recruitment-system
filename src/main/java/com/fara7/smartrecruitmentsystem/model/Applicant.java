package com.fara7.smartrecruitmentsystem.model;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Represents a single job applicant in the Smart Recruitment Management System.
 *
 * This class is intentionally kept simple (a plain data holder / POJO) so that
 * it can be reused unchanged by both the console/algorithm layer and the
 * JavaFX presentation layer (e.g. inside an ObservableList / TableView).
 */
public class Applicant {

    private final int id;
    private String fullName;
    private int age;
    private double yearsOfExperience;
    private List<String> skills;
    private double evaluationScore;

    public Applicant(int id, String fullName, int age, double yearsOfExperience,
                      List<String> skills, double evaluationScore) {
        this.id = id;
        this.fullName = fullName;
        this.age = age;
        this.yearsOfExperience = yearsOfExperience;
        this.skills = (skills != null) ? new ArrayList<>(skills) : new ArrayList<>();
        this.evaluationScore = evaluationScore;
    }

    public int getId() {
        return id;
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public int getAge() {
        return age;
    }

    public void setAge(int age) {
        this.age = age;
    }

    public double getYearsOfExperience() {
        return yearsOfExperience;
    }

    public void setYearsOfExperience(double yearsOfExperience) {
        this.yearsOfExperience = yearsOfExperience;
    }

    public List<String> getSkills() {
        return skills;
    }

    public void setSkills(List<String> skills) {
        this.skills = (skills != null) ? new ArrayList<>(skills) : new ArrayList<>();
    }

    public String getSkillsAsString() {
        return String.join(", ", skills);
    }

    public double getEvaluationScore() {
        return evaluationScore;
    }

    public void setEvaluationScore(double evaluationScore) {
        this.evaluationScore = evaluationScore;
    }

    @Override
    public String toString() {
        return "Applicant{" +
                "id=" + id +
                ", fullName='" + fullName + '\'' +
                ", age=" + age +
                ", yearsOfExperience=" + yearsOfExperience +
                ", skills=" + skills +
                ", evaluationScore=" + evaluationScore +
                '}';
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Applicant)) return false;
        Applicant applicant = (Applicant) o;
        return id == applicant.id;
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
}
