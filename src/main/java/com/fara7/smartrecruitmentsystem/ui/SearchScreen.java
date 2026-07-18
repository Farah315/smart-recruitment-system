package com.fara7.smartrecruitmentsystem.ui;

import com.fara7.smartrecruitmentsystem.algorithms.BinarySearch;
import com.fara7.smartrecruitmentsystem.algorithms.LinearSearch;
import com.fara7.smartrecruitmentsystem.algorithms.MergeSort;
import com.fara7.smartrecruitmentsystem.manager.ApplicantManager;
import com.fara7.smartrecruitmentsystem.model.Applicant;
import com.fara7.smartrecruitmentsystem.util.AlgorithmResult;
import javafx.geometry.Insets;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

import java.util.List;

/**
 * Search Screen: Search by Applicant ID (Binary Search, requires sorting
 * first — Transform and Conquer) and Search by Applicant Name (Linear Search).
 */
public class SearchScreen {

    private final ApplicantManager manager;
    private final VBox view = new VBox(20);

    private final TextField idField = new TextField();
    private final Label idResultLabel = new Label();
    private final Label idStatsLabel = new Label();

    private final TextField nameField = new TextField();
    private final Label nameResultLabel = new Label();
    private final Label nameStatsLabel = new Label();

    public SearchScreen(ApplicantManager manager) {
        this.manager = manager;
        build();
    }

    private void build() {
        view.setPadding(new Insets(30));

        Label header = new Label("Search");
        header.setFont(Font.font("System", FontWeight.BOLD, 24));

        // --- Search by ID (Binary Search) ---
        Label idHeader = new Label("Search by Applicant ID (Binary Search)");
        idHeader.setFont(Font.font("System", FontWeight.BOLD, 15));

        idField.setPromptText("Enter Applicant ID");
        Button idSearchBtn = new Button("Search");
        idSearchBtn.setOnAction(e -> handleIdSearch());
        HBox idRow = new HBox(10, idField, idSearchBtn);

        VBox idSection = new VBox(8, idHeader, idRow, idResultLabel, idStatsLabel);

        // --- Search by Name (Linear Search) ---
        Label nameHeader = new Label("Search by Applicant Name (Linear Search)");
        nameHeader.setFont(Font.font("System", FontWeight.BOLD, 15));

        nameField.setPromptText("Enter full or partial name");
        Button nameSearchBtn = new Button("Search");
        nameSearchBtn.setOnAction(e -> handleNameSearch());
        HBox nameRow = new HBox(10, nameField, nameSearchBtn);

        VBox nameSection = new VBox(8, nameHeader, nameRow, nameResultLabel, nameStatsLabel);

        view.getChildren().addAll(header, idSection, nameSection);
    }

    private void handleIdSearch() {
        String text = idField.getText().trim();
        int targetId;
        try {
            targetId = Integer.parseInt(text);
        } catch (NumberFormatException ex) {
            idResultLabel.setText("Please enter a valid numeric ID.");
            idResultLabel.setStyle("-fx-text-fill: #dc2626;");
            idStatsLabel.setText("");
            return;
        }

        // Transform (sort) before Binary Search — this is the whole point of
        // "Transform and Conquer": Binary Search is only valid on sorted data.
        AlgorithmResult<List<Applicant>> sortResult = MergeSort.sort(manager.getAllApplicants());
        AlgorithmResult<Applicant> searchResult = BinarySearch.searchById(sortResult.getValue(), targetId);

        if (searchResult.getValue() != null) {
            Applicant a = searchResult.getValue();
            idResultLabel.setText("Found: " + a.getFullName() + " | Age: " + a.getAge() +
                    " | Experience: " + a.getYearsOfExperience() + " | Skills: " + a.getSkillsAsString() +
                    " | Score: " + a.getEvaluationScore());
            idResultLabel.setStyle("-fx-text-fill: #059669;");
        } else {
            idResultLabel.setText("No applicant found with ID " + targetId);
            idResultLabel.setStyle("-fx-text-fill: #dc2626;");
        }

        idStatsLabel.setText(String.format(
                "Sort (Merge Sort): %d comparisons, %.4f ms  |  Binary Search: %d comparisons, %.4f ms",
                sortResult.getComparisons(), sortResult.getElapsedMillis(),
                searchResult.getComparisons(), searchResult.getElapsedMillis()));
    }

    private void handleNameSearch() {
        String name = nameField.getText().trim();
        if (name.isEmpty()) {
            nameResultLabel.setText("Please enter a name to search for.");
            nameResultLabel.setStyle("-fx-text-fill: #dc2626;");
            return;
        }

        AlgorithmResult<Applicant> result = LinearSearch.searchByName(manager.getAllApplicants(), name);

        if (result.getValue() != null) {
            Applicant a = result.getValue();
            nameResultLabel.setText("Found: " + a.getFullName() + " (ID: " + a.getId() +
                    ", Score: " + a.getEvaluationScore() + ")");
            nameResultLabel.setStyle("-fx-text-fill: #059669;");
        } else {
            nameResultLabel.setText("No applicant found matching \"" + name + "\"");
            nameResultLabel.setStyle("-fx-text-fill: #dc2626;");
        }

        nameStatsLabel.setText(String.format("Linear Search: %d comparisons, %.4f ms",
                result.getComparisons(), result.getElapsedMillis()));
    }

    public void refresh() {
        // Search screen operates on live data on each search — nothing to pre-load.
    }

    public VBox getView() {
        return view;
    }
}
