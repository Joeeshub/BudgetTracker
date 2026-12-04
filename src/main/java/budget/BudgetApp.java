/*
 * File:    BudgetApp.java
 * Team:    Oluwatosin Joseph Adeola, William Levar Bennett,
 *          Tristian Anthony Felan-Lindsey, Tyree James Littles
 * Author:  Tristian Anthony Felan-Lindsey (GUI Developer)
 * Purpose: The main JavaFX window for the Student Budget & Expense Tracker.
 *          It builds everything the user sees and clicks: the input form, the
 *          transaction history table, the filter/sort controls and the totals bar.
 *          It never touches the file or the list directly; it always works
 *          through BudgetManager (the list) and FileManager (the save file).
 */
package budget;

import javafx.application.Application;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.beans.property.SimpleStringProperty;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.control.RadioButton;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.ToggleGroup;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyCodeCombination;
import javafx.scene.input.KeyCombination;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.net.URL;
import java.text.NumberFormat;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Locale;
import java.util.Optional;

/**
 * BudgetApp extends Application, which makes it a JavaFX program.
 * JavaFX calls start(Stage) for us when the program launches.
 */

public class BudgetApp extends Application {

    // ----------------------------------------------------------------------
    // Constants
    // ----------------------------------------------------------------------
    private static final String APP_TITLE = "Student Budget Tracker";

    /** Category choices change depending on whether Income or Expense is picked. */
    private static final String[] INCOME_CATEGORIES = {
            "Paycheck", "Financial Aid", "Scholarship", "Family Support", "Gift", "Other"
    };
    private static final String[] EXPENSE_CATEGORIES = {
            "Food", "Rent", "Tuition & Books", "Transportation", "Utilities",
            "Phone & Internet", "Entertainment", "Health", "Other"
    };

    /** Formats numbers as US money, e.g. 1234.5 becomes "$1,234.50". */
    private static final NumberFormat MONEY = NumberFormat.getCurrencyInstance(Locale.US);
    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("MMM d, yyyy");

    // ----------------------------------------------------------------------
    // Fields
    // Controls are FIELDS (not local variables) so every event handler can reach them.
    // ----------------------------------------------------------------------
    private final BudgetManager manager = new BudgetManager();
    private final FileManager fileManager = new FileManager();

    private Stage window;

    // Input form
    private RadioButton incomeRadio;
    private RadioButton expenseRadio;
    private TextField amountField;
    private TextField descriptionField;
    private ComboBox<String> categoryBox;
    private DatePicker datePicker;

    // History area
    private TableView<Transaction> historyTable;
    private final ObservableList<Transaction> tableRows = FXCollections.observableArrayList();
    private ComboBox<String> filterBox;
    private ComboBox<String> sortBox;
    private Label countLabel;

    // Totals bar
    private Label incomeTotalLabel;
    private Label expenseTotalLabel;
    private Label balanceLabel;
    private Label statusLabel;

    /** True when something changed since the last save. Shown as "*" in the title bar. */
    private boolean unsavedChanges = false;

    // ======================================================================
    // Program entry points
    // ======================================================================

    /** Standard Java entry point. launch() starts JavaFX, which then calls start(). */
    public static void main(String[] args) {
        launch(args);
    }

    /** JavaFX entry point: builds the window and shows it. */
    @Override
    public void start(Stage stage) {
        window = stage;

        // BorderPane has five regions: top, left, center, right, bottom.
        BorderPane root = new BorderPane();
        root.getStyleClass().add("app-root");
        root.setTop(buildHeader());
        root.setLeft(buildForm());
        root.setCenter(buildHistory());
        root.setBottom(buildTotalsBar());

        Scene scene = new Scene(root, 1060, 640);
        addStylesheet(scene);
        addKeyboardShortcuts(scene);

        loadData();        // read transactions.csv through FileManager
        refreshView();     // fill the table and the totals

        // Save automatically when the user closes the window.
        stage.setOnCloseRequest(event -> {
            if (!saveData()) {
                // Saving failed. Ask before closing so no data is lost by surprise.
                boolean closeAnyway = confirm("Close without saving?",
                        "Your changes could not be saved. Close the app anyway?");
                if (!closeAnyway) {
                    event.consume();   // consume() cancels the close
                }
            }
        });

        stage.setTitle(APP_TITLE);
        stage.setMinWidth(900);
        stage.setMinHeight(560);
        stage.setScene(scene);
        stage.show();
        amountField.requestFocus();
    }

