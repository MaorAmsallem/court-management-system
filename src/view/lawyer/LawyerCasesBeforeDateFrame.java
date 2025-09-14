package view.lawyer;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;

import control.Court;
import model.Case;
import model.Lawyer;
import view.common.UIConstants;
import view.common.UIUtils;

/**
 * Frame for searching lawyer's cases finished before a specific date.
 * Allows lawyers to analyze their case completion history.
 */
public class LawyerCasesBeforeDateFrame extends JInternalFrame {
    private static final long serialVersionUID = 1L;
    
    private final Court court = Court.getInstance();
    private final Lawyer lawyer;
    
    // Form components
    private JTextField dateField;
    private JButton searchButton;
    private JPanel resultPanel;
    private JLabel resultLabel;
    private JButton closeButton;
    
    public LawyerCasesBeforeDateFrame(Lawyer lawyer) {
        super("Cases Before Date - " + 
              (lawyer != null ? lawyer.getFirstName() + " " + lawyer.getLastName() : "Unknown"), 
              true, true, true, true);
        
        this.lawyer = lawyer;
        
        if (lawyer == null) {
            JOptionPane.showMessageDialog(this, "Lawyer not found", "Error", JOptionPane.ERROR_MESSAGE);
            dispose();
            return;
        }
        
        initializeComponents();
        setupLayout();
        setupResponsiveSize();
    }
    
