package com.fara7.smartrecruitmentsystem.algorithms;

import com.fara7.smartrecruitmentsystem.model.Applicant;
import com.fara7.smartrecruitmentsystem.util.AlgorithmResult;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;
import java.util.concurrent.atomic.AtomicLong;

/**
 * PART C — Transform and Conquer (Sorting Phase), Option 2: Quick Sort.
 *
 * Sorts applicants by Applicant ID in ascending order (in-place) using the
 * classic Lomuto partition scheme with a randomized pivot choice to avoid the
 * O(n^2) worst case on already-sorted or adversarial input.
 *
 * Steps:
 *   1. Pick a pivot element.
 *   2. Partition the list so everything smaller than the pivot is on its left
 *      and everything larger is on its right.
 *   3. Recursively quick-sort the left and right partitions.
 *
 * Complexity:
 *   - Time:  O(n log n) average case, O(n^2) worst case (mitigated here with
 *            a random pivot so the worst case is exceedingly unlikely on
 *            typical/real-world data such as applicant records).
 *   - Space: O(log n) average recursion depth (in-place partitioning).
 *   - Not stable (equal elements may be reordered).
 */
public class QuickSort {

    private static final Random RANDOM = new Random();

    public static AlgorithmResult<List<Applicant>> sort(List<Applicant> applicants) {
        AtomicLong comparisons = new AtomicLong(0);
        long start = System.nanoTime();

        List<Applicant> copy = new ArrayList<>(applicants);
        if (copy.size() > 1) {
            quickSort(copy, 0, copy.size() - 1, comparisons);
        }

        long elapsed = System.nanoTime() - start;
        return new AlgorithmResult<>(copy, comparisons.get(), elapsed, "Quick Sort");
    }

    private static void quickSort(List<Applicant> list, int low, int high, AtomicLong comparisons) {
        if (low < high) {
            int pivotIndex = partition(list, low, high, comparisons);
            quickSort(list, low, pivotIndex - 1, comparisons);
            quickSort(list, pivotIndex + 1, high, comparisons);
        }
    }

    private static int partition(List<Applicant> list, int low, int high, AtomicLong comparisons) {
        // Randomize pivot to avoid worst-case O(n^2) on sorted/near-sorted data.
        int randomIndex = low + RANDOM.nextInt(high - low + 1);
        Collections.swap(list, randomIndex, high);

        int pivotId = list.get(high).getId();
        int i = low - 1;

        for (int j = low; j < high; j++) {
            comparisons.incrementAndGet();
            if (list.get(j).getId() < pivotId) {
                i++;
                Collections.swap(list, i, j);
            }
        }
        Collections.swap(list, i + 1, high);
        return i + 1;
    }
}
