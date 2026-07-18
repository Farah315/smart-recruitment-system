package com.fara7.smartrecruitmentsystem.performance;

import com.fara7.smartrecruitmentsystem.model.Applicant;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Random;

/**
 * Generates synthetic applicant datasets of arbitrary size for the
 * Performance Comparison section (Section 6): 1,000 / 5,000 / 10,000 records.
 */
public class DatasetGenerator {

    private static final String[] FIRST_NAMES = {
            "Farah", "Ahmed", "Mohammed", "Sara", "Laila", "Yousef", "Omar", "Huda",
            "Khaled", "Rana", "Tariq", "Nour", "Ziad", "Dina", "Karim", "Salma"
    };
    private static final String[] LAST_NAMES = {
            "Al-Aqsa", "Al-Najjar", "Abu Amra", "Al-Hammas", "Al-Ejla", "Shaath",
            "Al-Masri", "Barghouti", "Al-Sheikh", "Qadura"
    };
    private static final String[] SKILL_POOL = {
            "Java", "Kotlin", "SQL", "JavaFX", "Spring", "Algorithms", "Data Structures",
            "Python", "Git", "OOP", "Problem Solving", "System Design"
    };

    private static final Random RANDOM = new Random(42); // fixed seed -> reproducible datasets

    /**
     * Generates {@code size} applicants with randomized but realistic-looking data.
     * IDs are shuffled (not pre-sorted) so that the "before sorting" state is
     * realistic for demonstrating why Binary Search needs the Transform step first.
     */
    public static List<Applicant> generate(int size) {
        List<Integer> ids = new ArrayList<>(size);
        for (int i = 1; i <= size; i++) {
            ids.add(i);
        }
        Collections.shuffle(ids, RANDOM);

        List<Applicant> applicants = new ArrayList<>(size);
        for (int i = 0; i < size; i++) {
            String name = FIRST_NAMES[RANDOM.nextInt(FIRST_NAMES.length)] + " " +
                    LAST_NAMES[RANDOM.nextInt(LAST_NAMES.length)];
            int age = 20 + RANDOM.nextInt(25); // 20 - 44
            double experience = Math.round(RANDOM.nextDouble() * 15 * 10) / 10.0; // 0 - 15 yrs
            List<String> skills = randomSkills();
            double score = Math.round((40 + RANDOM.nextDouble() * 60) * 100) / 100.0; // 40 - 100

            applicants.add(new Applicant(ids.get(i), name, age, experience, skills, score));
        }
        return applicants;
    }

    private static List<String> randomSkills() {
        int count = 2 + RANDOM.nextInt(3); // 2 - 4 skills
        List<String> pool = new ArrayList<>(Arrays.asList(SKILL_POOL));
        Collections.shuffle(pool, RANDOM);
        return pool.subList(0, count);
    }
}