    private void initializeComponents() {
        setBackground(UIConstants.LIGHT_BACKGROUND);
        
        // Date input field with placeholder text
        dateField = new JTextField(15);
        dateField.setFont(UIConstants.DEFAULT_FONT);
        dateField.setToolTipText("Enter date in format: dd/MM/yyyy (e.g., 01/01/2024)");
        
        // Search button
        searchButton = UIUtils.createPrimaryButton("Search");
        searchButton.addActionListener(this::searchCasesBeforeDate);
        
        // Result panel
        resultPanel = new JPanel(new BorderLayout());
        resultPanel.setBackground(Color.WHITE);
        resultPanel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(UIConstants.NAVY_BLUE, 1),
            BorderFactory.createEmptyBorder(16, 16, 16, 16)
        ));
        
        resultLabel = new JLabel("<html><div style='text-align: center;'>" +
                                "Enter a date and click 'Search' to see how many cases<br>" +
                                "were finished before the specified date.</div></html>");
        resultLabel.setFont(UIConstants.DEFAULT_FONT);
        resultLabel.setHorizontalAlignment(SwingConstants.CENTER);
        resultPanel.add(resultLabel, BorderLayout.CENTER);
        
        // Close button
        closeButton = UIUtils.createPrimaryButton("Close");
        closeButton.addActionListener(e -> dispose());
    }
    
    private void setupLayout() {
        setLayout(new BorderLayout(16, 16));
        
        // Header
        JPanel header = createHeader();
        add(header, BorderLayout.NORTH);
        
        // Center - Input panel
        JPanel inputPanel = createInputPanel();
        add(inputPanel, BorderLayout.CENTER);
        
        // South - Button panel
        JPanel buttonPanel = createButtonPanel();
        add(buttonPanel, BorderLayout.SOUTH);
    }
    
    private JPanel createHeader() {
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(UIConstants.NAVY_BLUE);
        header.setBorder(BorderFactory.createEmptyBorder(12, 16, 12, 16));
        
        JLabel title = new JLabel("Cases Before Date Analysis");
        title.setFont(UIConstants.TITLE_FONT);
        title.setForeground(Color.WHITE);
        header.add(title, BorderLayout.WEST);
        
        JLabel subtitle = new JLabel("Search for cases finished before a specific date");
        subtitle.setFont(UIConstants.DEFAULT_FONT);
        subtitle.setForeground(Color.LIGHT_GRAY);
        header.add(subtitle, BorderLayout.SOUTH);
        
        return header;
    }
    
    private JPanel createInputPanel() {
        JPanel mainPanel = new JPanel(new BorderLayout(16, 16));
        mainPanel.setBackground(UIConstants.LIGHT_BACKGROUND);
        
        // Date input section
        JPanel inputSection = new JPanel(new GridBagLayout());
        inputSection.setBackground(UIConstants.LIGHT_BACKGROUND);
        inputSection.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(UIConstants.NAVY_BLUE, 1),
                "Date Search",
                0, 0,
                UIConstants.DEFAULT_BOLD_FONT,
                UIConstants.NAVY_BLUE
            ),
            BorderFactory.createEmptyBorder(16, 16, 16, 16)
        ));
        
        GridBagConstraints gbc = new GridBagConstraints();
        
        // Date label
        gbc.gridx = 0; gbc.gridy = 0;
        gbc.anchor = GridBagConstraints.WEST;
        gbc.insets = new Insets(0, 0, 12, 12);
        JLabel dateLabel = new JLabel("Enter Date (dd/MM/yyyy):");
        dateLabel.setFont(UIConstants.DEFAULT_BOLD_FONT);
        inputSection.add(dateLabel, gbc);
        
        // Date field
        gbc.gridx = 1; gbc.gridy = 0;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;
        inputSection.add(dateField, gbc);
        
        // Search button
        gbc.gridx = 0; gbc.gridy = 1;
        gbc.gridwidth = 2;
        gbc.fill = GridBagConstraints.NONE;
        gbc.anchor = GridBagConstraints.CENTER;
        gbc.insets = new Insets(16, 0, 0, 0);
        inputSection.add(searchButton, gbc);
        
        // Add input section to main panel
        mainPanel.add(inputSection, BorderLayout.NORTH);
        
        // Add result panel
        resultPanel.setPreferredSize(new Dimension(500, 150));
        mainPanel.add(resultPanel, BorderLayout.CENTER);
        
        return mainPanel;
    }
    
    private JPanel createButtonPanel() {
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 16, 12));
        buttonPanel.setBackground(UIConstants.LIGHT_BACKGROUND);
        
        buttonPanel.add(closeButton);
        
        return buttonPanel;
    }
    
    private void searchCasesBeforeDate(ActionEvent e) {
        String dateString = dateField.getText().trim();
        
        if (dateString.isEmpty()) {
            JOptionPane.showMessageDialog(this, 
                "Please enter a date in format dd/MM/yyyy", 
                "Input Required", 
                JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        try {
            // Parse the date
            SimpleDateFormat dateFormat = new SimpleDateFormat("dd/MM/yyyy");
            dateFormat.setLenient(false); // Strict parsing
            Date searchDate = dateFormat.parse(dateString);
            
            // Synchronize case references to ensure accurate data
            court.synchronizeCaseReferences();
            
            // Count cases for this lawyer that were finished before the date
            int casesBeforeDate = countLawyerCasesBeforeDate(searchDate);
            
            // Display the result
            displayResult(dateString, casesBeforeDate);
            
        } catch (ParseException ex) {
            JOptionPane.showMessageDialog(this, 
                "Invalid date format. Please use dd/MM/yyyy format (e.g., 01/01/2024)", 
                "Invalid Date", 
                JOptionPane.ERROR_MESSAGE);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, 
                "Error searching cases: " + ex.getMessage(), 
                "Search Error", 
                JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private int countLawyerCasesBeforeDate(Date searchDate) {
        int count = 0;
        
        // Iterate through all cases in the system
        for (Case caseObj : court.getAllCases().values()) {
            if (caseObj != null && caseObj.getLawyer() != null && 
                caseObj.getLawyer().equals(lawyer)) {
                
                // Check if case has a verdict (finished)
                if (caseObj.getVerdict() != null && 
                    caseObj.getVerdict().getIssuedDate() != null) {
                    
                    // Check if verdict was issued before the search date
                    if (caseObj.getVerdict().getIssuedDate().before(searchDate)) {
                        count++;
                    }
                }
            }
        }
        
        return count;
    }
    
    private void displayResult(String dateEntered, int casesCount) {
        StringBuilder result = new StringBuilder();
        result.append("<html><div style='text-align: center; font-size: 12px;'>");
        result.append("<h3 style='color: #2E3B4E; margin-bottom: 10px;'>Search Results</h3>");
        result.append("<table style='margin: auto; border-spacing: 8px;'>");
        
        result.append("<tr><td style='font-weight: bold; text-align: right;'>Lawyer:</td>");
        result.append("<td style='color: #2E3B4E;'>").append(lawyer.getFirstName())
              .append(" ").append(lawyer.getLastName()).append("</td></tr>");
        
        result.append("<tr><td style='font-weight: bold; text-align: right;'>Date Entered:</td>");
        result.append("<td style='color: #2E3B4E;'>").append(dateEntered).append("</td></tr>");
        
        result.append("<tr><td style='font-weight: bold; text-align: right;'>Cases Finished Before Date:</td>");
        result.append("<td style='color: #2E3B4E; font-size: 14px; font-weight: bold;'>")
              .append(casesCount).append("</td></tr>");
        
        result.append("</table>");
        result.append("<p style='margin-top: 15px; font-size: 11px; color: #666;'>");
        result.append("This count includes only cases where you are the assigned lawyer<br>");
        result.append("and the verdict was issued before the specified date.");
        result.append("</p>");
        result.append("</div></html>");
        
        resultLabel.setText(result.toString());
    }
    
    private void setupResponsiveSize() {
        // Apply responsive sizing using UIUtils
        UIUtils.makeDialogResponsive(this);
    }
}
