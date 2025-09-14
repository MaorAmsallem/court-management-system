package view.admin;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.text.SimpleDateFormat;
import java.text.ParseException;
import java.util.Date;
import java.util.Map;

import control.Court;
import enums.Status;
import model.*;
import view.common.UIConstants;
import view.common.UIUtils;

/**
 * Internal frame for adding new verdicts to cases.
 * Allows selection of case, judge, and entering verdict details.
 */
public class AddVerdictFrame extends JInternalFrame {
    private static final long serialVersionUID = 1L;
    
    private Court court;
    private SimpleDateFormat dateFormat;
    
    // Form components
    private JComboBox<Case> caseCombo;
    private JComboBox<Judge> judgeCombo;
    private JTextArea summaryArea;
    private JTextField issueDateField;
    
    // Buttons
    private JButton addButton;
    private JButton cancelButton;
    
    // Parent reference for refresh
    private Component parentComponent;

    public AddVerdictFrame() {
        this(null);
    }

    public AddVerdictFrame(Component parentComponent) {
        super("Add New Verdict", true, true, true, true); // resizable, closable, maximizable, iconifiable
        this.court = Court.getInstance();
        this.dateFormat = new SimpleDateFormat("dd/MM/yyyy");
        this.parentComponent = parentComponent;
        
        // Set responsive size relative to screen
        Dimension screenSize = Toolkit.getDefaultToolkit().getScreenSize();
        int width = Math.max(600, (int)(screenSize.width * 0.8));
        int height = Math.max(400, (int)(screenSize.height * 0.8));
        setSize(width, height);
        
        setFrameIcon(null);
        setBorder(BorderFactory.createLineBorder(UIConstants.NAVY_BLUE, 2));
        getContentPane().setBackground(UIConstants.LIGHT_BACKGROUND);
        
        initializeComponents();
        layoutComponents();
        setupEventHandlers();
        populateComboBoxes();
        
        setDefaultCloseOperation(JInternalFrame.DISPOSE_ON_CLOSE);
        setResizable(true);
    }

    private void initializeComponents() {
        // Case selection
        caseCombo = new JComboBox<>();
        caseCombo.setFont(UIConstants.DEFAULT_FONT);
        caseCombo.setRenderer(new CaseComboRenderer());
        
        // Judge selection
        judgeCombo = new JComboBox<>();
        judgeCombo.setFont(UIConstants.DEFAULT_FONT);
        judgeCombo.setRenderer(new JudgeComboRenderer());
        
        // Verdict summary
        summaryArea = new JTextArea(5, 30);
        summaryArea.setFont(UIConstants.DEFAULT_FONT);
        summaryArea.setLineWrap(true);
        summaryArea.setWrapStyleWord(true);
        summaryArea.setBorder(BorderFactory.createLoweredBevelBorder());
        
        // Issue date (default to today)
        issueDateField = new JTextField(15);
        issueDateField.setFont(UIConstants.DEFAULT_FONT);
        issueDateField.setText(dateFormat.format(new Date()));
        
        // Buttons
        addButton = UIUtils.createPrimaryButton("Add Verdict");
        cancelButton = new JButton("Cancel");
        cancelButton.setFont(UIConstants.DEFAULT_FONT);
    }

