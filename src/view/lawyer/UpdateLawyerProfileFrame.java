package view.lawyer;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.util.regex.Pattern;

import control.Court;
import enums.Specialization;
import model.Lawyer;
import view.common.UIConstants;
import view.common.UIUtils;

/**
 * Frame for updating lawyer profile information.
 * Allows editing of specific fields while keeping others read-only.
 */
public class UpdateLawyerProfileFrame extends JInternalFrame {
    private static final long serialVersionUID = 1L;
    
    private final Court court = Court.getInstance();
    private final Lawyer lawyer;
    private final LawyerPanelFrame parentFrame;
    
    // Form components
    private JTextField firstNameField;
    private JTextField lastNameField;
    private JTextField emailField;
    private JTextField phoneField;
    private JTextArea addressArea;
    // Removed specializationCombo - specialization should not be editable
    
    // Read-only display fields
    private JLabel idLabel;
    private JLabel licenseLabel;
    private JLabel departmentLabel;
    private JLabel birthdateLabel;
    
    // Email validation pattern
    private static final Pattern EMAIL_PATTERN = Pattern.compile(
        "^[A-Za-z0-9+_.-]+@([A-Za-z0-9.-]+\\.[A-Za-z]{2,})$"
    );
    
    public UpdateLawyerProfileFrame(Lawyer lawyer, LawyerPanelFrame parentFrame) {
        super("Update Lawyer Profile - " + 
              (lawyer != null ? lawyer.getFirstName() + " " + lawyer.getLastName() : "Unknown"), 
              true, true, true, true);
        
        this.lawyer = lawyer;
        this.parentFrame = parentFrame;
        
        if (lawyer == null) {
            JOptionPane.showMessageDialog(this, "Lawyer not found", "Error", JOptionPane.ERROR_MESSAGE);
            dispose();
            return;
        }
        
        initializeComponents();
        setupLayout();
        loadLawyerData();
        setupResponsiveSize();
    }
    
