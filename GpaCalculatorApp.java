import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.text.DecimalFormat;
import java.util.HashMap;
import java.util.Map;

/**
 * A Swing application for calculating a student's GPA/CGPA on a 5-point grading system.
 * Features a sleek, modern dark theme with custom styling for components,
 * generous padding, and a well-organized layout for excellent user experience.
 */
public class GPACalculatorApp extends JFrame {

    // --- UI Constants for Theme and Styling ---
    private static final Color DARK_BACKGROUND = new Color(45, 45, 45);
    private static final Color LIGHT_TEXT = new Color(220, 220, 220);
    private static final Color ACCENT_COLOR = new Color(0, 123, 255); // A vibrant blue for highlights
    private static final Color ACCENT_HOVER_COLOR = new Color(0, 140, 255); // Slightly brighter blue for hover
    private static final Color BORDER_COLOR = new Color(60, 60, 60); // Color for borders and separators
    private static final Color COMPONENT_BACKGROUND = new Color(60, 60, 60); // Background for text fields, combo boxes
    private static final Color TABLE_ROW_BACKGROUND = new Color(55, 55, 55); // Background for table rows
    private static final Color TABLE_HEADER_BACKGROUND = new Color(70, 70, 70); // Background for table header

    // Attempt to use Segoe UI, fallback to generic sans-serif
    private static final Font MODERN_FONT = new Font("Segoe UI", Font.PLAIN, 14);
    private static final Font LARGE_FONT = new Font("Segoe UI", Font.BOLD, 28);
    private static final int PADDING = 15; // Generous padding for layout

    // --- Grade Point Mapping (A=5, B=4, C=3, D=2, E=1, F=0) ---
    private static final Map<String, Integer> GRADE_POINTS = new HashMap<>();
    static {
        GRADE_POINTS.put("A", 5);
        GRADE_POINTS.put("B", 4);
        GRADE_POINTS.put("C", 3);
        GRADE_POINTS.put("D", 2);
        GRADE_POINTS.put("E", 1);
        GRADE_POINTS.put("F", 0);
    }

    // --- UI Components ---
    private JTextField courseNameField;
    private JTextField unitsField;
    private JComboBox<String> gradeComboBox;
    private DefaultTableModel tableModel;
    private JTable courseTable;
    private JLabel cgpaResultLabel;