    private void layoutComponents() {
        // Create main panel with all components
        JPanel mainPanel = new JPanel(new BorderLayout(12, 12));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        mainPanel.setBackground(UIConstants.LIGHT_BACKGROUND);
        
        // Header
        mainPanel.add(createHeader(), BorderLayout.NORTH);
        
        // Create main form panel
        JPanel formPanel = createFormPanel();
        mainPanel.add(formPanel, BorderLayout.CENTER);
        
        // Create button panel
        JPanel buttonPanel = createButtonPanel();
        mainPanel.add(buttonPanel, BorderLayout.SOUTH);
        
        // Wrap main panel in JScrollPane and set as content pane
        JScrollPane scrollPane = new JScrollPane(mainPanel);
        scrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);
        scrollPane.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        scrollPane.setBorder(null);
        setContentPane(scrollPane);
    }

    private JComponent createHeader() {
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(UIConstants.NAVY_BLUE);
        header.setBorder(BorderFactory.createEmptyBorder(12, 16, 12, 16));
        
        JLabel title = new JLabel("Add New Verdict");
        title.setFont(UIConstants.TITLE_FONT);
        title.setForeground(Color.WHITE);
        header.add(title, BorderLayout.WEST);
        
        return header;
    }

    private JPanel createFormPanel() {
        JPanel form = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 10, 8, 10);
        gbc.anchor = GridBagConstraints.WEST;
        
        int row = 0;
        
        // Case field
        addFormField(form, gbc, row++, "Case:", caseCombo, true);
        
        // Judge field
        addFormField(form, gbc, row++, "Judge:", judgeCombo, true);
        
        // Verdict summary field
        gbc.gridx = 0;
        gbc.gridy = row;
        gbc.weightx = 0;
        gbc.weighty = 0;
        gbc.fill = GridBagConstraints.NONE;
        gbc.anchor = GridBagConstraints.NORTHWEST;
        
        JLabel summaryLabel = new JLabel("Verdict Summary: *");
        summaryLabel.setFont(UIConstants.DEFAULT_FONT);
        summaryLabel.setForeground(UIConstants.NAVY_BLUE);
        form.add(summaryLabel, gbc);
        
        gbc.gridx = 1;
        gbc.weightx = 1.0;
        gbc.weighty = 1.0;
        gbc.fill = GridBagConstraints.BOTH;
        
        JScrollPane summaryScroll = new JScrollPane(summaryArea);
        summaryScroll.setPreferredSize(new Dimension(300, 120));
        form.add(summaryScroll, gbc);
        
        row++;
        
        // Issue date field
        addFormField(form, gbc, row++, "Issue Date (dd/MM/yyyy):", issueDateField, true);
        
        return form;
    }

    private void addFormField(JPanel parent, GridBagConstraints gbc, int row, 
                            String labelText, JComponent component, boolean required) {
        // Label
        gbc.gridx = 0;
        gbc.gridy = row;
        gbc.gridwidth = 1;
        gbc.weightx = 0;
        gbc.weighty = 0;
        gbc.fill = GridBagConstraints.NONE;
        gbc.anchor = GridBagConstraints.WEST;
        
        JLabel label = new JLabel(labelText);
        label.setFont(UIConstants.DEFAULT_FONT);
        if (required) {
            label.setText(labelText + (labelText.endsWith(":") ? "" : ":") + " *");
            label.setForeground(UIConstants.NAVY_BLUE);
        }
        parent.add(label, gbc);
        
        // Component
        gbc.gridx = 1;
        gbc.gridwidth = GridBagConstraints.REMAINDER;
        gbc.weightx = 1.0;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        
        if (component instanceof JComboBox) {
            component.setPreferredSize(new Dimension(250, 30));
            component.setMinimumSize(new Dimension(200, 25));
        } else if (component instanceof JTextField) {
            ((JTextField) component).setColumns(20);
        }
        
        parent.add(component, gbc);
    }

    private JPanel createButtonPanel() {
        JPanel buttonPanel = new JPanel(new GridBagLayout());
        buttonPanel.setOpaque(false);
        
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 8, 8, 8);
        gbc.gridwidth = 1;
        gbc.weightx = 0;
        gbc.fill = GridBagConstraints.NONE;
        gbc.anchor = GridBagConstraints.CENTER;
        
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

    private void setupEventHandlers() {
        addButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                addVerdict();
            }
        });
        
        cancelButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                dispose();
            }
        });
    }

    private void populateComboBoxes() {
        // Populate case combo with cases that don't have verdicts
        caseCombo.removeAllItems();
        Map<String, Case> allCases = court.getAllCases();
        
        for (Case caseObj : allCases.values()) {
            if (caseObj != null && caseObj.getVerdict() == null) {
                caseCombo.addItem(caseObj);
            }
        }
        
        // Populate judge combo
        judgeCombo.removeAllItems();
        Map<Integer, Judge> allJudges = court.getSelectableJudges();
        
        for (Judge judge : allJudges.values()) {
            if (judge != null) {
                judgeCombo.addItem(judge);
            }
        }
        
        // Refresh combo boxes
        caseCombo.revalidate();
        caseCombo.repaint();
        judgeCombo.revalidate();
        judgeCombo.repaint();
    }

    private void addVerdict() {
        try {
            // Validate all fields
            if (!validateInput()) {
                return;
            }
            
            // Get form data
            Case selectedCase = (Case) caseCombo.getSelectedItem();
            Judge selectedJudge = (Judge) judgeCombo.getSelectedItem();
            String summary = summaryArea.getText().trim();
            String dateStr = issueDateField.getText().trim();
            
            // Parse date
            Date issueDate;
            try {
                issueDate = dateFormat.parse(dateStr);
            } catch (ParseException e) {
                JOptionPane.showMessageDialog(this,
                    "Invalid date format. Please use dd/MM/yyyy format.",
                    "Invalid Date",
                    JOptionPane.ERROR_MESSAGE);
                issueDateField.requestFocus();
                return;
            }
            
            // Create verdict
            Verdict verdict = new Verdict(summary, issueDate, selectedJudge, selectedCase);
            
            // Add verdict to court
            court.addVerdict(verdict);
            
            // Set verdict to case (this automatically changes case status to finished)
            selectedCase.setVerdict(verdict);
            
            // Explicitly ensure case status is finished (business logic requirement)
            selectedCase.setCaseStatus(Status.finished);
            
            // Show success message
            JOptionPane.showMessageDialog(this,
                "Verdict added successfully!\nCase status changed to 'Finished'.",
                "Success",
                JOptionPane.INFORMATION_MESSAGE);
            
            // Close dialog
            dispose();
            
            // Refresh parent if it has a refresh method
            refreshParentData();
            
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this,
                "An error occurred while adding the verdict:\n" + e.getMessage(),
                "Error",
                JOptionPane.ERROR_MESSAGE);
            e.printStackTrace();
        }
    }

    private boolean validateInput() {
        // Check case selection
        if (caseCombo.getSelectedItem() == null) {
            JOptionPane.showMessageDialog(this,
                "Please select a case.",
                "Validation Error",
                JOptionPane.WARNING_MESSAGE);
            caseCombo.requestFocus();
            return false;
        }
        
        // Check judge selection
        if (judgeCombo.getSelectedItem() == null) {
            JOptionPane.showMessageDialog(this,
                "Please select a judge.",
                "Validation Error",
                JOptionPane.WARNING_MESSAGE);
            judgeCombo.requestFocus();
            return false;
        }
        
        // Check summary
        if (summaryArea.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this,
                "Please enter a verdict summary.",
                "Validation Error",
                JOptionPane.WARNING_MESSAGE);
            summaryArea.requestFocus();
            return false;
        }
        
        // Check date
        if (issueDateField.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this,
                "Please enter the issue date.",
                "Validation Error",
                JOptionPane.WARNING_MESSAGE);
            issueDateField.requestFocus();
            return false;
        }
        
        // Check if case already has a verdict
        Case selectedCase = (Case) caseCombo.getSelectedItem();
        if (selectedCase != null && selectedCase.getVerdict() != null) {
            JOptionPane.showMessageDialog(this,
                "This case already has a verdict.",
                "Validation Error",
                JOptionPane.WARNING_MESSAGE);
            return false;
        }
        
        return true;
    }

    private void refreshParentData() {
        // Try to refresh parent data if possible
        if (parentComponent != null) {
            // Look for a refresh method in parent
            try {
                if (parentComponent.getClass().getMethod("refreshData") != null) {
                    parentComponent.getClass().getMethod("refreshData").invoke(parentComponent);
                }
            } catch (Exception e) {
                // Parent doesn't have refresh method, that's OK
            }
        }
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

    /**
     * Custom renderer for case combo box
     */
    private static class CaseComboRenderer extends DefaultListCellRenderer {
        @Override
        public Component getListCellRendererComponent(JList<?> list, Object value,
                int index, boolean isSelected, boolean cellHasFocus) {
            super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
            
            if (value instanceof Case) {
                Case caseObj = (Case) value;
                String accusedName = caseObj.getAccused() != null ? 
                    caseObj.getAccused().getFirstName() + " " + caseObj.getAccused().getLastName() : "Unknown";
                setText(caseObj.getCode() + " - " + accusedName + " (" + caseObj.getCaseStatus() + ")");
            }
            
            return this;
        }
    }

    /**
     * Custom renderer for judge combo box
     */
    private static class JudgeComboRenderer extends DefaultListCellRenderer {
        @Override
        public Component getListCellRendererComponent(JList<?> list, Object value,
                int index, boolean isSelected, boolean cellHasFocus) {
            super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
            
            if (value instanceof Judge) {
                Judge judge = (Judge) value;
                setText(judge.getFirstName() + " " + judge.getLastName() + 
                       " (" + judge.getSpecialization() + ")");
            }
            
            return this;
        }
    }
}
