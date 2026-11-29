// File: BudgetApp.java
// Team: Oluwatosin Adeola, Tristian Felan-Lindsey, Tyree Littles, William Bennett
// Purpose: Main JavaFX window (Member 2 builds this out)
package budget;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.stage.Stage;

public class BudgetApp extends Application {
    @Override
    public void start(Stage stage) {
        stage.setTitle("Student Budget Tracker");
        stage.setScene(new Scene(new Label("Coming soon"), 400, 300));
        stage.show();
    }
}