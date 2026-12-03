// File: SummaryWindow.java
// Team: Oluwatosin Adeola, Tristian Felan-Lindsey, Tyree Littles, William Bennett
// Purpose: Second window showing totals and spending by category
package budget;

import java.util.LinkedHashMap;
import java.util.Map;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.Separator;
import javafx.scene.layout.VBox;
import javafx.stage.Modality;
import javafx.stage.Stage;

public class SummaryWindow {

    // Opens a pop-up window with the budget totals
    public void show(BudgetManager manager) {
        Stage stage = new Stage();
        stage.setTitle("Budget Summary");
        stage.initModality(Modality.APPLICATION_MODAL); // must close it to go back

        VBox layout = new VBox(8);
        layout.setPadding(new Insets(20));

        Label totalsHeading = new Label("Totals");
        totalsHeading.setStyle("-fx-font-size: 16px; -fx-font-weight: bold;");
        layout.getChildren().addAll(
                totalsHeading,
                new Label(String.format("Total income: $%.2f", manager.getTotalIncome())),
                new Label(String.format("Total expenses: $%.2f", manager.getTotalExpenses())),
                new Label(String.format("Balance: $%.2f", manager.getBalance())),
                new Separator()
        );

        Label categoryHeading = new Label("Spending by category");
        categoryHeading.setStyle("-fx-font-size: 16px; -fx-font-weight: bold;");
        layout.getChildren().add(categoryHeading);

        // Add up expenses for each category, in the order they first appear
        Map<String, Double> byCategory = new LinkedHashMap<>();
        for (Transaction t : manager.getAll()) {
            if (t.getType().equals("Expense")) {
                byCategory.merge(t.getCategory(), t.getAmount(), Double::sum);
            }
        }

        if (byCategory.isEmpty()) {
            layout.getChildren().add(new Label("No expenses yet."));
        } else {
            for (Map.Entry<String, Double> entry : byCategory.entrySet()) {
                layout.getChildren().add(
                        new Label(String.format("%s: $%.2f", entry.getKey(), entry.getValue())));
            }
        }

        Button close = new Button("Close");
        close.setOnAction(e -> stage.close());
        layout.getChildren().add(close);

        stage.setScene(new Scene(layout, 320, 400));
        stage.show();
    }
}