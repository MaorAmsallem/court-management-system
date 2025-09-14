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
import exceptions.PersonAlreadyExistException;
import model.Accused;
import view.common.UIConstants;
import view.common.UIUtils;

/**
 * Internal frame for adding new accused persons.
 * Provides form fields for accused information with validation.
 */
public class AddAccusedFrame extends JInternalFrame {
    private static final long serialVersionUID = 1L;

    private final Court court = Court.getInstance();
    private final SimpleDateFormat dateFormat = new SimpleDateFormat("dd/MM/yyyy");

    // Form fields
    private JTextField idField;
    private JTextField firstNameField;
    private JTextField lastNameField;
    private JTextField birthdateField;
    private JTextField addressField;
    private JTextField phoneField;
    private JTextField emailField;
    private JComboBox<Gender> genderCombo;
    private JTextField jobField;

    // Buttons
    private JButton addButton;
    private JButton cancelButton;

    public AddAccusedFrame() {
        super("Add New Accused", true, true, true, true); // resizable, closable, maximizable, iconifiable
        
        // Set frame size relative to screen
        Dimension screenSize = Toolkit.getDefaultToolkit().getScreenSize();
        int width = Math.max(600, (int)(screenSize.width * 0.8));
        int height = Math.max(400, (int)(screenSize.height * 0.8));
        setSize(width, height);
        
        setDefaultCloseOperation(JInternalFrame.DISPOSE_ON_CLOSE);
        setFrameIcon(null);
        setBorder(BorderFactory.createLineBorder(UIConstants.NAVY_BLUE, 2));
        getContentPane().setBackground(UIConstants.LIGHT_BACKGROUND);

        initializeAndLayoutComponents();
        setResizable(true);
    }

