package view.lawyer;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.util.HashMap;
import java.util.Map;

import control.Court;
import model.Department;
import model.Lawyer;
import view.common.UIConstants;
import view.common.UIUtils;

/**
 * Frame for displaying department case report showing inactive cases count by department.
 * Shows the results of findInActiveCasesCountByDepartment() method.
 */
public class LawyerDepartmentCaseReportFrame extends JInternalFrame {
    private static final long serialVersionUID = 1L;
    
    private final Court court = Court.getInstance();
    private final Lawyer lawyer;
    private JTable reportTable;
    private DefaultTableModel tableModel;
    
    public LawyerDepartmentCaseReportFrame(Lawyer lawyer) {
        super("Department Case Report - " + 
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
        loadReportData();
        setupResponsiveSize();
    }
    
    private void initializeComponents() {
        setBackground(UIConstants.LIGHT_BACKGROUND);
        
        // Create table model with non-editable cells
        String[] columns = {"Department Name", "Closed Cases Count"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false; // Make table non-editable
            }
        };
        
        reportTable = new JTable(tableModel);
        reportTable.setFont(UIConstants.DEFAULT_FONT);
        reportTable.setRowHeight(25);
        reportTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        reportTable.getTableHeader().setFont(UIConstants.DEFAULT_BOLD_FONT);
        reportTable.getTableHeader().setBackground(UIConstants.NAVY_BLUE);
        reportTable.getTableHeader().setForeground(Color.WHITE);
        reportTable.setGridColor(Color.LIGHT_GRAY);
        reportTable.setShowGrid(true);
        
        // Set column widths
        reportTable.getColumnModel().getColumn(0).setPreferredWidth(300);
        reportTable.getColumnModel().getColumn(1).setPreferredWidth(150);
    }
    
    private void setupLayout() {
        setLayout(new BorderLayout(16, 16));
        
        // Header
        JPanel header = createHeader();
        add(header, BorderLayout.NORTH);
        
        // Center - Table
        JScrollPane scrollPane = new JScrollPane(reportTable);
        scrollPane.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(UIConstants.NAVY_BLUE, 1),
                "Department Inactive Cases Report",
                0, 0,
                UIConstants.DEFAULT_BOLD_FONT,
                UIConstants.NAVY_BLUE
            ),
            BorderFactory.createEmptyBorder(8, 8, 8, 8)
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
        
        JLabel title = new JLabel("Department Case Report");
        title.setFont(UIConstants.TITLE_FONT);
        title.setForeground(Color.WHITE);
        header.add(title, BorderLayout.WEST);
        
        JLabel subtitle = new JLabel("Inactive (Closed) cases count by department");
        subtitle.setFont(UIConstants.DEFAULT_FONT);
        subtitle.setForeground(Color.LIGHT_GRAY);
        header.add(subtitle, BorderLayout.SOUTH);
        
        return header;
    }
    
    private JPanel createButtonPanel() {
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 12, 12));
        buttonPanel.setBackground(UIConstants.LIGHT_BACKGROUND);
        
        JButton refreshButton = UIUtils.createPrimaryButton("Refresh");
        refreshButton.addActionListener(this::refreshReport);
        
        JButton closeButton = UIUtils.createPrimaryButton("Close");
        closeButton.addActionListener(e -> dispose());
        
        buttonPanel.add(refreshButton);
        buttonPanel.add(closeButton);
        
        return buttonPanel;
    }
    
    private void loadReportData() {
        tableModel.setRowCount(0); // Clear existing data
        
        try {
            // Synchronize case references to ensure accurate data
            court.synchronizeCaseReferences();
            
            // Call the Court method to get inactive cases count by department
            HashMap<Department, Integer> reportData = court.findInActiveCasesCountByDepartment();
            
            // Populate the table with the report data
            for (Map.Entry<Department, Integer> entry : reportData.entrySet()) {
                Department department = entry.getKey();
                Integer casesCount = entry.getValue();
                
                Object[] rowData = {
                    department != null ? department.getName() : "Unknown Department",
                    casesCount != null ? casesCount : 0
                };
                
                tableModel.addRow(rowData);
            }
            
            // If no data is available, show a message
            if (reportData.isEmpty()) {
                Object[] noDataRow = {"No departments found", "0"};
                tableModel.addRow(noDataRow);
            }
            
        } catch (Exception e) {
            // Handle any errors during data loading
            JOptionPane.showMessageDialog(this, 
                "Error loading department report: " + e.getMessage(), 
                "Data Loading Error", 
                JOptionPane.ERROR_MESSAGE);
                
            // Add error row to table
            Object[] errorRow = {"Error loading data", "N/A"};
            tableModel.addRow(errorRow);
        }
        
        // Update table display
        reportTable.revalidate();
        reportTable.repaint();
    }
    
    private void refreshReport(ActionEvent e) {
        loadReportData();
        JOptionPane.showMessageDialog(this, 
            "Department report refreshed successfully!", 
            "Refresh Complete", 
            JOptionPane.INFORMATION_MESSAGE);
    }
    
    private void setupResponsiveSize() {
        // Apply responsive sizing using UIUtils
        UIUtils.makeTableResponsive(this);
    }
}
