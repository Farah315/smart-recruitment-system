package com.fara7.smartrecruitmentsystem.ui;

import com.fara7.smartrecruitmentsystem.manager.ApplicantManager;
import com.fara7.smartrecruitmentsystem.model.Applicant;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.*;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

import java.util.Arrays;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * Applicant Management Screen: Add / Edit / Delete Applicant, backed by a
 * TableView that always reflects the current state of the ApplicantManager
 * ("Display All Applicants" + "View Applicant Details" requirements).
 */
public class ApplicantManagementScreen {

    private final ApplicantManager manager;
    private final VBox view = new VBox(16);

    private final ObservableList<Applicant> tableData = FXCollections.observableArrayList();
    private final TableView<Applicant> table = new TableView<>();

    // Form fields
    private final TextField idField = new TextField();
    private final TextField nameField = new TextField();
    private final TextField ageField = new TextField();
    private final TextField experienceField = new TextField();
    private final TextField skillsField = new TextField();
    private final TextField scoreField = new TextField();
    private final Label statusLabel = new Label();

    public ApplicantManagementScreen(ApplicantManager manager) {
        this.manager = manager;
        build();
    }

    private void build() {
        view.setPadding(new Insets(30));

        Label header = new Label("Applicant Management");
        header.setFont(Font.font("System", FontWeight.BOLD, 24));

        buildTable();
        GridPane form = buildForm();

        view.getChildren().addAll(header, table, form, statusLabel);
        VBox.setVgrow(table, Priority.ALWAYS);
        refresh();
    }

    @SuppressWarnings("unchecked")
    private void buildTable() {
        TableColumn<Applicant, Number> idCol = new TableColumn<>("ID");
        idCol.setCellValueFactory(new PropertyValueFactory<>("id"));

        TableColumn<Applicant, String> nameCol = new TableColumn<>("Full Name");
        nameCol.setCellValueFactory(new PropertyValueFactory<>("fullName"));
        nameCol.setPrefWidth(180);

        TableColumn<Applicant, Number> ageCol = new TableColumn<>("Age");
        ageCol.setCellValueFactory(new PropertyValueFactory<>("age"));

        TableColumn<Applicant, Number> expCol = new TableColumn<>("Experience (yrs)");
        expCol.setCellValueFactory(new PropertyValueFactory<>("yearsOfExperience"));

        TableColumn<Applicant, String> skillsCol = new TableColumn<>("Skills");
        skillsCol.setCellValueFactory(cellData ->
                new javafx.beans.property.SimpleStringProperty(cellData.getValue().getSkillsAsString()));
        skillsCol.setPrefWidth(220);

        TableColumn<Applicant, Number> scoreCol = new TableColumn<>("Evaluation Score");
        scoreCol.setCellValueFactory(new PropertyValueFactory<>("evaluationScore"));

        table.getColumns().addAll(idCol, nameCol, ageCol, expCol, skillsCol, scoreCol);
        table.setItems(tableData);
        table.setPrefHeight(280);

        table.getSelectionModel().selectedItemProperty().addListener((obs, oldSel, newSel) -> {
            if (newSel != null) {
                populateForm(newSel);
            }
        });
    }

    private GridPane buildForm() {
        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(16, 0, 0, 0));

        idField.setPromptText("Auto-generated");
        idField.setDisable(true);
        nameField.setPromptText("Full Name");
        ageField.setPromptText("Age");
        experienceField.setPromptText("Years of Experience");
        skillsField.setPromptText("Skills (comma-separated)");
        scoreField.setPromptText("Evaluation Score (0-100)");

        grid.add(new Label("ID:"), 0, 0);
        grid.add(idField, 1, 0);
        grid.add(new Label("Full Name:"), 0, 1);
        grid.add(nameField, 1, 1);
        grid.add(new Label("Age:"), 0, 2);
        grid.add(ageField, 1, 2);
        grid.add(new Label("Experience:"), 2, 0);
        grid.add(experienceField, 3, 0);
        grid.add(new Label("Skills:"), 2, 1);
        grid.add(skillsField, 3, 1);
        grid.add(new Label("Score:"), 2, 2);
        grid.add(scoreField, 3, 2);

