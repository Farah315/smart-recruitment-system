package com.fara7.smartrecruitmentsystem.algorithms;

import com.fara7.smartrecruitmentsystem.model.Applicant;
import com.fara7.smartrecruitmentsystem.util.AlgorithmResult;

import java.util.List;

/**
 * PART C — Transform and Conquer (Searching Phase): Binary Search.
 *
 * IMPORTANT: This algorithm ONLY works correctly on a list that has already
 * been sorted by Applicant ID (see MergeSort / QuickSort). This is exactly
 * why "Transform and Conquer" is the right name for Part C as a whole: we
 * first TRANSFORM the data (sort it) so that a much faster search technique
 * (Binary Search) becomes possible afterward.
 *
 * Why sorting is required before Binary Search:
 *   Binary Search works by repeatedly comparing the target to the middle
 *   element and discarding the half of the list that cannot contain the
 *   target. This "discard half" trick is ONLY valid if the list is ordered —
 *   on unsorted data there is no guarantee about which half the target could
 *   be in, so the algorithm could give a wrong answer or fail to find an
 *   applicant that is actually present.
 *
 * Complexity:
 *   - Time:  O(log n) — the search space is halved on every comparison.
 *   - Space: O(1) iterative implementation (no extra memory beyond a few
 *            index variables).
 *
 * Compare this to Linear Search (see LinearSearch.java) which is O(n) and
 * does not require the data to be sorted.
 */
public class BinarySearch {

    /**
     * Searches for an applicant by ID.
     * @param sortedApplicants a list ALREADY sorted ascending by Applicant ID.
     */
    public static AlgorithmResult<Applicant> searchById(List<Applicant> sortedApplicants, int targetId) {
        long comparisons = 0;
        long start = System.nanoTime();

        int low = 0;
        int high = sortedApplicants.size() - 1;
        Applicant found = null;

        while (low <= high) {
            int mid = low + (high - low) / 2;
            Applicant midApplicant = sortedApplicants.get(mid);
            comparisons++;

            if (midApplicant.getId() == targetId) {
                found = midApplicant;
                break;
            } else if (midApplicant.getId() < targetId) {
                low = mid + 1;
            } else {
                high = mid - 1;
            }
        }

        long elapsed = System.nanoTime() - start;
        return new AlgorithmResult<>(found, comparisons, elapsed, "Binary Search");
    }
}
