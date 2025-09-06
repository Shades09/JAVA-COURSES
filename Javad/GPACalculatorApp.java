import javafx.application.Application;
import javafx.beans.property.*;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.*;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.Stage;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

/**
 * A JavaFX application for calculating a student's GPA/CGPA on a 5-point grading system.
 * The application features a sleek, modern dark theme UI with input validation,
 * a TableView to display courses, and buttons for adding, calculating, and clearing data.
 */
public class GPACalculatorApp extends Application {

    // ObservableList to hold Course objects for the TableView, allowing dynamic updates.
    private final ObservableList<Course> courseList = FXCollections.observableArrayList();

    // UI Components for input and display.
    private TextField courseNameField;
    private TextField unitsField;
    private TextField gradeField;
    private Label cgpaResultLabel;
    private TableView<Course> courseTableView;

    // Static map to define the 5-point grading system (A=5, B=4, C=3, D=2, E=1, F=0).
    private static final Map<String, Integer> GRADE_POINTS = new HashMap<>();
    static {
        GRADE_POINTS.put("A", 5);
        GRADE_POINTS.put("B", 4);
        GRADE_POINTS.put("C", 3);
        GRADE_POINTS.put("D", 2);
        GRADE_POINTS.put("E", 1);
        GRADE_POINTS.put("F", 0);
    }

    /**
     * The main entry point for all JavaFX applications.
     * The start method is called after the init method has returned, and after the system is ready for the application to begin running.
     *
     * @param primaryStage The primary stage for this application, onto which the application scene can be set.
     *                     The first stage is constructed by the platform.
     */
    @Override
    public void start(Stage primaryStage) {
        primaryStage.setTitle("CGPA Calculator (5-Point System)");

        // --- Root Layout (VBox) ---
        // VBox is used to arrange components vertically. Generous spacing and padding are applied for good UX.
        VBox root = new VBox(20); // Spacing of 20px between children
        root.setPadding(new Insets(30)); // Padding around the entire content
        root.setAlignment(Pos.TOP_CENTER); // Align content to top center

        // --- CSS Styling ---
        // Embed the CSS stylesheet directly into the scene.
        String css = getStylesheet();
        Scene scene = new Scene(root, 900, 700); // Increased width for better table display
        scene.getStylesheets().add("data:text/css," + css);

        // Apply a base font to the scene's root for consistency.
        scene.getRoot().setStyle("-fx-font-family: 'Segoe UI', 'System';");

        // --- Title Label ---
        Label titleLabel = new Label("CGPA Calculator");
        titleLabel.getStyleClass().add("title-label"); // Apply custom style defined in CSS

        // --- Input Section (GridPane) ---
        // GridPane is used for a structured layout of labels and text fields.
        GridPane inputGrid = new GridPane();
        inputGrid.setHgap(15); // Horizontal gap between columns
        inputGrid.setVgap(15); // Vertical gap between rows
        inputGrid.setPadding(new Insets(20)); // Padding inside the grid
        inputGrid.setAlignment(Pos.CENTER);
        inputGrid.getStyleClass().add("input-grid"); // Apply custom style

        // Course Name input
        Label courseNameLabel = new Label("Course Name:");
        courseNameField = new TextField();
        courseNameField.setPromptText("e.g., Introduction to Java");
        inputGrid.add(courseNameLabel, 0, 0); // Column 0, Row 0
        inputGrid.add(courseNameField, 1, 0); // Column 1, Row 0

        // Units input
        Label unitsLabel = new Label("Units:");
        unitsField = new TextField();
        unitsField.setPromptText("e.g., 3");
        inputGrid.add(unitsLabel, 0, 1); // Column 0, Row 1
        inputGrid.add(unitsField, 1, 1); // Column 1, Row 1

        // Grade input
        Label gradeLabel = new Label("Grade (A-F):");
        gradeField = new TextField();
        gradeField.setPromptText("e.g., A");
        inputGrid.add(gradeLabel, 0, 2); // Column 0, Row 2
        inputGrid.add(gradeField, 1, 2); // Column 1, Row 2

        // --- Buttons for Input Section ---
        HBox inputButtons = new HBox(15); // Spacing between buttons
        inputButtons.setAlignment(Pos.CENTER);
        Button addCourseButton = new Button("Add Course");
        addCourseButton.getStyleClass().add("action-button"); // Apply custom style
        addCourseButton.setOnAction(e -> addCourse()); // Event handler for adding a course
        inputButtons.getChildren().add(addCourseButton);

        // --- TableView Section ---
        // TableView displays the list of courses with their details.
        courseTableView = new TableView<>();
        courseTableView.setItems(courseList); // Bind to the observable list
        courseTableView.setPlaceholder(new Label("No courses added yet.")); // Message when table is empty
        courseTableView.getStyleClass().add("course-table"); // Apply custom style

        // Define TableColumns and link them to Course properties using PropertyValueFactory.
        TableColumn<Course, String> nameCol = new TableColumn<>("Course Name");
        nameCol.setCellValueFactory(new PropertyValueFactory<>("courseName"));
        nameCol.setPrefWidth(250); // Set preferred width for better readability

        TableColumn<Course, Integer> unitsCol = new TableColumn<>("Units");
        unitsCol.setCellValueFactory(new PropertyValueFactory<>("units"));
        unitsCol.setPrefWidth(100);
        unitsCol.setStyle("-fx-alignment: CENTER;"); // Center align text in units column

        TableColumn<Course, String> gradeCol = new TableColumn<>("Grade");
        gradeCol.setCellValueFactory(new PropertyValueFactory<>("grade"));
        gradeCol.setPrefWidth(100);
        gradeCol.setStyle("-fx-alignment: CENTER;");

        TableColumn<Course, Double> qualityPointsCol = new TableColumn<>("Quality Points");
        qualityPointsCol.setCellValueFactory(new PropertyValueFactory<>("qualityPoints"));
        qualityPointsCol.setPrefWidth(150);
        qualityPointsCol.setStyle("-fx-alignment: CENTER;");

        courseTableView.getColumns().addAll(nameCol, unitsCol, gradeCol, qualityPointsCol);
        // Distribute any extra space among columns.
        courseTableView.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);

