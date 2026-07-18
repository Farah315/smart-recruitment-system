package com.fara7.smartrecruitmentsystem.ui;

import com.fara7.smartrecruitmentsystem.algorithms.*;
import com.fara7.smartrecruitmentsystem.manager.ApplicantManager;
import com.fara7.smartrecruitmentsystem.model.Applicant;
import com.fara7.smartrecruitmentsystem.performance.PerformanceTester;
import com.fara7.smartrecruitmentsystem.util.AlgorithmResult;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.concurrent.Task;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

import java.util.List;

/**
 * Analysis Screen: Algorithm Comparison Results + Complexity Analysis Results
 * (Section 3 requirement), and a live Performance Comparison runner
 * (Section 6 requirement: 1,000 / 5,000 / 10,000 applicant datasets).
 */
public class AnalysisScreen {

    private final ApplicantManager manager;
    private final VBox view = new VBox(20);

    private final Label comparisonResultLabel = new Label();
    private final TableView<PerformanceTester.PerformanceRow> perfTable = new TableView<>();
    private final ObservableList<PerformanceTester.PerformanceRow> perfData = FXCollections.observableArrayList();
    private final Button runPerfBtn = new Button("Run Performance Test (1,000 / 5,000 / 10,000)");
    private final ProgressIndicator progressIndicator = new ProgressIndicator();

    public AnalysisScreen(ApplicantManager manager) {
        this.manager = manager;
        build();
    }

    private void build() {
        view.setPadding(new Insets(30));

        Label header = new Label("Analysis");
        header.setFont(Font.font("System", FontWeight.BOLD, 24));

        // --- Algorithm Comparison Results (on current in-memory dataset) ---
        Label comparisonHeader = new Label("Algorithm Comparison Results (current data)");
        comparisonHeader.setFont(Font.font("System", FontWeight.BOLD, 15));

        Button runComparisonBtn = new Button("Compare Brute Force vs Divide and Conquer (Find Max)");
        runComparisonBtn.setOnAction(e -> runComparison());

        VBox comparisonSection = new VBox(8, comparisonHeader, runComparisonBtn, comparisonResultLabel);

        // --- Complexity Analysis Results (static reference table) ---
        Label complexityHeader = new Label("Complexity Analysis Results");
        complexityHeader.setFont(Font.font("System", FontWeight.BOLD, 15));

        TextArea complexityTable = new TextArea(buildComplexityText());
        complexityTable.setEditable(false);
        complexityTable.setPrefRowCount(9);
        complexityTable.setStyle("-fx-font-family: monospace;");

        VBox complexitySection = new VBox(8, complexityHeader, complexityTable);

        // --- Performance Comparison (large datasets) ---
        Label perfHeader = new Label("Performance Comparison (1,000 / 5,000 / 10,000 applicants)");
        perfHeader.setFont(Font.font("System", FontWeight.BOLD, 15));

        buildPerfTable();
        progressIndicator.setVisible(false);
        progressIndicator.setPrefSize(24, 24);
        runPerfBtn.setOnAction(e -> runPerformanceTest());
        HBox perfControlRow = new HBox(10, runPerfBtn, progressIndicator);

        VBox perfSection = new VBox(8, perfHeader, perfControlRow, perfTable);
        VBox.setVgrow(perfTable, Priority.ALWAYS);

        view.getChildren().addAll(header, comparisonSection, complexitySection, perfSection);
    }

    private void buildPerfTable() {
        TableColumn<PerformanceTester.PerformanceRow, Number> sizeCol = new TableColumn<>("Dataset Size");
        sizeCol.setCellValueFactory(new PropertyValueFactory<>("datasetSize"));

        TableColumn<PerformanceTester.PerformanceRow, String> algoCol = new TableColumn<>("Algorithm");
        algoCol.setCellValueFactory(new PropertyValueFactory<>("algorithm"));
        algoCol.setPrefWidth(240);

        TableColumn<PerformanceTester.PerformanceRow, Number> compCol = new TableColumn<>("Comparisons");
        compCol.setCellValueFactory(new PropertyValueFactory<>("comparisons"));

        TableColumn<PerformanceTester.PerformanceRow, Number> timeCol = new TableColumn<>("Time (ms)");
        timeCol.setCellValueFactory(new PropertyValueFactory<>("elapsedMillis"));

        perfTable.getColumns().addAll(sizeCol, algoCol, compCol, timeCol);
        perfTable.setItems(perfData);
        perfTable.setPrefHeight(260);
    }

    private void runComparison() {
        List<Applicant> data = manager.getAllApplicants();
        if (data.isEmpty()) {
            comparisonResultLabel.setText("No applicants to analyze yet — add some in Applicant Management first.");
            comparisonResultLabel.setStyle("-fx-text-fill: #dc2626;");
            return;
        }

        AlgorithmResult<Applicant> brute = BruteForceMax.findBest(data);
        AlgorithmResult<Applicant> dc = DivideConquerMax.findBest(data);

        comparisonResultLabel.setText(String.format(
                "Brute Force  -> winner: %s (score %.2f) | comparisons=%d | time=%.4f ms%n" +
                "Divide&Conquer -> winner: %s (score %.2f) | comparisons=%d | time=%.4f ms",
                brute.getValue().getFullName(), brute.getValue().getEvaluationScore(),
                brute.getComparisons(), brute.getElapsedMillis(),
                dc.getValue().getFullName(), dc.getValue().getEvaluationScore(),
                dc.getComparisons(), dc.getElapsedMillis()));
        comparisonResultLabel.setStyle("-fx-text-fill: #111827;");
    }

    /** Runs the heavy 1k/5k/10k performance test off the JavaFX Application Thread so the UI doesn't freeze. */
    private void runPerformanceTest() {
        runPerfBtn.setDisable(true);
        progressIndicator.setVisible(true);

        Task<List<PerformanceTester.PerformanceRow>> task = new Task<>() {
            @Override
            protected List<PerformanceTester.PerformanceRow> call() {
                return PerformanceTester.runFullComparison(new int[]{1000, 5000, 10000});
            }
        };

        task.setOnSucceeded(e -> {
            perfData.setAll(task.getValue());
            runPerfBtn.setDisable(false);
            progressIndicator.setVisible(false);
        });

        task.setOnFailed(e -> {
            runPerfBtn.setDisable(false);
            progressIndicator.setVisible(false);
        });

        Thread thread = new Thread(task);
        thread.setDaemon(true);
        thread.start();
    }

    private String buildComplexityText() {
        return String.join("\n",
                "Algorithm                    | Best        | Average     | Worst       | Space",
                "------------------------------------------------------------------------------",
                "Linear Search                | O(1)        | O(n)        | O(n)        | O(1)",
                "Binary Search                | O(1)        | O(log n)    | O(log n)    | O(1)",
                "Merge Sort                   | O(n log n)  | O(n log n)  | O(n log n)  | O(n)",
                "Quick Sort                   | O(n log n)  | O(n log n)  | O(n^2)      | O(log n)",
                "Brute Force Max              | O(n)        | O(n)        | O(n)        | O(1)",
                "Divide and Conquer Max       | O(n)        | O(n)        | O(n)        | O(log n)",
                "Applicant Mgmt (Add/Delete)  | O(1)/O(n)   | O(1)/O(n)   | O(1)/O(n)   | O(1)"
        );
    }

    public void refresh() {
        // No auto-refresh needed; results are generated on demand via buttons.
    }

    public VBox getView() {
        return view;
    }
}
