package com.fara7.smartrecruitmentsystem.manager;

import com.fara7.smartrecruitmentsystem.model.Applicant;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Central in-memory data store for applicants.
 *
 * Responsible ONLY for CRUD operations (Add / Update / Delete / View / Display all).
 * All algorithmic work (searching, sorting, finding the maximum, etc.) is kept
 * out of this class on purpose and delegated to the classes inside the
 * {@code algorithms} package. This follows the Single Responsibility Principle
 * and mirrors how the ByteBloom/LogiRoute team structures its layers
 * (Domain / Data separation).
 */
public class ApplicantManager {

    private final List<Applicant> applicants = new ArrayList<>();
    private int nextId = 1;

    /** Adds a new applicant and auto-assigns the next available ID. */
    public Applicant addApplicant(String fullName, int age, double experience,
                                   List<String> skills, double score) {
        Applicant applicant = new Applicant(nextId++, fullName, age, experience, skills, score);
        applicants.add(applicant);
        return applicant;
    }

    /** Adds an already-built applicant object (used by the dataset generator for testing). */
    public void addApplicant(Applicant applicant) {
        applicants.add(applicant);
        if (applicant.getId() >= nextId) {
            nextId = applicant.getId() + 1;
        }
    }

    /** Updates an existing applicant's fields in place. Returns true if found. */
    public boolean updateApplicant(int id, String fullName, int age, double experience,
                                    List<String> skills, double score) {
        Optional<Applicant> found = getApplicantById(id);
        if (found.isPresent()) {
            Applicant a = found.get();
            a.setFullName(fullName);
            a.setAge(age);
            a.setYearsOfExperience(experience);
            a.setSkills(skills);
            a.setEvaluationScore(score);
            return true;
        }
        return false;
    }

    /** Deletes an applicant by ID. Returns true if an applicant was removed. */
    public boolean deleteApplicant(int id) {
        return applicants.removeIf(a -> a.getId() == id);
    }

    /** Linear lookup by ID (O(n)) — kept here only for convenience/CRUD use,
     *  NOT to be confused with the Binary Search algorithm implementation. */
    public Optional<Applicant> getApplicantById(int id) {
        return applicants.stream().filter(a -> a.getId() == id).findFirst();
    }

    /** Returns the live backing list (used by algorithm classes that need direct access). */
    public List<Applicant> getAllApplicants() {
        return applicants;
    }

    /** Returns a defensive copy so callers (e.g. sorting demos) don't mutate the master list. */
    public List<Applicant> getAllApplicantsCopy() {
        return new ArrayList<>(applicants);
    }

    public int count() {
        return applicants.size();
    }

    public void clear() {
        applicants.clear();
        nextId = 1;
    }
}
