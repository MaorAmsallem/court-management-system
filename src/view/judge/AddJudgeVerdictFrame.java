package view.judge;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;

import control.Court;
import enums.Status;
import model.*;
import view.common.UIConstants;

/**
 * Internal frame for adding a verdict to a case by a judge.
 * Automatically updates the case status to "finished" when verdict is added.
 */
public class AddJudgeVerdictFrame extends JInternalFrame {
    private static final long serialVersionUID = 1L;

    // UI Components
    private JLabel caseLabel;
    private JLabel judgeLabel;
    private JTextArea summaryArea;
    private JTextField issuedDateField;
    
    // Buttons
    private JButton saveButton;
    private JButton cancelButton;
    
    // Data
    private Case targetCase;
    private Judge currentJudge;
    private Object parentFrame;
    private SimpleDateFormat dateFormat = new SimpleDateFormat("dd/MM/yyyy");

    public AddJudgeVerdictFrame(Case caseObj, Judge judge, Object parentFrame) {
        super("Add Verdict", true, true, false, true);
        this.targetCase = caseObj;
        this.currentJudge = judge;
        this.parentFrame = parentFrame;
        
        initializeComponents();
        layoutComponents();
        populateData();
        addEventHandlers();
        
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        makeResponsive();
    }

    private void initializeComponents() {
        // Case and judge labels (read-only displays)
        caseLabel = new JLabel();
        caseLabel.setFont(caseLabel.getFont().deriveFont(Font.BOLD));
        
        judgeLabel = new JLabel();
        judgeLabel.setFont(judgeLabel.getFont().deriveFont(Font.BOLD));
        
        // Verdict summary text area
        summaryArea = new JTextArea(6, 30);
        summaryArea.setFont(UIConstants.DEFAULT_FONT);
        summaryArea.setLineWrap(true);
        summaryArea.setWrapStyleWord(true);
        summaryArea.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLoweredBevelBorder(),
            BorderFactory.createEmptyBorder(5, 5, 5, 5)
        ));
        
        // Issued date field
        issuedDateField = new JTextField(15);
        issuedDateField.setFont(UIConstants.DEFAULT_FONT);
        // Pre-populate with today's date
        issuedDateField.setText(dateFormat.format(new Date()));
        
        // Buttons
        saveButton = new JButton("Add Verdict");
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
        
        // Row 0: Case Information
        gbc.gridx = 0; gbc.gridy = 0; gbc.weightx = 0.0;
        mainPanel.add(new JLabel("Case:"), gbc);
        gbc.gridx = 1; gbc.weightx = 1.0;
        mainPanel.add(caseLabel, gbc);
        
        // Row 1: Judge Information
        gbc.gridx = 0; gbc.gridy = 1; gbc.weightx = 0.0;
        mainPanel.add(new JLabel("Judge:"), gbc);
        gbc.gridx = 1; gbc.weightx = 1.0;
        mainPanel.add(judgeLabel, gbc);
        
        // Row 2: Issue Date
        gbc.gridx = 0; gbc.gridy = 2; gbc.weightx = 0.0;
        mainPanel.add(new JLabel("Issue Date (dd/MM/yyyy):"), gbc);
        gbc.gridx = 1; gbc.weightx = 1.0;
        mainPanel.add(issuedDateField, gbc);
        
        // Row 3: Verdict Summary
        gbc.gridx = 0; gbc.gridy = 3; gbc.weightx = 0.0; gbc.anchor = GridBagConstraints.NORTHWEST;
        mainPanel.add(new JLabel("Verdict Summary:"), gbc);
        gbc.gridx = 1; gbc.weightx = 1.0; gbc.fill = GridBagConstraints.BOTH; gbc.weighty = 1.0;
        JScrollPane summaryScrollPane = new JScrollPane(summaryArea);
        summaryScrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);
        summaryScrollPane.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        mainPanel.add(summaryScrollPane, gbc);
        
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
        if (targetCase != null) {
            String caseInfo = String.format("Case %s - %s", 
                targetCase.getCode(),
                targetCase.getAccused() != null ? 
                    (targetCase.getAccused().getFirstName() + " " + targetCase.getAccused().getLastName()) : 
                    "Unknown Accused");
            caseLabel.setText(caseInfo);
        }
        
        if (currentJudge != null) {
            judgeLabel.setText(currentJudge.getFirstName() + " " + currentJudge.getLastName());
        }
    }

    private void addEventHandlers() {
        saveButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                saveVerdict();
            }
        });
        
        cancelButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                dispose();
            }
        });
    }

    private void saveVerdict() {
        try {
            // Validate input
            String summaryText = summaryArea.getText().trim();
            if (summaryText.isEmpty()) {
                showError("Please enter a verdict summary.");
                return;
            }
            
            String dateText = issuedDateField.getText().trim();
            if (dateText.isEmpty()) {
                showError("Please enter the issue date.");
                return;
            }
            
            Date issuedDate;
            try {
                issuedDate = dateFormat.parse(dateText);
                
                // Validate date is not in the future
                if (issuedDate.after(new Date())) {
                    showError("Issue date cannot be in the future.");
                    return;
                }
                
                // Validate date is not before case open date
                if (targetCase.getOpenDate() != null && issuedDate.before(targetCase.getOpenDate())) {
                    showError("Issue date cannot be before the case open date (" + 
                             dateFormat.format(targetCase.getOpenDate()) + ").");
                    return;
                }
            } catch (ParseException ex) {
                showError("Invalid date format. Please use dd/MM/yyyy format.");
                return;
            }
            
            // Ensure we're working with the master case reference
            Case masterCase = Court.getInstance().getAllCases().get(targetCase.getCode());
            if (masterCase != null) {
                targetCase = masterCase; // Use the master reference
            }
            
            // Create the verdict
            Verdict verdict = new Verdict(summaryText, issuedDate, currentJudge, targetCase);
            
            // Add verdict to court
            boolean added = Court.getInstance().addVerdict(verdict);
            
            if (added) {
                // Update the case with the verdict and change status to finished
                targetCase.setVerdict(verdict);
                targetCase.setCaseStatus(Status.finished); // Business logic requirement
                
                // Save to file
                Court.getInstance().saveToFile();
                
                // Refresh parent frame if possible
                refreshParentFrame();
                
                JOptionPane.showMessageDialog(this,
                    "Verdict added successfully!\nCase status updated to 'Finished'.",
                    "Success",
                    JOptionPane.INFORMATION_MESSAGE);
                
                dispose();
            } else {
                showError("Failed to add verdict. The verdict might already exist.");
            }
            
        } catch (Exception ex) {
            showError("Error adding verdict: " + ex.getMessage());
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