        Button addBtn = new Button("Add Applicant");
        addBtn.setOnAction(e -> handleAdd());

        Button updateBtn = new Button("Update Selected");
        updateBtn.setOnAction(e -> handleUpdate());

        Button deleteBtn = new Button("Delete Selected");
        deleteBtn.setOnAction(e -> handleDelete());

        Button clearBtn = new Button("Clear Form");
        clearBtn.setOnAction(e -> clearForm());

        HBox buttonRow = new HBox(10, addBtn, updateBtn, deleteBtn, clearBtn);
        grid.add(buttonRow, 0, 3, 4, 1);

        return grid;
    }

    private void populateForm(Applicant a) {
        idField.setText(String.valueOf(a.getId()));
        nameField.setText(a.getFullName());
        ageField.setText(String.valueOf(a.getAge()));
        experienceField.setText(String.valueOf(a.getYearsOfExperience()));
        skillsField.setText(a.getSkillsAsString());
        scoreField.setText(String.valueOf(a.getEvaluationScore()));
    }

    private void clearForm() {
        table.getSelectionModel().clearSelection();
        idField.clear();
        nameField.clear();
        ageField.clear();
        experienceField.clear();
        skillsField.clear();
        scoreField.clear();
        statusLabel.setText("");
    }

    private void handleAdd() {
        Optional<FormValues> values = readForm();
        if (values.isEmpty()) return;

        FormValues v = values.get();
        manager.addApplicant(v.name, v.age, v.experience, v.skills, v.score);
        setStatus("Applicant added successfully.", false);
        clearForm();
        refresh();
    }

    private void handleUpdate() {
        Applicant selected = table.getSelectionModel().getSelectedItem();
        if (selected == null) {
            setStatus("Select an applicant in the table first.", true);
            return;
        }
        Optional<FormValues> values = readForm();
        if (values.isEmpty()) return;

        FormValues v = values.get();
        manager.updateApplicant(selected.getId(), v.name, v.age, v.experience, v.skills, v.score);
        setStatus("Applicant #" + selected.getId() + " updated successfully.", false);
        clearForm();
        refresh();
    }

    private void handleDelete() {
        Applicant selected = table.getSelectionModel().getSelectedItem();
        if (selected == null) {
            setStatus("Select an applicant in the table first.", true);
            return;
        }
        manager.deleteApplicant(selected.getId());
        setStatus("Applicant #" + selected.getId() + " deleted.", false);
        clearForm();
        refresh();
    }

    private Optional<FormValues> readForm() {
        String name = nameField.getText().trim();
        if (name.isEmpty()) {
            setStatus("Full name is required.", true);
            return Optional.empty();
        }
        int age;
        double experience;
        double score;
        try {
            age = Integer.parseInt(ageField.getText().trim());
            experience = Double.parseDouble(experienceField.getText().trim());
            score = Double.parseDouble(scoreField.getText().trim());
        } catch (NumberFormatException ex) {
            setStatus("Age, Experience, and Score must be valid numbers.", true);
            return Optional.empty();
        }

        java.util.List<String> skills = Arrays.stream(skillsField.getText().split(","))
                .map(String::trim)
                .filter(s -> !s.isEmpty())
                .collect(Collectors.toList());

        return Optional.of(new FormValues(name, age, experience, skills, score));
    }

    private void setStatus(String message, boolean error) {
        statusLabel.setText(message);
        statusLabel.setStyle(error ? "-fx-text-fill: #dc2626;" : "-fx-text-fill: #059669;");
    }

    public void refresh() {
        tableData.setAll(manager.getAllApplicants());
    }

    public VBox getView() {
        return view;
    }

    private static class FormValues {
        final String name;
        final int age;
        final double experience;
        final java.util.List<String> skills;
        final double score;

        FormValues(String name, int age, double experience, java.util.List<String> skills, double score) {
            this.name = name;
            this.age = age;
            this.experience = experience;
            this.skills = skills;
            this.score = score;
        }
    }
}
