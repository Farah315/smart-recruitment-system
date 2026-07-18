package com.fara7.smartrecruitmentsystem.algorithms;

import com.fara7.smartrecruitmentsystem.model.Applicant;
import com.fara7.smartrecruitmentsystem.util.AlgorithmResult;

import java.util.List;
import java.util.concurrent.atomic.AtomicLong;

/**
 * PART B — Divide and Conquer.
 *
 * Recursively splits the applicant list into two halves, finds the best
 * applicant in each half independently, then combines the two partial
 * results with a single comparison to get the overall best applicant.
 *
 * Steps (matches the assignment's requirements exactly):
 *   1. Divide  -> split the list into two sublists (left / right).
 *   2. Conquer -> recursively find the best applicant in each half.
 *   3. Combine -> compare the two winners and return the higher score.
 *
 * Complexity:
 *   - Recurrence: T(n) = 2T(n/2) + O(1)
 *   - By the Master Theorem (a=2, b=2, f(n)=O(1)) this resolves to T(n) = O(n).
 *   - So Divide and Conquer has the SAME asymptotic time complexity as Brute
 *     Force for this particular problem (finding a max has no way to do
 *     better than O(n), since every element must be looked at at least once).
 *   - The point of implementing it here is educational: it demonstrates the
 *     D&C pattern (divide / conquer / combine) even though, for a simple
 *     "find max" problem, it doesn't beat brute force asymptotically.
 *     Where D&C truly pays off is in problems like sorting (Merge Sort,
 *     Part C) where combining is more powerful than a single comparison.
 *   - Space: O(log n) due to recursion call stack depth.
 */
public class DivideConquerMax {

    public static AlgorithmResult<Applicant> findBest(List<Applicant> applicants) {
        AtomicLong comparisons = new AtomicLong(0);
        long start = System.nanoTime();

        Applicant best = null;
        if (!applicants.isEmpty()) {
            best = findBestRecursive(applicants, 0, applicants.size() - 1, comparisons);
        }

        long elapsed = System.nanoTime() - start;
        return new AlgorithmResult<>(best, comparisons.get(), elapsed, "Divide and Conquer Max");
    }

    private static Applicant findBestRecursive(List<Applicant> applicants, int low, int high,
                                                AtomicLong comparisons) {
        // Base case: only one applicant left in this sublist.
        if (low == high) {
            return applicants.get(low);
        }

        // Base case: exactly two applicants — compare directly.
        if (high - low == 1) {
            comparisons.incrementAndGet();
            Applicant a = applicants.get(low);
            Applicant b = applicants.get(high);
            return (a.getEvaluationScore() >= b.getEvaluationScore()) ? a : b;
        }

        // Divide
        int mid = low + (high - low) / 2;

        // Conquer (recurse on each half)
        Applicant leftBest = findBestRecursive(applicants, low, mid, comparisons);
        Applicant rightBest = findBestRecursive(applicants, mid + 1, high, comparisons);

        // Combine
        comparisons.incrementAndGet();
        return (leftBest.getEvaluationScore() >= rightBest.getEvaluationScore()) ? leftBest : rightBest;
    }
}
