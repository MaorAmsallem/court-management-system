package view.judge;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.List;

import control.Court;
import model.Case;
import model.Judge;
import view.common.UIConstants;
import view.common.UIUtils;

/**
 * Internal frame showing cases assigned to a specific judge.
 */
public class MyCasesFrame extends JInternalFrame {
    private static final long serialVersionUID = 1L;
    
    private final Judge judge;
    private JTable casesTable;
    private DefaultTableModel tableModel;
    
    public MyCasesFrame(Judge judge) {
        super("My Cases - " + (judge != null ? judge.getFirstName() + " " + judge.getLastName() : "Unknown"), 
              true, true, true, true);
        
        this.judge = judge;
        
        if (judge == null) {
            JOptionPane.showMessageDialog(this, "Judge not found", "Error", JOptionPane.ERROR_MESSAGE);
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
        String[] columns = {"Case ID", "Accused Name", "Case Type", "Status", "Open Date", "Lawyer Name"};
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
            "Cases Assigned to " + judge.getFirstName() + " " + judge.getLastName(),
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
        Court.getInstance().synchronizeCaseReferences();
        
        List<Case> judgeCases = getJudgeCases();
        SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd");
        
        for (Case caseObj : judgeCases) {
            Object[] rowData = {
                caseObj.getCode(),
                caseObj.getAccused() != null ? 
                    caseObj.getAccused().getFirstName() + " " + caseObj.getAccused().getLastName() : "N/A",
                caseObj.getCaseType() != null ? caseObj.getCaseType() : "Unknown",
                caseObj.getVerdict() != null ? "Closed" : "Open",
                caseObj.getOpenDate() != null ? 
                    dateFormat.format(caseObj.getOpenDate()) : "N/A",
                caseObj.getLawyer() != null ? 
                    caseObj.getLawyer().getFirstName() + " " + caseObj.getLawyer().getLastName() : "N/A"
            };
            tableModel.addRow(rowData);
        }
        
        // Update table display
        casesTable.revalidate();
        casesTable.repaint();
    }
    
    private List<Case> getJudgeCases() {
        List<Case> judgeCases = new ArrayList<>();
        
        // Since casesHandled now contains ALL assigned cases, we only need to use casesHandled
        if (judge.getCasesHandled() != null) {
            judgeCases.addAll(judge.getCasesHandled());
        }
        
        return judgeCases;
    }
    
    private void refreshTable(ActionEvent e) {
        loadCasesData();
        JOptionPane.showMessageDialog(this, 
            "Cases refreshed successfully!", 
            "Refresh Complete", 
            JOptionPane.INFORMATION_MESSAGE);
    }
    
    private void setupResponsiveSize() {
        SwingUtilities.invokeLater(() -> {
            Container parent = getParent();
            if (parent != null) {
                Dimension parentSize = parent.getSize();
                int width = Math.max(800, (int)(parentSize.width * 0.8));
                int height = Math.max(600, (int)(parentSize.height * 0.8));
                setSize(width, height);
                setLocation(
                    Math.max(0, (parentSize.width - width) / 2),
                    Math.max(0, (parentSize.height - height) / 2)
                );
            } else {
                setSize(800, 600);
                // Center on screen if no parent
                Dimension screenSize = Toolkit.getDefaultToolkit().getScreenSize();
                setLocation(
                    (screenSize.width - 800) / 2,
                    (screenSize.height - 600) / 2
                );
            }
        });
    }
}
