import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.plaf.ColorUIResource;
import javax.swing.plaf.metal.DefaultMetalTheme;
import javax.swing.plaf.metal.MetalLookAndFeel;

import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.HashMap;
import java.util.Map;

public class CGPACalculatorGUI extends JFrame {

    // --- UI Components ---
    private JTextField courseNameField;
    private JComboBox<Integer> unitsComboBox;
    private JComboBox<String> gradeComboBox;
    private JButton addCourseButton;
    private JButton calculateCGPAButton;
    private JButton clearAllButton;
    private JTable courseTable;
    private DefaultTableModel tableModel;
    private JLabel cgpaResultLabel;

    // --- Data Structures ---
    private final Map<String, Integer> gradePointsMap;

    // --- Colors & Fonts (Custom Theme) ---
    private static final Color PRIMARY_DARK_BG = new Color(30, 30, 30); // Very dark gray for main background
    private static final Color SECONDARY_DARK_BG = new Color(45, 45, 45); // Dark gray for components like text fields, table
    private static final Color TEXT_COLOR = Color.WHITE; // White text
    private static final Color ACCENT_BLUE = new Color(0, 123, 255); // Bright blue for accents and buttons
    private static final Color ACCENT_BLUE_HOVER = new Color(20, 143, 255); // Slightly lighter blue for button hover
    private static final Color TABLE_GRID_COLOR = new Color(60, 60, 60); // Darker grid lines for table
    private static final Color TABLE_HEADER_BG = new Color(60, 60, 60); // Table header background
    private static final Color TABLE_SELECTION_BG = new Color(0, 90, 200); // Darker blue for table row selection

    // Custom fonts, attempting 'Sora' first, then falling back to 'Arial'
    private static final Font HEADER_FONT = getCustomFont("Sora", Font.BOLD, 20);
    private static final Font LABEL_FONT = getCustomFont("Sora", Font.PLAIN, 14);
    private static final Font INPUT_FONT = getCustomFont("Sora", Font.PLAIN, 14);
    private static final Font BUTTON_FONT = getCustomFont("Sora", Font.BOLD, 14);
    private static final Font TABLE_FONT = getCustomFont("Sora", Font.PLAIN, 13);
    private static final Font CGPA_RESULT_FONT = getCustomFont("Sora", Font.BOLD, 36);

    /**
     * Helper method to get a custom font by name, or fall back to Arial if not available.
     * @param fontName The desired font name (e.g., "Sora").
     * @param style The font style (e.g., Font.PLAIN, Font.BOLD).
     * @param size The font size.
     * @return The Font object.
     */
    private static Font getCustomFont(String fontName, int style, int size) {
        try {
            // Check if the font is available in the system
            GraphicsEnvironment ge = GraphicsEnvironment.getLocalGraphicsEnvironment();
            for (String fn : ge.getAvailableFontFamilyNames()) {
                if (fn.equalsIgnoreCase(fontName)) {
                    return new Font(fontName, style, size);
                }
            }
        } catch (Exception e) {
            // Fallback if font loading fails or is not found
            System.err.println("Font '" + fontName + "' not found or error loading. Falling back to Arial.");
        }
        return new Font("Arial", style, size); // Fallback font
    }

    /**
     * Custom Metal Theme to achieve a dark mode look.
     * Overrides default Metal colors with our dark palette.
     */
    static class CustomDarkTheme extends DefaultMetalTheme {
        @Override
        public String getName() { return "DarkTheme"; }

        // Primary colors (used for highlights, active elements)
        @Override
        protected ColorUIResource getPrimary1() { return new ColorUIResource(ACCENT_BLUE.darker()); }
        @Override
        protected ColorUIResource getPrimary2() { return new ColorUIResource(ACCENT_BLUE); }
        @Override
        protected ColorUIResource getPrimary3() { return new ColorUIResource(ACCENT_BLUE.brighter()); }

        // Secondary colors (used for backgrounds, inactive elements)
        @Override
        protected ColorUIResource getSecondary1() { return new ColorUIResource(PRIMARY_DARK_BG); }
        @Override
        protected ColorUIResource getSecondary2() { return new ColorUIResource(SECONDARY_DARK_BG); }
        @Override
        protected ColorUIResource getSecondary3() { return new ColorUIResource(TEXT_COLOR); }

        // Text and general UI element colors
        @Override
        protected ColorUIResource getBlack() { return new ColorUIResource(TEXT_COLOR); } // General text color
        @Override
        protected ColorUIResource getWhite() { return new ColorUIResource(PRIMARY_DARK_BG); } // General background color
        