        // --- CGPA Result and Action Buttons ---
        // This section displays the calculated CGPA and provides global action buttons.
        VBox resultSection = new VBox(15);
        resultSection.setAlignment(Pos.CENTER);
        resultSection.setPadding(new Insets(20, 0, 0, 0)); // Top padding to separate from table

        cgpaResultLabel = new Label("CGPA: N/A");
        cgpaResultLabel.getStyleClass().add("cgpa-result-label"); // Apply custom style for prominence

        HBox actionButtons = new HBox(20); // Spacing between buttons
        actionButtons.setAlignment(Pos.CENTER);
        Button calculateButton = new Button("Calculate CGPA");
        calculateButton.getStyleClass().add("action-button");
        calculateButton.setOnAction(e -> calculateCGPA()); // Event handler for calculation

        Button clearAllButton = new Button("Clear All");
        clearAllButton.getStyleClass().add("action-button");
        clearAllButton.setOnAction(e -> clearAll()); // Event handler for clearing data

        actionButtons.getChildren().addAll(calculateButton, clearAllButton);
        resultSection.getChildren().addAll(cgpaResultLabel, actionButtons);

        // --- Add all sections to the root VBox ---
        root.getChildren().addAll(titleLabel, inputGrid, inputButtons, courseTableView, resultSection);

