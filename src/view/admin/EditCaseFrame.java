package view.admin;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Map;

import control.Court;
import enums.*;
import model.*;

public class EditCaseFrame extends JInternalFrame {
    private static final long serialVersionUID = 1L;

    // UI Components
    private JLabel codeLabel;
    private JComboBox<Accused> accusedCombo;
    private JTextField openDateField;
    private JComboBox<Status> statusCombo;
    private JComboBox<Specialization> typeCombo;
    private JComboBox<Lawyer> lawyerCombo;
    private JComboBox<Judge> judgeCombo;
    
    // Buttons
    private JButton saveButton;
    private JButton cancelButton;
    
    // Data
    private Case caseToEdit;
    private Object parentFrame;
    private SimpleDateFormat dateFormat = new SimpleDateFormat("dd/MM/yyyy");

    public EditCaseFrame(Case caseObj, Object parentFrame) {
        super("Edit Case", true, true, false, true);
        this.caseToEdit = caseObj;
        this.parentFrame = parentFrame;
        
        initializeComponents();
        layoutComponents();
        populateData();
        addEventHandlers();
        
        pack();
        setMinimumSize(new Dimension(400, 300));
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
    }

    private void initializeComponents() {
        codeLabel = new JLabel();
        codeLabel.setFont(codeLabel.getFont().deriveFont(Font.BOLD));
        
        // Initialize combo boxes with data
        accusedCombo = new JComboBox<>();
        accusedCombo.setRenderer(new AccusedRenderer());
        populateAccusedCombo();
        
        openDateField = new JTextField(10);
        
        statusCombo = new JComboBox<>(Status.values());
        typeCombo = new JComboBox<>(Specialization.values());
        
        lawyerCombo = new JComboBox<>();
        lawyerCombo.setRenderer(new LawyerRenderer());
        populateLawyerCombo();
        
        judgeCombo = new JComboBox<>();
        judgeCombo.setRenderer(new JudgeRenderer());
        populateJudgeCombo();
        
        saveButton = new JButton("Save Changes");
        cancelButton = new JButton("Cancel");
        
        // Style buttons
        saveButton.setBackground(new Color(76, 175, 80));
        saveButton.setForeground(Color.WHITE);
        saveButton.setFocusPainted(false);
        
        cancelButton.setBackground(new Color(244, 67, 54));
        cancelButton.setForeground(Color.WHITE);
        cancelButton.setFocusPainted(false);
    }

    private void populateAccusedCombo() {
        accusedCombo.removeAllItems();
        accusedCombo.addItem(null); // Allow null selection
        
        Map<Integer, Accused> allAccused = Court.getInstance().getAllAccused();
        for (Accused accused : allAccused.values()) {
            if (accused != null) {
                accusedCombo.addItem(accused);
            }
        }
    }

    private void populateLawyerCombo() {
        lawyerCombo.removeAllItems();
        lawyerCombo.addItem(null); // Allow null selection
        
        Map<Integer, Lawyer> allLawyers = Court.getInstance().getAllLawyers();
        for (Lawyer lawyer : allLawyers.values()) {
            if (lawyer != null) {
                lawyerCombo.addItem(lawyer);
            }
        }
    }

    private void populateJudgeCombo() {
        judgeCombo.removeAllItems();
        judgeCombo.addItem(null); // Allow null selection
        
        Map<Integer, Judge> allJudges = Court.getInstance().getAllJudges();
        for (Judge judge : allJudges.values()) {
            if (judge != null) {
                judgeCombo.addItem(judge);
            }
        }
    }

