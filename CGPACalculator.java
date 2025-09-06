import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.text.DecimalFormat;

/**
 * A Swing application for calculating a student's CGPA (Cumulative Grade Point Average)
 * based on a 5-point grading system.
 *
 * Grading System: A=5, B=4, C=3, D=2, E=1, F=0
 *
 * The application allows users to:
 * - Enter course name, units, and grade.
 * - Add courses to a table.
 * - Calculate the CGPA based on all entered courses.
 * - Clear all courses from the table.
 * - Validates user input for units and grades.
 */
public class GpaCalculatorApp extends JFrame {

    // --- GUI Components ---
    private JTextField courseNameField; // Input field for course name
    private JTextField unitsField;      // Input field for course units
    private JTextField gradeField;      // Input field for letter grade (A-F)
    private JButton addCourseButton;    // Button to add a course to the table
    private JButton calculateGpaButton; // Button to calculate and display CGPA
    private JButton clearTableButton;   // Button to clear all courses from the table
    private JTable courseTable;         // Table to display entered courses
    private DefaultTableModel tableModel; // Model for the JTable
    private JLabel gpaResultLabel;      // Label to display the calculated CGPA

    /**
     * Constructor for the GpaCalculatorApp.
     * Initializes the frame, components, and sets up the layout.
     */
    public GpaCalculatorApp() {
        // Set up the main frame properties
        setTitle("CGPA Calculator (5-Point System)");
        setSize(700, 500); // Set initial window size
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE); // Exit application on close
        setLocationRelativeTo(null); // Center the window on the screen

        // Initialize all GUI components
        initComponents();

        // Set up the main layout for the frame using BorderLayout
        setLayout(new BorderLayout(10, 10)); // Add some padding between panels