    private void initializeComponents() {
        setBackground(UIConstants.LIGHT_BACKGROUND);
        
        // Editable fields
        firstNameField = new JTextField();
        firstNameField.setFont(UIConstants.DEFAULT_FONT);
        
        lastNameField = new JTextField();
        lastNameField.setFont(UIConstants.DEFAULT_FONT);
        
        emailField = new JTextField();
        emailField.setFont(UIConstants.DEFAULT_FONT);
        
        phoneField = new JTextField();
        phoneField.setFont(UIConstants.DEFAULT_FONT);
        
        addressArea = new JTextArea(3, 20);
        addressArea.setFont(UIConstants.DEFAULT_FONT);
        addressArea.setLineWrap(true);
        addressArea.setWrapStyleWord(true);
        addressArea.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(Color.GRAY),
            BorderFactory.createEmptyBorder(4, 4, 4, 4)
        ));
        
        // Removed specialization combo box - specialization is now read-only
        
        // Read-only labels
        idLabel = new JLabel();
        idLabel.setFont(UIConstants.DEFAULT_FONT);
        idLabel.setOpaque(true);
        idLabel.setBackground(Color.LIGHT_GRAY);
        idLabel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(Color.GRAY),
            BorderFactory.createEmptyBorder(6, 8, 6, 8)
        ));
        
        licenseLabel = new JLabel();
        licenseLabel.setFont(UIConstants.DEFAULT_FONT);
        licenseLabel.setOpaque(true);
        licenseLabel.setBackground(Color.LIGHT_GRAY);
        licenseLabel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(Color.GRAY),
            BorderFactory.createEmptyBorder(6, 8, 6, 8)
        ));
        
        departmentLabel = new JLabel();
        departmentLabel.setFont(UIConstants.DEFAULT_FONT);
        departmentLabel.setOpaque(true);
        departmentLabel.setBackground(Color.LIGHT_GRAY);
        departmentLabel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(Color.GRAY),
            BorderFactory.createEmptyBorder(6, 8, 6, 8)
        ));
        
        birthdateLabel = new JLabel();
        birthdateLabel.setFont(UIConstants.DEFAULT_FONT);
        birthdateLabel.setOpaque(true);
        birthdateLabel.setBackground(Color.LIGHT_GRAY);
        birthdateLabel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(Color.GRAY),
            BorderFactory.createEmptyBorder(6, 8, 6, 8)
        ));
    }
    
    private void setupLayout() {
        setLayout(new BorderLayout(16, 16));
        
        // Header
        JPanel header = createHeader();
        add(header, BorderLayout.NORTH);
        
        // Main form with scroll pane
        JPanel formPanel = createFormPanel();
        JScrollPane scrollPane = new JScrollPane(formPanel);
        scrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);
        scrollPane.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        scrollPane.setBorder(null);
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);
        add(scrollPane, BorderLayout.CENTER);
        
        // Buttons
        JPanel buttonPanel = createButtonPanel();
        add(buttonPanel, BorderLayout.SOUTH);
    }
    
    private JPanel createHeader() {
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(UIConstants.NAVY_BLUE);
        header.setBorder(BorderFactory.createEmptyBorder(12, 16, 12, 16));
        
        JLabel title = new JLabel("Update Lawyer Profile");
        title.setFont(UIConstants.TITLE_FONT);
        title.setForeground(Color.WHITE);
        header.add(title, BorderLayout.WEST);
        
        JLabel subtitle = new JLabel("Edit your profile information");
        subtitle.setFont(UIConstants.DEFAULT_FONT);
        subtitle.setForeground(Color.LIGHT_GRAY);
        header.add(subtitle, BorderLayout.SOUTH);
        
        return header;
    }
    
    private JPanel createFormPanel() {
        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBorder(BorderFactory.createEmptyBorder(24, 24, 24, 24));
        formPanel.setBackground(UIConstants.LIGHT_BACKGROUND);
        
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
        
        // Lawyer ID (read-only)
        gbc.gridx = 0; gbc.gridy = row; gbc.weightx = 0.0;
        JLabel idTitleLabel = new JLabel("Lawyer ID:");
        idTitleLabel.setFont(UIConstants.DEFAULT_BOLD_FONT);
        formPanel.add(idTitleLabel, gbc);
        gbc.gridx = 1; gbc.fill = GridBagConstraints.HORIZONTAL; gbc.weightx = 1.0;
        formPanel.add(idLabel, gbc);
        gbc.fill = GridBagConstraints.NONE; gbc.weightx = 0.0;
        row++;
        
        // License Number (read-only)
        gbc.gridx = 0; gbc.gridy = row;
        JLabel licenseTitleLabel = new JLabel("License Number:");
        licenseTitleLabel.setFont(UIConstants.DEFAULT_BOLD_FONT);
        formPanel.add(licenseTitleLabel, gbc);
        gbc.gridx = 1; gbc.fill = GridBagConstraints.HORIZONTAL; gbc.weightx = 1.0;
        formPanel.add(licenseLabel, gbc);
        gbc.fill = GridBagConstraints.NONE; gbc.weightx = 0.0;
        row++;
        
        // Department (read-only)
        gbc.gridx = 0; gbc.gridy = row;
        JLabel deptTitleLabel = new JLabel("Department:");
        deptTitleLabel.setFont(UIConstants.DEFAULT_BOLD_FONT);
        formPanel.add(deptTitleLabel, gbc);
        gbc.gridx = 1; gbc.fill = GridBagConstraints.HORIZONTAL; gbc.weightx = 1.0;
        formPanel.add(departmentLabel, gbc);
        gbc.fill = GridBagConstraints.NONE; gbc.weightx = 0.0;
        row++;
        
        // Birth Date (read-only)
        gbc.gridx = 0; gbc.gridy = row;
        JLabel birthTitleLabel = new JLabel("Birth Date:");
        birthTitleLabel.setFont(UIConstants.DEFAULT_BOLD_FONT);
        formPanel.add(birthTitleLabel, gbc);
        gbc.gridx = 1; gbc.fill = GridBagConstraints.HORIZONTAL; gbc.weightx = 1.0;
        formPanel.add(birthdateLabel, gbc);
        gbc.fill = GridBagConstraints.NONE; gbc.weightx = 0.0;
        row++;
        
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
        gbc.gridx = 0; gbc.gridy = row; gbc.weightx = 0.0;
        JLabel firstNameTitleLabel = new JLabel("First Name: *");
        firstNameTitleLabel.setFont(UIConstants.DEFAULT_BOLD_FONT);
        formPanel.add(firstNameTitleLabel, gbc);
        gbc.gridx = 1; gbc.fill = GridBagConstraints.HORIZONTAL; gbc.weightx = 1.0;
        firstNameField.setPreferredSize(new Dimension(250, 28));
        formPanel.add(firstNameField, gbc);
        gbc.fill = GridBagConstraints.NONE; gbc.weightx = 0.0;
        row++;
        
        // Last Name
        gbc.gridx = 0; gbc.gridy = row;
        JLabel lastNameTitleLabel = new JLabel("Last Name: *");
        lastNameTitleLabel.setFont(UIConstants.DEFAULT_BOLD_FONT);
        formPanel.add(lastNameTitleLabel, gbc);
        gbc.gridx = 1; gbc.fill = GridBagConstraints.HORIZONTAL; gbc.weightx = 1.0;
        lastNameField.setPreferredSize(new Dimension(250, 28));
        formPanel.add(lastNameField, gbc);
        gbc.fill = GridBagConstraints.NONE; gbc.weightx = 0.0;
        row++;
        
        // Email
        gbc.gridx = 0; gbc.gridy = row;
        JLabel emailTitleLabel = new JLabel("Email: *");
        emailTitleLabel.setFont(UIConstants.DEFAULT_BOLD_FONT);
        formPanel.add(emailTitleLabel, gbc);
        gbc.gridx = 1; gbc.fill = GridBagConstraints.HORIZONTAL; gbc.weightx = 1.0;
        emailField.setPreferredSize(new Dimension(250, 28));
        formPanel.add(emailField, gbc);
        gbc.fill = GridBagConstraints.NONE; gbc.weightx = 0.0;
        row++;
        
        // Phone
        gbc.gridx = 0; gbc.gridy = row;
        JLabel phoneTitleLabel = new JLabel("Phone Number: *");
        phoneTitleLabel.setFont(UIConstants.DEFAULT_BOLD_FONT);
        formPanel.add(phoneTitleLabel, gbc);
        gbc.gridx = 1; gbc.fill = GridBagConstraints.HORIZONTAL; gbc.weightx = 1.0;
        phoneField.setPreferredSize(new Dimension(250, 28));
        formPanel.add(phoneField, gbc);
        gbc.fill = GridBagConstraints.NONE; gbc.weightx = 0.0;
        row++;
        
        // Address
        gbc.gridx = 0; gbc.gridy = row; gbc.anchor = GridBagConstraints.NORTHWEST;
        JLabel addressTitleLabel = new JLabel("Address: *");
        addressTitleLabel.setFont(UIConstants.DEFAULT_BOLD_FONT);
        formPanel.add(addressTitleLabel, gbc);
        gbc.gridx = 1; gbc.fill = GridBagConstraints.BOTH; gbc.anchor = GridBagConstraints.WEST; gbc.weightx = 1.0;
        JScrollPane addressScroll = new JScrollPane(addressArea);
        addressScroll.setPreferredSize(new Dimension(250, 90));
        formPanel.add(addressScroll, gbc);
        gbc.fill = GridBagConstraints.NONE; gbc.anchor = GridBagConstraints.WEST; gbc.weightx = 0.0;
        row++;
        
        // Specialization - Display as read-only
        gbc.gridx = 0; gbc.gridy = row;
        JLabel specializationTitleLabel = new JLabel("Specialization:");
        specializationTitleLabel.setFont(UIConstants.DEFAULT_BOLD_FONT);
        formPanel.add(specializationTitleLabel, gbc);
        gbc.gridx = 1; gbc.fill = GridBagConstraints.HORIZONTAL; gbc.weightx = 1.0;
        
        JLabel specializationDisplay = new JLabel(lawyer.getSpecialization().toString());
        specializationDisplay.setFont(UIConstants.DEFAULT_FONT);
        specializationDisplay.setOpaque(true);
        specializationDisplay.setBackground(Color.LIGHT_GRAY);
        specializationDisplay.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(Color.GRAY),
            BorderFactory.createEmptyBorder(6, 8, 6, 8)
        ));
        specializationDisplay.setPreferredSize(new Dimension(250, 28));
        formPanel.add(specializationDisplay, gbc);
        gbc.fill = GridBagConstraints.NONE; gbc.weightx = 0.0;
        row++;
        
        // Note about required fields
        JLabel noteLabel = new JLabel("* Required fields");
        noteLabel.setFont(UIConstants.DEFAULT_FONT);
        noteLabel.setForeground(Color.GRAY);
        gbc.gridx = 0; gbc.gridy = row; gbc.gridwidth = 2; gbc.anchor = GridBagConstraints.CENTER;
        gbc.insets = new Insets(20, 12, 12, 12);
        formPanel.add(noteLabel, gbc);
        
        return formPanel;
    }
    
    private JPanel createButtonPanel() {
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 12, 12));
        buttonPanel.setBackground(UIConstants.LIGHT_BACKGROUND);
        
        JButton saveButton = UIUtils.createPrimaryButton("Save Changes");
        saveButton.addActionListener(this::saveProfile);
        
        JButton cancelButton = UIUtils.createPrimaryButton("Cancel");
        cancelButton.setBackground(Color.GRAY);
        cancelButton.addActionListener(e -> dispose());
        
        buttonPanel.add(saveButton);
        buttonPanel.add(cancelButton);
        
        return buttonPanel;
    }
    
    private void loadLawyerData() {
        // Load read-only data
        idLabel.setText(String.valueOf(lawyer.getId()));
        licenseLabel.setText(String.valueOf(lawyer.getLicenseNumber()));
        departmentLabel.setText(lawyer.getDepartment() != null ? lawyer.getDepartment().getName() : "Not Assigned");
        
        // Format birth date
        if (lawyer.getBirthdate() != null) {
            java.text.SimpleDateFormat sdf = new java.text.SimpleDateFormat("yyyy-MM-dd");
            birthdateLabel.setText(sdf.format(lawyer.getBirthdate()));
        } else {
            birthdateLabel.setText("Not Set");
        }
        
        // Load editable data
        firstNameField.setText(lawyer.getFirstName() != null ? lawyer.getFirstName() : "");
        lastNameField.setText(lawyer.getLastName() != null ? lawyer.getLastName() : "");
        emailField.setText(lawyer.getEmail() != null ? lawyer.getEmail() : "");
        phoneField.setText(lawyer.getPhoneNumber() != null ? lawyer.getPhoneNumber() : "");
        addressArea.setText(lawyer.getAddress() != null ? lawyer.getAddress() : "");
        
        // Specialization is now displayed as read-only label in the form itself
    }
    
    private void saveProfile(ActionEvent e) {
        if (!validateInput()) {
            return;
        }
        
        try {
            // Get the real lawyer from Court to ensure we're updating the master reference
            Lawyer realLawyer = court.getRealLawyer(lawyer.getId());
            if (realLawyer == null) {
                JOptionPane.showMessageDialog(this, 
                    "Lawyer not found in system", 
                    "Error", 
                    JOptionPane.ERROR_MESSAGE);
                return;
            }
            
            // Update the lawyer's editable fields only - specialization is now read-only
            realLawyer.setFirstName(firstNameField.getText().trim());
            realLawyer.setLastName(lastNameField.getText().trim());
            realLawyer.setEmail(emailField.getText().trim());
            realLawyer.setPhoneNumber(phoneField.getText().trim());
            realLawyer.setAddress(addressArea.getText().trim());
            
            // Note: Specialization is no longer editable - it remains unchanged
            
            // Persist changes
            court.saveToFile();
            
            // Refresh parent frame to show updated information
            if (parentFrame != null) {
                SwingUtilities.invokeLater(() -> {
                    parentFrame.refreshProfile();
                });
            }
            
            // Show success message and close
            JOptionPane.showMessageDialog(this, 
                "Profile updated successfully!", 
                "Success", 
                JOptionPane.INFORMATION_MESSAGE);
                
            dispose();
            
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, 
                "Error saving profile: " + ex.getMessage(), 
                "Save Error", 
                JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private boolean validateInput() {
        // Validate first name
        if (firstNameField.getText().trim().isEmpty()) {
            showValidationError("First Name is required");
            firstNameField.requestFocus();
            return false;
        }
        
        // Validate last name
        if (lastNameField.getText().trim().isEmpty()) {
            showValidationError("Last Name is required");
            lastNameField.requestFocus();
            return false;
        }
        
        // Validate email
        String email = emailField.getText().trim();
        if (email.isEmpty()) {
            showValidationError("Email is required");
            emailField.requestFocus();
            return false;
        }
        
        if (!EMAIL_PATTERN.matcher(email).matches()) {
            showValidationError("Please enter a valid email address");
            emailField.requestFocus();
            return false;
        }
        
        // Validate phone number
        if (phoneField.getText().trim().isEmpty()) {
            showValidationError("Phone Number is required");
            phoneField.requestFocus();
            return false;
        }
        
        // Validate address
        if (addressArea.getText().trim().isEmpty()) {
            showValidationError("Address is required");
            addressArea.requestFocus();
            return false;
        }
        
        return true;
    }
    
    private void showValidationError(String message) {
        JOptionPane.showMessageDialog(this, 
            message, 
            "Validation Error", 
            JOptionPane.WARNING_MESSAGE);
    }
    
    private void setupResponsiveSize() {
        // Apply responsive sizing using UIUtils for profile forms
        UIUtils.makeProfileFormResponsive(this);
    }
}
