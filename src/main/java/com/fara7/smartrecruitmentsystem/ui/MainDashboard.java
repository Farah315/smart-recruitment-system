package com.fara7.smartrecruitmentsystem.ui;

import com.fara7.smartrecruitmentsystem.manager.ApplicantManager;
import com.fara7.smartrecruitmentsystem.model.Applicant;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

import java.util.List;
import java.util.Optional;

/**
 * Main Dashboard: Total Applicants + Search Section + Statistics Section
 * (as required in Section 3 of the assignment).
 */
public class MainDashboard {

    private final ApplicantManager manager;
    private final Runnable onGoToManagement;
    private final Runnable onGoToSearch;

    private final VBox view = new VBox(20);
    private final Label totalLabel = new Label();
    private final Label avgScoreLabel = new Label();
    private final Label avgExperienceLabel = new Label();
    private final Label topApplicantLabel = new Label();
    private final Label quickSearchResultLabel = new Label();
    private final TextField quickSearchField = new TextField();

    public MainDashboard(ApplicantManager manager, Runnable onGoToManagement, Runnable onGoToSearch) {
        this.manager = manager;
        this.onGoToManagement = onGoToManagement;
        this.onGoToSearch = onGoToSearch;
        build();
    }

    private void build() {
        view.setPadding(new Insets(30));

        Label header = new Label("Main Dashboard");
        header.setFont(Font.font("System", FontWeight.BOLD, 24));

        // --- Total Applicants card ---
        VBox totalCard = statCard("Total Applicants", totalLabel);

        // --- Statistics Section ---
        VBox avgScoreCard = statCard("Average Evaluation Score", avgScoreLabel);
        VBox avgExpCard = statCard("Average Experience (yrs)", avgExperienceLabel);
        VBox topCard = statCard("Top Applicant (Brute Force)", topApplicantLabel);

        HBox statsRow = new HBox(16, totalCard, avgScoreCard, avgExpCard, topCard);

        // --- Search Section (quick search by ID from the dashboard) ---
        Label searchHeader = new Label("Quick Search (by Applicant ID)");
        searchHeader.setFont(Font.font("System", FontWeight.BOLD, 16));

        quickSearchField.setPromptText("Enter Applicant ID...");
        Button quickSearchBtn = new Button("Search");
        quickSearchBtn.setOnAction(e -> doQuickSearch());
        Button goToFullSearchBtn = new Button("Open Full Search Screen");
        goToFullSearchBtn.setOnAction(e -> onGoToSearch.run());

        HBox searchRow = new HBox(10, quickSearchField, quickSearchBtn, goToFullSearchBtn);
        searchRow.setAlignment(Pos.CENTER_LEFT);

        VBox searchSection = new VBox(10, searchHeader, searchRow, quickSearchResultLabel);

        // --- Shortcut buttons ---
        Button manageBtn = new Button("Go to Applicant Management");
        manageBtn.setOnAction(e -> onGoToManagement.run());
        manageBtn.setStyle("-fx-font-size: 13px;");

        view.getChildren().addAll(header, statsRow, searchSection, manageBtn);
        refresh();
    }

    private VBox statCard(String title, Label valueLabel) {
        Label titleLabel = new Label(title);
        titleLabel.setFont(Font.font("System", FontWeight.NORMAL, 12));
        titleLabel.setStyle("-fx-text-fill: #6b7280;");

        valueLabel.setFont(Font.font("System", FontWeight.BOLD, 20));

        VBox card = new VBox(6, titleLabel, valueLabel);
        card.setPadding(new Insets(16));
        card.setStyle("-fx-background-color: #f3f4f6; -fx-background-radius: 10;");
        card.setPrefWidth(220);
        HBox.setHgrow(card, Priority.ALWAYS);
        return card;
    }

    private void doQuickSearch() {
        String text = quickSearchField.getText();
        try {
            int id = Integer.parseInt(text.trim());
            Optional<Applicant> found = manager.getApplicantById(id);
            if (found.isPresent()) {
                Applicant a = found.get();
                quickSearchResultLabel.setText("Found: " + a.getFullName() + " (score: " + a.getEvaluationScore() + ")");
                quickSearchResultLabel.setStyle("-fx-text-fill: #059669;");
            } else {
                quickSearchResultLabel.setText("No applicant found with ID " + id);
                quickSearchResultLabel.setStyle("-fx-text-fill: #dc2626;");
            }
        } catch (NumberFormatException ex) {
            quickSearchResultLabel.setText("Please enter a valid numeric ID.");
            quickSearchResultLabel.setStyle("-fx-text-fill: #dc2626;");
        }
    }

    public void refresh() {
        List<Applicant> all = manager.getAllApplicants();
        totalLabel.setText(String.valueOf(all.size()));

        if (all.isEmpty()) {
            avgScoreLabel.setText("-");
            avgExperienceLabel.setText("-");
            topApplicantLabel.setText("-");
            return;
        }

        double avgScore = all.stream().mapToDouble(Applicant::getEvaluationScore).average().orElse(0);
        double avgExp = all.stream().mapToDouble(Applicant::getYearsOfExperience).average().orElse(0);

        avgScoreLabel.setText(String.format("%.2f", avgScore));
        avgExperienceLabel.setText(String.format("%.2f", avgExp));

        com.fara7.smartrecruitmentsystem.util.AlgorithmResult<Applicant> best =
                com.fara7.smartrecruitmentsystem.algorithms.BruteForceMax.findBest(all);
        if (best.getValue() != null) {
            topApplicantLabel.setText(best.getValue().getFullName() + " (" + best.getValue().getEvaluationScore() + ")");
        }
    }

    public VBox getView() {
        return view;
    }
}