        // Add different panels to the frame's regions
        add(createInputPanel(), BorderLayout.NORTH);   // Input fields at the top
        add(createTablePanel(), BorderLayout.CENTER);  // Course table in the center
        add(createControlPanel(), BorderLayout.SOUTH); // Control buttons and result at the bottom
    }

    /**
     * Initializes all individual GUI components (text fields, buttons, table, label).
     */
    private void initComponents() {
        // Initialize text fields with a preferred column width
        courseNameField = new JTextField(20);
        unitsField = new JTextField(5);
        gradeField = new JTextField(5); // For single letter grades A, B, C, D, E, F

        // Initialize buttons
        addCourseButton = new JButton("Add Course");
        calculateGpaButton = new JButton("Calculate CGPA");
        clearTableButton = new JButton("Clear All Courses");

        // Define column names for the table
        String[] columnNames = {"Course Name", "Units", "Grade", "Quality Points"};
        // Initialize table model, making cells non-editable
        tableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false; // All cells in the table are non-editable
            }
        };
        courseTable = new JTable(tableModel);
        courseTable.setFillsViewportHeight(true); // Table uses the entire height of the scroll pane

        // Initialize GPA result label, centered and with a larger font
        gpaResultLabel = new JLabel("CGPA: N/A", SwingConstants.CENTER);
        gpaResultLabel.setFont(new Font("SansSerif", Font.BOLD, 18));

        // Attach action listeners to buttons
        addCourseButton.addActionListener(new AddCourseListener());
        calculateGpaButton.addActionListener(new CalculateGpaListener());
        clearTableButton.addActionListener(new ClearTableListener());
    }

    /**
     * Creates and returns the panel containing input fields for course details
     * and the "Add Course" button. Uses GridBagLayout for flexible arrangement.
     *
     * @return A JPanel configured for course input.
     */
    private JPanel createInputPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBorder(BorderFactory.createTitledBorder("Add New Course")); // Add a titled border
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5); // Padding around components
        gbc.fill = GridBagConstraints.HORIZONTAL; // Components fill their display area horizontally

        // Add "Course Name" label and text field
        gbc.gridx = 0; // Column 0
        gbc.gridy = 0; // Row 0
        panel.add(new JLabel("Course Name:"), gbc);
        gbc.gridx = 1; // Column 1
        gbc.gridy = 0; // Row 0
        gbc.weightx = 1.0; // Allow this component to take extra horizontal space
        panel.add(courseNameField, gbc);

        // Add "Units" label and text field
        gbc.gridx = 0; // Column 0
        gbc.gridy = 1; // Row 1
        gbc.weightx = 0; // Reset weightx for labels
        panel.add(new JLabel("Units:"), gbc);
        gbc.gridx = 1; // Column 1
        gbc.gridy = 1; // Row 1
        gbc.weightx = 1.0;
        panel.add(unitsField, gbc);

        // Add "Grade" label and text field
        gbc.gridx = 0; // Column 0
        gbc.gridy = 2; // Row 2
        gbc.weightx = 0;
        panel.add(new JLabel("Grade (A-F):"), gbc);
        gbc.gridx = 1; // Column 1
        gbc.gridy = 2; // Row 2
        gbc.weightx = 1.0;
        panel.add(gradeField, gbc);

        // Add "Add Course" button
        gbc.gridx = 0; // Column 0
        gbc.gridy = 3; // Row 3
        gbc.gridwidth = 2; // Span across two columns
        gbc.fill = GridBagConstraints.NONE; // Button does not fill horizontally
        gbc.anchor = GridBagConstraints.CENTER; // Center the button
        panel.add(addCourseButton, gbc);

        return panel;
    }

    /**
     * Creates and returns the panel containing the JTable, wrapped in a JScrollPane.
     *
     * @return A JPanel configured for displaying courses in a table.
     */
    private JPanel createTablePanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createTitledBorder("Entered Courses")); // Add a titled border
        panel.add(new JScrollPane(courseTable), BorderLayout.CENTER); // Add table to a scroll pane
        return panel;
    }

    /**
     * Creates and returns the panel containing the "Calculate CGPA" and "Clear All Courses"
     * buttons, and the CGPA result label. Uses FlowLayout for simple arrangement.
     *
     * @return A JPanel configured for controls and result display.
     */
    private JPanel createControlPanel() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 10)); // Center alignment, with gaps
        panel.add(calculateGpaButton);
        panel.add(clearTableButton);
        panel.add(gpaResultLabel);
        return panel;
    }

    /**
     * Converts a letter grade (A-F) to its corresponding grade points on a 5-point system.
     * A=5, B=4, C=3, D=2, E=1, F=0.
     *
     * @param gradeLetter The letter grade as a String (case-insensitive).
     * @return The integer grade points, or -1 if the grade is invalid.
     */
    private int getGradePoints(String gradeLetter) {
        switch (gradeLetter.toUpperCase()) { // Convert to uppercase for case-insensitivity
            case "A": return 5;
            case "B": return 4;
            case "C": return 3;
            case "D": return 2;
            case "E": return 1;
            case "F": return 0;
            default: return -1; // Indicate an invalid grade
        }
    }

    /**
     * Checks if a given grade letter is valid (A, B, C, D, E, or F).
     *
     * @param gradeLetter The letter grade as a String.
     * @return true if the grade is valid, false otherwise.
     */
    private boolean isValidGrade(String gradeLetter) {
        return getGradePoints(gradeLetter) != -1; // A grade is valid if getGradePoints returns something other than -1
    }

    /**
     * ActionListener implementation for the "Add Course" button.
     * Handles input validation, calculates quality points, and adds the course to the table.
     */
    private class AddCourseListener implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            // Get text from input fields and trim whitespace
            String courseName = courseNameField.getText().trim();
            String unitsText = unitsField.getText().trim();
            String gradeLetter = gradeField.getText().trim();

            // --- Input Validation ---
            if (courseName.isEmpty()) {
                JOptionPane.showMessageDialog(GpaCalculatorApp.this,
                        "Course Name cannot be empty.", "Input Error", JOptionPane.ERROR_MESSAGE);
                return; // Stop processing if validation fails
            }

            int units;
            try {
                units = Integer.parseInt(unitsText); // Attempt to parse units as an integer
                if (units <= 0) {
                    JOptionPane.showMessageDialog(GpaCalculatorApp.this,
                            "Units must be a positive number.", "Input Error", JOptionPane.ERROR_MESSAGE);
                    return;
                }
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(GpaCalculatorApp.this,
                        "Units must be a valid integer.", "Input Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            if (!isValidGrade(gradeLetter)) {
                JOptionPane.showMessageDialog(GpaCalculatorApp.this,
                        "Grade must be A, B, C, D, E, or F.", "Input Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            // --- Calculation ---
            int gradePoints = getGradePoints(gradeLetter);
            int qualityPoints = gradePoints * units; // Quality Points = Grade Points * Units

            // Add the new course data as a row to the table model
            Object[] rowData = {courseName, units, gradeLetter.toUpperCase(), qualityPoints};
            tableModel.addRow(rowData);

            // Clear input fields after successful addition
            courseNameField.setText("");
            unitsField.setText("");
            gradeField.setText("");
            gpaResultLabel.setText("CGPA: N/A"); // Reset CGPA display as table content changed
        }
    }

    /**
     * ActionListener implementation for the "Calculate CGPA" button.
     * Iterates through the table, sums units and quality points, and calculates the CGPA.
     */
    private class CalculateGpaListener implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            double totalQualityPoints = 0;
            int totalUnits = 0;

            // Iterate through each row in the table model
            for (int i = 0; i < tableModel.getRowCount(); i++) {
                // Retrieve units and quality points from the table
                // Units are at column index 1, Quality Points at column index 3
                int units = (int) tableModel.getValueAt(i, 1);
                int qualityPoints = (int) tableModel.getValueAt(i, 3);

                totalUnits += units;
                totalQualityPoints += qualityPoints;
            }

            // Handle case where no courses are added or total units is zero
            if (totalUnits == 0) {
                gpaResultLabel.setText("CGPA: 0.00 (No courses)");
                return;
            }

            // Calculate CGPA
            double cgpa = totalQualityPoints / totalUnits;

            // Format CGPA to two decimal places
            DecimalFormat df = new DecimalFormat("0.00");
            gpaResultLabel.setText("CGPA: " + df.format(cgpa));
        }
    }

    /**
     * ActionListener implementation for the "Clear All Courses" button.
     * Removes all rows from the table and resets the CGPA display.
     */
    private class ClearTableListener implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            tableModel.setRowCount(0); // Clears all rows from the table model
            gpaResultLabel.setText("CGPA: N/A"); // Reset CGPA display
        }
    }

    /**
     * Main method to start the GPA Calculator application.
     * Ensures that the GUI is created and updated on the Event Dispatch Thread (EDT).
     *
     * @param args Command line arguments (not used).
     */
    public static void main(String[] args) {
        // Schedule a job for the event-dispatching thread:
        // creating and showing this application's GUI.
        SwingUtilities.invokeLater(() -> {
            new GpaCalculatorApp().setVisible(true); // Create and display the main frame
        });
    }
}