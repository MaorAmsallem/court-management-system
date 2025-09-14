package view.admin;

import javax.swing.*;
import javax.swing.text.AbstractDocument;
import javax.swing.text.AttributeSet;
import javax.swing.text.BadLocationException;
import javax.swing.text.DocumentFilter;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.Map;

import control.Court;
import enums.Specialization;
import model.Department;
import model.Judge;
import view.common.UIConstants;
import view.common.UIUtils;

/**
 * Internal frame for adding new departments to the system.
 */
public class AddDepartmentFrame extends JInternalFrame {
    private static final long serialVersionUID = 1L;
    
    private final Court court = Court.getInstance();
    
    // Form components
    private JTextField departmentNumberField;
    private JTextField departmentNameField;
    private JTextField buildingField;
    private JComboBox<Specialization> specializationCombo;
    private JComboBox<Judge> managerCombo;
    
    // Buttons
    private JButton addButton, cancelButton;
    
    // Parent reference for callback
    private ManageDepartmentsFrame parentFrame;

    public AddDepartmentFrame() {
        this(null);
    }

    public AddDepartmentFrame(ManageDepartmentsFrame parentFrame) {
        super("Add New Department", true, true, true, true); // resizable, closable, maximizable, iconifiable
        this.parentFrame = parentFrame;
        
        // Set responsive size after calling super()
        Dimension screenSize = Toolkit.getDefaultToolkit().getScreenSize();
        int width = Math.max(600, (int)(screenSize.width * 0.8));
        int height = Math.max(400, (int)(screenSize.height * 0.8));
        setSize(width, height);
        
        setFrameIcon(null);
        setBorder(BorderFactory.createLineBorder(UIConstants.NAVY_BLUE, 2));
        getContentPane().setBackground(UIConstants.LIGHT_BACKGROUND);
        initializeComponents();
        layoutComponents();
        setupEventHandlers();
        populateComboBoxes();
    }

    private void initializeComponents() {
        // Create text fields
        departmentNumberField = new JTextField();
        departmentNumberField.setFont(UIConstants.DEFAULT_FONT);
        
        // Add number-only filter to department number field
        ((AbstractDocument) departmentNumberField.getDocument()).setDocumentFilter(new NumberOnlyFilter());
        
        departmentNameField = new JTextField();
        departmentNameField.setFont(UIConstants.DEFAULT_FONT);
        
        buildingField = new JTextField();
        buildingField.setFont(UIConstants.DEFAULT_FONT);
        
        // Create combo boxes
        specializationCombo = new JComboBox<>(Specialization.values());
        specializationCombo.setFont(UIConstants.DEFAULT_FONT);
        specializationCombo.setPreferredSize(new Dimension(200, specializationCombo.getPreferredSize().height));
        
        managerCombo = new JComboBox<>();
        managerCombo.setFont(UIConstants.DEFAULT_FONT);
        managerCombo.setRenderer(new ManagerComboRenderer());
        managerCombo.setPreferredSize(new Dimension(220, 30));
        managerCombo.setMinimumSize(new Dimension(200, 28));
        managerCombo.setMaximumSize(new Dimension(300, 32));
        
        // Initialize with data
        populateComboBoxes();
        
        // Create buttons
        addButton = UIUtils.createPrimaryButton("Add Department");
        cancelButton = new JButton("Cancel");
        cancelButton.setFont(UIConstants.DEFAULT_FONT);
    }

