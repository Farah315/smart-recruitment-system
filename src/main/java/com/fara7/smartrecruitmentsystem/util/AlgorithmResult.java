package com.fara7.smartrecruitmentsystem.util;

/**
 * Generic wrapper returned by every algorithm implementation in this project.
 *
 * Bundling the "answer" together with its performance counters (comparisons
 * made, elapsed time in nanoseconds) means the Analysis Screen and the
 * PerformanceTester can report on ANY algorithm the exact same way, without
 * each algorithm needing its own bespoke stats class.
 *
 * @param <T> the type of the result produced by the algorithm (e.g. Applicant,
 *            Integer index, List<Applicant>)
 */
public class AlgorithmResult<T> {

    private final T value;
    private final long comparisons;
    private final long elapsedNanos;
    private final String algorithmName;

    public AlgorithmResult(T value, long comparisons, long elapsedNanos, String algorithmName) {
        this.value = value;
        this.comparisons = comparisons;
        this.elapsedNanos = elapsedNanos;
        this.algorithmName = algorithmName;
    }

    public T getValue() {
        return value;
    }

    public long getComparisons() {
        return comparisons;
    }

    public long getElapsedNanos() {
        return elapsedNanos;
    }

    public double getElapsedMillis() {
        return elapsedNanos / 1_000_000.0;
    }

    public String getAlgorithmName() {
        return algorithmName;
    }

    @Override
    public String toString() {
        return String.format("%-20s | comparisons=%-10d | time=%.4f ms | result=%s",
                algorithmName, comparisons, getElapsedMillis(), value);
    }
}
