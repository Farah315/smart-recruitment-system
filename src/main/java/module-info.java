module com.fara7.smartrecruitmentsystem {
    requires javafx.controls;
    requires javafx.fxml;


    opens com.fara7.smartrecruitmentsystem to javafx.fxml;
    exports com.fara7.smartrecruitmentsystem;
}