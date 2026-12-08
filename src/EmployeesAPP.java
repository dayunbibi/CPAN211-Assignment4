import java.util.Scanner;

import javafx.application.Application;
import javafx.event.ActionEvent;
import javafx.event.EventHandler;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.text.Font;
import javafx.scene.text.FontPosture;
import javafx.scene.text.FontWeight;
import javafx.stage.Stage;

public class EmployeesAPP extends Application {

    private final WorkHourDAO dao = new WorkHourDAO();

    private TextField tfName;
    private TextField tfRole;
    private TextField tfHours;

    private TextArea taOutput;

    private TableView<WorkHourEntry> table;

    private String outputText = "";

    @Override
    public void start(Stage primaryStage) {

        // Text Fields
        tfName = new TextField();
        tfName.setPromptText("Name");

        tfRole = new TextField();
        tfRole.setPromptText("Role");

        tfHours = new TextField();
        tfHours.setPromptText("Hours");

        // Table
        table = new TableView<>();
        setUpTableView();

        // Output Area
        taOutput = new TextArea();
        taOutput.setEditable(false);
        taOutput.setPrefHeight(200);

        // Buttons
        Button btAdd = new Button("Add");
        Button btUpdate = new Button("Update");
        Button btDelete = new Button("Delete");
        Button btLoad = new Button("Load");

        // Title
        Label lblTitle = new Label("Employee Hours Management System");

        lblTitle.setFont(Font.font(
                "Times New Roman",
                FontWeight.BOLD,
                FontPosture.ITALIC,
                20));

        // Form Layout
        GridPane formPane = new GridPane();
        formPane.setAlignment(Pos.CENTER);
        formPane.setHgap(10);
        formPane.setVgap(10);

        formPane.add(new Label("Employee Name:"), 0, 0);
        formPane.add(tfName, 1, 0);

        formPane.add(new Label("Role:"), 0, 1);
        formPane.add(tfRole, 1, 1);

        formPane.add(new Label("Hours Worked:"), 0, 2);
        formPane.add(tfHours, 1, 2);

        // Button Layout
        HBox buttonPane = new HBox(10);
        buttonPane.setAlignment(Pos.CENTER);

        buttonPane.getChildren().addAll(
                btAdd,
                btUpdate,
                btDelete,
                btLoad);

        // Add
        btAdd.setOnAction(new AddHandler());

        // Update
        btUpdate.setOnAction(e -> {

            WorkHourEntry selected =
                    table.getSelectionModel().getSelectedItem();

            if (selected != null) {

                String name = tfName.getText().trim();
                String role = tfRole.getText().trim();
                String hours = tfHours.getText().trim();

                // Check empty fields before updating
                if (name.isEmpty() || role.isEmpty() || hours.isEmpty()) {
                    addOutput("Please fill all fields.");
                    return;
                }

                // Check hours is a number (stops the app from crashing)
                if (!isNumber(hours)) {
                    addOutput("Hours must be numeric.");
                    return;
                }

                WorkHourEntry updatedEntry =
                        new WorkHourEntry(
                                selected.getId(),
                                name,
                                role,
                                toNumber(hours));

                addOutput(
                        dao.updateWorkEntry(
                                selected.getId(),
                                updatedEntry));

                // Show the new values in the table
                loadTable();
            } else {
                addOutput("Select a row to update.");
            }
        });

        // Delete
        btDelete.setOnAction(e -> {

            WorkHourEntry selected =
                    table.getSelectionModel().getSelectedItem();

            if (selected != null) {

                addOutput(
                        dao.removeWorkEntry(
                                selected.getId()));

                // Reload so the table matches the database
                loadTable();
            } else {
                addOutput("Select a row to delete.");
            }
        });

        // Load
        btLoad.setOnAction(e -> {
            loadTable();
            addOutput("Data loaded: " + table.getItems().size() + " entries.");
        });

        // When a row is clicked, copy its values into the text fields
        // so the user can edit them and press Update
        table.getSelectionModel().selectedItemProperty().addListener(
                (obs, oldRow, newRow) -> {
                    if (newRow != null) {
                        tfName.setText(newRow.getName());
                        tfRole.setText(newRow.getRole());
                        tfHours.setText(String.valueOf(newRow.getHours()));
                    }
                });

        // Main Layout
        VBox root = new VBox(15);
        root.setPadding(new Insets(20));
        root.setAlignment(Pos.CENTER);

        root.getChildren().addAll(
                lblTitle,
                formPane,
                buttonPane,
                table,
                new Label("Output"),
                taOutput);

        Scene scene = new Scene(root, 700, 600);

        primaryStage.setTitle("Employee Hours Management System");
        primaryStage.setScene(scene);
        primaryStage.show();
    }

    // Get all rows from the database and show them in the table
    private void loadTable() {
        table.getItems().clear();
        table.getItems().addAll(dao.getAllWorkHours());
    }

    private void addOutput(String line) {
        outputText += line + "\n";
        taOutput.setText(outputText);
    }

    class AddHandler implements EventHandler<ActionEvent> {

        @Override
        public void handle(ActionEvent event) {

            String name = tfName.getText().trim();
            String role = tfRole.getText().trim();
            String hours = tfHours.getText().trim();

            if (name.isEmpty() ||
                    role.isEmpty() ||
                    hours.isEmpty()) {

                addOutput("Please fill all fields.");
                return;
            }

            if (!isNumber(hours)) {
                addOutput("Hours must be numeric.");
                return;
            }

            double hoursWorked = toNumber(hours);

            WorkHourEntry entry =
                    new WorkHourEntry(
                            0,
                            name,
                            role,
                            hoursWorked);

            addOutput(
                    dao.addWorkHour(entry));

            tfName.clear();
            tfRole.clear();
            tfHours.clear();

            // Show the new row in the table
            loadTable();
        }
    }

    // Hours can have decimals (e.g. 6.5), so check for a double, not an int
    private boolean isNumber(String text) {

        Scanner scanner = new Scanner(text);

        boolean result = false;

        if (scanner.hasNextDouble()) {
            scanner.nextDouble();
            result = !scanner.hasNext();
        }

        scanner.close();

        return result;
    }

    private double toNumber(String text) {

        Scanner scanner = new Scanner(text);

        double number = scanner.nextDouble();

        scanner.close();

        return number;
    }

    private void setUpTableView() {

        TableColumn<WorkHourEntry, Integer> idColumn =
                new TableColumn<>("ID");
        idColumn.setCellValueFactory(
                new PropertyValueFactory<>("id"));

        TableColumn<WorkHourEntry, String> nameColumn =
                new TableColumn<>("Name");
        nameColumn.setCellValueFactory(
                new PropertyValueFactory<>("name"));

        TableColumn<WorkHourEntry, String> roleColumn =
                new TableColumn<>("Role");
        roleColumn.setCellValueFactory(
                new PropertyValueFactory<>("role"));

        TableColumn<WorkHourEntry, Double> hoursColumn =
                new TableColumn<>("Hours");
        hoursColumn.setCellValueFactory(
                new PropertyValueFactory<>("hours"));

        table.getColumns().addAll(
                idColumn,
                nameColumn,
                roleColumn,
                hoursColumn);
    }

    public static void main(String[] args) {
        launch(args);
    }
}