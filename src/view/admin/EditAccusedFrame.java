package view.admin;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;

import control.Court;
import enums.Gender;
import exceptions.InvalidBirthDateException;
import model.Accused;
import view.common.UIConstants;

/**
 * Internal frame for editing accused person information.
 * Provides responsive form with minimal details following established patterns.
 */
public class EditAccusedFrame extends JInternalFrame {
    private static final long serialVersionUID = 1L;

    // UI Components
    private JLabel idLabel;
    private JTextField firstNameField;
    private JTextField lastNameField;
    private JTextField birthdateField;
    private JTextField addressField;
    private JTextField phoneField;
    private JTextField emailField;
    private JComboBox<Gender> genderCombo;
    private JTextField jobField;
    
    // Buttons
    private JButton saveButton;
    private JButton cancelButton;
    
    // Data
    private Accused accusedToEdit;
    private Object parentFrame;
    private SimpleDateFormat dateFormat = new SimpleDateFormat("dd/MM/yyyy");

    public EditAccusedFrame(Accused accused, Object parentFrame) {
        super("Edit Accused Person", true, true, false, true);
        this.accusedToEdit = accused;
        this.parentFrame = parentFrame;
        
        initializeComponents();
        layoutComponents();
        populateData();
        addEventHandlers();
        
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        makeResponsive();
    }

    private void initializeComponents() {
        // ID label (read-only)
        idLabel = new JLabel();
        idLabel.setFont(idLabel.getFont().deriveFont(Font.BOLD));
        
        // Text fields
        firstNameField = new JTextField(15);
        firstNameField.setFont(UIConstants.DEFAULT_FONT);
        
        lastNameField = new JTextField(15);
        lastNameField.setFont(UIConstants.DEFAULT_FONT);
        
        birthdateField = new JTextField(15);
        birthdateField.setFont(UIConstants.DEFAULT_FONT);
        
        addressField = new JTextField(15);
        addressField.setFont(UIConstants.DEFAULT_FONT);
        
        phoneField = new JTextField(15);
        phoneField.setFont(UIConstants.DEFAULT_FONT);
        
        emailField = new JTextField(15);
        emailField.setFont(UIConstants.DEFAULT_FONT);
        
        jobField = new JTextField(15);
        jobField.setFont(UIConstants.DEFAULT_FONT);
        
        // Gender combo box
        genderCombo = new JComboBox<>(Gender.values());
        genderCombo.setFont(UIConstants.DEFAULT_FONT);
        
        // Buttons
        saveButton = new JButton("Save Changes");
        saveButton.setFont(UIConstants.DEFAULT_FONT);
        saveButton.setBackground(new Color(76, 175, 80));
        saveButton.setForeground(Color.WHITE);
        saveButton.setOpaque(true);
        saveButton.setBorderPainted(false);
        saveButton.setFocusPainted(false);
        
        cancelButton = new JButton("Cancel");
        cancelButton.setFont(UIConstants.DEFAULT_FONT);
        cancelButton.setBackground(new Color(244, 67, 54));
        cancelButton.setForeground(Color.WHITE);
        cancelButton.setOpaque(true);
        cancelButton.setBorderPainted(false);
        cancelButton.setFocusPainted(false);
    }

    private void layoutComponents() {
        setLayout(new BorderLayout());
        
        // Main panel with responsive GridBagLayout
        JPanel mainPanel = new JPanel(new GridBagLayout());
        mainPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        mainPanel.setBackground(UIConstants.LIGHT_BACKGROUND);
        
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 8, 8, 8);
        gbc.anchor = GridBagConstraints.WEST;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        
        // Row 0: ID (read-only)
        gbc.gridx = 0; gbc.gridy = 0; gbc.weightx = 0.0;
        mainPanel.add(new JLabel("ID:"), gbc);
        gbc.gridx = 1; gbc.weightx = 1.0;
        mainPanel.add(idLabel, gbc);
        
        // Row 1: First Name
        gbc.gridx = 0; gbc.gridy = 1; gbc.weightx = 0.0;
        mainPanel.add(new JLabel("First Name:"), gbc);
        gbc.gridx = 1; gbc.weightx = 1.0;
        mainPanel.add(firstNameField, gbc);
        
        // Row 2: Last Name
        gbc.gridx = 0; gbc.gridy = 2; gbc.weightx = 0.0;
        mainPanel.add(new JLabel("Last Name:"), gbc);
        gbc.gridx = 1; gbc.weightx = 1.0;
        mainPanel.add(lastNameField, gbc);
        
        // Row 3: Job
        gbc.gridx = 0; gbc.gridy = 3; gbc.weightx = 0.0;
        mainPanel.add(new JLabel("Job:"), gbc);
        gbc.gridx = 1; gbc.weightx = 1.0;
        mainPanel.add(jobField, gbc);
        
        // Row 4: Gender
        gbc.gridx = 0; gbc.gridy = 4; gbc.weightx = 0.0;
        mainPanel.add(new JLabel("Gender:"), gbc);
        gbc.gridx = 1; gbc.weightx = 1.0;
        mainPanel.add(genderCombo, gbc);
        
        // Row 5: Birthdate
        gbc.gridx = 0; gbc.gridy = 5; gbc.weightx = 0.0;
        mainPanel.add(new JLabel("Birthdate (dd/MM/yyyy):"), gbc);
        gbc.gridx = 1; gbc.weightx = 1.0;
        mainPanel.add(birthdateField, gbc);
        
        // Row 6: Address
        gbc.gridx = 0; gbc.gridy = 6; gbc.weightx = 0.0;
        mainPanel.add(new JLabel("Address:"), gbc);
        gbc.gridx = 1; gbc.weightx = 1.0;
        mainPanel.add(addressField, gbc);
        
