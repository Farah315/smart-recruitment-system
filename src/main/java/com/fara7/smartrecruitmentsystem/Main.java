package com.fara7.smartrecruitmentsystem;

import com.fara7.smartrecruitmentsystem.manager.ApplicantManager;
import com.fara7.smartrecruitmentsystem.ui.AnalysisScreen;
import com.fara7.smartrecruitmentsystem.ui.ApplicantManagementScreen;
import com.fara7.smartrecruitmentsystem.ui.MainDashboard;
import com.fara7.smartrecruitmentsystem.ui.SearchScreen;
import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.Stage;

import java.util.Arrays;

/**
 * Application entry point.
 *
 * Sets up a simple, robust single-window layout: a left navigation sidebar
 * plus a center content area that swaps between the four required screens
 * (Main Dashboard, Applicant Management, Search, Analysis). All four screens
 * share ONE {@link ApplicantManager} instance so data stays consistent as the
 * user navigates around the app.
 */
public class Main extends Application {

    private final ApplicantManager manager = new ApplicantManager();
    private BorderPane root;

    private MainDashboard dashboard;
    private ApplicantManagementScreen managementScreen;
    private SearchScreen searchScreen;
    private AnalysisScreen analysisScreen;

    @Override
    public void start(Stage primaryStage) {
        seedSampleData();

        dashboard = new MainDashboard(manager, this::showManagementScreen, this::showSearchScreen);
        managementScreen = new ApplicantManagementScreen(manager);
        searchScreen = new SearchScreen(manager);
        analysisScreen = new AnalysisScreen(manager);

        root = new BorderPane();
        root.setLeft(buildSidebar());
        root.setCenter(dashboard.getView());

        Scene scene = new Scene(root, 1100, 700);
        primaryStage.setTitle("Smart Recruitment Management System");
        primaryStage.setScene(scene);
        primaryStage.show();
    }

    private VBox buildSidebar() {
        VBox sidebar = new VBox(12);
        sidebar.setPadding(new Insets(20, 14, 20, 14));
        sidebar.setPrefWidth(210);
        sidebar.setAlignment(Pos.TOP_CENTER);
        sidebar.setStyle("-fx-background-color: #1f2937;");

        javafx.scene.text.Text title = new javafx.scene.text.Text("Recruitment\nSystem");
        title.setFill(Color.WHITE);
        title.setFont(Font.font("System", FontWeight.BOLD, 18));
        title.setTextAlignment(javafx.scene.text.TextAlignment.CENTER);

        Button dashboardBtn = navButton("Main Dashboard");
        Button managementBtn = navButton("Applicant Management");
        Button searchBtn = navButton("Search");
        Button analysisBtn = navButton("Analysis");

        dashboardBtn.setOnAction(e -> showDashboard());
        managementBtn.setOnAction(e -> showManagementScreen());
        searchBtn.setOnAction(e -> showSearchScreen());
        analysisBtn.setOnAction(e -> showAnalysisScreen());

        sidebar.getChildren().addAll(title, dashboardBtn, managementBtn, searchBtn, analysisBtn);
        return sidebar;
    }

    private Button navButton(String text) {
        Button button = new Button(text);
        button.setMaxWidth(Double.MAX_VALUE);
        button.setPrefHeight(40);
        button.setStyle("-fx-background-color: #374151; -fx-text-fill: white; -fx-font-size: 13px; -fx-background-radius: 6;");
        return button;
    }

    private void showDashboard() {
        dashboard.refresh();
        root.setCenter(dashboard.getView());
    }

    private void showManagementScreen() {
        managementScreen.refresh();
        root.setCenter(managementScreen.getView());
    }

    private void showSearchScreen() {
        searchScreen.refresh();
        root.setCenter(searchScreen.getView());
    }

    private void showAnalysisScreen() {
        analysisScreen.refresh();
        root.setCenter(analysisScreen.getView());
    }

    /** Seeds a small starting dataset so the app is not empty on first launch. */
    private void seedSampleData() {
        manager.addApplicant("Farah Al-Hammas", 22, 2.5, Arrays.asList("Kotlin", "Android", "OOP"), 88.5);
        manager.addApplicant("Ahmed Al-Najjar", 25, 4.0, Arrays.asList("Java", "SQL", "Algorithms"), 79.0);
        manager.addApplicant("Sara Abu Amra", 23, 1.5, Arrays.asList("Python", "Data Structures"), 91.2);
        manager.addApplicant("Khaled Shaath", 27, 5.5, Arrays.asList("JavaFX", "Spring", "Git"), 73.4);
        manager.addApplicant("Nour Al-Masri", 21, 1.0, Arrays.asList("Java", "Problem Solving"), 65.8);
        manager.addApplicant("Omar Barghouti", 26, 3.0, Arrays.asList("Kotlin", "System Design"), 82.0);
    }

    public static void main(String[] args) {
        launch(args);
    }
}