    // ======================================================================
    // Building the screen (layout)
    // ======================================================================

    /** Top region: the app name and a one-line tagline. */
    private HBox buildHeader() {
        Label title = new Label(APP_TITLE);
        title.getStyleClass().add("app-title");

        Label tagline = new Label("Track what comes in, what goes out, and what's left.");
        tagline.getStyleClass().add("app-tagline");

        VBox text = new VBox(2, title, tagline);
        HBox header = new HBox(text);
        header.getStyleClass().add("header");
        header.setAlignment(Pos.CENTER_LEFT);
        return header;
    }

    /** Left region: the "Add a transaction" form, laid out with a GridPane. */
    private VBox buildForm() {
        Label heading = new Label("Add a transaction");
        heading.getStyleClass().add("card-title");

        // RadioButtons in the same ToggleGroup: only one can be selected at a time.
        ToggleGroup typeGroup = new ToggleGroup();
        incomeRadio = new RadioButton("Income");
        expenseRadio = new RadioButton("Expense");
        incomeRadio.setToggleGroup(typeGroup);
        expenseRadio.setToggleGroup(typeGroup);
        expenseRadio.setSelected(true);        // most entries are expenses
        HBox typeRow = new HBox(16, expenseRadio, incomeRadio);

        amountField = new TextField();
        amountField.setPromptText("e.g. 12.50");

        descriptionField = new TextField();
        descriptionField.setPromptText("e.g. Groceries at H-E-B");

        categoryBox = new ComboBox<>();
        categoryBox.setPromptText("Choose a category");
        categoryBox.setMaxWidth(Double.MAX_VALUE);
        categoryBox.getItems().setAll(EXPENSE_CATEGORIES);
        // JavaFX quirk: after the value is reset to null, the prompt text disappears.
        // This custom "button cell" shows the prompt again whenever nothing is chosen.
        categoryBox.setButtonCell(new ListCell<String>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty || item == null ? categoryBox.getPromptText() : item);
            }
        });

        // When the type changes, swap the category list to match it.
        typeGroup.selectedToggleProperty().addListener((observable, oldValue, newValue) -> {
            if (newValue == incomeRadio) {
                categoryBox.getItems().setAll(INCOME_CATEGORIES);
            } else {
                categoryBox.getItems().setAll(EXPENSE_CATEGORIES);
            }
            categoryBox.setValue(null);
        });

        datePicker = new DatePicker(LocalDate.now());
        datePicker.setMaxWidth(Double.MAX_VALUE);

        // GridPane: rows and columns. add(node, column, row).
        GridPane grid = new GridPane();
        grid.getStyleClass().add("form-grid");
        grid.setHgap(10);
        grid.setVgap(12);
        grid.add(new Label("Type"), 0, 0);
        grid.add(typeRow, 1, 0);
        grid.add(new Label("Amount ($)"), 0, 1);
        grid.add(amountField, 1, 1);
        grid.add(new Label("Description"), 0, 2);
        grid.add(descriptionField, 1, 2);
        grid.add(new Label("Category"), 0, 3);
        grid.add(categoryBox, 1, 3);
        grid.add(new Label("Date"), 0, 4);
        grid.add(datePicker, 1, 4);

        Button addButton = new Button("Add");
        addButton.getStyleClass().add("primary-button");
        addButton.setDefaultButton(true);      // pressing Enter clicks Add
        addButton.setMaxWidth(Double.MAX_VALUE);
        addButton.setOnAction(event -> handleAdd());

        Button clearButton = new Button("Clear");
        clearButton.getStyleClass().add("secondary-button");
        clearButton.setOnAction(event -> clearForm());

        HBox buttons = new HBox(10, addButton, clearButton);
        HBox.setHgrow(addButton, Priority.ALWAYS);

        Label tip = new Label("Tip: press Enter to add, Delete to remove the selected row, Ctrl+S to save.");
        tip.getStyleClass().add("hint");
        tip.setWrapText(true);

        VBox card = new VBox(16, heading, grid, buttons, tip);
        card.getStyleClass().addAll("card", "form-card");
        card.setPrefWidth(340);
        BorderPane.setMargin(card, new Insets(16, 8, 16, 16));
        return card;
    }

    /** Center region: filter/sort toolbar, the history table, and the action buttons. */
    private VBox buildHistory() {
        Label heading = new Label("Transaction history");
        heading.getStyleClass().add("card-title");

        countLabel = new Label();
        countLabel.getStyleClass().add("hint");

        filterBox = new ComboBox<>();
        filterBox.getItems().addAll("All", "Income", "Expense");
        filterBox.setValue("All");
        filterBox.setOnAction(event -> refreshView());

        sortBox = new ComboBox<>();
        sortBox.getItems().addAll("Date", "Amount");
        sortBox.setValue("Date");
        sortBox.setOnAction(event -> refreshView());

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);   // pushes the filter/sort to the right

        HBox toolbar = new HBox(8, heading, countLabel, spacer,
                new Label("Show"), filterBox, new Label("Sort by"), sortBox);
        toolbar.setAlignment(Pos.CENTER_LEFT);

        historyTable = buildTable();
        VBox.setVgrow(historyTable, Priority.ALWAYS);

        Button deleteButton = new Button("Delete selected");
        deleteButton.getStyleClass().add("danger-button");
        deleteButton.setOnAction(event -> handleDelete());

        Button saveButton = new Button("Save");
        saveButton.getStyleClass().add("secondary-button");
        saveButton.setOnAction(event -> handleSave());

        Button summaryButton = new Button("View summary");
        summaryButton.getStyleClass().add("primary-button");
        summaryButton.setOnAction(event -> handleSummary());

        Region buttonSpacer = new Region();
        HBox.setHgrow(buttonSpacer, Priority.ALWAYS);
        HBox actions = new HBox(10, deleteButton, buttonSpacer, saveButton, summaryButton);

        VBox card = new VBox(12, toolbar, historyTable, actions);
        card.getStyleClass().add("card");
        BorderPane.setMargin(card, new Insets(16, 16, 16, 8));
        return card;
    }

    /** The history table. Each row is one Transaction from BudgetManager. */
    private TableView<Transaction> buildTable() {
        TableView<Transaction> table = new TableView<>(tableRows);
        table.setPlaceholder(new Label("No transactions yet. Add one using the form on the left."));
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);

        // Each column gets a "cell value factory": a small function that says
        // what text to show for a given Transaction in that column.
        TableColumn<Transaction, String> dateCol = new TableColumn<>("Date");
        dateCol.setCellValueFactory(cell ->
                new SimpleStringProperty(cell.getValue().getDate().format(DATE_FORMAT)));

        TableColumn<Transaction, String> typeCol = new TableColumn<>("Type");
        typeCol.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getType()));

        TableColumn<Transaction, String> categoryCol = new TableColumn<>("Category");
        categoryCol.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getCategory()));

        TableColumn<Transaction, String> descriptionCol = new TableColumn<>("Description");
        descriptionCol.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getDescription()));

        // Amount uses getSignedAmount(): +amount for Income, -amount for Expense.
        // This is polymorphism: the same call behaves differently for each subclass.
        TableColumn<Transaction, String> amountCol = new TableColumn<>("Amount");
        amountCol.setCellValueFactory(cell ->
                new SimpleStringProperty(formatSigned(cell.getValue().getSignedAmount())));
        amountCol.setCellFactory(column -> new AmountCell());
        amountCol.getStyleClass().add("amount-column");

        // Sorting is done by BudgetManager (sortByDate / sortByAmount), so the
        // column headers are not clickable-sortable. This keeps one source of truth.
        dateCol.setSortable(false);
        typeCol.setSortable(false);
        categoryCol.setSortable(false);
        descriptionCol.setSortable(false);
        amountCol.setSortable(false);

        dateCol.setPrefWidth(100);
        typeCol.setPrefWidth(75);
        categoryCol.setPrefWidth(120);
        descriptionCol.setPrefWidth(270);
        amountCol.setPrefWidth(105);

        table.getColumns().add(dateCol);
        table.getColumns().add(typeCol);
        table.getColumns().add(categoryCol);
        table.getColumns().add(descriptionCol);
        table.getColumns().add(amountCol);

        // Pressing the Delete or Backspace key on a selected row deletes it.
        table.setOnKeyPressed(event -> {
            if (event.getCode() == KeyCode.DELETE || event.getCode() == KeyCode.BACK_SPACE) {
                handleDelete();
            }
        });
        return table;
    }

    /** Bottom region: total income, total expenses, balance and a status message. */
    private HBox buildTotalsBar() {
        incomeTotalLabel = new Label();
        expenseTotalLabel = new Label();
        balanceLabel = new Label();
        balanceLabel.getStyleClass().add("balance-value");

        statusLabel = new Label("Ready.");
        statusLabel.getStyleClass().add("status");

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        HBox bar = new HBox(28,
                totalBlock("Total income", incomeTotalLabel, "income-value"),
                totalBlock("Total expenses", expenseTotalLabel, "expense-value"),
                totalBlock("Balance", balanceLabel, null),
                spacer,
                statusLabel);
        bar.getStyleClass().add("totals-bar");
        bar.setAlignment(Pos.CENTER_LEFT);
        return bar;
    }

    /** Helper: a small caption above a big number, used three times in the totals bar. */
    private VBox totalBlock(String caption, Label valueLabel, String styleClass) {
        Label captionLabel = new Label(caption.toUpperCase());
        captionLabel.getStyleClass().add("total-caption");
        valueLabel.getStyleClass().add("total-value");
        if (styleClass != null) {
            valueLabel.getStyleClass().add(styleClass);
        }
        return new VBox(2, captionLabel, valueLabel);
    }

    // ======================================================================
    // Event handlers (what happens when the user clicks something)
    // ======================================================================

    /** Add button: check every field, list ALL problems at once, then build an Income or Expense. */
    private void handleAdd() {
        // Collect every problem instead of stopping at the first one,
        // so the user sees exactly what to fix in a single pop-up.
        ArrayList<String> problems = new ArrayList<>();
        javafx.scene.Node firstBadField = null;   // we move the cursor here afterwards

        double amount = 0;
        try {
            amount = InputValidator.parseAmount(amountField.getText());
        } catch (InvalidAmountException ex) {
            problems.add(messageOr(ex, "Please enter a valid amount, like 12.50."));
            firstBadField = amountField;
        }

        String description = "";
        try {
            description = InputValidator.requireText(descriptionField.getText(), "description");
        } catch (IllegalArgumentException ex) {
            problems.add(messageOr(ex, "Please enter a description."));
            if (firstBadField == null) firstBadField = descriptionField;
        }

        if (categoryBox.getValue() == null) {
            problems.add("Please choose a category from the list.");
            if (firstBadField == null) firstBadField = categoryBox;
        }

        if (datePicker.getValue() == null) {
            problems.add("Please pick a date.");
            if (firstBadField == null) firstBadField = datePicker;
        }

        // Anything wrong? Show one friendly pop-up listing all of it, and stop.
        if (!problems.isEmpty()) {
            String header = problems.size() == 1
                    ? "Please fix this"
                    : "Please fix these " + problems.size() + " things";
            showError(header, "• " + String.join("\n• ", problems));
            firstBadField.requestFocus();
            if (firstBadField == amountField) {
                amountField.selectAll();
            }
            return;
        }

        String category = categoryBox.getValue();
        LocalDate date = datePicker.getValue();

        // Declared as the superclass type, Transaction, but holds an Income or an Expense.
        Transaction transaction;
        if (incomeRadio.isSelected()) {
            transaction = new Income(amount, description, category, date);
        } else {
            transaction = new Expense(amount, description, category, date);
        }

        manager.add(transaction);
        markChanged();
        refreshView();
        historyTable.getSelectionModel().select(transaction);
        historyTable.scrollTo(transaction);
        setStatus("Added " + transaction.getType().toLowerCase() + ": "
                + description + " (" + MONEY.format(amount) + ").");
        clearForm();
    }

    /** Delete button: remove the selected row after the user confirms. */
    private void handleDelete() {
        Transaction selected = historyTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showError("Nothing selected", "Click a row in the table first, then press Delete.");
            return;
        }

        boolean sure = confirm("Delete transaction?",
                "Delete \"" + selected.getDescription() + "\" ("
                        + formatSigned(selected.getSignedAmount()) + ")?");
        if (sure) {
            manager.remove(selected);
            markChanged();
            refreshView();
            setStatus("Deleted: " + selected.getDescription() + ".");
        }
    }

    /** Save button (and Ctrl+S). */
    private void handleSave() {
        if (saveData()) {
            setStatus("Saved " + manager.getAll().size() + " transaction(s).");
        }
    }

    /** View summary button: opens Member 4's second window. */
    private void handleSummary() {
        try {
            new SummaryWindow().show(manager);
        } catch (Exception ex) {
            showError("Summary unavailable", messageOr(ex, "The summary window could not be opened."));
        }
    }

    /** Clear button: reset the form but keep the chosen type and date. */
    private void clearForm() {
        amountField.clear();
        descriptionField.clear();
        categoryBox.setValue(null);
        amountField.requestFocus();
    }

    /** Keyboard shortcut: Ctrl+S (Cmd+S on a Mac) saves. */
    private void addKeyboardShortcuts(Scene scene) {
        scene.getAccelerators().put(
                new KeyCodeCombination(KeyCode.S, KeyCombination.SHORTCUT_DOWN),
                this::handleSave);
    }

    // ======================================================================
    // Loading and saving (always through FileManager)
    // ======================================================================

    /** Reads saved transactions when the app opens. A missing file just means an empty list. */
    private void loadData() {
        try {
            ArrayList<Transaction> saved = fileManager.load();
            if (saved != null) {
                for (Transaction t : saved) {
                    manager.add(t);
                }
            }
            setStatus("Loaded " + manager.getAll().size() + " saved transaction(s).");
        } catch (Exception ex) {
            showError("Could not load saved data",
                    messageOr(ex, "The save file could not be read.")
                            + "\n\nThe app will start with an empty list.");
            setStatus("Started with an empty list.");
        }
    }

    /** Writes every transaction to the save file. Returns true if it worked. */
    private boolean saveData() {
        try {
            fileManager.save(manager.getAll());
            unsavedChanges = false;
            updateTitle();
            return true;
        } catch (Exception ex) {
            showError("Could not save", messageOr(ex, "Your transactions could not be saved."));
            return false;
        }
    }

    // ======================================================================
    // Keeping the screen in sync with BudgetManager
    // ======================================================================

    /** Re-reads the list from BudgetManager, applies sort and filter, updates every label. */
    private void refreshView() {
        // 1. Sort (BudgetManager sorts its own ArrayList).
        if ("Amount".equals(sortBox.getValue())) {
            manager.sortByAmount();
        } else {
            manager.sortByDate();
        }

        // 2. Filter by type.
        String filter = filterBox.getValue();
        ArrayList<Transaction> visible;
        if (filter == null || filter.equals("All")) {
            visible = manager.getAll();
        } else {
            visible = manager.getByType(filter);
        }
        tableRows.setAll(visible);

        int total = manager.getAll().size();
        if (visible.size() == total) {
            countLabel.setText("(" + total + ")");
        } else {
            countLabel.setText("(" + visible.size() + " of " + total + ")");
        }

        // 3. Totals. The balance turns red when it goes negative.
        incomeTotalLabel.setText(MONEY.format(manager.getTotalIncome()));
        expenseTotalLabel.setText(MONEY.format(manager.getTotalExpenses()));

        double balance = manager.getBalance();
        balanceLabel.setText(MONEY.format(balance));
        balanceLabel.getStyleClass().removeAll("positive", "negative");
        balanceLabel.getStyleClass().add(balance < 0 ? "negative" : "positive");
    }

    private void markChanged() {
        unsavedChanges = true;
        updateTitle();
    }

    /** Puts a "*" in the title bar when there are unsaved changes. */
    private void updateTitle() {
        if (window != null) {
            window.setTitle(unsavedChanges ? APP_TITLE + " *" : APP_TITLE);
        }
    }

    private void setStatus(String message) {
        if (statusLabel != null) {
            statusLabel.setText(message);
        }
    }

    // ======================================================================
    // Small helpers
    // ======================================================================

    /** Formats a signed amount: +$50.00 or -$12.50. */
    private static String formatSigned(double value) {
        String sign = value < 0 ? "-" : "+";
        return sign + MONEY.format(Math.abs(value));
    }

    /** Uses the exception's own message if it has one, otherwise a fallback. */
    private static String messageOr(Exception ex, String fallback) {
        String message = ex.getMessage();
        return (message == null || message.isBlank()) ? fallback : message;
    }

    /** Friendly error pop-up. */
    private void showError(String header, String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Oops");
        alert.setHeaderText(header);
        alert.setContentText(message);
        styleDialog(alert);
        alert.showAndWait();
    }

    /** Yes/No pop-up. Returns true if the user clicked OK. */
    private boolean confirm(String header, String message) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Please confirm");
        alert.setHeaderText(header);
        alert.setContentText(message);
        styleDialog(alert);
        Optional<ButtonType> result = alert.showAndWait();
        return result.isPresent() && result.get() == ButtonType.OK;
    }

    /** Gives pop-ups the same look as the main window, and centers them on it. */
    private void styleDialog(Alert alert) {
        if (window != null && window.isShowing()) {
            alert.initOwner(window);
        }
        URL css = getClass().getResource("style.css");
        if (css != null) {
            alert.getDialogPane().getStylesheets().add(css.toExternalForm());
        }
    }

    /** Loads style.css from the same package. If it's missing, the app still runs unstyled. */
    private void addStylesheet(Scene scene) {
        URL css = getClass().getResource("style.css");
        if (css != null) {
            scene.getStylesheets().add(css.toExternalForm());
        }
    }

    // ======================================================================
    // Inner class: colors the Amount cell green for income, red for expenses.
    // ======================================================================
    private static class AmountCell extends TableCell<Transaction, String> {
        @Override
        protected void updateItem(String text, boolean empty) {
            super.updateItem(text, empty);
            getStyleClass().removeAll("amount-income", "amount-expense");
            if (empty || text == null) {
                setText(null);
            } else {
                setText(text);
                getStyleClass().add(text.startsWith("-") ? "amount-expense" : "amount-income");
            }
        }
    }
}