        @Override
        public ColorUIResource getControl() { return new ColorUIResource(SECONDARY_DARK_BG); }
        @Override
        public ColorUIResource getControlHighlight() { return new ColorUIResource(ACCENT_BLUE); }
        @Override
        public ColorUIResource getControlShadow() { return new ColorUIResource(PRIMARY_DARK_BG); }
        @Override
        public ColorUIResource getControlDarkShadow() { return new ColorUIResource(PRIMARY_DARK_BG); }
        @Override
        public ColorUIResource getControlTextColor() { return new ColorUIResource(TEXT_COLOR); }
        @Override
        public ColorUIResource getInactiveControlTextColor() { return new ColorUIResource(TEXT_COLOR.darker()); }
        @Override
        public ColorUIResource getMenuBackground() { return new ColorUIResource(SECONDARY_DARK_BG); }
        @Override
        public ColorUIResource getMenuForeground() { return new ColorUIResource(TEXT_COLOR); }
        @Override
        public ColorUIResource getMenuSelectedBackground() { return new ColorUIResource(ACCENT_BLUE); }
        @Override
        public ColorUIResource getMenuSelectedForeground() { return new ColorUIResource(TEXT_COLOR); }
        @Override
        public ColorUIResource getAcceleratorForeground() { return new ColorUIResource(TEXT_COLOR); }
        @Override
        public ColorUIResource getAcceleratorSelectedForeground() { return new ColorUIResource(TEXT_COLOR); }
        @Override
        public ColorUIResource getWindowBackground() { return new ColorUIResource(PRIMARY_DARK_BG); }
        @Override
        public ColorUIResource getDesktopColor() { return new ColorUIResource(PRIMARY_DARK_BG); }
        public ColorUIResource getTextColor() { return new ColorUIResource(TEXT_COLOR); }
        @Override
        public ColorUIResource getTextHighlightColor() { return new ColorUIResource(ACCENT_BLUE); }
        public ColorUIResource getToggleButtonBackground() { return new ColorUIResource(SECONDARY_DARK_BG); }
        public ColorUIResource getToggleButtonForeground() { return new ColorUIResource(TEXT_COLOR); }
    }


    /**
     * Constructor for the CGPACalculatorGUI.
     * Initializes the grade points map, sets up the frame, applies the custom theme,
     * initializes components, and adds event listeners.
     */
    public CGPACalculatorGUI() {
        // Initialize grade points map for 5-point system
        gradePointsMap = new HashMap<>();
        gradePointsMap.put("A", 5);
        gradePointsMap.put("B", 4);
        gradePointsMap.put("C", 3);
        gradePointsMap.put("D", 2);
        gradePointsMap.put("E", 1);
        gradePointsMap.put("F", 0);

        setTitle("CGPA Calculator (5-Point System)");
        setSize(900, 700); // Set initial window size
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null); // Center the window on the screen

