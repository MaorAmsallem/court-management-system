package view.judge;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.util.Map;

import control.Court;
import model.Case;
import model.Judge;
import model.Lawyer;
import view.common.UIConstants;
import view.common.UIUtils;

/**
 * Frame for analyzing lawyer case duration differences.
 * Only accessible by judges.
 */
public class LawyerCaseAnalysisFrame extends JInternalFrame {
    private static final long serialVersionUID = 1L;
    
    private final Court court = Court.getInstance();
    private final Judge judge;
    private JComboBox<LawyerItem> lawyerComboBox;
    private JTextArea resultArea;
    private JButton calculateButton;
    
    public LawyerCaseAnalysisFrame(Judge judge) {
        super("Lawyer Case Duration Analysis - " + 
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
        populateLawyers();
        setupResponsiveSize();
    }
    
    private void initializeComponents() {
        setBackground(UIConstants.LIGHT_BACKGROUND);
        
        // Lawyer selection combo box
        lawyerComboBox = new JComboBox<>();
        lawyerComboBox.setFont(UIConstants.DEFAULT_FONT);
        lawyerComboBox.setPreferredSize(new Dimension(300, 30));
        
        // Calculate button
        calculateButton = UIUtils.createPrimaryButton("Calculate Difference");
        calculateButton.addActionListener(this::calculateDifference);
        
        // Result text area
        resultArea = new JTextArea(8, 50);
        resultArea.setFont(UIConstants.DEFAULT_FONT);
        resultArea.setEditable(false);
        resultArea.setBackground(Color.WHITE);
        resultArea.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
        resultArea.setText("Select a lawyer and click 'Calculate Difference' to see the analysis.");
    }
    
    private void setupLayout() {
        setLayout(new BorderLayout(16, 16));
        
        // Header
        JPanel header = createHeader();
        add(header, BorderLayout.NORTH);
        
        // Center - Input panel
        JPanel inputPanel = createInputPanel();
        add(inputPanel, BorderLayout.CENTER);
        
        // South - Result panel
        JPanel resultPanel = createResultPanel();
        add(resultPanel, BorderLayout.SOUTH);
    }
    
    private JPanel createHeader() {
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(UIConstants.NAVY_BLUE);
        header.setBorder(BorderFactory.createEmptyBorder(12, 16, 12, 16));
        
        JLabel title = new JLabel("Lawyer Case Duration Analysis");
        title.setFont(UIConstants.TITLE_FONT);
        title.setForeground(Color.WHITE);
        header.add(title, BorderLayout.WEST);
        
        JLabel subtitle = new JLabel("Analyze case duration differences for lawyers");
        subtitle.setFont(UIConstants.DEFAULT_FONT);
        subtitle.setForeground(Color.LIGHT_GRAY);
        header.add(subtitle, BorderLayout.SOUTH);
        
        return header;
    }
    
    private JPanel createInputPanel() {
        JPanel inputPanel = new JPanel(new GridBagLayout());
        inputPanel.setBackground(UIConstants.LIGHT_BACKGROUND);
        inputPanel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(UIConstants.NAVY_BLUE, 1),
                "Select Lawyer for Analysis",
                0, 0,
                UIConstants.DEFAULT_BOLD_FONT,
                UIConstants.NAVY_BLUE
            ),
            BorderFactory.createEmptyBorder(16, 16, 16, 16)
        ));
        
        GridBagConstraints gbc = new GridBagConstraints();
        
        // Lawyer selection label
        gbc.gridx = 0; gbc.gridy = 0;
        gbc.anchor = GridBagConstraints.WEST;
        gbc.insets = new Insets(0, 0, 12, 12);
        JLabel lawyerLabel = new JLabel("Select Lawyer:");
        lawyerLabel.setFont(UIConstants.DEFAULT_BOLD_FONT);
        inputPanel.add(lawyerLabel, gbc);
        
        // Lawyer combo box
        gbc.gridx = 1; gbc.gridy = 0;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;
        inputPanel.add(lawyerComboBox, gbc);
        
        // Calculate button
        gbc.gridx = 0; gbc.gridy = 1;
        gbc.gridwidth = 2;
        gbc.fill = GridBagConstraints.NONE;
        gbc.anchor = GridBagConstraints.CENTER;
        gbc.insets = new Insets(20, 0, 0, 0);
        inputPanel.add(calculateButton, gbc);
        
        return inputPanel;
    }
    
    private JPanel createResultPanel() {
        JPanel resultPanel = new JPanel(new BorderLayout());
        resultPanel.setBackground(UIConstants.LIGHT_BACKGROUND);
        resultPanel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(UIConstants.NAVY_BLUE, 1),
                "Analysis Results",
                0, 0,
                UIConstants.DEFAULT_BOLD_FONT,
                UIConstants.NAVY_BLUE
            ),
            BorderFactory.createEmptyBorder(8, 8, 8, 8)
        ));
        
        JScrollPane scrollPane = new JScrollPane(resultArea);
        scrollPane.setPreferredSize(new Dimension(600, 150));
        resultPanel.add(scrollPane, BorderLayout.CENTER);
        
        // Button panel
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 12, 12));
        buttonPanel.setBackground(UIConstants.LIGHT_BACKGROUND);
        
        JButton clearButton = UIUtils.createPrimaryButton("Clear Results");
        clearButton.setBackground(Color.LIGHT_GRAY);
        clearButton.addActionListener(e -> {
            resultArea.setText("Select a lawyer and click 'Calculate Difference' to see the analysis.");
        });
        
        JButton closeButton = UIUtils.createPrimaryButton("Close");
        closeButton.addActionListener(e -> dispose());
        
        buttonPanel.add(clearButton);
        buttonPanel.add(closeButton);
        
        resultPanel.add(buttonPanel, BorderLayout.SOUTH);
        
        return resultPanel;
    }
    
    private void populateLawyers() {
        lawyerComboBox.removeAllItems();
        lawyerComboBox.addItem(new LawyerItem(null, "-- Select a Lawyer --"));
        
        Map<Integer, Lawyer> lawyers = court.getAllLawyers();
        for (Lawyer lawyer : lawyers.values()) {
            if (lawyer != null) {
                lawyerComboBox.addItem(new LawyerItem(lawyer, 
                    lawyer.getFirstName() + " " + lawyer.getLastName() + " (ID: " + lawyer.getId() + ")"));
            }
        }
    }
    
    private void calculateDifference(ActionEvent e) {
        LawyerItem selectedItem = (LawyerItem) lawyerComboBox.getSelectedItem();
        if (selectedItem == null || selectedItem.lawyer == null) {
            JOptionPane.showMessageDialog(this, 
                "Please select a lawyer to analyze", 
                "Selection Required", 
                JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        Lawyer selectedLawyer = selectedItem.lawyer;
        
        try {
            // Call the Court method to calculate the difference
            int daysDifference = court.differenceBetweenTheLatestAndEarliestCase(selectedLawyer);
            
            // Format and display the result
            StringBuilder result = new StringBuilder();
            result.append("=== LAWYER CASE DURATION ANALYSIS ===\n\n");
            result.append("Lawyer: ").append(selectedLawyer.getFirstName())
                  .append(" ").append(selectedLawyer.getLastName()).append("\n");
            result.append("ID: ").append(selectedLawyer.getId()).append("\n");
            result.append("Total Cases Handled: ").append(selectedLawyer.getCasesHandled().size()).append("\n");
            
            // Show case codes
            if (!selectedLawyer.getCasesHandled().isEmpty()) {
                result.append("Case Codes: ");
                for (int i = 0; i < selectedLawyer.getCasesHandled().size(); i++) {
                    Case c = selectedLawyer.getCasesHandled().get(i);
                    if (c != null && c.getCode() != null) {
                        result.append(c.getCode());
                        if (i < selectedLawyer.getCasesHandled().size() - 1) {
                            result.append(", ");
                        }
                    }
                }
                result.append("\n");
            }
            
            result.append("\n");
            
            if (daysDifference == 0) {
                if (selectedLawyer.getCasesHandled().isEmpty()) {
                    result.append("RESULT: This lawyer has not handled any cases yet.\n");
                } else if (selectedLawyer.getCasesHandled().size() == 1) {
                    result.append("RESULT: This lawyer has handled only one case, so there is no duration difference to calculate.\n");
                } else {
                    result.append("RESULT: All cases for this lawyer were opened on the same date.\n");
                    result.append("Duration Difference: 0 days\n");
                }
            } else {
                result.append("RESULT: The difference between the longest and shortest case durations\n");
                result.append("for this lawyer is ").append(daysDifference).append(" days.\n\n");
                result.append("This means there is a ").append(daysDifference)
                      .append("-day span between the earliest case opening date\n");
                result.append("and the latest case opening date for this lawyer.\n");
            }
            
            result.append("\n--- Analysis completed by Judge ")
                  .append(judge.getFirstName()).append(" ").append(judge.getLastName())
                  .append(" ---");
            
            resultArea.setText(result.toString());
            
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, 
                "Error calculating duration difference: " + ex.getMessage(), 
                "Calculation Error", 
                JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private void setupResponsiveSize() {
        SwingUtilities.invokeLater(() -> {
            Container parent = getParent();
            if (parent != null) {
                Dimension parentSize = parent.getSize();
                int width = Math.max(700, (int)(parentSize.width * 0.7));
                int height = Math.max(500, (int)(parentSize.height * 0.7));
                setSize(width, height);
                setLocation(
                    Math.max(0, (parentSize.width - width) / 2),
                    Math.max(0, (parentSize.height - height) / 2)
                );
            } else {
                setSize(700, 500);
                // Center on screen if no parent
                Dimension screenSize = Toolkit.getDefaultToolkit().getScreenSize();
                setLocation(
                    (screenSize.width - 700) / 2,
                    (screenSize.height - 500) / 2
                );
            }
        });
    }
    
    /**
     * Helper class to hold lawyer information in combo box
     */
    private static class LawyerItem {
        final Lawyer lawyer;
        final String displayName;
        
        LawyerItem(Lawyer lawyer, String displayName) {
            this.lawyer = lawyer;
            this.displayName = displayName;
        }
        
        @Override
        public String toString() {
            return displayName;
        }
    }
}