    /**
     * Constructor for the GPACalculatorApp.
     * Initializes the frame, sets up the UI, and applies custom styling.
     */
    public GPACalculatorApp() {
        // --- Frame Setup ---
        setTitle("GPA/CGPA Calculator");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(800, 700);
        setLocationRelativeTo(null); // Center the window on the screen
        setResizable(true);

        // --- Apply Dark Theme and Modern Look and Feel (Nimbus) ---
        try {
            // Attempt to set Nimbus L&F for a modern look
            for (UIManager.LookAndFeelInfo info : UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
            // Custom UIManager properties for a consistent dark theme
            UIManager.put("control", DARK_BACKGROUND); // General control background
            UIManager.put("info", DARK_BACKGROUND); // Info text background
            UIManager.put("nimbusBase", DARK_BACKGROUND); // Nimbus base color
            UIManager.put("nimbusBlueGrey", COMPONENT_BACKGROUND); // Darker shade for some Nimbus components
            UIManager.put("text", LIGHT_TEXT); // Default text color
            UIManager.put("nimbusLightBackground", DARK_BACKGROUND); // Light background areas
            UIManager.put("OptionPane.background", DARK_BACKGROUND);
            UIManager.put("Panel.background", DARK_BACKGROUND);
            UIManager.put("Label.foreground", LIGHT_TEXT);
            UIManager.put("TextField.background", COMPONENT_BACKGROUND);
            UIManager.put("TextField.foreground", LIGHT_TEXT);
            UIManager.put("TextField.caretForeground", LIGHT_TEXT); // Cursor color
            UIManager.put("ComboBox.background", COMPONENT_BACKGROUND);
            UIManager.put("ComboBox.foreground", LIGHT_TEXT);
            UIManager.put("ComboBox.selectionBackground", ACCENT_COLOR);
            UIManager.put("ComboBox.selectionForeground", Color.WHITE);
            UIManager.put("Button.background", ACCENT_COLOR);
            UIManager.put("Button.foreground", Color.WHITE);
            UIManager.put("Button.border", BorderFactory.createEmptyBorder(8, 15, 8, 15)); // Default button padding
            UIManager.put("Button.font", MODERN_FONT.deriveFont(Font.BOLD));
            UIManager.put("Table.background", TABLE_ROW_BACKGROUND);
            UIManager.put("Table.foreground", LIGHT_TEXT);
            UIManager.put("Table.selectionBackground", ACCENT_COLOR);
            UIManager.put("Table.selectionForeground", Color.WHITE);
            UIManager.put("TableHeader.background", TABLE_HEADER_BACKGROUND);
            UIManager.put("TableHeader.foreground", LIGHT_TEXT);
            UIManager.put("TableHeader.font", MODERN_FONT.deriveFont(Font.BOLD));
            UIManager.put("ScrollPane.background", DARK_BACKGROUND);
            UIManager.put("Viewport.background", TABLE_ROW_BACKGROUND); // Background for JTable viewport
            UIManager.put("Border.lineColor", BORDER_COLOR); // For borders
            UIManager.put("TitledBorder.titleColor", LIGHT_TEXT);
            UIManager.put("ToolTip.background", TABLE_HEADER_BACKGROUND);
            UIManager.put("ToolTip.foreground", LIGHT_TEXT);

            // Set default font for all components for consistency
            UIManager.put("Label.font", MODERN_FONT);
            UIManager.put("TextField.font", MODERN_FONT);
            UIManager.put("ComboBox.font", MODERN_FONT);
            UIManager.put("Table.font", MODERN_FONT);
            UIManager.put("TableHeader.font", MODERN_FONT.deriveFont(Font.BOLD));
            UIManager.put("TextArea.font", MODERN_FONT);
            UIManager.put("TextPane.font", MODERN_FONT);
            UIManager.put("EditorPane.font", MODERN_FONT);
            UIManager.put("FormattedTextField.font", MODERN_FONT);
            UIManager.put("PasswordField.font", MODERN_FONT);
            UIManager.put("Spinner.font", MODERN_FONT);
            UIManager.put("List.font", MODERN_FONT);
            UIManager.put("Tree.font", MODERN_FONT);
            UIManager.put("MenuItem.font", MODERN_FONT);
            UIManager.put("Menu.font", MODERN_FONT);
            UIManager.put("CheckBox.font", MODERN_FONT);
            UIManager.put("RadioButton.font", MODERN_FONT);
            UIManager.put("ToggleButton.font", MODERN_FONT);
            UIManager.put("TabbedPane.font", MODERN_FONT);
            UIManager.put("TitledBorder.font", MODERN_FONT.deriveFont(Font.BOLD));

        } catch (Exception e) {
            // Fallback to default L&F if Nimbus is not available or error occurs
            System.err.println("Could not set Nimbus Look and Feel or custom UI properties: " + e.getMessage());
            // Ensure basic colors are set even without Nimbus
            UIManager.put("Panel.background", DARK_BACKGROUND);
            UIManager.put("Label.foreground", LIGHT_TEXT);
        }

        // --- Main Panel Setup (Content Pane) ---
        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.setBackground(DARK_BACKGROUND);
        mainPanel.setBorder(new EmptyBorder(PADDING, PADDING, PADDING, PADDING)); // Outer padding for the whole app
        add(mainPanel);

        // --- Header Panel (North) ---
        JLabel titleLabel = new JLabel("Student GPA/CGPA Calculator", SwingConstants.CENTER);
        titleLabel.setFont(LARGE_FONT.deriveFont(Font.BOLD, 32f));
        titleLabel.setForeground(ACCENT_COLOR);
        titleLabel.setBorder(new EmptyBorder(0, 0, PADDING, 0)); // Padding below title
        mainPanel.add(titleLabel, BorderLayout.NORTH);

        // --- Center Content Panel (Holds Input, Table, Controls, Result) ---
        JPanel centerContentPanel = new JPanel();
        centerContentPanel.setLayout(new BoxLayout(centerContentPanel, BoxLayout.Y_AXIS)); // Stack vertically
        centerContentPanel.setBackground(DARK_BACKGROUND);
        mainPanel.add(centerContentPanel, BorderLayout.CENTER);

        // --- Input Panel ---
        JPanel inputPanel = new JPanel(new GridBagLayout());
        inputPanel.setBackground(DARK_BACKGROUND);
        inputPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createTitledBorder(
                        BorderFactory.createLineBorder(BORDER_COLOR, 1),
                        "Add Course Details",
                        javax.swing.border.TitledBorder.LEFT,
                        javax.swing.border.TitledBorder.TOP,
                        MODERN_FONT.deriveFont(Font.BOLD),
                        LIGHT_TEXT
                ),
                new EmptyBorder(PADDING, PADDING, PADDING, PADDING) // Inner padding for the titled border
        ));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5); // Padding between components in GridBagLayout
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // Course Name Input
        gbc.gridx = 0; gbc.gridy = 0; gbc.weightx = 0;
        inputPanel.add(new JLabel("Course Name:"), gbc);
        gbc.gridx = 1; gbc.gridy = 0; gbc.weightx = 1.0;
        courseNameField = new JTextField(20);
        courseNameField.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER_COLOR, 1),
                BorderFactory.createEmptyBorder(5, 10, 5, 10) // Internal padding for text field
        ));
        inputPanel.add(courseNameField, gbc);

        // Units Input
        gbc.gridx = 0; gbc.gridy = 1; gbc.weightx = 0;
        inputPanel.add(new JLabel("Units:"), gbc);
        gbc.gridx = 1; gbc.gridy = 1; gbc.weightx = 1.0;
        unitsField = new JTextField(5);
        unitsField.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER_COLOR, 1),
                BorderFactory.createEmptyBorder(5, 10, 5, 10)
        ));
        inputPanel.add(unitsField, gbc);

        // Grade ComboBox
        gbc.gridx = 0; gbc.gridy = 2; gbc.weightx = 0;
        inputPanel.add(new JLabel("Grade (A-F):"), gbc);
        gbc.gridx = 1; gbc.gridy = 2; gbc.weightx = 1.0;
        String[] grades = {"A", "B", "C", "D", "E", "F"};
        gradeComboBox = new JComboBox<>(grades);
        // Custom renderer for JComboBox items to ensure consistent padding
        gradeComboBox.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value, int index, boolean isSelected, boolean cellHasFocus) {
                JLabel label = (JLabel) super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                label.setBorder(BorderFactory.createEmptyBorder(5, 10, 5, 10));
                return label;
            }
        });
        gradeComboBox.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER_COLOR, 1),
                BorderFactory.createEmptyBorder(0, 0, 0, 0) // ComboBox has its own internal padding, adjust as needed
        ));
        inputPanel.add(gradeComboBox, gbc);

        // Add Course Button
        gbc.gridx = 0; gbc.gridy = 3; gbc.gridwidth = 2;
        gbc.fill = GridBagConstraints.NONE; // Button should not fill horizontally
        gbc.anchor = GridBagConstraints.CENTER; // Center the button
        gbc.insets = new Insets(PADDING, 5, 5, 5); // More space above the button
        JButton addCourseButton = createStyledButton("Add Course");
        addCourseButton.addActionListener(e -> addCourse());
        inputPanel.add(addCourseButton, gbc);

        centerContentPanel.add(inputPanel);
        centerContentPanel.add(Box.createVerticalStrut(PADDING)); // Vertical space

        // --- Course Table ---
        tableModel = new DefaultTableModel(new Object[]{"Course Name", "Units", "Grade", "Quality Points"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false; // Make table cells non-editable
            }
        };
        courseTable = new JTable(tableModel);
        courseTable.setRowHeight(28); // Increase row height for better readability
        courseTable.getTableHeader().setReorderingAllowed(false); // Prevent column reordering
        courseTable.getTableHeader().setResizingAllowed(true); // Allow column resizing
        courseTable.setShowGrid(false); // No grid lines for a cleaner look
        courseTable.setIntercellSpacing(new Dimension(0, 0)); // No space between cells
        courseTable.setFillsViewportHeight(true); // Table fills the height of its scroll pane
        courseTable.setBorder(BorderFactory.createLineBorder(BORDER_COLOR, 1));

        // Custom cell renderer for table to apply padding and alignment
        courseTable.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
                Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                ((JLabel) c).setBorder(BorderFactory.createEmptyBorder(5, 10, 5, 10)); // Internal padding for cells
                if (column == 1 || column == 3) { // Units and Quality Points columns
                    ((JLabel) c).setHorizontalAlignment(SwingConstants.CENTER);
                } else {
                    ((JLabel) c).setHorizontalAlignment(SwingConstants.LEFT);
                }
                return c;
            }
        });

        JScrollPane scrollPane = new JScrollPane(courseTable);
        scrollPane.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createEmptyBorder(0, 0, 0, 0), // No extra padding around scroll pane
                BorderFactory.createLineBorder(BORDER_COLOR, 1)
        ));
        scrollPane.getViewport().setBackground(TABLE_ROW_BACKGROUND); // Match table background for empty areas

        centerContentPanel.add(scrollPane);
        centerContentPanel.add(Box.createVerticalStrut(PADDING)); // Vertical space

        // --- Control Buttons Panel ---
        JPanel controlButtonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, PADDING, 0)); // Horizontal padding
        controlButtonPanel.setBackground(DARK_BACKGROUND);
        JButton calculateButton = createStyledButton("Calculate CGPA");
        calculateButton.addActionListener(e -> calculateCGPA());
        JButton clearButton = createStyledButton("Clear All");
        clearButton.addActionListener(e -> clearAll());
        controlButtonPanel.add(calculateButton);
        controlButtonPanel.add(clearButton);

        centerContentPanel.add(controlButtonPanel);
        centerContentPanel.add(Box.createVerticalStrut(PADDING)); // Vertical space

        // --- CGPA Result Panel ---
        JPanel resultPanel = new JPanel(new BorderLayout());
        resultPanel.setBackground(DARK_BACKGROUND);
        resultPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createTitledBorder(
                        BorderFactory.createLineBorder(BORDER_COLOR, 1),
                        "Overall CGPA",
                        javax.swing.border.TitledBorder.LEFT,
                        javax.swing.border.TitledBorder.TOP,
                        MODERN_FONT.deriveFont(Font.BOLD),
                        LIGHT_TEXT
                ),
                new EmptyBorder(PADDING, PADDING, PADDING, PADDING) // Inner padding for the titled border
        ));

        cgpaResultLabel = new JLabel("CGPA: N/A", SwingConstants.CENTER);
        cgpaResultLabel.setFont(LARGE_FONT);
        cgpaResultLabel.setForeground(ACCENT_COLOR);
        resultPanel.add(cgpaResultLabel, BorderLayout.CENTER);

        centerContentPanel.add(resultPanel);
    }

    /**
     * Creates a visually appealing JButton with custom styling and a hover effect.
     *
     * @param text The text to display on the button.
     * @return A styled JButton instance.
     */
    private JButton createStyledButton(String text) {
        JButton button = new JButton(text);
        button.setBackground(ACCENT_COLOR);
        button.setForeground(Color.WHITE);
        button.setFocusPainted(false); // Remove focus border
        button.setBorderPainted(false); // Remove default border
        button.setFont(MODERN_FONT.deriveFont(Font.BOLD));
        button.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20)); // Internal padding
        button.setCursor(new Cursor(Cursor.HAND_CURSOR)); // Change cursor on hover

        // Add hover effect using MouseListener
        button.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                button.setBackground(ACCENT_HOVER_COLOR);
            }

            @Override
            public void mouseExited(MouseEvent e) {
                button.setBackground(ACCENT_COLOR);
            }
        });
        return button;
    }

    /**
     * Adds a new course to the table after validating user inputs.
     * Displays error messages for invalid inputs.
     */
    private void addCourse() {
        String courseName = courseNameField.getText().trim();
        String unitsText = unitsField.getText().trim();
        String grade = (String) gradeComboBox.getSelectedItem();

        // Input validation
        if (courseName.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Course Name cannot be empty.",
                    "Input Error", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (unitsText.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Units cannot be empty.",
                    "Input Error", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int units;
        try {
            units = Integer.parseInt(unitsText);
            if (units <= 0) {
                JOptionPane.showMessageDialog(this, "Units must be a positive number.",
                        "Input Error", JOptionPane.WARNING_MESSAGE);
                return;
            }
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Units must be a valid whole number.",
                    "Input Error", JOptionPane.WARNING_MESSAGE);
            return;
        }

        Integer gradePoint = GRADE_POINTS.get(grade);
        // This check is mostly for robustness, as JComboBox limits choices
        if (gradePoint == null) {
            JOptionPane.showMessageDialog(this, "Invalid grade selected. Please choose from A-F.",
                    "Input Error", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int qualityPoints = gradePoint * units;
        tableModel.addRow(new Object[]{courseName, units, grade, qualityPoints});

        // Clear input fields and reset CGPA display
        courseNameField.setText("");
        unitsField.setText("");
        gradeComboBox.setSelectedIndex(0);
        courseNameField.requestFocusInWindow(); // Set focus back to course name field
        cgpaResultLabel.setText("CGPA: N/A"); // Reset CGPA display as table changed
    }

    /**
     * Calculates the CGPA based on the courses currently in the table.
     * Displays the result in the dedicated CGPA label, rounded to two decimal places.
     */
    private void calculateCGPA() {
        if (tableModel.getRowCount() == 0) {
            JOptionPane.showMessageDialog(this, "Please add some courses first to calculate CGPA.",
                    "Calculation Error", JOptionPane.WARNING_MESSAGE);
            return;
        }

        double totalQualityPoints = 0;
        int totalUnits = 0;

        // Iterate through the table rows to sum up quality points and units
        for (int i = 0; i < tableModel.getRowCount(); i++) {
            int units = (int) tableModel.getValueAt(i, 1);
            int qualityPoints = (int) tableModel.getValueAt(i, 3);

            totalUnits += units;
            totalQualityPoints += qualityPoints;
        }

        if (totalUnits == 0) {
            cgpaResultLabel.setText("CGPA: N/A (Total units are zero)");
            return;
        }

        double cgpa = totalQualityPoints / totalUnits;
        DecimalFormat df = new DecimalFormat("#.##"); // Format to two decimal places
        cgpaResultLabel.setText("CGPA: " + df.format(cgpa));
    }

    /**
     * Clears all courses from the table and resets the CGPA display and input fields.
     */
    private void clearAll() {
        tableModel.setRowCount(0); // Clears all rows from the table
        cgpaResultLabel.setText("CGPA: N/A"); // Reset CGPA display
        courseNameField.setText("");
        unitsField.setText("");
        gradeComboBox.setSelectedIndex(0);
        courseNameField.requestFocusInWindow(); // Set focus back to course name field
    }

    /**
     * Main method to run the GPA Calculator application.
     * Ensures that Swing UI updates are performed on the Event Dispatch Thread.
     * @param args Command line arguments (not used).
     */
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            new GPACalculatorApp().setVisible(true);
        });
    }
}