        applyCustomTheme(); // Apply custom UIManager settings and Look and Feel
        initComponents();   // Initialize and layout all Swing components
        addListeners();     // Attach event listeners to interactive components
    }

    /**
     * Applies a custom dark theme using MetalLookAndFeel and UIManager properties.
     * This method sets global styles for various Swing components.
     */
    private void applyCustomTheme() {
        try {
            // Set custom Metal Theme
            MetalLookAndFeel.setCurrentTheme(new CustomDarkTheme());
            UIManager.setLookAndFeel(new MetalLookAndFeel());
        } catch (Exception e) {
            System.err.println("Could not set Metal Look and Feel: " + e);
            // Fallback to default system L&F if Metal fails
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception ex) {
                System.err.println("Could not set System Look and Feel: " + ex);
            }
        }

        // Apply global UIManager properties for a consistent dark theme
        UIManager.put("Panel.background", PRIMARY_DARK_BG);
        UIManager.put("Frame.background", PRIMARY_DARK_BG);
        UIManager.put("Label.foreground", TEXT_COLOR);
        UIManager.put("Label.font", LABEL_FONT);

        UIManager.put("TextField.background", SECONDARY_DARK_BG);
        UIManager.put("TextField.foreground", TEXT_COLOR);
        UIManager.put("TextField.caretForeground", TEXT_COLOR);
        UIManager.put("TextField.border", BorderFactory.createLineBorder(ACCENT_BLUE.darker(), 1));
        UIManager.put("TextField.font", INPUT_FONT);

        UIManager.put("ComboBox.background", SECONDARY_DARK_BG);
        UIManager.put("ComboBox.foreground", TEXT_COLOR);
        UIManager.put("ComboBox.selectionBackground", ACCENT_BLUE);
        UIManager.put("ComboBox.selectionForeground", TEXT_COLOR);
        UIManager.put("ComboBox.border", BorderFactory.createLineBorder(ACCENT_BLUE.darker(), 1));
        UIManager.put("ComboBox.font", INPUT_FONT);
        UIManager.put("ComboBox.buttonBackground", ACCENT_BLUE.darker()); // Dropdown arrow button

        UIManager.put("Button.font", BUTTON_FONT);
        UIManager.put("Button.background", ACCENT_BLUE);
        UIManager.put("Button.foreground", TEXT_COLOR);
        UIManager.put("Button.borderPainted", false); // No default border
        UIManager.put("Button.focusPainted", false);  // No focus rectangle
        UIManager.put("Button.contentAreaFilled", true);
        UIManager.put("Button.rolloverEnabled", true); // Enable rollover for custom hover effect

        // Table styling
        UIManager.put("Table.background", SECONDARY_DARK_BG);
        UIManager.put("Table.foreground", TEXT_COLOR);
        UIManager.put("Table.selectionBackground", TABLE_SELECTION_BG);
        UIManager.put("Table.selectionForeground", TEXT_COLOR);
        UIManager.put("Table.gridColor", TABLE_GRID_COLOR);
        UIManager.put("Table.font", TABLE_FONT);
        UIManager.put("TableHeader.background", TABLE_HEADER_BG);
        UIManager.put("TableHeader.foreground", TEXT_COLOR);
        UIManager.put("TableHeader.font", BUTTON_FONT);
        UIManager.put("ScrollPane.background", PRIMARY_DARK_BG);
        UIManager.put("Viewport.background", SECONDARY_DARK_BG); // Important for JScrollPane background

        // Dialogs (for error messages, etc.)
        UIManager.put("OptionPane.background", SECONDARY_DARK_BG);
        UIManager.put("OptionPane.messageForeground", TEXT_COLOR);
        UIManager.put("OptionPane.buttonFont", BUTTON_FONT);
        UIManager.put("OptionPane.messageFont", LABEL_FONT);
        UIManager.put("Panel.background", SECONDARY_DARK_BG); // For option pane internal panels
    }

    /**
     * Initializes and lays out all the Swing components on the JFrame.
     * Uses BorderLayout for the main frame and GridBagLayout for input panels
     * to achieve precise control and generous spacing.
     */
    private void initComponents() {
        // Set main frame layout with generous spacing
        setLayout(new BorderLayout(20, 20)); 

        // --- Header Panel ---
        JLabel titleLabel = new JLabel("CGPA Calculator", SwingConstants.CENTER);
        titleLabel.setFont(HEADER_FONT);
        titleLabel.setForeground(ACCENT_BLUE);
        titleLabel.setBorder(new EmptyBorder(20, 0, 10, 0)); // Top and bottom padding
        add(titleLabel, BorderLayout.NORTH);

        // --- Input Panel (Left side) ---
        JPanel inputPanel = new JPanel(new GridBagLayout());
        inputPanel.setBorder(new EmptyBorder(15, 20, 15, 20)); // Padding around the panel
        inputPanel.setBackground(PRIMARY_DARK_BG); // Set background for the panel

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10); // Padding between components within the grid
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // Course Name input
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.anchor = GridBagConstraints.WEST;
        inputPanel.add(new JLabel("Course Name:"), gbc);

        gbc.gridx = 1;
        gbc.gridy = 0;
        gbc.weightx = 1.0; // Allow text field to expand horizontally
        courseNameField = new JTextField(20);
        inputPanel.add(courseNameField, gbc);

        // Units dropdown
        gbc.gridx = 0;
        gbc.gridy = 1;
        gbc.weightx = 0; // Reset weight
        inputPanel.add(new JLabel("Units:"), gbc);

        gbc.gridx = 1;
        gbc.gridy = 1;
        Integer[] unitsOptions = {1, 2, 3, 4, 5, 6, 7, 8, 9, 10}; // Units from 1 to 10
        unitsComboBox = new JComboBox<>(unitsOptions);
        inputPanel.add(unitsComboBox, gbc);

        // Grade dropdown
        gbc.gridx = 0;
        gbc.gridy = 2;
        inputPanel.add(new JLabel("Grade (A-F):"), gbc);

        gbc.gridx = 1;
        gbc.gridy = 2;
        String[] gradeOptions = {"A", "B", "C", "D", "E", "F"}; // Grade options
        gradeComboBox = new JComboBox<>(gradeOptions);
        inputPanel.add(gradeComboBox, gbc);

        // Add Course Button
        gbc.gridx = 0;
        gbc.gridy = 3;
        gbc.gridwidth = 2; // Span two columns
        gbc.fill = GridBagConstraints.NONE; // Don't fill horizontally
        gbc.anchor = GridBagConstraints.CENTER;
        addCourseButton = createStyledButton("Add Course", ACCENT_BLUE, TEXT_COLOR, ACCENT_BLUE_HOVER);
        addCourseButton.setPreferredSize(new Dimension(150, 40)); // Fixed size for button
        inputPanel.add(addCourseButton, gbc);

        // --- Table Panel (Center) ---
        String[] columnNames = {"Course Name", "Units", "Grade", "Grade Points", "Quality Points"};
        tableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false; // Make table non-editable
            }
        };
        courseTable = new JTable(tableModel);
        courseTable.setRowHeight(25); // Set row height for better readability
        courseTable.getTableHeader().setReorderingAllowed(false); // Prevent column reordering
        courseTable.getTableHeader().setResizingAllowed(false); // Prevent column resizing

        // Center align table header text
        ((DefaultTableCellRenderer) courseTable.getTableHeader().getDefaultRenderer()).setHorizontalAlignment(SwingConstants.CENTER);

        // Center align table cell text
        DefaultTableCellRenderer centerRenderer = new DefaultTableCellRenderer();
        centerRenderer.setHorizontalAlignment(SwingConstants.CENTER);
        for (int i = 0; i < courseTable.getColumnCount(); i++) {
            courseTable.getColumnModel().getColumn(i).setCellRenderer(centerRenderer);
        }

        JScrollPane scrollPane = new JScrollPane(courseTable);
        scrollPane.setBorder(BorderFactory.createLineBorder(TABLE_GRID_COLOR, 1)); // Border for scroll pane
        scrollPane.getViewport().setBackground(SECONDARY_DARK_BG); // Ensure viewport background is dark

        // --- Action Button Panel (Bottom) ---
        JPanel actionButtonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 10)); // Spacing between buttons
        actionButtonPanel.setBackground(PRIMARY_DARK_BG);
        actionButtonPanel.setBorder(new EmptyBorder(0, 0, 10, 0)); // Bottom padding

        calculateCGPAButton = createStyledButton("Calculate CGPA", ACCENT_BLUE, TEXT_COLOR, ACCENT_BLUE_HOVER);
        calculateCGPAButton.setPreferredSize(new Dimension(180, 45));
        clearAllButton = createStyledButton("Clear All", new Color(200, 50, 50), TEXT_COLOR, new Color(220, 70, 70)); // Red for clear button
        clearAllButton.setPreferredSize(new Dimension(150, 45));

        actionButtonPanel.add(calculateCGPAButton);
        actionButtonPanel.add(clearAllButton);

        // --- CGPA Result Panel (Right side) ---
        JPanel resultPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        resultPanel.setBackground(PRIMARY_DARK_BG);
        resultPanel.setBorder(new EmptyBorder(10, 0, 20, 0)); // Top and bottom padding
        cgpaResultLabel = new JLabel("CGPA: 0.00", SwingConstants.CENTER);
        cgpaResultLabel.setFont(CGPA_RESULT_FONT);
        cgpaResultLabel.setForeground(ACCENT_BLUE);
        resultPanel.add(cgpaResultLabel);

        // --- Combine all panels into the main frame ---
        JPanel centerPanel = new JPanel(new BorderLayout(15, 15)); // Spacing between input and table
        centerPanel.setBackground(PRIMARY_DARK_BG);
        centerPanel.add(inputPanel, BorderLayout.WEST); // Input panel on the left
        centerPanel.add(scrollPane, BorderLayout.CENTER); // Table in the center

        add(centerPanel, BorderLayout.CENTER);
        add(actionButtonPanel, BorderLayout.SOUTH); // Action buttons at the bottom
        add(resultPanel, BorderLayout.EAST); // CGPA result on the right
    }

    /**
     * Creates a visually styled JButton with custom colors and hover effect.
     * @param text The text to display on the button.
     * @param bgColor The default background color of the button.
     * @param fgColor The foreground (text) color of the button.
     * @param hoverColor The background color when the mouse hovers over the button.
     * @return A styled JButton instance.
     */
    private JButton createStyledButton(String text, Color bgColor, Color fgColor, Color hoverColor) {
        JButton button = new JButton(text);
        button.setBackground(bgColor);
        button.setForeground(fgColor);
        button.setBorderPainted(false); // Remove default border
        button.setFocusPainted(false);  // Remove focus border
        button.setFont(BUTTON_FONT);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR)); // Change cursor to hand on hover

        // Add mouse listener for hover effect
        button.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                button.setBackground(hoverColor);
            }

            @Override
            public void mouseExited(MouseEvent e) {
                button.setBackground(bgColor);
            }
        });
        return button;
    }

    /**
     * Adds action listeners to the buttons.
     */
    private void addListeners() {
        addCourseButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                addCourse();
            }
        });

        calculateCGPAButton.addActionListener(e -> calculateCGPA());

        clearAllButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                clearAll();
            }
        });
    }

    /**
     * Handles adding a new course to the table.
     * Validates input and calculates quality points before adding the row.
     */
    private void addCourse() {
        String courseName = courseNameField.getText().trim();
        Integer units = (Integer) unitsComboBox.getSelectedItem();
        String grade = (String) gradeComboBox.getSelectedItem();

        // Input validation
        if (courseName.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Course Name cannot be empty.", "Input Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        int gradePoints = getGradePoints(grade);
        int qualityPoints = units * gradePoints;

        // Add course data as a new row to the table model
        tableModel.addRow(new Object[]{courseName, units, grade, gradePoints, qualityPoints});

        // Clear input fields after successful addition
        courseNameField.setText("");
        unitsComboBox.setSelectedIndex(0);
        gradeComboBox.setSelectedIndex(0);
    }

    /**
     * Calculates the cumulative GPA (CGPA) based on all courses in the table.
     * Displays the result in the cgpaResultLabel, rounded to two decimal places.
     */
    private void calculateCGPA() {
        if (tableModel.getRowCount() == 0) {
            JOptionPane.showMessageDialog(this, "Please add courses to calculate CGPA.", "No Courses", JOptionPane.INFORMATION_MESSAGE);
            cgpaResultLabel.setText("CGPA: 0.00"); // Reset if no courses
            return;
        }

        double totalQualityPoints = 0;
        double totalUnits = 0;

        // Iterate through all rows in the table to sum units and quality points
        for (int i = 0; i < tableModel.getRowCount(); i++) {
            totalUnits += (Integer) tableModel.getValueAt(i, 1); // Units column (index 1)
            totalQualityPoints += (Integer) tableModel.getValueAt(i, 4); // Quality Points column (index 4)
        }

        // Handle division by zero if total units are 0 (shouldn't happen with unit dropdown)
        if (totalUnits == 0) {
            cgpaResultLabel.setText("CGPA: 0.00");
            return;
        }

        double cgpa = totalQualityPoints / totalUnits;
        cgpaResultLabel.setText(String.format("CGPA: %.2f", cgpa)); // Display CGPA rounded to 2 decimal places
    }

    /**
     * Clears all courses from the table and resets the CGPA display.
     * Includes a confirmation dialog for user experience.
     */
    private void clearAll() {
        int confirm = JOptionPane.showConfirmDialog(this, "Are you sure you want to clear all courses?", "Confirm Clear", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            tableModel.setRowCount(0); // Clear all rows from the table
            cgpaResultLabel.setText("CGPA: 0.00"); // Reset CGPA display
            courseNameField.setText(""); // Clear input fields
            unitsComboBox.setSelectedIndex(0);
            gradeComboBox.setSelectedIndex(0);
        }
    }

    /**
     * Retrieves the grade points for a given grade string.
     * @param grade The grade string (e.g., "A", "B").
     * @return The corresponding integer grade points, or 0 if grade is not found.
     */
    private int getGradePoints(String grade) {
        return gradePointsMap.getOrDefault(grade, 0);
    }

    /**
     * Main method to run the CGPA Calculator application.
     * Ensures that the GUI is created and updated on the Event Dispatch Thread (EDT).
     * @param args Command line arguments (not used).
     */
    public static void main(String[] args) {
        SwingUtilities.invokeLater(new Runnable() {
            @Override
            public void run() {
                new CGPACalculatorGUI().setVisible(true);
            }
        });
    }
}