        primaryStage.setScene(scene);
        primaryStage.show();
    }

    /**
     * Handles adding a new course to the table.
     * Performs input validation for course name, units, and grade.
     * If valid, a new Course object is created and added to the observable list,
     * which automatically updates the TableView.
     */
    private void addCourse() {
        String courseName = courseNameField.getText().trim();
        String unitsText = unitsField.getText().trim();
        String gradeText = gradeField.getText().trim().toUpperCase(); // Convert grade to uppercase for validation

        // Input validation: Check if any field is empty.
        if (courseName.isEmpty() || unitsText.isEmpty() || gradeText.isEmpty()) {
            showAlert(Alert.AlertType.ERROR, "Input Error", "Please fill in all fields.");
            return;
        }

        int units;
        try {
            units = Integer.parseInt(unitsText); // Attempt to parse units as an integer.
            if (units <= 0) {
                showAlert(Alert.AlertType.ERROR, "Input Error", "Units must be a positive number.");
                return;
            }
        } catch (NumberFormatException e) {
            // Handle cases where units input is not a valid number.
            showAlert(Alert.AlertType.ERROR, "Input Error", "Units must be a valid number.");
            return;
        }

        // Validate grade against the predefined grading system.
        if (!GRADE_POINTS.containsKey(gradeText)) {
            showAlert(Alert.AlertType.ERROR, "Input Error", "Grade must be one of A, B, C, D, E, F.");
            return;
        }

        // Calculate quality points for the new course based on units and grade.
        double qualityPoints = units * GRADE_POINTS.get(gradeText);

        // Create a new Course object and add it to the observable list.
        Course newCourse = new Course(courseName, units, gradeText, qualityPoints);
        courseList.add(newCourse);

        // Clear input fields after successful addition and set focus back to course name.
        courseNameField.clear();
        unitsField.clear();
        gradeField.clear();
        courseNameField.requestFocus();
    }

    /**
     * Calculates the CGPA based on all courses currently in the TableView.
     * Iterates through the course list, sums total quality points and total units,
     * then computes the CGPA. Handles cases with no courses or zero total units.
     */
    private void calculateCGPA() {
        if (courseList.isEmpty()) {
            cgpaResultLabel.setText("CGPA: N/A");
            showAlert(Alert.AlertType.INFORMATION, "Calculation Info", "No courses to calculate CGPA.");
            return;
        }

        double totalQualityPoints = 0;
        int totalUnits = 0;

        // Sum quality points and units from all courses.
        for (Course course : courseList) {
            totalQualityPoints += course.getQualityPoints();
            totalUnits += course.getUnits();
        }

        // Prevent division by zero if total units are zero.
        if (totalUnits == 0) {
            cgpaResultLabel.setText("CGPA: N/A");
            showAlert(Alert.AlertType.INFORMATION, "Calculation Info", "Total units are zero, cannot calculate CGPA.");
            return;
        }

        // Calculate CGPA and display it, formatted to two decimal places.
        double cgpa = totalQualityPoints / totalUnits;
        cgpaResultLabel.setText(String.format("CGPA: %.2f", cgpa));
    }

    /**
     * Clears all courses from the table, resets input fields, and the CGPA display.
     * A confirmation dialog is shown to prevent accidental data loss.
     */
    private void clearAll() {
        Alert confirmAlert = new Alert(Alert.AlertType.CONFIRMATION);
        confirmAlert.setTitle("Confirm Clear All");
        confirmAlert.setHeaderText("Clear All Courses?");
        confirmAlert.setContentText("Are you sure you want to remove all courses and reset the calculator?");

        // Apply dark theme to the alert dialog for consistent UI.
        DialogPane dialogPane = confirmAlert.getDialogPane();
        dialogPane.getStylesheets().add("data:text/css," + getStylesheetForAlert());
        dialogPane.getStyleClass().add("dark-alert"); // Custom class for alert styling

        Optional<ButtonType> result = confirmAlert.showAndWait();
        if (result.isPresent() && result.get() == ButtonType.OK) {
            courseList.clear(); // Clear all items from the observable list.
            courseNameField.clear();
            unitsField.clear();
            gradeField.clear();
            cgpaResultLabel.setText("CGPA: N/A"); // Reset CGPA display.
            courseNameField.requestFocus(); // Set focus back to the first input field.
        }
    }

    /**
     * Helper method to display an alert dialog with a consistent dark theme.
     *
     * @param type    The type of alert (e.g., ERROR, INFORMATION, WARNING).
     * @param title   The title of the alert window.
     * @param message The message content displayed in the alert.
     */
    private void showAlert(Alert.AlertType type, String title, String message) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null); // No header text for a cleaner look
        alert.setContentText(message);

        // Apply dark theme to the alert dialog for consistent UI.
        DialogPane dialogPane = alert.getDialogPane();
        dialogPane.getStylesheets().add("data:text/css," + getStylesheetForAlert());
        dialogPane.getStyleClass().add("dark-alert"); // Custom class for alert styling

        alert.showAndWait();
    }

    /**
     * Defines the CSS stylesheet for the main application UI.
     * This string contains all the styling rules for the dark theme,
     * including colors, fonts, padding, and hover effects.
     *
     * @return A string containing the CSS rules.
     */
    private String getStylesheet() {
        return """
            .root {
                -fx-background-color: #2B2B2B; /* Dark background for the entire application */
                -fx-font-family: 'Segoe UI', 'System'; /* Modern, readable font with fallback */
                -fx-font-size: 14px;
            }

            .title-label {
                -fx-text-fill: #E0E0E0; /* Light text for the main title */
                -fx-font-size: 32px;
                -fx-font-weight: bold;
                -fx-padding: 10px 0 20px 0; /* Padding below the title */
            }

            .label {
                -fx-text-fill: #E0E0E0; /* Light text for general labels */
                -fx-font-size: 15px;
            }

            .input-grid {
                -fx-background-color: #3C3F41; /* Slightly lighter dark background for the input section */
                -fx-background-radius: 10px; /* Rounded corners */
                -fx-border-radius: 10px;
                -fx-padding: 25px; /* Generous padding inside the grid */
                -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.3), 10, 0, 0, 0); /* Subtle shadow for depth */
            }

            .text-field {
                -fx-background-color: #4E5254; /* Darker background for text fields */
                -fx-text-fill: #E0E0E0; /* Light text for input */
                -fx-prompt-text-fill: #A0A0A0; /* Lighter prompt text */
                -fx-border-color: #6A8EAE; /* Muted blue border */
                -fx-border-width: 1px;
                -fx-border-radius: 5px;
                -fx-background-radius: 5px;
                -fx-padding: 8px 10px;
                -fx-font-size: 14px;
            }
            .text-field:focused {
                -fx-border-color: #8AB4F8; /* Brighter blue on focus for better feedback */
                -fx-background-color: #5A5E60; /* Slightly lighter background on focus */
            }

            .action-button {
                -fx-background-color: #6A8EAE; /* Muted blue background for action buttons */
                -fx-text-fill: #FFFFFF; /* White text */
                -fx-font-size: 16px;
                -fx-font-weight: bold;
                -fx-padding: 10px 25px;
                -fx-border-radius: 8px;
                -fx-background-radius: 8px;
                -fx-cursor: hand; /* Hand cursor on hover to indicate interactivity */
                -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.2), 5, 0, 0, 0); /* Subtle shadow */
            }
            .action-button:hover {
                -fx-background-color: #7CA0C0; /* Lighter blue on hover */
                -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.4), 8, 0, 0, 0); /* Enhanced shadow on hover */
            }
            .action-button:pressed {
                -fx-background-color: #5B7A9A; /* Darker blue on press */
            }

            .course-table {
                -fx-background-color: #3C3F41; /* Dark background for the table */
                -fx-background-radius: 10px;
                -fx-border-radius: 10px;
                -fx-padding: 10px;
                -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.3), 10, 0, 0, 0);
            }
            .course-table .column-header-background {
                -fx-background-color: #4E5254; /* Darker header background */
                -fx-background-radius: 8px 8px 0 0; /* Rounded top corners */
            }
            .course-table .column-header .label {
                -fx-text-fill: #E0E0E0; /* Light text for column headers */
                -fx-font-weight: bold;
                -fx-font-size: 14px;
            }
            .course-table .table-cell {
                -fx-text-fill: #E0E0E0; /* Light text for cell content */
                -fx-background-color: #3C3F41; /* Dark background for cells */
                -fx-border-color: #4E5254; /* Subtle border between cells */
                -fx-border-width: 0 0 1px 0; /* Only bottom border */
                -fx-padding: 8px;
            }
            .course-table .table-row-cell:selected {
                -fx-background-color: #6A8EAE; /* Muted blue for selected row */
                -fx-text-fill: #FFFFFF;
            }
            .course-table .table-row-cell:selected .table-cell {
                -fx-text-fill: #FFFFFF;
            }
            .course-table .table-row-cell:odd {
                -fx-background-color: #383B3D; /* Slightly different background for odd rows for visual separation */
            }
            .course-table .table-row-cell:empty {
                -fx-background-color: #3C3F41; /* Background for empty rows */
            }
            .course-table .table-row-cell:empty .table-cell {
                -fx-border-width: 0px; /* No borders for empty cells */
            }
            .course-table .placeholder .label {
                -fx-text-fill: #A0A0A0; /* Lighter grey for placeholder text */
                -fx-font-style: italic;
            }

            .cgpa-result-label {
                -fx-text-fill: #8AB4F8; /* Brighter blue for the prominent CGPA result */
                -fx-font-size: 40px;
                -fx-font-weight: bold;
                -fx-padding: 10px;
                -fx-background-color: #3C3F41; /* Background for the result label */
                -fx-background-radius: 10px;
                -fx-border-radius: 10px;
                -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.4), 15, 0, 0, 0); /* Stronger shadow for prominence */
            }
        """;
    }

    /**
     * Defines a simplified CSS stylesheet specifically for Alert dialogs.
     * This ensures that alert dialogs also adhere to the dark theme,
     * as they are separate windows and don't inherit the main scene's stylesheet by default.
     *
     * @return A string containing the CSS rules for alerts.
     */
    private String getStylesheetForAlert() {
        return """
            .dialog-pane {
                -fx-background-color: #3C3F41; /* Dark background for dialog */
                -fx-border-color: #6A8EAE; /* Muted blue border */
                -fx-border-width: 1px;
                -fx-border-radius: 5px;
            }
            .dialog-pane .header-panel {
                -fx-background-color: #4E5254; /* Darker header background */
            }
            .dialog-pane .header-panel .label {
                -fx-text-fill: #E0E0E0; /* Light text for header */
                -fx-font-size: 16px;
                -fx-font-weight: bold;
            }
            .dialog-pane .content.label {
                -fx-text-fill: #E0E0E0; /* Light text for content */
                -fx-font-size: 14px;
            }
            .dialog-pane .button {
                -fx-background-color: #6A8EAE; /* Muted blue button */
                -fx-text-fill: #FFFFFF;
                -fx-font-size: 14px;
                -fx-padding: 5px 15px;
                -fx-border-radius: 5px;
                -fx-background-radius: 5px;
            }
            .dialog-pane .button:hover {
                -fx-background-color: #7CA0C0; /* Lighter blue on hover */
            }
            .dialog-pane .button:pressed {
                -fx-background-color: #5B7A9A; /* Darker blue on press */
            }
        """;
    }

    /**
     * Inner static class to represent a Course.
     * Uses JavaFX properties (StringProperty, IntegerProperty, DoubleProperty)
     * which are essential for seamless integration with TableView and its PropertyValueFactory.
     */
    public static class Course {
        private final StringProperty courseName;
        private final IntegerProperty units;
        private final StringProperty grade;
        private final DoubleProperty qualityPoints;

        /**
         * Constructor for the Course class.
         *
         * @param courseName The name of the course.
         * @param units The credit units for the course.
         * @param grade The letter grade received (A-F).
         * @param qualityPoints The calculated quality points for this course (units * grade_value).
         */
        public Course(String courseName, int units, String grade, double qualityPoints) {
            this.courseName = new SimpleStringProperty(courseName);
            this.units = new SimpleIntegerProperty(units);
            this.grade = new SimpleStringProperty(grade);
            this.qualityPoints = new SimpleDoubleProperty(qualityPoints);
        }

        // --- Getters for properties (required by PropertyValueFactory in TableColumn) ---
        // These methods allow the TableView to access the values of the properties.

        public String getCourseName() {
            return courseName.get();
        }

        public StringProperty courseNameProperty() {
            return courseName;
        }

        public int getUnits() {
            return units.get();
        }

        public IntegerProperty unitsProperty() {
            return units;
        }

        public String getGrade() {
            return grade.get();
        }

        public StringProperty gradeProperty() {
            return grade;
        }

        public double getQualityPoints() {
            return qualityPoints.get();
        }

        public DoubleProperty qualityPointsProperty() {
            return qualityPoints;
        }
    }

    /**
     * The main method is the entry point for the Java application.
     * It calls launch(args) to start the JavaFX application.
     *
     * @param args Command line arguments.
     */
    public static void main(String[] args) {
        launch(args);
    }
}