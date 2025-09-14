package view.admin;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.text.SimpleDateFormat;
import java.util.Map;
import view.*;

import control.Court;
import model.Case;
import model.Accused;
import model.Lawyer;
import model.Judge;
import view.common.UIConstants;
import view.common.UIUtils;

/**
 * Internal frame for managing cases in the system.
 * Allows viewing, adding, and deleting cases.
 */
public class ManageCasesFrame extends JInternalFrame {
    private static final long serialVersionUID = 1L;

    private final Court court = Court.getInstance();
    private final SimpleDateFormat dateFormat = new SimpleDateFormat("dd/MM/yyyy");
    
    private JTable casesTable;
    private DefaultTableModel tableModel;
    private JButton addButton, deleteButton, refreshButton, editButton;
    private JLabel statusLabel;

    public ManageCasesFrame() {
        super("Case Management", true, true, true, true);
        setBorder(BorderFactory.createLineBorder(UIConstants.NAVY_BLUE, 2));
        getContentPane().setBackground(UIConstants.LIGHT_BACKGROUND);
        setLayout(new BorderLayout(12, 12));
        ((JComponent) getContentPane()).setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));

        add(buildHeader(), BorderLayout.NORTH);
        add(buildCenter(), BorderLayout.CENTER);
        add(buildStatusBar(), BorderLayout.SOUTH);

        loadCasesData();
    }

    private JComponent buildHeader() {
        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        
        // Title section
        JPanel titlePanel = new JPanel(new BorderLayout());
        titlePanel.setBackground(UIConstants.NAVY_BLUE);
        titlePanel.setBorder(BorderFactory.createEmptyBorder(12, 16, 12, 16));
        JLabel title = new JLabel("Case Management");
        title.setForeground(Color.WHITE);
        title.setFont(UIConstants.TITLE_FONT);
        titlePanel.add(title, BorderLayout.WEST);
        

        // Action buttons section
        JPanel buttonsPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 8));
        buttonsPanel.setOpaque(false);
        buttonsPanel.setBorder(BorderFactory.createEmptyBorder(8, 0, 8, 0));
        
        
        addButton = UIUtils.createPrimaryButton("Add New Case");
        editButton = UIUtils.createPrimaryButton("Edit Selected");
        deleteButton = createWarningButton("Delete Selected");
        refreshButton = new JButton("Refresh");
        refreshButton.setFont(UIConstants.DEFAULT_FONT);
        
        // Initially disable buttons until selection is made
        deleteButton.setEnabled(false);
        editButton.setEnabled(false);
        
        buttonsPanel.add(refreshButton);
        buttonsPanel.add(editButton);
        buttonsPanel.add(deleteButton);
        buttonsPanel.add(addButton);
        
        attachButtonActions();
        
        header.add(titlePanel, BorderLayout.NORTH);
        header.add(buttonsPanel, BorderLayout.SOUTH);
        return header;
    }

    private JButton createWarningButton(String text) {
        JButton button = new JButton(text);
        button.setFont(UIConstants.DEFAULT_BOLD_FONT);
        button.setBackground(new Color(220, 53, 69)); // Bootstrap danger red
        button.setForeground(Color.WHITE);
        button.setFocusPainted(false);
        button.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(200, 35, 51), 1),
            BorderFactory.createEmptyBorder(8, 16, 8, 16)
        ));
        
        // Hover effect
        button.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                if (button.isEnabled()) {
                    button.setBackground(new Color(200, 35, 51));
                }
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                if (button.isEnabled()) {
                    button.setBackground(new Color(220, 53, 69));
                }
            }
        });
        
        return button;
    }

    private JComponent buildCenter() {
        // Create table with columns
        String[] columnNames = {
            "Case ID", "Accused Name", "Case Type", "Status", 
            "Open Date", "Lawyer Name", "Judge Name"
        };
        
        tableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false; // Make table read-only
            }
        };
        
        casesTable = new JTable(tableModel);
        casesTable.setFont(UIConstants.DEFAULT_FONT);
        casesTable.setRowHeight(25);
        casesTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        casesTable.setAutoResizeMode(JTable.AUTO_RESIZE_ALL_COLUMNS);
        
        // Set preferred column widths
        casesTable.getColumnModel().getColumn(0).setPreferredWidth(80);  // Case ID
        casesTable.getColumnModel().getColumn(1).setPreferredWidth(150); // Accused Name
        casesTable.getColumnModel().getColumn(2).setPreferredWidth(120); // Case Type
        casesTable.getColumnModel().getColumn(3).setPreferredWidth(100); // Status
        casesTable.getColumnModel().getColumn(4).setPreferredWidth(100); // Open Date
        casesTable.getColumnModel().getColumn(5).setPreferredWidth(150); // Lawyer Name
        casesTable.getColumnModel().getColumn(6).setPreferredWidth(150); // Judge Name
        
        // Add selection listener to enable/disable delete button
        casesTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                boolean rowSelected = casesTable.getSelectedRow() != -1;
                deleteButton.setEnabled(rowSelected);
                editButton.setEnabled(rowSelected);
            }
        });
        
        JScrollPane scrollPane = new JScrollPane(casesTable);
        scrollPane.setPreferredSize(new Dimension(800, 400));
        
        return scrollPane;
    }

    private JComponent buildStatusBar() {
        JPanel statusBar = new JPanel(new BorderLayout());
        statusBar.setBackground(UIConstants.NAVY_BLUE);
        statusBar.setBorder(BorderFactory.createEmptyBorder(8, 16, 8, 16));
        
        statusLabel = new JLabel();
        statusLabel.setForeground(Color.WHITE);
        statusLabel.setFont(UIConstants.DEFAULT_FONT);
        
        statusBar.add(statusLabel, BorderLayout.WEST);
        return statusBar;
    }

    private void attachButtonActions() {
        addButton.addActionListener(e -> openAddCaseFrame());
        editButton.addActionListener(e -> editSelectedCase());
        deleteButton.addActionListener(e -> deleteSelectedCase());
        refreshButton.addActionListener(e -> loadCasesData());
    }

    private void openAddCaseFrame() {
        // Find the main frame as parent
        Frame parentFrame = null;
        Container parent = this.getParent();
        while (parent != null) {
            if (parent instanceof Frame) {
                parentFrame = (Frame) parent;
                break;
            }
            parent = parent.getParent();
        }
        
        // Create and open the AddCaseFrame as internal frame
        AddCaseFrame addCaseFrame = new AddCaseFrame(this);
        if (parentFrame instanceof MainFrame) {
            ((MainFrame) parentFrame).openInternalFrame(addCaseFrame);
        } else {
            // Fallback: show directly
            addCaseFrame.setVisible(true);
        }
    }

    private void editSelectedCase() {
        int selectedRow = casesTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this,
                "Please select a case to edit.",
                "No Selection",
                JOptionPane.WARNING_MESSAGE);
            return;
        }

        try {
            // Get case ID from the selected row
            String caseId = (String) tableModel.getValueAt(selectedRow, 0);
            Case caseToEdit = court.getAllCases().get(caseId);

            if (caseToEdit == null) {
                JOptionPane.showMessageDialog(this,
                    "The selected case could not be found.",
                    "Error",
                    JOptionPane.ERROR_MESSAGE);
                return;
            }

            // Open the edit frame
            EditCaseFrame editFrame = new EditCaseFrame(caseToEdit, this);
            JDesktopPane desktopPane = getDesktopPane();
            if (desktopPane != null) {
                desktopPane.add(editFrame);
                editFrame.setVisible(true);
            } else {
                JOptionPane.showMessageDialog(this, "Could not find the main application window to open the edit frame.", "Error", JOptionPane.ERROR_MESSAGE);
            }

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this,
                "An error occurred while trying to edit the case:\n" + e.getMessage(),
                "Error",
                JOptionPane.ERROR_MESSAGE);
        }
    }

    private void deleteSelectedCase() {
        int selectedRow = casesTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, 
                "Please select a case to delete", 
                "No Selection", 
                JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        try {
            // Get case ID from selected row
            String caseId = (String) tableModel.getValueAt(selectedRow, 0);
            Case caseToDelete = court.getAllCases().get(caseId);
            
            if (caseToDelete == null) {
                JOptionPane.showMessageDialog(this, 
                    "Case not found", 
                    "Error", 
                    JOptionPane.ERROR_MESSAGE);
                return;
            }
            
            // Confirm deletion
            String accusedName = caseToDelete.getAccused() != null ? 
                caseToDelete.getAccused().getFirstName() + " " + caseToDelete.getAccused().getLastName() :
                "Unknown";
                
            int result = JOptionPane.showConfirmDialog(this,
                String.format("Are you sure you want to delete case %s for %s?\nThis action cannot be undone.",
                    caseId, accusedName),
                "Confirm Deletion",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE);
                
            if (result == JOptionPane.YES_OPTION) {
                if (court.removeCase(caseToDelete)) {
                    JOptionPane.showMessageDialog(this, 
                        "Case deleted successfully", 
                        "Success", 
                        JOptionPane.INFORMATION_MESSAGE);
                    loadCasesData(); // Refresh the table
                } else {
                    JOptionPane.showMessageDialog(this, 
                        "Failed to delete case", 
                        "Error", 
                        JOptionPane.ERROR_MESSAGE);
                }
            }
            
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, 
                "Error deleting case: " + ex.getMessage(), 
                "Error", 
                JOptionPane.ERROR_MESSAGE);
        }
    }

    private void loadCasesData() {
        try {
            // Clear existing data
            tableModel.setRowCount(0);
            
            // Load all cases from court
            Map<String, Case> allCases = court.getAllCases();
            
            for (Map.Entry<String, Case> entry : allCases.entrySet()) {
                Case caseObj = entry.getValue();
                
                // Extract data for table row
                String caseId = caseObj.getCode();
                
                String accusedName = "Unknown";
                if (caseObj.getAccused() != null) {
                    Accused accused = caseObj.getAccused();
                    accusedName = accused.getFirstName() + " " + accused.getLastName();
                }
                
                String caseType = caseObj.getCaseType() != null ? 
                    caseObj.getCaseType().toString() : "Unknown";
                
                String status = caseObj.getCaseStatus() != null ? 
                    caseObj.getCaseStatus().toString() : "Unknown";
                
                String openDate = caseObj.getOpenDate() != null ? 
                    dateFormat.format(caseObj.getOpenDate()) : "Unknown";
                
                String lawyerName = "Not Assigned";
                if (caseObj.getLawyer() != null) {
                    Lawyer lawyer = caseObj.getLawyer();
                    lawyerName = lawyer.getFirstName() + " " + lawyer.getLastName();
                }
                
                String judgeName = "Not Assigned";
                // Find the judge assigned to this case by checking casesHandled
                // (casesPresided is now a subset of casesHandled, so we only need to check casesHandled)
                Map<Integer, Judge> allJudges = court.getSelectableJudges();
                for (Judge judge : allJudges.values()) {
                    if (judge != null && judge.getCasesHandled() != null) {
                        if (judge.getCasesHandled().contains(caseObj)) {
                            judgeName = judge.getFirstName() + " " + judge.getLastName();
                            break;
                        }
                    }
                }
                
                // Add row to table
                tableModel.addRow(new Object[]{
                    caseId, accusedName, caseType, status, 
                    openDate, lawyerName, judgeName
                });
            }
            
            // Update status bar
            updateStatusBar(allCases.size());
            
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, 
                "Error loading cases data: " + ex.getMessage(), 
                "Error", 
                JOptionPane.ERROR_MESSAGE);
            updateStatusBar(0);
        }
    }

    private void updateStatusBar(int totalCases) {
        statusLabel.setText(String.format("Total Cases: %d", totalCases));
    }

    /**
     * Public method to refresh data from external classes
     */
    public void refreshData() {
        loadCasesData();
    }

    @Override
    public void addNotify() {
        super.addNotify();
        // Apply responsive sizing using UIUtils
        UIUtils.makeTableResponsive(this);
    }
}