    private void layoutComponents() {
        setLayout(new BorderLayout());
        
        // Main panel with proper scrolling support
        JPanel mainPanel = new JPanel(new GridBagLayout());
        mainPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.anchor = GridBagConstraints.WEST;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;
        
        // Case Code (read-only)
        gbc.gridx = 0; gbc.gridy = 0; gbc.weightx = 0.0; gbc.fill = GridBagConstraints.NONE;
        mainPanel.add(new JLabel("Case Code:"), gbc);
        gbc.gridx = 1; gbc.weightx = 1.0; gbc.fill = GridBagConstraints.HORIZONTAL;
        mainPanel.add(codeLabel, gbc);
        
        // Accused
        gbc.gridx = 0; gbc.gridy = 1; gbc.weightx = 0.0; gbc.fill = GridBagConstraints.NONE;
        mainPanel.add(new JLabel("Accused:"), gbc);
        gbc.gridx = 1; gbc.weightx = 1.0; gbc.fill = GridBagConstraints.HORIZONTAL;
        mainPanel.add(accusedCombo, gbc);
        
        // Open Date
        gbc.gridx = 0; gbc.gridy = 2; gbc.weightx = 0.0; gbc.fill = GridBagConstraints.NONE;
        mainPanel.add(new JLabel("Open Date (dd/MM/yyyy):"), gbc);
        gbc.gridx = 1; gbc.weightx = 1.0; gbc.fill = GridBagConstraints.HORIZONTAL;
        mainPanel.add(openDateField, gbc);
        
        // Status
        gbc.gridx = 0; gbc.gridy = 3; gbc.weightx = 0.0; gbc.fill = GridBagConstraints.NONE;
        mainPanel.add(new JLabel("Status:"), gbc);
        gbc.gridx = 1; gbc.weightx = 1.0; gbc.fill = GridBagConstraints.HORIZONTAL;
        mainPanel.add(statusCombo, gbc);
        
        // Type
        gbc.gridx = 0; gbc.gridy = 4; gbc.weightx = 0.0; gbc.fill = GridBagConstraints.NONE;
        mainPanel.add(new JLabel("Case Type:"), gbc);
        gbc.gridx = 1; gbc.weightx = 1.0; gbc.fill = GridBagConstraints.HORIZONTAL;
        mainPanel.add(typeCombo, gbc);
        
        // Lawyer
        gbc.gridx = 0; gbc.gridy = 5; gbc.weightx = 0.0; gbc.fill = GridBagConstraints.NONE;
        mainPanel.add(new JLabel("Lawyer:"), gbc);
        gbc.gridx = 1; gbc.weightx = 1.0; gbc.fill = GridBagConstraints.HORIZONTAL;
        mainPanel.add(lawyerCombo, gbc);
        
        // Judge
        gbc.gridx = 0; gbc.gridy = 6; gbc.weightx = 0.0; gbc.fill = GridBagConstraints.NONE;
        mainPanel.add(new JLabel("Judge:"), gbc);
        gbc.gridx = 1; gbc.weightx = 1.0; gbc.fill = GridBagConstraints.HORIZONTAL;
        mainPanel.add(judgeCombo, gbc);
        
        // Add scroll pane for responsive design
        JScrollPane scrollPane = new JScrollPane(mainPanel);
        scrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);
        scrollPane.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        scrollPane.setBorder(null);
        add(scrollPane, BorderLayout.CENTER);
        
