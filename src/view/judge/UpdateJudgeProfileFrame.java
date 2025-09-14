package view.judge;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.text.SimpleDateFormat;

import control.Court;
import enums.Gender;
import enums.Specialization;
import model.Judge;
import view.common.UIConstants;
import view.common.UIUtils;

/**
 * Frame for updating judge profile information.
 * Allows editing of         } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, 
                "Error updating profile: " + ex.getMessage(), 
                "Error", 
                JOptionPane.ERROR_MESSAGE);
        }c fields while keeping others read-only.
 */
public class UpdateJudgeProfileFrame extends JInternalFrame {
    private static final long serialVersionUID = 1L;
    
    private final Court court = Court.getInstance();
    private final Judge judge;
    
    // Form components
    private JTextField idField;
    private JTextField firstNameField;
    private JTextField lastNameField;
    private JTextField birthDateField;
    private JTextField addressField;
    private JTextField phoneField;
    private JTextField emailField;
    // Removed sensitive fields: gender, specialization, salary, experience
    private JTextField licenseField;
    
    private JButton saveButton;
    private JButton cancelButton;
    
    public UpdateJudgeProfileFrame(Judge judge) {
        super("Update Profile - " + 
              (judge != null ? judge.getFirstName() + " " + judge.getLastName() : "Unknown"), 
              true, true, true, true);
        
        this.judge = judge;
        
        if (judge == null) {
            JOptionPane.showMessageDialog(this, "Judge not found", "Error", JOptionPane.ERROR_MESSAGE);
            dispose();
            return;
        }
        
        initializeComponents();
        setupLayout();
        populateFields();
        setupResponsiveSize();
    }
    
    private void initializeComponents() {
        setBackground(UIConstants.LIGHT_BACKGROUND);
        
        // Initialize form fields
        idField = new JTextField(20);
        idField.setEditable(false); // Read-only
        idField.setBackground(Color.LIGHT_GRAY);
        
        firstNameField = new JTextField(20);
        lastNameField = new JTextField(20);
        
        birthDateField = new JTextField(20);
        birthDateField.setEditable(false); // Read-only
        birthDateField.setBackground(Color.LIGHT_GRAY);
        
        addressField = new JTextField(20);
        phoneField = new JTextField(20);
        emailField = new JTextField(20);
        
        licenseField = new JTextField(20);
        licenseField.setEditable(false); // Read-only
        licenseField.setBackground(Color.LIGHT_GRAY);
        
        // Removed sensitive fields - they should not be editable by judges
        
        // Buttons
        saveButton = UIUtils.createPrimaryButton("Save Changes");
        saveButton.addActionListener(this::saveProfile);
        
        cancelButton = UIUtils.createPrimaryButton("Cancel");
        cancelButton.setBackground(Color.GRAY);
        cancelButton.addActionListener(e -> dispose());
        
        // Set fonts
        Font fieldFont = UIConstants.DEFAULT_FONT;
        
        Component[] fields = {idField, firstNameField, lastNameField, birthDateField,
                             addressField, phoneField, emailField, licenseField};  // Removed salary and experience
        
        for (Component field : fields) {
            field.setFont(fieldFont);
        }
    }
    