    private void layoutComponents() {
        // Create main panel with all components
        JPanel mainPanel = new JPanel(new BorderLayout(12, 12));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        mainPanel.setBackground(UIConstants.LIGHT_BACKGROUND);
        
        // Header
        mainPanel.add(createHeader(), BorderLayout.NORTH);
        
        // Form
        mainPanel.add(createForm(), BorderLayout.CENTER);
        
        // Buttons
        mainPanel.add(createButtonPanel(), BorderLayout.SOUTH);
        
        // Wrap main panel in JScrollPane
        JScrollPane scrollPane = new JScrollPane(mainPanel);
        scrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);
        scrollPane.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        scrollPane.setBorder(null);
        setContentPane(scrollPane);
    }

    private JComponent createHeader() {
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(UIConstants.NAVY_BLUE);
        header.setBorder(BorderFactory.createEmptyBorder(12, 16, 12, 16));
        
        JLabel title = new JLabel("Add New Department");
        title.setFont(UIConstants.TITLE_FONT);
        title.setForeground(Color.WHITE);
        header.add(title, BorderLayout.WEST);
        
        return header;
    }

    private JComponent createForm() {
        JPanel form = new JPanel(new GridBagLayout());
        form.setOpaque(false);
        
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 10, 8, 10);
        gbc.anchor = GridBagConstraints.WEST;
        
        int row = 0;
        
        // Department Number field
        addFormField(form, gbc, row++, "Department Number:", departmentNumberField, true);
        
        // Department Name field
        addFormField(form, gbc, row++, "Department Name:", departmentNameField, true);
        
        // Building field
        addFormField(form, gbc, row++, "Building:", buildingField, true);
        
        // Specialization field
        addFormField(form, gbc, row++, "Specialization:", specializationCombo, true);
        
        // Manager field (optional) - Make sure this is added!
        addFormField(form, gbc, row++, "Manager:", managerCombo, false);
        
        // Add some vertical padding at bottom
        gbc.gridx = 0;
        gbc.gridy = row;
        gbc.weighty = 1.0;
        gbc.fill = GridBagConstraints.VERTICAL;
        form.add(Box.createVerticalGlue(), gbc);
        
        return form;
    }

    private void addFormField(JPanel parent, GridBagConstraints gbc, int row, 
                            String labelText, JComponent component, boolean required) {
        // Label
        gbc.gridx = 0;
        gbc.gridy = row;
        gbc.gridwidth = 1;
        gbc.weightx = 0;
        gbc.weighty = 0;
        gbc.fill = GridBagConstraints.NONE;
        gbc.anchor = GridBagConstraints.LINE_END;
        
        JLabel label = new JLabel(labelText);
        label.setFont(UIConstants.DEFAULT_FONT);
        if (required) {
            label.setText(labelText + " *");
            label.setForeground(UIConstants.DARK_TEXT);
        }
        parent.add(label, gbc);
        
        // Component
        gbc.gridx = 1;
        gbc.gridwidth = GridBagConstraints.REMAINDER;
        gbc.weightx = 1.0;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.anchor = GridBagConstraints.LINE_START;
        
        if (component instanceof JTextField) {
            ((JTextField) component).setColumns(15);
            ((JTextField) component).setMinimumSize(new Dimension(150, component.getPreferredSize().height));
        } else if (component instanceof JComboBox) {
            component.setMinimumSize(new Dimension(150, component.getPreferredSize().height));
            component.setPreferredSize(new Dimension(200, 30)); // Ensure good size
            
            // Debug for manager combo
            if (labelText.contains("Manager")) {
                JComboBox<?> combo = (JComboBox<?>) component;
                System.out.println("DEBUG: Adding Manager combo - items: " + combo.getItemCount());
                System.out.println("DEBUG: Manager combo bounds will be: " + component.getPreferredSize());
            }
        }
        
        parent.add(component, gbc);
        
        // Final debug for manager field
        if (labelText.contains("Manager")) {
            System.out.println("DEBUG: Manager field added to form at position (" + gbc.gridx + ", " + gbc.gridy + ")");
        }
    }

    private JComponent createButtonPanel() {
        JPanel buttonPanel = new JPanel(new GridBagLayout());
        buttonPanel.setOpaque(false);
        
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 8, 8, 8);
        gbc.gridwidth = 1;
        gbc.weightx = 0;
        gbc.fill = GridBagConstraints.NONE;
        gbc.anchor = GridBagConstraints.CENTER;
        
        // Add horizontal glue to push buttons to the right
        gbc.gridx = 0;
        gbc.weightx = 1.0;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        buttonPanel.add(Box.createHorizontalGlue(), gbc);
        
        // Cancel button
        gbc.gridx = 1;
        gbc.weightx = 0;
        gbc.fill = GridBagConstraints.NONE;
        buttonPanel.add(cancelButton, gbc);
        
        // Add button
        gbc.gridx = 2;
        buttonPanel.add(addButton, gbc);
        
        return buttonPanel;
    }

    private void setupEventHandlers() {
        addButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                addDepartment();
            }
        });
        
        cancelButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                dispose();
            }
        });
        
        // Enter key on fields triggers add
        ActionListener enterAction = new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                addDepartment();
            }
        };
        
        departmentNumberField.addActionListener(enterAction);
        departmentNameField.addActionListener(enterAction);
        buildingField.addActionListener(enterAction);
    }

    private void populateComboBoxes() {
        // Populate manager combo
        managerCombo.removeAllItems();
        managerCombo.addItem(null); // No manager option
        
        Map<Integer, Judge> allJudges = court.getSelectableJudges();
        System.out.println("DEBUG: Total judges available: " + allJudges.size()); // Debug
        
        for (Map.Entry<Integer, Judge> entry : allJudges.entrySet()) {
            Judge judge = entry.getValue();
            // Only add judges who are not already managing a department
            if (!isJudgeAlreadyManager(judge)) {
                managerCombo.addItem(judge);
                System.out.println("DEBUG: Added judge: " + judge.getFirstName() + " " + judge.getLastName()); // Debug
            } else {
                System.out.println("DEBUG: Judge already managing: " + judge.getFirstName() + " " + judge.getLastName()); // Debug
            }
        }
        
        System.out.println("DEBUG: Manager combo has " + managerCombo.getItemCount() + " items"); // Debug
        
        // Force refresh of combo box
        managerCombo.revalidate();
        managerCombo.repaint();
    }

    private boolean isJudgeAlreadyManager(Judge judge) {
        for (Map.Entry<Integer, Department> entry : court.getAllDepartments().entrySet()) {
            Department dept = entry.getValue();
            if (dept.getManager() != null && dept.getManager().equals(judge)) {
                return true;
            }
        }
        return false;
    }

    private void addDepartment() {
        try {
            // Validate form
            if (!validateForm()) {
                return;
            }
            
            // Get form values
            int departmentNumber = Integer.parseInt(departmentNumberField.getText().trim());
            String departmentName = departmentNameField.getText().trim();
            String building = buildingField.getText().trim();
            Specialization specialization = (Specialization) specializationCombo.getSelectedItem();
            Judge manager = (Judge) managerCombo.getSelectedItem(); // Can be null
            
            // Create new department
            Department newDepartment;
            if (manager != null) {
                newDepartment = new Department(departmentNumber, departmentName, manager, building, specialization);
            } else {
                newDepartment = new Department(departmentNumber, departmentName, building, specialization);
            }
            
            // Add to court
            try {
                court.addDepartment(newDepartment);
                JOptionPane.showMessageDialog(this,
                    "Department added successfully!",
                    "Success",
                    JOptionPane.INFORMATION_MESSAGE);
                
                // Refresh parent frame if available
                if (parentFrame != null) {
                    parentFrame.refreshData();
                }
                
                // Close dialog
                dispose();
                
            } catch (Exception e) {
                JOptionPane.showMessageDialog(this, e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
            
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this,
                "Department number must be a valid number.",
                "Invalid Number",
                JOptionPane.WARNING_MESSAGE);
            departmentNumberField.requestFocus();
            
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this,
                "Error adding department: " + ex.getMessage(),
                "Error",
                JOptionPane.ERROR_MESSAGE);
        }
    }

    private boolean validateForm() {
        // Check department number
        String numberText = departmentNumberField.getText().trim();
        if (numberText.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                "Please enter a department number.",
                "Validation Error",
                JOptionPane.WARNING_MESSAGE);
            departmentNumberField.requestFocus();
            return false;
        }
        
        try {
            int departmentNumber = Integer.parseInt(numberText);
            if (departmentNumber <= 0) {
                JOptionPane.showMessageDialog(this,
                    "Department number must be greater than 0.",
                    "Validation Error",
                    JOptionPane.WARNING_MESSAGE);
                departmentNumberField.requestFocus();
                return false;
            }
            
            // Check if department number already exists
            if (court.getAllDepartments().containsKey(departmentNumber)) {
                JOptionPane.showMessageDialog(this,
                    "Department number " + departmentNumber + " already exists. Please choose a different number.",
                    "Duplicate Department Number",
                    JOptionPane.WARNING_MESSAGE);
                departmentNumberField.requestFocus();
                return false;
            }
            
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this,
                "Department number must be a valid number.",
                "Invalid Number",
                JOptionPane.WARNING_MESSAGE);
            departmentNumberField.requestFocus();
            return false;
        }
        
        // Check department name
        if (departmentNameField.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this,
                "Please enter a department name.",
                "Validation Error",
                JOptionPane.WARNING_MESSAGE);
            departmentNameField.requestFocus();
            return false;
        }
        
        // Check building
        if (buildingField.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this,
                "Please enter a building name.",
                "Validation Error",
                JOptionPane.WARNING_MESSAGE);
            buildingField.requestFocus();
            return false;
        }
        
        // Check specialization
        if (specializationCombo.getSelectedItem() == null) {
            JOptionPane.showMessageDialog(this,
                "Please select a specialization.",
                "Validation Error",
                JOptionPane.WARNING_MESSAGE);
            specializationCombo.requestFocus();
            return false;
        }
        
        return true;
    }

    /**
     * Custom renderer for Manager combo box to show judge names
     */
    private static class ManagerComboRenderer extends DefaultListCellRenderer {
        @Override
        public Component getListCellRendererComponent(JList<?> list, Object value,
                int index, boolean isSelected, boolean cellHasFocus) {
            super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
            
            if (value == null) {
                setText("-- No Manager --");
                setForeground(isSelected ? Color.WHITE : Color.GRAY);
            } else if (value instanceof Judge) {
                Judge judge = (Judge) value;
                setText(judge.getFirstName() + " " + judge.getLastName() + 
                       " (" + judge.getSpecialization() + ")");
                setForeground(isSelected ? Color.WHITE : Color.BLACK);
            }
            
            return this;
        }
    }

    @Override
    public void setVisible(boolean visible) {
        if (visible) {
            // Ensure all components are properly sized before showing
            revalidate();
            repaint();
            
            // Force combo boxes to update their display
            if (managerCombo != null) {
                managerCombo.revalidate();
                managerCombo.repaint();
                System.out.println("DEBUG: Making dialog visible - Manager combo has " + managerCombo.getItemCount() + " items");
                for (int i = 0; i < managerCombo.getItemCount(); i++) {
                    System.out.println("DEBUG: Item " + i + ": " + managerCombo.getItemAt(i));
                }
            }
            
            // Note: JInternalFrame positioning is handled by addNotify() method
        }
        super.setVisible(visible);
    }

    @Override
    public void addNotify() {
        super.addNotify();
        // Center the frame inside the parent desktop pane
        SwingUtilities.invokeLater(() -> {
            Container parent = getParent();
            if (parent != null) {
                Dimension parentSize = parent.getSize();
                Dimension frameSize = getSize();
                
                // Center the frame
                int x = (parentSize.width - frameSize.width) / 2;
                int y = (parentSize.height - frameSize.height) / 2;
                setLocation(Math.max(0, x), Math.max(0, y));
                
                // Ensure frame is visible and selected
                setVisible(true);
                toFront();
                try { 
                    setSelected(true);
                    setIcon(false);
                } catch (Exception ignored) {}
            }
        });
    }

    /**
     * Document filter to allow only numbers in department number field
     */
    private static class NumberOnlyFilter extends DocumentFilter {
        @Override
        public void insertString(FilterBypass fb, int offset, String string, AttributeSet attr)
                throws BadLocationException {
            if (string == null) return;
            
            if (isNumeric(string)) {
                super.insertString(fb, offset, string, attr);
            }
        }

        @Override
        public void replace(FilterBypass fb, int offset, int length, String text, AttributeSet attrs)
                throws BadLocationException {
            if (text == null) return;
            
            if (isNumeric(text)) {
                super.replace(fb, offset, length, text, attrs);
            }
        }

        private boolean isNumeric(String text) {
            return text.matches("\\d*"); // Only digits
        }
    }
}