        // Button panel
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        buttonPanel.setBorder(BorderFactory.createEmptyBorder(5, 10, 10, 10));
        buttonPanel.add(cancelButton);
        buttonPanel.add(saveButton);
        add(buttonPanel, BorderLayout.SOUTH);
    }

    private void populateData() {
        if (caseToEdit != null) {
            codeLabel.setText(caseToEdit.getCode());
            
            // Set accused
            if (caseToEdit.getAccused() != null) {
                accusedCombo.setSelectedItem(caseToEdit.getAccused());
            }
            
            // Set open date
            if (caseToEdit.getOpenDate() != null) {
                openDateField.setText(dateFormat.format(caseToEdit.getOpenDate()));
            }
            
            // Set status
            if (caseToEdit.getCaseStatus() != null) {
                statusCombo.setSelectedItem(caseToEdit.getCaseStatus());
            }
            
            // Set type
            if (caseToEdit.getCaseType() != null) {
                typeCombo.setSelectedItem(caseToEdit.getCaseType());
            }
            
            // Set lawyer
            if (caseToEdit.getLawyer() != null) {
                lawyerCombo.setSelectedItem(caseToEdit.getLawyer());
            }
            
            // Set judge (find which judge has this case)
            Judge assignedJudge = findJudgeForCase(caseToEdit);
            if (assignedJudge != null) {
                judgeCombo.setSelectedItem(assignedJudge);
            }
        }
    }

    /**
     * Finds which judge is assigned to the given case by searching through all judges.
     */
    private Judge findJudgeForCase(Case caseObj) {
        if (caseObj == null) return null;
        
        Map<Integer, Judge> allJudges = Court.getInstance().getAllJudges();
        for (Judge judge : allJudges.values()) {
            if (judge != null) {
                // Check both active cases and presided cases
                if (judge.getCasesHandled().contains(caseObj) || 
                    judge.getCasesPresided().contains(caseObj)) {
                    return judge;
                }
            }
        }
        return null;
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
            Accused selectedAccused = (Accused) accusedCombo.getSelectedItem();
            if (selectedAccused == null) {
                showError("Please select an accused person.");
                return;
            }
            
            String dateText = openDateField.getText().trim();
            if (dateText.isEmpty()) {
                showError("Please enter the open date.");
                return;
            }
            
            Date openDate;
            try {
                openDate = dateFormat.parse(dateText);
                
                // Validate date is not in the future
                if (openDate.after(new Date())) {
                    showError("Open date cannot be in the future.");
                    return;
                }
            } catch (ParseException ex) {
                showError("Invalid date format. Please use dd/MM/yyyy format.");
                return;
            }
            
            Status selectedStatus = (Status) statusCombo.getSelectedItem();
            if (selectedStatus == null) {
                showError("Please select a status.");
                return;
            }
            
            Specialization selectedType = (Specialization) typeCombo.getSelectedItem();
            if (selectedType == null) {
                showError("Please select a case type.");
                return;
            }
            
            Lawyer selectedLawyer = (Lawyer) lawyerCombo.getSelectedItem();
            if (selectedLawyer == null) {
                showError("Please select a lawyer.");
                return;
            }
            
            Judge selectedJudge = (Judge) judgeCombo.getSelectedItem();
            if (selectedJudge == null) {
                showError("Please select a judge.");
                return;
            }
            
            // Update the case object
            caseToEdit.setAccused(selectedAccused);
            caseToEdit.setOpenDate(openDate);
            
            // Validate status change before applying
            try {
                caseToEdit.setCaseStatus(selectedStatus);
            } catch (IllegalStateException ex) {
                showError("Cannot set case status: " + ex.getMessage());
                return;
            }
            
            caseToEdit.setCaseType(selectedType);
            caseToEdit.setLawyer(selectedLawyer);
            
            // Handle judge assignment changes
            Judge currentJudge = findJudgeForCase(caseToEdit);
            if (currentJudge != selectedJudge) {
                // Make sure we're working with the master case reference
                Case masterCase = Court.getInstance().getAllCases().get(caseToEdit.getCode());
                if (masterCase != null) {
                    caseToEdit = masterCase; // Use the master reference
                }
                
                // Remove case from old judge if exists
                if (currentJudge != null) {
                    currentJudge.removeCase(caseToEdit);
                }
                // Add case to new judge
                if (selectedJudge != null) {
                    selectedJudge.addCase(caseToEdit);
                }
            }
            
            // Save to file
            Court.getInstance().saveToFile();
            
            // Refresh parent frame if possible
            refreshParentFrame();
            
            JOptionPane.showMessageDialog(this,
                "Case updated successfully!",
                "Success",
                JOptionPane.INFORMATION_MESSAGE);
            
            dispose();
            
        } catch (Exception ex) {
            showError("Error updating case: " + ex.getMessage());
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

    /**
     * Custom renderer for Accused combo box to display only the name.
     */
    private static class AccusedRenderer extends DefaultListCellRenderer {
        @Override
        public Component getListCellRendererComponent(JList<?> list, Object value, int index, boolean isSelected, boolean cellHasFocus) {
            super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
            if (value instanceof Accused) {
                Accused accused = (Accused) value;
                setText(accused.getFirstName() + " " + accused.getLastName());
            } else if (value == null) {
                setText("No Accused Selected");
            }
            return this;
        }
    }

    /**
     * Custom renderer for Lawyer combo box to display only the name.
     */
    private static class LawyerRenderer extends DefaultListCellRenderer {
        @Override
        public Component getListCellRendererComponent(JList<?> list, Object value, int index, boolean isSelected, boolean cellHasFocus) {
            super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
            if (value instanceof Lawyer) {
                Lawyer lawyer = (Lawyer) value;
                setText(lawyer.getFirstName() + " " + lawyer.getLastName());
            } else if (value == null) {
                setText("No Lawyer Selected");
            }
            return this;
        }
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
                setText(judge.getFirstName() + " " + judge.getLastName() + 
                       " (" + judge.getSpecialization() + ")");
            } else if (value == null) {
                setText("No Judge Selected");
            }
            return this;
        }
    }
}
