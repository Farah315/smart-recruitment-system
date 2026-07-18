package com.fara7.smartrecruitmentsystem.algorithms;

import com.fara7.smartrecruitmentsystem.model.Applicant;
import com.fara7.smartrecruitmentsystem.util.AlgorithmResult;

import java.util.List;

/**
 * PART A — Brute Force.
 *
 * Finds the applicant with the highest evaluation score by examining every
 * single element in the list, one by one, without skipping or exploiting any
 * structure in the data.
 *
 * Why this IS Brute Force:
 *   - It tries every candidate exhaustively (no divide, no transform, no
 *     assumption about ordering).
 *   - It solves the problem in the most direct, "obvious" way possible,
 *     which is the defining trait of a brute-force algorithm.
 *
 * Complexity:
 *   - Time:  O(n)  — one full pass over all n applicants, n-1 comparisons.
 *   - Space: O(1)  — only a few extra variables are used regardless of n.
 */
public class BruteForceMax {

    public static AlgorithmResult<Applicant> findBest(List<Applicant> applicants) {
        long comparisons = 0;
        long start = System.nanoTime();

        Applicant best = null;
        if (!applicants.isEmpty()) {
            best = applicants.get(0);
            for (int i = 1; i < applicants.size(); i++) {
                Applicant current = applicants.get(i);
                comparisons++;
                if (current.getEvaluationScore() > best.getEvaluationScore()) {
                    best = current;
                }
            }
        }

        long elapsed = System.nanoTime() - start;
        return new AlgorithmResult<>(best, comparisons, elapsed, "Brute Force Max");
    }
}
