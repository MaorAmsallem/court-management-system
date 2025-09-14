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
import enums.Status;
import model.*;
import view.common.UIConstants;
import view.common.UIUtils;

public class EditVerdictFrame extends JInternalFrame {
    private static final long serialVersionUID = 1L;

    private final Verdict verdictToEdit;
    private final Object parentFrame;
    private final SimpleDateFormat dateFormat = new SimpleDateFormat("dd/MM/yyyy");

    // UI Components
    private JLabel idLabel;
    private JTextArea summaryArea;
    private JTextField dateField;
    private JComboBox<Judge> judgeCombo;
    private JComboBox<Case> caseCombo;
    private JButton saveButton, cancelButton;

    public EditVerdictFrame(Verdict verdict, Object parentFrame) {
        super("Edit Verdict", true, true, false, true);
        this.verdictToEdit = verdict;
        this.parentFrame = parentFrame;
        
        setBorder(BorderFactory.createLineBorder(UIConstants.NAVY_BLUE, 2));
        getContentPane().setBackground(UIConstants.LIGHT_BACKGROUND);
        setLayout(new BorderLayout(10, 10));
        ((JComponent) getContentPane()).setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));
        
        initializeComponents();
        layoutComponents();
        populateData();
        addEventHandlers();
        pack();
        setMinimumSize(new Dimension(450, 400));
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
    }

    private void initializeComponents() {
        idLabel = new JLabel();
        idLabel.setFont(UIConstants.DEFAULT_BOLD_FONT);
        
        summaryArea = new JTextArea(4, 20);
        summaryArea.setLineWrap(true);
        summaryArea.setWrapStyleWord(true);
        summaryArea.setFont(UIConstants.DEFAULT_FONT);
        
        dateField = new JTextField(10);
        
        judgeCombo = new JComboBox<>();
        judgeCombo.setRenderer(new JudgeRenderer());
        
        caseCombo = new JComboBox<>();
        caseCombo.setRenderer(new CaseRenderer());
        
        saveButton = UIUtils.createPrimaryButton("Save Changes");
        cancelButton = new JButton("Cancel");
        cancelButton.setFont(UIConstants.DEFAULT_FONT);
        
        populateCombos();
    }

    private void populateCombos() {
        // Judges
        judgeCombo.removeAllItems();
        Map<Integer, Judge> allJudges = Court.getInstance().getSelectableJudges();
        for (Judge judge : allJudges.values()) {
            if (judge != null) {
                judgeCombo.addItem(judge);
            }
        }
        // Cases
        caseCombo.removeAllItems();
        Map<String, Case> allCases = Court.getInstance().getAllCases();
        for (Case c : allCases.values()) {
            if (c != null) {
                caseCombo.addItem(c);
            }
        }
    }

    private void layoutComponents() {
        JPanel mainPanel = new JPanel(new GridBagLayout());
        mainPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.anchor = GridBagConstraints.WEST;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;

        // Verdict ID (read-only)
        gbc.gridx = 0; gbc.gridy = 0; gbc.weightx = 0.0; gbc.fill = GridBagConstraints.NONE;
        mainPanel.add(new JLabel("Verdict ID:"), gbc);
        gbc.gridx = 1; gbc.weightx = 1.0; gbc.fill = GridBagConstraints.HORIZONTAL;
        mainPanel.add(idLabel, gbc);

        // Summary
        gbc.gridx = 0; gbc.gridy = 1; gbc.weightx = 0.0; gbc.fill = GridBagConstraints.NONE; gbc.anchor = GridBagConstraints.NORTHWEST;
        mainPanel.add(new JLabel("Summary:"), gbc);
        gbc.gridx = 1; gbc.weightx = 1.0; gbc.fill = GridBagConstraints.BOTH; gbc.weighty = 1.0; gbc.anchor = GridBagConstraints.WEST;
        JScrollPane summaryScrollPane = new JScrollPane(summaryArea);
        summaryScrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);
        summaryScrollPane.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        mainPanel.add(summaryScrollPane, gbc);

        // Issued Date
        gbc.gridx = 0; gbc.gridy = 2; gbc.weightx = 0.0; gbc.fill = GridBagConstraints.NONE; gbc.weighty = 0.0; gbc.anchor = GridBagConstraints.WEST;
        mainPanel.add(new JLabel("Issued Date (dd/MM/yyyy):"), gbc);
        gbc.gridx = 1; gbc.weightx = 1.0; gbc.fill = GridBagConstraints.HORIZONTAL;
        mainPanel.add(dateField, gbc);

        // Judge
        gbc.gridx = 0; gbc.gridy = 3; gbc.weightx = 0.0; gbc.fill = GridBagConstraints.NONE;
        mainPanel.add(new JLabel("Judge:"), gbc);
        gbc.gridx = 1; gbc.weightx = 1.0; gbc.fill = GridBagConstraints.HORIZONTAL;
        mainPanel.add(judgeCombo, gbc);

        // Case
        gbc.gridx = 0; gbc.gridy = 4; gbc.weightx = 0.0; gbc.fill = GridBagConstraints.NONE;
        mainPanel.add(new JLabel("Case:"), gbc);
        gbc.gridx = 1; gbc.weightx = 1.0; gbc.fill = GridBagConstraints.HORIZONTAL;
        mainPanel.add(caseCombo, gbc);

        // Add scroll pane for responsive design
        JScrollPane scrollPane = new JScrollPane(mainPanel);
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
        if (verdictToEdit != null) {
            idLabel.setText(String.valueOf(verdictToEdit.getVerdictID()));
            summaryArea.setText(verdictToEdit.getVerdictSummary());
            if (verdictToEdit.getIssuedDate() != null) {
                dateField.setText(dateFormat.format(verdictToEdit.getIssuedDate()));
            }
            if (verdictToEdit.getJudge() != null) {
                judgeCombo.setSelectedItem(verdictToEdit.getJudge());
            }
            if (verdictToEdit.getCaseObj() != null) {
                caseCombo.setSelectedItem(verdictToEdit.getCaseObj());
            }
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
            String summary = summaryArea.getText().trim();
            if (summary.isEmpty()) {
                showError("Please enter a summary.");
                return;
            }
            String dateText = dateField.getText().trim();
            if (dateText.isEmpty()) {
                showError("Please enter the issued date.");
                return;
            }
            Date issuedDate;
            try {
                issuedDate = dateFormat.parse(dateText);
                if (issuedDate.after(new Date())) {
                    showError("Issued date cannot be in the future.");
                    return;
                }
            } catch (ParseException ex) {
                showError("Invalid date format. Please use dd/MM/yyyy format.");
                return;
            }
            Judge selectedJudge = (Judge) judgeCombo.getSelectedItem();
            if (selectedJudge == null) {
                showError("Please select a judge.");
                return;
            }
            Case selectedCase = (Case) caseCombo.getSelectedItem();
            if (selectedCase == null) {
                showError("Please select a case.");
                return;
            }
            // Update the verdict object
            verdictToEdit.setVerdictSummary(summary);
            verdictToEdit.setIssuedDate(issuedDate);
            verdictToEdit.setJudge(selectedJudge);
            verdictToEdit.setCaseObj(selectedCase);
            
            // Business logic requirement: Ensure case status is "finished" when verdict exists
            if (selectedCase != null) {
                selectedCase.setCaseStatus(Status.finished);
            }
            
            // Save to file
            Court.getInstance().saveToFile();
            refreshParentFrame();
            JOptionPane.showMessageDialog(this,
                "Verdict updated successfully!",
                "Success",
                JOptionPane.INFORMATION_MESSAGE);
            dispose();
        } catch (Exception ex) {
            showError("Error updating verdict: " + ex.getMessage());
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
            // Ignore if refresh method doesn't exist
        }
    }

    private void showError(String message) {
        JOptionPane.showMessageDialog(this, message, "Input Error", JOptionPane.ERROR_MESSAGE);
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
                setText("No Judge Selected");
            }
            return this;
        }
    }

    /**
     * Custom renderer for Case combo box to display case code and accused name.
     */
    private static class CaseRenderer extends DefaultListCellRenderer {
        @Override
        public Component getListCellRendererComponent(JList<?> list, Object value, int index, boolean isSelected, boolean cellHasFocus) {
            super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
            if (value instanceof Case) {
                Case caseObj = (Case) value;
                String accusedName = "Unknown";
                if (caseObj.getAccused() != null) {
                    accusedName = caseObj.getAccused().getFirstName() + " " + caseObj.getAccused().getLastName();
                }
                setText("Case " + caseObj.getCode() + " - " + accusedName);
            } else if (value == null) {
                setText("No Case Selected");
            }
            return this;
        }
    }
}
