package view.admin;

import javax.swing.*;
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

public class EditDepartmentFrame extends JInternalFrame {
    private static final long serialVersionUID = 1L;

    private Department departmentToEdit;
    private Object parentFrame;

    private JLabel numberLabel;
    private JTextField nameField;
    private JTextField buildingField;
    private JComboBox<Specialization> specializationCombo;
    private JComboBox<Judge> managerCombo;

    private JButton saveButton;
    private JButton cancelButton;

    public EditDepartmentFrame(Department department, Object parent) {
        super("Edit Department", true, true, true, true);
        this.departmentToEdit = department;
        this.parentFrame = parent;

        setBorder(BorderFactory.createLineBorder(UIConstants.NAVY_BLUE, 2));
        getContentPane().setBackground(UIConstants.LIGHT_BACKGROUND);
        setLayout(new BorderLayout(10, 10));
        ((JComponent) getContentPane()).setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));

        initializeComponents();
        layoutComponents();
        populateData();
        addEventHandlers();

        pack();
        setMinimumSize(new Dimension(350, 250));
        setLocationToCenter();
    }

    private void initializeComponents() {
        numberLabel = new JLabel();
        numberLabel.setFont(UIConstants.DEFAULT_BOLD_FONT);
        nameField = new JTextField(15);
        buildingField = new JTextField(15);
        specializationCombo = new JComboBox<>(Specialization.values());
        managerCombo = new JComboBox<>();
        managerCombo.setRenderer(new JudgeRenderer());

        saveButton = UIUtils.createPrimaryButton("Save Changes");
        cancelButton = new JButton("Cancel");
        cancelButton.setFont(UIConstants.DEFAULT_FONT);
    }

    private void layoutComponents() {
        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.anchor = GridBagConstraints.WEST;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;

        // Number
        gbc.gridx = 0; gbc.gridy = 0; gbc.weightx = 0.0; gbc.fill = GridBagConstraints.NONE;
        formPanel.add(new JLabel("Department Number:"), gbc);
        gbc.gridx = 1; gbc.weightx = 1.0; gbc.fill = GridBagConstraints.HORIZONTAL;
        formPanel.add(numberLabel, gbc);

        // Name
        gbc.gridx = 0; gbc.gridy = 1; gbc.weightx = 0.0; gbc.fill = GridBagConstraints.NONE;
        formPanel.add(new JLabel("Name:"), gbc);
        gbc.gridx = 1; gbc.weightx = 1.0; gbc.fill = GridBagConstraints.HORIZONTAL;
        formPanel.add(nameField, gbc);

        // Building
        gbc.gridx = 0; gbc.gridy = 2; gbc.weightx = 0.0; gbc.fill = GridBagConstraints.NONE;
        formPanel.add(new JLabel("Building:"), gbc);
        gbc.gridx = 1; gbc.weightx = 1.0; gbc.fill = GridBagConstraints.HORIZONTAL;
        formPanel.add(buildingField, gbc);

        // Specialization
        gbc.gridx = 0; gbc.gridy = 3; gbc.weightx = 0.0; gbc.fill = GridBagConstraints.NONE;
        formPanel.add(new JLabel("Specialization:"), gbc);
        gbc.gridx = 1; gbc.weightx = 1.0; gbc.fill = GridBagConstraints.HORIZONTAL;
        formPanel.add(specializationCombo, gbc);

        // Manager
        gbc.gridx = 0; gbc.gridy = 4; gbc.weightx = 0.0; gbc.fill = GridBagConstraints.NONE;
        formPanel.add(new JLabel("Manager:"), gbc);
        gbc.gridx = 1; gbc.weightx = 1.0; gbc.fill = GridBagConstraints.HORIZONTAL;
        formPanel.add(managerCombo, gbc);

        // Add scroll pane for responsive design
        JScrollPane scrollPane = new JScrollPane(formPanel);
        scrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);
        scrollPane.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        scrollPane.setBorder(null);
        add(scrollPane, BorderLayout.CENTER);

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        buttonPanel.setBorder(BorderFactory.createEmptyBorder(5, 10, 10, 10));
        buttonPanel.add(cancelButton);
        buttonPanel.add(saveButton);

        add(buttonPanel, BorderLayout.SOUTH);
    }

    private void populateData() {
        // Populate manager combo
        managerCombo.addItem(null); // Option for no manager
        Map<Integer, Judge> judges = Court.getInstance().getSelectableJudges();
        for (Judge judge : judges.values()) {
            managerCombo.addItem(judge);
        }

        // Set fields from department object
        if (departmentToEdit != null) {
            numberLabel.setText(String.valueOf(departmentToEdit.getNumber()));
            nameField.setText(departmentToEdit.getName());
            buildingField.setText(departmentToEdit.getBuilding());
            specializationCombo.setSelectedItem(departmentToEdit.getSpecialization());
            
            // Find the correct judge object in the combo box model to select
            if (departmentToEdit.getManager() != null) {
                for (int i = 0; i < managerCombo.getItemCount(); i++) {
                    Judge judgeInCombo = managerCombo.getItemAt(i);
                    if (judgeInCombo != null && judgeInCombo.equals(departmentToEdit.getManager())) {
                        managerCombo.setSelectedIndex(i);
                        break;
                    }
                }
            } else {
                managerCombo.setSelectedItem(null);
            }
        }
    }

    private void addEventHandlers() {
        saveButton.addActionListener(e -> saveChanges());
        cancelButton.addActionListener(e -> dispose());
    }

    private void saveChanges() {
        // Validation
        if (nameField.getText().trim().isEmpty()) {
            showError("Department name cannot be empty.");
            return;
        }
        if (buildingField.getText().trim().isEmpty()) {
            showError("Building name cannot be empty.");
            return;
        }
        if (specializationCombo.getSelectedItem() == null) {
            showError("Please select a specialization.");
            return;
        }

        try {
            // Update department object
            departmentToEdit.setName(nameField.getText().trim());
            departmentToEdit.setBuilding(buildingField.getText().trim());
            departmentToEdit.setSpecialization((Specialization) specializationCombo.getSelectedItem());
            departmentToEdit.setManager((Judge) managerCombo.getSelectedItem());

            // Save changes
            Court.getInstance().saveToFile();

            JOptionPane.showMessageDialog(this, "Department updated successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);

            // Refresh parent and close
            refreshParentFrame();
            dispose();

        } catch (Exception ex) {
            showError("An error occurred while saving: " + ex.getMessage());
            ex.printStackTrace();
        }
    }

    private void refreshParentFrame() {
        try {
            if (parentFrame != null) {
                java.lang.reflect.Method refreshMethod = parentFrame.getClass().getMethod("refreshData");
                refreshMethod.invoke(parentFrame);
            }
        } catch (Exception e) {
            // Method not found or other error, ignore
        }
    }

    private void showError(String message) {
        JOptionPane.showMessageDialog(this, message, "Validation Error", JOptionPane.ERROR_MESSAGE);
    }

    private void setLocationToCenter() {
        SwingUtilities.invokeLater(() -> {
            Container parent = getDesktopPane();
            if (parent != null) {
                setLocation((parent.getWidth() - getWidth()) / 2, (parent.getHeight() - getHeight()) / 2);
            }
        });
    }

    /**
     * Custom renderer for Judge combo box to display only the name.
     */
    private static class JudgeRenderer extends DefaultListCellRenderer {
        @Override
        public Component getListCellRendererComponent(JList<?> list, Object value, int index, boolean isSelected, boolean cellHasFocus) {
            super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
            if (value instanceof Judge) {
                Judge judge = (Judge) value;
                setText(judge.getFirstName() + " " + judge.getLastName());
            } else if (value == null) {
                setText("No Manager");
            }
            return this;
        }
    }
}
