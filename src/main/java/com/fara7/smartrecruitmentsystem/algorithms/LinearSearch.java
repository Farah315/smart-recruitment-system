package com.fara7.smartrecruitmentsystem.algorithms;

import com.fara7.smartrecruitmentsystem.model.Applicant;
import com.fara7.smartrecruitmentsystem.util.AlgorithmResult;

import java.util.List;

/**
 * Baseline Brute Force search used purely as the comparison point for
 * Binary Search in the Performance Comparison section (Section 6 of the
 * assignment). Works on unsorted data, unlike Binary Search.
 *
 * Complexity: O(n) time, O(1) space.
 */
public class LinearSearch {

    public static AlgorithmResult<Applicant> searchById(List<Applicant> applicants, int targetId) {
        long comparisons = 0;
        long start = System.nanoTime();

        Applicant found = null;
        for (Applicant a : applicants) {
            comparisons++;
            if (a.getId() == targetId) {
                found = a;
                break;
            }
        }

        long elapsed = System.nanoTime() - start;
        return new AlgorithmResult<>(found, comparisons, elapsed, "Linear Search");
    }

    /** Search by (partial, case-insensitive) name — used by the Search Screen's "search by name" feature. */
    public static AlgorithmResult<Applicant> searchByName(List<Applicant> applicants, String name) {
        long comparisons = 0;
        long start = System.nanoTime();

        Applicant found = null;
        String target = name.trim().toLowerCase();
        for (Applicant a : applicants) {
            comparisons++;
            if (a.getFullName().toLowerCase().contains(target)) {
                found = a;
                break;
            }
        }

        long elapsed = System.nanoTime() - start;
        return new AlgorithmResult<>(found, comparisons, elapsed, "Linear Search (by name)");
    }
}
