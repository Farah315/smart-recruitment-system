package com.fara7.smartrecruitmentsystem.performance;

import com.fara7.smartrecruitmentsystem.algorithms.*;
import com.fara7.smartrecruitmentsystem.model.Applicant;
import com.fara7.smartrecruitmentsystem.util.AlgorithmResult;

import java.util.List;
import java.util.Random;

/**
 * Runs every algorithm required by Section 6 (Performance Comparison) against
 * datasets of 1,000 / 5,000 / 10,000 applicants and records:
 *   - Execution time
 *   - Number of comparisons
 *
 * Results are collected into {@link PerformanceRow} objects that both the
 * console demo (Main.java) and the JavaFX Analysis Screen can render.
 */
public class PerformanceTester {

    public static class PerformanceRow {
        public final int datasetSize;
        public final String algorithm;
        public final long comparisons;
        public final double elapsedMillis;

        public PerformanceRow(int datasetSize, String algorithm, long comparisons, double elapsedMillis) {
            this.datasetSize = datasetSize;
            this.algorithm = algorithm;
            this.comparisons = comparisons;
            this.elapsedMillis = elapsedMillis;
        }

        @Override
        public String toString() {
            return String.format("n=%-6d | %-22s | comparisons=%-10d | time=%.4f ms",
                    datasetSize, algorithm, comparisons, elapsedMillis);
        }
    }

    private static final Random RANDOM = new Random(7);

    public static List<PerformanceRow> runFullComparison(int[] datasetSizes) {
        List<PerformanceRow> results = new java.util.ArrayList<>();

        for (int size : datasetSizes) {
            List<Applicant> unsorted = DatasetGenerator.generate(size);
            int targetId = unsorted.get(RANDOM.nextInt(size)).getId();

            // --- Search Operations: Linear vs Binary ---
            AlgorithmResult<Applicant> linear = LinearSearch.searchById(unsorted, targetId);
            results.add(new PerformanceRow(size, linear.getAlgorithmName(),
                    linear.getComparisons(), linear.getElapsedMillis()));

            AlgorithmResult<List<Applicant>> mergeSorted = MergeSort.sort(unsorted);
            results.add(new PerformanceRow(size, "Merge Sort (pre-search transform)",
                    mergeSorted.getComparisons(), mergeSorted.getElapsedMillis()));

            AlgorithmResult<Applicant> binary = BinarySearch.searchById(mergeSorted.getValue(), targetId);
            results.add(new PerformanceRow(size, binary.getAlgorithmName(),
                    binary.getComparisons(), binary.getElapsedMillis()));

            // --- Maximum Applicant Detection: Brute Force vs Divide and Conquer ---
            AlgorithmResult<Applicant> bruteMax = BruteForceMax.findBest(unsorted);
            results.add(new PerformanceRow(size, bruteMax.getAlgorithmName(),
                    bruteMax.getComparisons(), bruteMax.getElapsedMillis()));

            AlgorithmResult<Applicant> dcMax = DivideConquerMax.findBest(unsorted);
            results.add(new PerformanceRow(size, dcMax.getAlgorithmName(),
                    dcMax.getComparisons(), dcMax.getElapsedMillis()));

            // --- Sorting comparison: Merge Sort vs Quick Sort ---
            AlgorithmResult<List<Applicant>> quickSorted = QuickSort.sort(unsorted);
            results.add(new PerformanceRow(size, quickSorted.getAlgorithmName(),
                    quickSorted.getComparisons(), quickSorted.getElapsedMillis()));
        }

        return results;
    }
}