    private void setupLayout() {
        setLayout(new BorderLayout(16, 16));
        
        // Header
        JPanel header = createHeader();
        add(header, BorderLayout.NORTH);
        
        // Center - Form panel with scroll pane
        JPanel formPanel = createFormPanel();
        JScrollPane scrollPane = new JScrollPane(formPanel);
        scrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);
        scrollPane.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        scrollPane.setBorder(null);
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);
        add(scrollPane, BorderLayout.CENTER);
        
        // South - Button panel
        JPanel buttonPanel = createButtonPanel();
        add(buttonPanel, BorderLayout.SOUTH);
    }
    
    private JPanel createHeader() {
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(UIConstants.NAVY_BLUE);
        header.setBorder(BorderFactory.createEmptyBorder(12, 16, 12, 16));
        
        JLabel title = new JLabel("Update Judge Profile");
        title.setFont(UIConstants.TITLE_FONT);
        title.setForeground(Color.WHITE);
        header.add(title, BorderLayout.WEST);
        
        JLabel subtitle = new JLabel("Modify your personal and professional information");
        subtitle.setFont(UIConstants.DEFAULT_FONT);
        subtitle.setForeground(Color.LIGHT_GRAY);
        header.add(subtitle, BorderLayout.SOUTH);
        
        return header;
    }
    
    private JPanel createFormPanel() {
        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBackground(UIConstants.LIGHT_BACKGROUND);
        formPanel.setBorder(BorderFactory.createEmptyBorder(24, 24, 24, 24));
        
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(12, 12, 12, 12);
        gbc.anchor = GridBagConstraints.WEST;
        
        int row = 0;
        
        // Read-only fields section
        JLabel readOnlyTitle = new JLabel("Read-Only Information");
        readOnlyTitle.setFont(UIConstants.DEFAULT_BOLD_FONT);
        readOnlyTitle.setForeground(UIConstants.NAVY_BLUE);
        gbc.gridx = 0; gbc.gridy = row++; gbc.gridwidth = 2; gbc.anchor = GridBagConstraints.CENTER;
        formPanel.add(readOnlyTitle, gbc);
        
        gbc.gridwidth = 1; gbc.anchor = GridBagConstraints.WEST;
        
        // ID (Read-only)
        addFormField(formPanel, gbc, row++, "Judge ID:", idField, true);
        
        // Birth Date (Read-only)
        addFormField(formPanel, gbc, row++, "Birth Date:", birthDateField, true);
        
        // License Number (Read-only)
        addFormField(formPanel, gbc, row++, "License Number:", licenseField, true);
        
        // Separator with more space
        JSeparator separator = new JSeparator();
        gbc.gridx = 0; gbc.gridy = row++; gbc.gridwidth = 2; gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(20, 0, 20, 0);
        formPanel.add(separator, gbc);
        gbc.gridwidth = 1; gbc.fill = GridBagConstraints.NONE;
        gbc.insets = new Insets(12, 12, 12, 12);
        
        // Editable fields section
        JLabel editableTitle = new JLabel("Editable Information");
        editableTitle.setFont(UIConstants.DEFAULT_BOLD_FONT);
        editableTitle.setForeground(UIConstants.NAVY_BLUE);
        gbc.gridx = 0; gbc.gridy = row++; gbc.gridwidth = 2; gbc.anchor = GridBagConstraints.CENTER;
        formPanel.add(editableTitle, gbc);
        
        gbc.gridwidth = 1; gbc.anchor = GridBagConstraints.WEST;
        
        // First Name
        addFormField(formPanel, gbc, row++, "First Name: *", firstNameField, false);
        
        // Last Name
        addFormField(formPanel, gbc, row++, "Last Name: *", lastNameField, false);
        
        // Address
        addFormField(formPanel, gbc, row++, "Address: *", addressField, false);
        
        // Phone
        addFormField(formPanel, gbc, row++, "Phone: *", phoneField, false);
        
        // Email
        addFormField(formPanel, gbc, row++, "Email: *", emailField, false);
        
        // Display sensitive information as read-only labels
        JLabel genderDisplay = new JLabel(judge.getGender().toString());
        genderDisplay.setFont(UIConstants.DEFAULT_FONT);
        addFormField(formPanel, gbc, row++, "Gender:", genderDisplay, true);
        
        JLabel specializationDisplay = new JLabel(judge.getSpecialization().toString());
        specializationDisplay.setFont(UIConstants.DEFAULT_FONT);
        addFormField(formPanel, gbc, row++, "Specialization:", specializationDisplay, true);
        
        JLabel salaryDisplay = new JLabel(String.valueOf(judge.getSalary()));
        salaryDisplay.setFont(UIConstants.DEFAULT_FONT);
        addFormField(formPanel, gbc, row++, "Salary:", salaryDisplay, true);
        
        JLabel experienceDisplay = new JLabel(String.valueOf(judge.getExperienceYear()));
        experienceDisplay.setFont(UIConstants.DEFAULT_FONT);
        addFormField(formPanel, gbc, row++, "Experience Years:", experienceDisplay, true);
        
        // Note about required fields
        JLabel noteLabel = new JLabel("* Required fields");
        noteLabel.setFont(UIConstants.DEFAULT_FONT);
        noteLabel.setForeground(Color.GRAY);
        gbc.gridx = 0; gbc.gridy = row; gbc.gridwidth = 2; gbc.anchor = GridBagConstraints.CENTER;
        gbc.insets = new Insets(20, 12, 12, 12);
        formPanel.add(noteLabel, gbc);
        
        return formPanel;
    }
    
    private void addFormField(JPanel parent, GridBagConstraints gbc, int row, String labelText, 
                             Component field, boolean isReadOnly) {
        // Label
        gbc.gridx = 0;
        gbc.gridy = row;
        gbc.fill = GridBagConstraints.NONE;
        gbc.weightx = 0;
        gbc.anchor = GridBagConstraints.WEST;
        
        JLabel label = new JLabel(labelText);
        label.setFont(UIConstants.DEFAULT_BOLD_FONT);
        if (isReadOnly) {
            label.setForeground(Color.GRAY);
            // Make the field look read-only
            if (field instanceof JTextField) {
                JTextField textField = (JTextField) field;
                textField.setEditable(false);
                textField.setBackground(Color.LIGHT_GRAY);
            }
        }
        parent.add(label, gbc);
        
        // Field
        gbc.gridx = 1;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;
        
        // Set preferred size for consistent appearance
        if (field instanceof JComponent) {
            JComponent jField = (JComponent) field;
            jField.setPreferredSize(new Dimension(250, 28));
        }
        
        parent.add(field, gbc);
    }
    
    private JPanel createButtonPanel() {
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 16, 12));
        buttonPanel.setBackground(UIConstants.LIGHT_BACKGROUND);
        
        buttonPanel.add(saveButton);
        buttonPanel.add(cancelButton);
        
        return buttonPanel;
    }
    
    private void populateFields() {
        if (judge == null) return;
        
        SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd");
        
        // Populate fields with current judge data
        idField.setText(String.valueOf(judge.getId()));
        firstNameField.setText(judge.getFirstName() != null ? judge.getFirstName() : "");
        lastNameField.setText(judge.getLastName() != null ? judge.getLastName() : "");
        birthDateField.setText(judge.getBirthdate() != null ? dateFormat.format(judge.getBirthdate()) : "");
        addressField.setText(judge.getAddress() != null ? judge.getAddress() : "");
        phoneField.setText(judge.getPhoneNumber() != null ? judge.getPhoneNumber() : "");
        emailField.setText(judge.getEmail() != null ? judge.getEmail() : "");
        
        licenseField.setText(String.valueOf(judge.getLicenseNumber()));
        
        // Sensitive fields are now displayed as read-only labels in the form itself
    }
    
    private void saveProfile(ActionEvent e) {
        try {
            // Validate required fields
            if (firstNameField.getText().trim().isEmpty()) {
                JOptionPane.showMessageDialog(this, "First name is required", "Validation Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            
            if (lastNameField.getText().trim().isEmpty()) {
                JOptionPane.showMessageDialog(this, "Last name is required", "Validation Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            
            if (emailField.getText().trim().isEmpty()) {
                JOptionPane.showMessageDialog(this, "Email is required", "Validation Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            
            // Update judge with only the editable fields - sensitive fields are read-only
            judge.setFirstName(firstNameField.getText().trim());
            judge.setLastName(lastNameField.getText().trim());
            judge.setAddress(addressField.getText().trim());
            judge.setPhoneNumber(phoneField.getText().trim());
            judge.setEmail(emailField.getText().trim());
            
            // Note: Gender, specialization, salary, and experience are no longer editable
            
            // Save to court system
            court.saveToFile();
            
            // Show success message
            JOptionPane.showMessageDialog(this, 
                "Profile updated successfully!", 
                "Update Complete", 
                JOptionPane.INFORMATION_MESSAGE);
            
            // Close the frame
            dispose();
            
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, 
                "Error updating profile: " + ex.getMessage(), 
                "Update Error", 
                JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private void setupResponsiveSize() {
        // Apply responsive sizing using UIUtils for profile forms
        UIUtils.makeProfileFormResponsive(this);
    }
}
