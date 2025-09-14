package view.admin;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.text.SimpleDateFormat;
import java.util.Date;

import control.Court;
import enums.Gender;
import enums.Specialization;
import exceptions.NegativeSalaryException;
import model.Lawyer;
import view.common.UIConstants;
import view.common.UIUtils;

/**
 * Frame for editing existing lawyers.
 */
public class EditLawyerFrame extends JInternalFrame {
    private static final long serialVersionUID = 1L;

    private final Court court = Court.getInstance();
    private final Lawyer originalLawyer;
    private final StaffListFrame parentFrame;
    private final SimpleDateFormat dateFormat = new SimpleDateFormat("dd/MM/yyyy");
    
    // Form fields
    private JTextField idField, firstNameField, lastNameField, addressField, phoneField, emailField;
    private JTextField licenseField, salaryField;
    private JFormattedTextField birthdateField;
    private JComboBox<Gender> genderCombo;
    private JComboBox<Specialization> specializationCombo;
    
    // Buttons
    private JButton saveButton, cancelButton;

    public EditLawyerFrame(Lawyer lawyer, StaffListFrame parentFrame) {
        super("Edit Lawyer - " + lawyer.getFirstName() + " " + lawyer.getLastName(), true, true, true, true);
        this.originalLawyer = lawyer;
        this.parentFrame = parentFrame;
        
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
        
        genderCombo = new JComboBox<>(Gender.values());
        
        // Professional information fields
        specializationCombo = new JComboBox<>(Specialization.values());
        licenseField = new JTextField(15);
        salaryField = new JTextField(15);
        
        // Style all fields
        for (JTextField field : new JTextField[]{firstNameField, lastNameField, addressField, 
                                                phoneField, emailField, licenseField, salaryField}) {
            field.setFont(UIConstants.DEFAULT_FONT);
        }
        
        birthdateField.setFont(UIConstants.DEFAULT_FONT);
        genderCombo.setFont(UIConstants.DEFAULT_FONT);
        specializationCombo.setFont(UIConstants.DEFAULT_FONT);
        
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
        
        JLabel title = new JLabel("Edit Lawyer Information");
        title.setForeground(Color.WHITE);
        title.setFont(UIConstants.TITLE_FONT);
        
        JLabel subtitle = new JLabel("ID: " + originalLawyer.getId() + " (Read-only)");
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
        addFormField(form, gbc, row++, "Lawyer ID:", idField, false);
        addFormField(form, gbc, row++, "First Name:", firstNameField, true);
        addFormField(form, gbc, row++, "Last Name:", lastNameField, true);
        addFormField(form, gbc, row++, "Birth Date (dd/MM/yyyy):", birthdateField, true);
        addFormField(form, gbc, row++, "Gender:", genderCombo, true);
        addFormField(form, gbc, row++, "Address:", addressField, true);
        addFormField(form, gbc, row++, "Phone:", phoneField, true);
        addFormField(form, gbc, row++, "Email:", emailField, true);
        
        // Professional Information Section
        addSectionHeader(form, gbc, row++, "Professional Information");
        addFormField(form, gbc, row++, "Specialization:", specializationCombo, true);
        addFormField(form, gbc, row++, "License Number:", licenseField, true);
        addFormField(form, gbc, row++, "Salary:", salaryField, true);
        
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
        idField.setText(String.valueOf(originalLawyer.getId()));
        firstNameField.setText(originalLawyer.getFirstName());
        lastNameField.setText(originalLawyer.getLastName());
        
        if (originalLawyer.getBirthdate() != null) {
            birthdateField.setValue(originalLawyer.getBirthdate());
        }
        
        genderCombo.setSelectedItem(originalLawyer.getGender());
        addressField.setText(originalLawyer.getAddress());
        phoneField.setText(originalLawyer.getPhoneNumber());
        emailField.setText(originalLawyer.getEmail());
        specializationCombo.setSelectedItem(originalLawyer.getSpecialization());
        licenseField.setText(String.valueOf(originalLawyer.getLicenseNumber()));
        salaryField.setText(String.valueOf(originalLawyer.getSalary()));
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
            
            // Validate salary
            double salary;
            try {
                salary = Double.parseDouble(salaryField.getText().trim());
                if (salary < 0) {
                    throw new NegativeSalaryException();
                }
            } catch (NumberFormatException ex) {
                showError("Invalid salary format", salaryField);
                return false;
            } catch (NegativeSalaryException ex) {
                showError(ex.getMessage(), salaryField);
                return false;
            }
            
            // Check for duplicate license number (if changed)
            if (licenseNumber != originalLawyer.getLicenseNumber()) {
                for (Lawyer lawyer : court.getAllLawyers().values()) {
                    if (lawyer != originalLawyer && lawyer.getLicenseNumber() == licenseNumber) {
                        showError("License number already exists", licenseField);
                        return false;
                    }
                }
            }
            
            // Update lawyer fields
            originalLawyer.setFirstName(firstNameField.getText().trim());
            originalLawyer.setLastName(lastNameField.getText().trim());
            originalLawyer.setBirthdate(birthdate);
            originalLawyer.setGender((Gender) genderCombo.getSelectedItem());
            originalLawyer.setAddress(addressField.getText().trim());
            originalLawyer.setPhoneNumber(phoneField.getText().trim());
            originalLawyer.setEmail(emailField.getText().trim());
            originalLawyer.setSpecialization((Specialization) specializationCombo.getSelectedItem());
            originalLawyer.setLicenseNumber(licenseNumber);
            originalLawyer.setSalary(salary);
            
            // Save to file
            court.saveToFile();
            
            // Refresh parent frame
            if (parentFrame != null) {
                parentFrame.refreshData();
            }
            
            JOptionPane.showMessageDialog(this,
                "Lawyer information updated successfully!",
                "Success",
                JOptionPane.INFORMATION_MESSAGE);
                
            return true;
            
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this,
                "Error saving lawyer information: " + ex.getMessage(),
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
                int h = Math.min(650, (int) (p.height * 0.8));
                setSize(w, h);
                setLocation((p.width - w) / 2, (p.height - h) / 2);
            }
        });
    }
}
