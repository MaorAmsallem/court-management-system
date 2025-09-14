package view.admin;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.text.SimpleDateFormat;
import java.util.Date;

import control.Court;
import model.Judge;
import view.common.UIConstants;
import view.common.UIUtils;

/**
 * Frame for editing existing judges.
 */
public class EditJudgeFrame extends JInternalFrame {
    private static final long serialVersionUID = 1L;

    private final Court court = Court.getInstance();
    private final Judge originalJudge;
    private final StaffListFrame parentFrame;
    private final SimpleDateFormat dateFormat = new SimpleDateFormat("dd/MM/yyyy");
    
    // Form fields
    private JTextField idField, firstNameField, lastNameField, addressField, phoneField, emailField;
    private JTextField licenseField;  // Removed salary and experience fields
    private JFormattedTextField birthdateField;
    // Removed gender and specialization combo boxes - they should not be editable
    
    // Buttons
    private JButton saveButton, cancelButton;

    public EditJudgeFrame(Judge judge, StaffListFrame parentFrame) {
        super("Edit Judge - " + judge.getFirstName() + " " + judge.getLastName(), true, true, true, true);
        this.originalJudge = judge;
        this.parentFrame = parentFrame;
        
        // Block editing of admin user
        if (judge.getId() == 123456789) {
            JOptionPane.showMessageDialog(this,
                "Cannot edit administrative user. This account is reserved for system administration.",
                "Edit Restricted",
                JOptionPane.WARNING_MESSAGE);
            dispose();
            return;
        }
        
        setBorder(BorderFactory.createLineBorder(UIConstants.NAVY_BLUE, 2));
        getContentPane().setBackground(UIConstants.LIGHT_BACKGROUND);
        setLayout(new BorderLayout(12, 12));
        ((JComponent) getContentPane()).setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));

        initializeComponents();
        layoutComponents();
        populateFields();
        setupEventHandlers();
    }

    private void initializeComponents() {
        // Personal information fields
        idField = new JTextField(15);
        idField.setEditable(false); // ID cannot be changed
        idField.setBackground(UIConstants.LIGHT_BACKGROUND.darker());
        
        firstNameField = new JTextField(15);
        lastNameField = new JTextField(15);
        birthdateField = new JFormattedTextField(dateFormat);
        birthdateField.setColumns(15);
        addressField = new JTextField(20);
        phoneField = new JTextField(15);
        emailField = new JTextField(20);
        
        // Professional information fields - only license field is editable
        licenseField = new JTextField(15);
        
        // Style all fields
        for (JTextField field : new JTextField[]{firstNameField, lastNameField, addressField, 
                                                phoneField, emailField, licenseField}) {  // Removed salary and experience fields
            field.setFont(UIConstants.DEFAULT_FONT);
        }
        
        birthdateField.setFont(UIConstants.DEFAULT_FONT);
        
        // Buttons
        saveButton = UIUtils.createPrimaryButton("Save Changes");
        cancelButton = new JButton("Cancel");
        cancelButton.setFont(UIConstants.DEFAULT_FONT);
    }

    private void layoutComponents() {
        // Header
        add(buildHeader(), BorderLayout.NORTH);
        
        // Form
        add(buildForm(), BorderLayout.CENTER);
        
        // Buttons
        add(buildButtonPanel(), BorderLayout.SOUTH);
    }

    private JComponent buildHeader() {
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(UIConstants.NAVY_BLUE);
        header.setBorder(BorderFactory.createEmptyBorder(12, 16, 12, 16));
        
        JLabel title = new JLabel("Edit Judge Information");
        title.setForeground(Color.WHITE);
        title.setFont(UIConstants.TITLE_FONT);
        
        JLabel subtitle = new JLabel("ID: " + originalJudge.getId() + " (Read-only)");
        subtitle.setForeground(Color.WHITE);
        subtitle.setFont(UIConstants.DEFAULT_FONT);
        
        header.add(title, BorderLayout.NORTH);
        header.add(subtitle, BorderLayout.SOUTH);
        
        return header;
    }

    private JComponent buildForm() {
        JPanel form = new JPanel(new GridBagLayout());
        form.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 8, 8, 8);
        
        int row = 0;
        
        // Personal Information Section
        addSectionHeader(form, gbc, row++, "Personal Information");
        addFormField(form, gbc, row++, "Judge ID:", idField, false);
        addFormField(form, gbc, row++, "First Name:", firstNameField, true);
        addFormField(form, gbc, row++, "Last Name:", lastNameField, true);
        addFormField(form, gbc, row++, "Birth Date (dd/MM/yyyy):", birthdateField, true);
        
        // Display gender as read-only info
        JLabel genderDisplay = new JLabel(originalJudge.getGender().toString());
        genderDisplay.setFont(UIConstants.DEFAULT_FONT);
        addFormField(form, gbc, row++, "Gender:", genderDisplay, false);
        
        addFormField(form, gbc, row++, "Address:", addressField, true);
        addFormField(form, gbc, row++, "Phone:", phoneField, true);
        addFormField(form, gbc, row++, "Email:", emailField, true);
        
        // Professional Information Section
        addSectionHeader(form, gbc, row++, "Professional Information");
        
        // Display specialization as read-only info
        JLabel specializationDisplay = new JLabel(originalJudge.getSpecialization().toString());
        specializationDisplay.setFont(UIConstants.DEFAULT_FONT);
        addFormField(form, gbc, row++, "Specialization:", specializationDisplay, false);
        
        addFormField(form, gbc, row++, "License Number:", licenseField, true);
        
        // Display salary as read-only info
        JLabel salaryDisplay = new JLabel(String.valueOf(originalJudge.getSalary()));
        salaryDisplay.setFont(UIConstants.DEFAULT_FONT);
        addFormField(form, gbc, row++, "Salary:", salaryDisplay, false);
        
        // Display experience as read-only info
        JLabel experienceDisplay = new JLabel(String.valueOf(originalJudge.getExperienceYear()));
        experienceDisplay.setFont(UIConstants.DEFAULT_FONT);
        addFormField(form, gbc, row++, "Experience (years):", experienceDisplay, false);
        
        return new JScrollPane(form);
    }

    private void addSectionHeader(JPanel form, GridBagConstraints gbc, int row, String title) {
        gbc.gridx = 0; gbc.gridy = row;
        gbc.gridwidth = 2;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        
        JLabel header = new JLabel(title);
        header.setFont(UIConstants.DEFAULT_BOLD_FONT);
        header.setForeground(UIConstants.NAVY_BLUE);
        header.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(0, 0, 1, 0, UIConstants.NAVY_BLUE),
            BorderFactory.createEmptyBorder(5, 0, 10, 0)
        ));
        
        form.add(header, gbc);
        gbc.gridwidth = 1; // Reset
    }

    private void addFormField(JPanel form, GridBagConstraints gbc, int row, String label, 
                             JComponent field, boolean required) {
        // Label
        gbc.gridx = 0; gbc.gridy = row;
        gbc.anchor = GridBagConstraints.EAST;
        gbc.fill = GridBagConstraints.NONE;
        
        JLabel jLabel = new JLabel(label + (required ? " *" : ""));
        jLabel.setFont(UIConstants.DEFAULT_FONT);
        if (required) {
            jLabel.setForeground(UIConstants.NAVY_BLUE);
        }
        form.add(jLabel, gbc);
        
        // Field
        gbc.gridx = 1;
        gbc.anchor = GridBagConstraints.WEST;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;
        
        form.add(field, gbc);
        gbc.weightx = 0; // Reset
    }

    private JComponent buildButtonPanel() {
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 10));
        buttonPanel.setOpaque(false);
        buttonPanel.add(cancelButton);
        buttonPanel.add(saveButton);
        return buttonPanel;
    }

    private void populateFields() {
        idField.setText(String.valueOf(originalJudge.getId()));
        firstNameField.setText(originalJudge.getFirstName());
        lastNameField.setText(originalJudge.getLastName());
        
        if (originalJudge.getBirthdate() != null) {
            birthdateField.setValue(originalJudge.getBirthdate());
        }
        
        addressField.setText(originalJudge.getAddress());
        phoneField.setText(originalJudge.getPhoneNumber());
        emailField.setText(originalJudge.getEmail());
        licenseField.setText(String.valueOf(originalJudge.getLicenseNumber()));
        
        // Note: Gender, specialization, salary, and experience are now displayed as read-only labels
    }

    private void setupEventHandlers() {
        saveButton.addActionListener(new SaveAction());
        cancelButton.addActionListener(e -> dispose());
    }

    private class SaveAction implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            if (validateAndSave()) {
                dispose();
            }
        }
    }

    private boolean validateAndSave() {
        try {
            // Validate required fields
            if (firstNameField.getText().trim().isEmpty()) {
                showError("First name is required", firstNameField);
                return false;
            }
            
            if (lastNameField.getText().trim().isEmpty()) {
                showError("Last name is required", lastNameField);
                return false;
            }
            
            // Validate birthdate
            Date birthdate = null;
            try {
                if (birthdateField.getValue() != null) {
                    birthdate = (Date) birthdateField.getValue();
                }
            } catch (Exception ex) {
                showError("Invalid birth date format. Use dd/MM/yyyy", birthdateField);
                return false;
            }
            
            // Validate license number
            int licenseNumber;
            try {
                licenseNumber = Integer.parseInt(licenseField.getText().trim());
                if (licenseNumber <= 0) {
                    throw new NumberFormatException();
                }
            } catch (NumberFormatException ex) {
                showError("License number must be a positive integer", licenseField);
                return false;
            }
            
            // Check for duplicate license number (if changed)
            if (licenseNumber != originalJudge.getLicenseNumber()) {
                for (Judge judge : court.getSelectableJudges().values()) {
                    if (judge != originalJudge && judge.getLicenseNumber() == licenseNumber) {
                        showError("License number already exists", licenseField);
                        return false;
                    }
                }
            }
            
            // Update only editable judge fields - sensitive fields are now read-only
            originalJudge.setFirstName(firstNameField.getText().trim());
            originalJudge.setLastName(lastNameField.getText().trim());
            originalJudge.setBirthdate(birthdate);
            originalJudge.setAddress(addressField.getText().trim());
            originalJudge.setPhoneNumber(phoneField.getText().trim());
            originalJudge.setEmail(emailField.getText().trim());
            originalJudge.setLicenseNumber(licenseNumber);
            
            // Note: Gender, specialization, salary, and experience are no longer editable
            
            // Save to file
            court.saveToFile();
            
            // Refresh parent frame
            if (parentFrame != null) {
                parentFrame.refreshData();
            }
            
            JOptionPane.showMessageDialog(this,
                "Judge information updated successfully!",
                "Success",
                JOptionPane.INFORMATION_MESSAGE);
                
            return true;
            
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this,
                "Error saving judge information: " + ex.getMessage(),
                "Error",
                JOptionPane.ERROR_MESSAGE);
            return false;
        }
    }

    private void showError(String message, JComponent field) {
        JOptionPane.showMessageDialog(this, message, "Validation Error", JOptionPane.ERROR_MESSAGE);
        if (field != null) {
            field.requestFocus();
        }
    }

    public void refreshData() {
        // Method for external refresh calls
        populateFields();
    }

    @Override
    public void addNotify() {
        super.addNotify();
        SwingUtilities.invokeLater(() -> {
            Container parent = getParent();
            if (parent != null) {
                Dimension p = parent.getSize();
                int w = Math.min(600, (int) (p.width * 0.7));
                int h = Math.min(700, (int) (p.height * 0.8));
                setSize(w, h);
                setLocation((p.width - w) / 2, (p.height - h) / 2);
            }
        });
    }
}