        // Row 7: Phone
        gbc.gridx = 0; gbc.gridy = 7; gbc.weightx = 0.0;
        mainPanel.add(new JLabel("Phone:"), gbc);
        gbc.gridx = 1; gbc.weightx = 1.0;
        mainPanel.add(phoneField, gbc);
        
        // Row 8: Email
        gbc.gridx = 0; gbc.gridy = 8; gbc.weightx = 0.0;
        mainPanel.add(new JLabel("Email:"), gbc);
        gbc.gridx = 1; gbc.weightx = 1.0;
        mainPanel.add(emailField, gbc);
        
        // Add scroll pane for responsive design
        JScrollPane scrollPane = new JScrollPane(mainPanel);
        scrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);
        scrollPane.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        scrollPane.setBorder(null);
        add(scrollPane, BorderLayout.CENTER);
        
        // Button panel
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        buttonPanel.setBorder(BorderFactory.createEmptyBorder(10, 20, 20, 20));
        buttonPanel.setBackground(UIConstants.LIGHT_BACKGROUND);
        buttonPanel.add(cancelButton);
        buttonPanel.add(Box.createHorizontalStrut(10));
        buttonPanel.add(saveButton);
        add(buttonPanel, BorderLayout.SOUTH);
    }

    private void populateData() {
        if (accusedToEdit != null) {
            idLabel.setText(String.valueOf(accusedToEdit.getId()));
            firstNameField.setText(accusedToEdit.getFirstName());
            lastNameField.setText(accusedToEdit.getLastName());
            jobField.setText(accusedToEdit.getJob());
            
            if (accusedToEdit.getGender() != null) {
                genderCombo.setSelectedItem(accusedToEdit.getGender());
            }
            
            if (accusedToEdit.getBirthdate() != null) {
                birthdateField.setText(dateFormat.format(accusedToEdit.getBirthdate()));
            }
            
            addressField.setText(accusedToEdit.getAddress());
            phoneField.setText(accusedToEdit.getPhoneNumber());
            emailField.setText(accusedToEdit.getEmail());
        }
    }

    private void addEventHandlers() {
        saveButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                saveChanges();
            }
        });
        
        cancelButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                dispose();
            }
        });
    }

    private void saveChanges() {
        try {
            // Validate and get input values
            String firstName = firstNameField.getText().trim();
            if (firstName.isEmpty()) {
                showError("Please enter first name.");
                return;
            }
            
            String lastName = lastNameField.getText().trim();
            if (lastName.isEmpty()) {
                showError("Please enter last name.");
                return;
            }
            
            String job = jobField.getText().trim();
            if (job.isEmpty()) {
                showError("Please enter job.");
                return;
            }
            
            Gender selectedGender = (Gender) genderCombo.getSelectedItem();
            if (selectedGender == null) {
                showError("Please select gender.");
                return;
            }
            
            String dateText = birthdateField.getText().trim();
            if (dateText.isEmpty()) {
                showError("Please enter birthdate.");
                return;
            }
            
            Date birthdate;
            try {
                birthdate = dateFormat.parse(dateText);
                
                // Validate date is not in the future
                if (birthdate.after(new Date())) {
                    showError("Birthdate cannot be in the future.");
                    return;
                }
            } catch (ParseException ex) {
                showError("Invalid date format. Please use dd/MM/yyyy format.");
                return;
            }
            
            String address = addressField.getText().trim();
            String phone = phoneField.getText().trim();
            String email = emailField.getText().trim();
            
            // Update the accused object
            accusedToEdit.setFirstName(firstName);
            accusedToEdit.setLastName(lastName);
            accusedToEdit.setJob(job);
            accusedToEdit.setGender(selectedGender);
            accusedToEdit.setBirthdate(birthdate);
            accusedToEdit.setAddress(address);
            accusedToEdit.setPhoneNumber(phone);
            accusedToEdit.setEmail(email);
            
            // Save to file
            Court.getInstance().saveToFile();
            
            // Refresh parent frame if possible
            refreshParentFrame();
            
            JOptionPane.showMessageDialog(this,
                "Accused person updated successfully!",
                "Success",
                JOptionPane.INFORMATION_MESSAGE);
            
            dispose();
            
        } catch (InvalidBirthDateException ex) {
            showError("Invalid birthdate: " + ex.getMessage());
        } catch (Exception ex) {
            showError("Error updating accused person: " + ex.getMessage());
            ex.printStackTrace();
        }
    }

    private void refreshParentFrame() {
        try {
            if (parentFrame != null) {
                // Try to call refreshData method if it exists
                java.lang.reflect.Method refreshMethod = parentFrame.getClass().getMethod("refreshData");
                refreshMethod.invoke(parentFrame);
            }
        } catch (Exception e) {
            // Ignore if refresh method doesn't exist
        }
    }

    private void showError(String message) {
        JOptionPane.showMessageDialog(this, message, "Input Error", JOptionPane.ERROR_MESSAGE);
    }

    private void makeResponsive() {
        SwingUtilities.invokeLater(() -> {
            Container parent = getParent();
            if (parent != null) {
                Dimension parentSize = parent.getSize();
                int width = (int) (parentSize.width * 0.6);
                int height = (int) (parentSize.height * 0.7);
                setSize(Math.max(500, width), Math.max(400, height));
                setLocation((parentSize.width - getWidth()) / 2, 
                           (parentSize.height - getHeight()) / 2);
            } else {
                setSize(600, 500);
            }
        });
    }
}
