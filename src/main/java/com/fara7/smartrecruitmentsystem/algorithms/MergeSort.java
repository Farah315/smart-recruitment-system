package com.fara7.smartrecruitmentsystem.algorithms;

import com.fara7.smartrecruitmentsystem.model.Applicant;
import com.fara7.smartrecruitmentsystem.util.AlgorithmResult;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicLong;

/**
 * PART C — Transform and Conquer (Sorting Phase), Option 1: Merge Sort.
 *
 * Sorts applicants by Applicant ID in ascending order so that Binary Search
 * (see BinarySearch.java) can subsequently be applied.
 *
 * This is a classic Divide and Conquer sorting algorithm:
 *   1. Divide the list into two halves.
 *   2. Recursively sort each half.
 *   3. Merge the two sorted halves back together.
 *
 * Complexity:
 *   - Time:  O(n log n) in ALL cases (best, average, worst) — the recursion
 *            always splits in half (log n levels) and each level does O(n)
 *            work during the merge step.
 *   - Space: O(n) extra space for the temporary arrays used while merging.
 *   - Stable sort (equal elements keep their relative order).
 */
public class MergeSort {

    public static AlgorithmResult<List<Applicant>> sort(List<Applicant> applicants) {
        AtomicLong comparisons = new AtomicLong(0);
        long start = System.nanoTime();

        List<Applicant> copy = new ArrayList<>(applicants);
        List<Applicant> sorted = mergeSort(copy, comparisons);

        long elapsed = System.nanoTime() - start;
        return new AlgorithmResult<>(sorted, comparisons.get(), elapsed, "Merge Sort");
    }

    private static List<Applicant> mergeSort(List<Applicant> list, AtomicLong comparisons) {
        if (list.size() <= 1) {
            return list;
        }

        int mid = list.size() / 2;
        List<Applicant> left = mergeSort(new ArrayList<>(list.subList(0, mid)), comparisons);
        List<Applicant> right = mergeSort(new ArrayList<>(list.subList(mid, list.size())), comparisons);

        return merge(left, right, comparisons);
    }

    private static List<Applicant> merge(List<Applicant> left, List<Applicant> right, AtomicLong comparisons) {
        List<Applicant> result = new ArrayList<>(left.size() + right.size());
        int i = 0, j = 0;

        while (i < left.size() && j < right.size()) {
            comparisons.incrementAndGet();
            if (left.get(i).getId() <= right.get(j).getId()) {
                result.add(left.get(i++));
            } else {
                result.add(right.get(j++));
            }
        }
        while (i < left.size()) {
            result.add(left.get(i++));
        }
        while (j < right.size()) {
            result.add(right.get(j++));
        }
        return result;
    }
}