    private void initializeAndLayoutComponents() {
        // Create main panel with all components
        JPanel mainPanel = new JPanel(new BorderLayout(16, 16));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));
        mainPanel.setBackground(UIConstants.LIGHT_BACKGROUND);

        mainPanel.add(buildHeader(), BorderLayout.NORTH);
        mainPanel.add(buildForm(), BorderLayout.CENTER);
        mainPanel.add(buildButtons(), BorderLayout.SOUTH);

        // Wrap main panel in JScrollPane and set as content pane
        JScrollPane scrollPane = new JScrollPane(mainPanel);
        scrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);
        scrollPane.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        scrollPane.setBorder(null);
        setContentPane(scrollPane);
    }

    private JComponent buildHeader() {
        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);

        JLabel title = new JLabel("Add New Accused");
        title.setFont(UIConstants.TITLE_FONT);
        title.setForeground(UIConstants.NAVY_BLUE);
        header.add(title, BorderLayout.WEST);

        return header;
    }

    private JComponent buildForm() {
        JPanel form = new JPanel(new GridBagLayout());
        form.setOpaque(false);
        form.setBorder(BorderFactory.createTitledBorder(
            BorderFactory.createLineBorder(UIConstants.NAVY_BLUE, 1),
            "Accused Information",
            0, 0,
            UIConstants.DEFAULT_BOLD_FONT,
            UIConstants.NAVY_BLUE
        ));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 8, 8, 8);
        gbc.anchor = GridBagConstraints.WEST;

        // Initialize form fields
        idField = new JTextField(15);
        firstNameField = new JTextField(15);
        lastNameField = new JTextField(15);
        birthdateField = new JTextField(15);
        addressField = new JTextField(15);
        phoneField = new JTextField(15);
        emailField = new JTextField(15);
        genderCombo = new JComboBox<>(Gender.values());
        jobField = new JTextField(15);

        // Set fonts
        Font fieldFont = UIConstants.DEFAULT_FONT;
        idField.setFont(fieldFont);
        firstNameField.setFont(fieldFont);
        lastNameField.setFont(fieldFont);
        birthdateField.setFont(fieldFont);
        addressField.setFont(fieldFont);
        phoneField.setFont(fieldFont);
        emailField.setFont(fieldFont);
        genderCombo.setFont(fieldFont);
        jobField.setFont(fieldFont);

        // Add placeholder text for birthdate
        birthdateField.setToolTipText("Format: dd/MM/yyyy (e.g., 15/03/1990)");

        // Add numeric-only restriction for ID field
        idField.addKeyListener(new java.awt.event.KeyAdapter() {
            @Override
            public void keyTyped(java.awt.event.KeyEvent evt) {
                char c = evt.getKeyChar();
                if (!Character.isDigit(c) && c != java.awt.event.KeyEvent.VK_BACK_SPACE && c != java.awt.event.KeyEvent.VK_DELETE) {
                    evt.consume();
                }
            }
        });

        int row = 0;

        // ID field
        addFormField(form, gbc, row++, "ID *:", idField);

        // First Name field
        addFormField(form, gbc, row++, "First Name *:", firstNameField);

        // Last Name field
        addFormField(form, gbc, row++, "Last Name *:", lastNameField);

        // Birthdate field
        addFormField(form, gbc, row++, "Birthdate *:", birthdateField);

        // Address field
        addFormField(form, gbc, row++, "Address:", addressField);

        // Phone field
        addFormField(form, gbc, row++, "Phone:", phoneField);

        // Email field
        addFormField(form, gbc, row++, "Email:", emailField);

        // Gender field
        addFormField(form, gbc, row++, "Gender *:", genderCombo);

        // Job field
        addFormField(form, gbc, row++, "Job:", jobField);

        return form;
    }

    private void addFormField(JPanel parent, GridBagConstraints gbc, int row, String labelText, JComponent component) {
        // Label
        gbc.gridx = 0;
        gbc.gridy = row;
        gbc.gridwidth = 1;
        gbc.weightx = 0;
        gbc.weighty = 0;
        gbc.fill = GridBagConstraints.NONE;
        gbc.anchor = GridBagConstraints.WEST;
        parent.add(createLabel(labelText), gbc);

        // Component
        gbc.gridx = 1;
        gbc.gridwidth = GridBagConstraints.REMAINDER;
        gbc.weightx = 1.0;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.anchor = GridBagConstraints.WEST;
        parent.add(component, gbc);
    }

    private JLabel createLabel(String text) {
        JLabel label = new JLabel(text);
        label.setFont(UIConstants.DEFAULT_FONT);
        label.setForeground(UIConstants.DARK_TEXT);
        return label;
    }

    private JComponent buildButtons() {
        JPanel buttonPanel = new JPanel(new GridBagLayout());
        buttonPanel.setOpaque(false);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 8, 8, 8);
        gbc.gridwidth = 1;
        gbc.weightx = 0;
        gbc.fill = GridBagConstraints.NONE;
        gbc.anchor = GridBagConstraints.CENTER;

        addButton = UIUtils.createPrimaryButton("Add");
        addButton.addActionListener(new AddButtonListener());

        cancelButton = new JButton("Cancel");
        cancelButton.setFont(UIConstants.DEFAULT_FONT);
        cancelButton.addActionListener(e -> dispose());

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

    private class AddButtonListener implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            try {
                // Validate required fields
                if (idField.getText().trim().isEmpty()) {
                    showError("Please enter an ID.");
                    idField.requestFocus();
                    return;
                }

                if (firstNameField.getText().trim().isEmpty()) {
                    showError("Please enter a first name.");
                    firstNameField.requestFocus();
                    return;
                }

                if (lastNameField.getText().trim().isEmpty()) {
                    showError("Please enter a last name.");
                    lastNameField.requestFocus();
                    return;
                }

                if (birthdateField.getText().trim().isEmpty()) {
                    showError("Please enter a birthdate.");
                    birthdateField.requestFocus();
                    return;
                }

                // Parse and validate data
                int id;
                try {
                    id = Integer.parseInt(idField.getText().trim());
                    if (id <= 0) {
                        showError("ID must be a positive number.");
                        idField.requestFocus();
                        return;
                    }
                } catch (NumberFormatException ex) {
                    showError("Invalid ID format. Please enter a valid number.");
                    idField.requestFocus();
                    return;
                }

                String firstName = firstNameField.getText().trim();
                String lastName = lastNameField.getText().trim();

                Date birthdate;
                try {
                    birthdate = dateFormat.parse(birthdateField.getText().trim());
                    
                    // Check if birthdate is in the future
                    if (birthdate.after(new Date())) {
                        showError("Birthdate cannot be in the future.");
                        birthdateField.requestFocus();
                        return;
                    }
                } catch (ParseException ex) {
                    showError("Invalid birthdate format. Please use dd/MM/yyyy (e.g., 15/03/1990).");
                    birthdateField.requestFocus();
                    return;
                }

                String address = addressField.getText().trim();
                String phone = phoneField.getText().trim();
                String email = emailField.getText().trim();
                Gender gender = (Gender) genderCombo.getSelectedItem();
                String job = jobField.getText().trim();

                // Use empty string for null fields to avoid null values
                if (address.isEmpty()) address = null;
                if (phone.isEmpty()) phone = null;
                if (email.isEmpty()) email = null;
                if (job.isEmpty()) job = null;

                // Create and add accused
                Accused newAccused = new Accused(id, firstName, lastName, birthdate, 
                                               address, phone, email, gender, job);

                court.addAccused(newAccused);
                JOptionPane.showMessageDialog(AddAccusedFrame.this,
                    "Accused '" + firstName + " " + lastName + "' has been successfully added.",
                    "Success",
                    JOptionPane.INFORMATION_MESSAGE);
                
                // Refresh ManageAccusedsFrame if it's open
                refreshManageAccusedsFrame();
                
                dispose(); // Close dialog

            } catch (PersonAlreadyExistException ex) {
                showError("An accused with this ID already exists. Please use a different ID.");
                idField.requestFocus();
            } catch (InvalidBirthDateException ex) {
                showError("Invalid birthdate: " + ex.getMessage());
                birthdateField.requestFocus();
            } catch (Exception ex) {
                showError("An unexpected error occurred: " + ex.getMessage());
            }
        }
    }

    private void showError(String message) {
        JOptionPane.showMessageDialog(this, message, "Validation Error", JOptionPane.ERROR_MESSAGE);
    }

    private void refreshManageAccusedsFrame() {
        // Find ManageAccusedsFrame in the parent MainFrame and refresh it
        try {
            Container parent = getParent();
            if (parent instanceof JDesktopPane) {
                JDesktopPane desktop = (JDesktopPane) parent;
                JInternalFrame[] frames = desktop.getAllFrames();
                for (JInternalFrame frame : frames) {
                    if (frame instanceof ManageAccusedsFrame) {
                        ((ManageAccusedsFrame) frame).refreshData();
                        break;
                    }
                }
            }
        } catch (Exception e) {
            // If refresh fails, that's okay - user can manually refresh
            System.out.println("Could not auto-refresh ManageAccusedsFrame: " + e.getMessage());
        }
    }
}
