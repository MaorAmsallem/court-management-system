package view.lawyer;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import control.Court;
import model.Case;
import model.Lawyer;
import view.common.UIConstants;
import view.common.UIUtils;

/**
 * Internal frame showing cases assigned to a specific lawyer.
 */
public class LawyerMyCasesFrame extends JInternalFrame {
    private static final long serialVersionUID = 1L;
    
    private final Court court = Court.getInstance();
    private final Lawyer lawyer;
    private JTable casesTable;
    private DefaultTableModel tableModel;
    
    public LawyerMyCasesFrame(Lawyer lawyer) {
        super("My Cases - " + (lawyer != null ? lawyer.getFirstName() + " " + lawyer.getLastName() : "Unknown"), 
              true, true, true, true);
        
        this.lawyer = lawyer;
        
        if (lawyer == null) {
            JOptionPane.showMessageDialog(this, "Lawyer not found", "Error", JOptionPane.ERROR_MESSAGE);
            dispose();
            return;
        }
        
        initializeComponents();
        setupLayout();
        loadCasesData();
        setupResponsiveSize();
    }
    
    private void initializeComponents() {
        setBackground(UIConstants.LIGHT_BACKGROUND);
        
        // Create table model with non-editable cells
        String[] columns = {"Case ID", "Accused Name", "Case Type", "Status", "Open Date", "Assigned Judge"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false; // Make table non-editable
            }
        };
        
        casesTable = new JTable(tableModel);
        casesTable.setFont(UIConstants.DEFAULT_FONT);
        casesTable.setRowHeight(25);
        casesTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        casesTable.getTableHeader().setFont(UIConstants.DEFAULT_BOLD_FONT);
        casesTable.getTableHeader().setBackground(UIConstants.NAVY_BLUE);
        casesTable.getTableHeader().setForeground(Color.WHITE);
        casesTable.setGridColor(Color.LIGHT_GRAY);
        casesTable.setShowGrid(true);
    }
    
    private void setupLayout() {
        setLayout(new BorderLayout(16, 16));
        
        // Header
        JPanel header = createHeader();
        add(header, BorderLayout.NORTH);
        
        // Center - Table
        JScrollPane scrollPane = new JScrollPane(casesTable);
        scrollPane.setBorder(BorderFactory.createTitledBorder(
            BorderFactory.createLineBorder(UIConstants.NAVY_BLUE, 1),
            "Cases Assigned to " + lawyer.getFirstName() + " " + lawyer.getLastName(),
            0, 0,
            UIConstants.DEFAULT_BOLD_FONT,
            UIConstants.NAVY_BLUE
        ));
        add(scrollPane, BorderLayout.CENTER);
        
        // South - Button panel
        JPanel buttonPanel = createButtonPanel();
        add(buttonPanel, BorderLayout.SOUTH);
    }
    
    private JPanel createHeader() {
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(UIConstants.NAVY_BLUE);
        header.setBorder(BorderFactory.createEmptyBorder(12, 16, 12, 16));
        
        JLabel title = new JLabel("My Cases");
        title.setFont(UIConstants.TITLE_FONT);
        title.setForeground(Color.WHITE);
        header.add(title, BorderLayout.WEST);
        
        return header;
    }
    
    private JPanel createButtonPanel() {
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 12, 12));
        buttonPanel.setBackground(UIConstants.LIGHT_BACKGROUND);
        
        JButton refreshButton = UIUtils.createPrimaryButton("Refresh");
        refreshButton.addActionListener(this::refreshTable);
        
        JButton closeButton = UIUtils.createPrimaryButton("Close");
        closeButton.addActionListener(e -> dispose());
        
        buttonPanel.add(refreshButton);
        buttonPanel.add(closeButton);
        
        return buttonPanel;
    }
    
    private void loadCasesData() {
        tableModel.setRowCount(0); // Clear existing data
        
        // Synchronize case references to ensure we have the most up-to-date data
        court.synchronizeCaseReferences();
        
        List<Case> lawyerCases = getLawyerCases();
        SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd");
        
        for (Case caseObj : lawyerCases) {
            // Determine status
            String status = "inProcess";
            if (caseObj.getVerdict() != null) {
                status = "finished";
            } else if (caseObj.getCaseStatus() != null) {
                status = caseObj.getCaseStatus().toString();
            }
            
            // Get assigned judge name
            String judgeName = findAssignedJudgeName(caseObj);
            
            Object[] rowData = {
                caseObj.getCode(),
                caseObj.getAccused() != null ? 
                    caseObj.getAccused().getFirstName() + " " + caseObj.getAccused().getLastName() : "N/A",
                caseObj.getCaseType() != null ? caseObj.getCaseType() : "Unknown",
                status,
                caseObj.getOpenDate() != null ? 
                    dateFormat.format(caseObj.getOpenDate()) : "N/A",
                judgeName
            };
            tableModel.addRow(rowData);
        }
        
        // Update table display
        casesTable.revalidate();
        casesTable.repaint();
    }
    
    private List<Case> getLawyerCases() {
        List<Case> lawyerCases = new ArrayList<>();
        
        // Use Court.getAllCases() as the source of truth and filter by assigned lawyer
        Map<String, Case> allCases = court.getAllCases();
        for (Case caseObj : allCases.values()) {
            if (caseObj != null && caseObj.getLawyer() != null) {
                // Check if this case is assigned to the current lawyer
                if (caseObj.getLawyer().equals(lawyer)) {
                    lawyerCases.add(caseObj);
                }
            }
        }
        
        return lawyerCases;
    }
    
    private String findAssignedJudgeName(Case caseObj) {
        // Use Court's method to find the assigned judge
        var assignedJudge = court.findJudgeForCase(caseObj.getCode());
        if (assignedJudge != null) {
            return assignedJudge.getFirstName() + " " + assignedJudge.getLastName();
        }
        return "Not Assigned";
    }
    
    private void refreshTable(ActionEvent e) {
        loadCasesData();
        JOptionPane.showMessageDialog(this, 
            "Cases refreshed successfully!", 
            "Refresh Complete", 
            JOptionPane.INFORMATION_MESSAGE);
    }
    
    private void setupResponsiveSize() {
        // Apply responsive sizing using UIUtils
        UIUtils.makeTableResponsive(this);
    }
}
