package view.judge;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.text.SimpleDateFormat;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import control.Court;
import enums.Status;
import model.*;
import view.MainFrame;
import view.admin.EditVerdictFrame;
import view.common.UIConstants;
import view.common.UIUtils;

/**
 * Internal frame for managing verdicts for cases assigned to a specific judge.
 * Only shows cases where the current judge is the assigned judge.
 */
public class ManageJudgeVerdictsFrame extends JInternalFrame {
    private static final long serialVersionUID = 1L;
    
    private Court court;
    private Judge currentJudge;
    private SimpleDateFormat dateFormat;
    
    // UI Components
    private JTable casesTable;
    private DefaultTableModel tableModel;
    private JButton addVerdictButton;
    private JButton editVerdictButton;
    private JButton deleteVerdictButton;
    private JButton refreshButton;
    private JLabel statusLabel;

    public ManageJudgeVerdictsFrame(Judge judge) {
        super("Manage Verdicts - " + judge.getFirstName() + " " + judge.getLastName(), true, true, true, true);
        this.court = Court.getInstance();
        this.currentJudge = judge;
        this.dateFormat = new SimpleDateFormat("dd/MM/yyyy");
        
        initializeComponents();
        setupLayout();
        setupEventHandlers();
        loadCasesData();
        makeResponsive();
        
        setDefaultCloseOperation(JInternalFrame.HIDE_ON_CLOSE);
    }

    private void initializeComponents() {
        // Create table model
        String[] columnNames = {
            "Case ID", "Accused Name", "Case Type", "Status", "Open Date", 
            "Lawyer Name", "Verdict Summary", "Verdict Date"
        };
        tableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        
        // Create table
        casesTable = new JTable(tableModel);
        setupTable();
        
        // Create buttons
        addVerdictButton = UIUtils.createPrimaryButton("Add Verdict");
        editVerdictButton = new JButton("Edit Verdict");
        editVerdictButton.setFont(UIConstants.DEFAULT_FONT);
        editVerdictButton.setBackground(UIConstants.GOLD);
        editVerdictButton.setForeground(UIConstants.DARK_TEXT);
        editVerdictButton.setOpaque(true);
        editVerdictButton.setBorderPainted(false);
        editVerdictButton.setFocusPainted(false);
        
        deleteVerdictButton = createWarningButton("Delete Verdict");
        refreshButton = new JButton("Refresh");
        refreshButton.setFont(UIConstants.DEFAULT_FONT);
        
        // Create status label
        statusLabel = new JLabel("Total cases: 0");
        statusLabel.setFont(UIConstants.DEFAULT_FONT);
        statusLabel.setForeground(UIConstants.DARK_TEXT);
    }

    private void setupTable() {
        casesTable.setFont(UIConstants.DEFAULT_FONT);
        casesTable.getTableHeader().setFont(UIConstants.DEFAULT_FONT);
        casesTable.getTableHeader().setBackground(UIConstants.NAVY_BLUE);
        casesTable.getTableHeader().setForeground(Color.WHITE);
        casesTable.setRowHeight(25);
        casesTable.setGridColor(Color.LIGHT_GRAY);
        casesTable.setSelectionBackground(UIConstants.GOLD);
        casesTable.setSelectionForeground(UIConstants.DARK_TEXT);
        casesTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        
        // Set column widths
        casesTable.getColumnModel().getColumn(0).setPreferredWidth(80);   // Case ID
        casesTable.getColumnModel().getColumn(1).setPreferredWidth(120);  // Accused Name
        casesTable.getColumnModel().getColumn(2).setPreferredWidth(100);  // Case Type
        casesTable.getColumnModel().getColumn(3).setPreferredWidth(80);   // Status
        casesTable.getColumnModel().getColumn(4).setPreferredWidth(90);   // Open Date
        casesTable.getColumnModel().getColumn(5).setPreferredWidth(120);  // Lawyer Name
        casesTable.getColumnModel().getColumn(6).setPreferredWidth(200);  // Verdict Summary
        casesTable.getColumnModel().getColumn(7).setPreferredWidth(90);   // Verdict Date
    }

    private JButton createWarningButton(String text) {
        JButton button = new JButton(text);
        button.setFont(UIConstants.DEFAULT_FONT);
        button.setBackground(new Color(220, 53, 69)); // Bootstrap danger color
        button.setForeground(Color.WHITE);
        button.setOpaque(true);
        button.setBorderPainted(false);
        button.setFocusPainted(false);
        return button;
    }

    private void setupLayout() {
        setLayout(new BorderLayout(10, 10));
        
        // Top panel with buttons
        JPanel topPanel = createTopPanel();
        add(topPanel, BorderLayout.NORTH);
        
        // Center panel with table
        JPanel centerPanel = createCenterPanel();
        add(centerPanel, BorderLayout.CENTER);
        
        // Bottom panel with status
        JPanel bottomPanel = createBottomPanel();
        add(bottomPanel, BorderLayout.SOUTH);
        
        // Add border to frame
        getRootPane().setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
    }

    private JPanel createTopPanel() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        panel.setBackground(UIConstants.LIGHT_BACKGROUND);
        panel.setBorder(BorderFactory.createTitledBorder(
            BorderFactory.createEtchedBorder(),
            "Actions",
            0, 0,
            UIConstants.DEFAULT_BOLD_FONT,
            UIConstants.NAVY_BLUE
        ));
        
        panel.add(addVerdictButton);
        panel.add(Box.createHorizontalStrut(10));
        panel.add(editVerdictButton);
        panel.add(Box.createHorizontalStrut(10));
        panel.add(deleteVerdictButton);
        panel.add(Box.createHorizontalStrut(10));
        panel.add(refreshButton);
        
        return panel;
    }

    private JPanel createCenterPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        
        // Create table with scroll pane
        JScrollPane scrollPane = new JScrollPane(casesTable);
        scrollPane.setPreferredSize(new Dimension(800, 400));
        scrollPane.setBorder(BorderFactory.createTitledBorder(
            BorderFactory.createEtchedBorder(),
            "My Cases and Verdicts",
            0, 0,
            UIConstants.DEFAULT_BOLD_FONT,
            UIConstants.NAVY_BLUE
        ));
        
        panel.add(scrollPane, BorderLayout.CENTER);
        return panel;
    }

    private JPanel createBottomPanel() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        panel.add(statusLabel);
        return panel;
    }

    private void setupEventHandlers() {
        addVerdictButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                addVerdictToSelectedCase();
            }
        });
        
        editVerdictButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                editSelectedVerdict();
            }
        });
        
        deleteVerdictButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                deleteSelectedVerdict();
            }
        });
        
        refreshButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                refreshData();
            }
        });
        
        // Enable/disable buttons based on selection and verdict existence
        casesTable.getSelectionModel().addListSelectionListener(e -> {
            int selectedRow = casesTable.getSelectedRow();
            boolean hasSelection = selectedRow != -1;
            boolean hasVerdict = false;
            
            if (hasSelection) {
                String verdictSummary = (String) tableModel.getValueAt(selectedRow, 6);
                hasVerdict = verdictSummary != null && !verdictSummary.equals("No Verdict");
            }
            
            addVerdictButton.setEnabled(hasSelection && !hasVerdict); // Can add verdict only if none exists
            editVerdictButton.setEnabled(hasSelection && hasVerdict);  // Can edit only if verdict exists
            deleteVerdictButton.setEnabled(hasSelection && hasVerdict); // Can delete only if verdict exists
        });
        
        // Initially disable all action buttons
        addVerdictButton.setEnabled(false);
        editVerdictButton.setEnabled(false);
        deleteVerdictButton.setEnabled(false);
    }

    private void addVerdictToSelectedCase() {
        int selectedRow = casesTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this,
                "Please select a case to add a verdict.",
                "No Selection",
                JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        // Get case ID from selected row
        String caseId = (String) tableModel.getValueAt(selectedRow, 0);
        
        try {
            // Find the case in court data
            Case selectedCase = court.getRealCase(caseId);
            
            if (selectedCase != null) {
                // Check if case already has a verdict
                if (selectedCase.getVerdict() != null) {
                    JOptionPane.showMessageDialog(this,
                        "This case already has a verdict. Use 'Edit Verdict' instead.",
                        "Verdict Already Exists",
                        JOptionPane.WARNING_MESSAGE);
                    return;
                }
                
                // Open add verdict dialog
                AddJudgeVerdictFrame addVerdictFrame = new AddJudgeVerdictFrame(selectedCase, currentJudge, this);
                MainFrame parentFrame = (MainFrame) SwingUtilities.getAncestorOfClass(MainFrame.class, this);
                if (parentFrame != null) {
                    parentFrame.openInternalFrame(addVerdictFrame);
                } else {
                    // Fallback: show directly
                    addVerdictFrame.setVisible(true);
                }
            } else {
                JOptionPane.showMessageDialog(this,
                    "Selected case not found.",
                    "Error",
                    JOptionPane.ERROR_MESSAGE);
            }
            
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this,
                "An error occurred while adding verdict:\n" + ex.getMessage(),
                "Error",
                JOptionPane.ERROR_MESSAGE);
            ex.printStackTrace();
        }
    }

    private void editSelectedVerdict() {
        int selectedRow = casesTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this,
                "Please select a case with a verdict to edit.",
                "No Selection",
                JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        // Get case ID from selected row
        String caseId = (String) tableModel.getValueAt(selectedRow, 0);
        
        try {
            // Find the case in court data
            Case selectedCase = court.getRealCase(caseId);
            
            if (selectedCase != null && selectedCase.getVerdict() != null) {
                // Open edit verdict dialog
                EditVerdictFrame editVerdictFrame = new EditVerdictFrame(selectedCase.getVerdict(), this);
                MainFrame parentFrame = (MainFrame) SwingUtilities.getAncestorOfClass(MainFrame.class, this);
                if (parentFrame != null) {
                    parentFrame.openInternalFrame(editVerdictFrame);
                } else {
                    // Fallback: show directly
                    editVerdictFrame.setVisible(true);
                }
            } else {
                JOptionPane.showMessageDialog(this,
                    "Selected case does not have a verdict to edit.",
                    "No Verdict",
                    JOptionPane.WARNING_MESSAGE);
            }
            
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this,
                "An error occurred while opening edit dialog:\n" + ex.getMessage(),
                "Error",
                JOptionPane.ERROR_MESSAGE);
            ex.printStackTrace();
        }
    }

    private void deleteSelectedVerdict() {
        int selectedRow = casesTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this,
                "Please select a case with a verdict to delete.",
                "No Selection",
                JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        // Get case information from selected row
        String caseId = (String) tableModel.getValueAt(selectedRow, 0);
        String accusedName = (String) tableModel.getValueAt(selectedRow, 1);
        
        // Confirm deletion
        int result = JOptionPane.showConfirmDialog(this,
            "Deleting this verdict will reopen the case for: " + accusedName + "\n" +
            "The case status will return to 'In Process'.\n\n" +
            "Are you sure you want to continue?",
            "Confirm Verdict Deletion",
            JOptionPane.YES_NO_OPTION,
            JOptionPane.WARNING_MESSAGE);
        
        if (result == JOptionPane.YES_OPTION) {
            try {
                // Find the case in court data
                Case selectedCase = court.getRealCase(caseId);
                
                if (selectedCase != null && selectedCase.getVerdict() != null) {
                    Verdict verdict = selectedCase.getVerdict();
                    
                    // Remove verdict from court and case
                    boolean deleted = court.removeVerdict(verdict);
                    
                    if (deleted) {
                        // Reset case status and verdict
                        selectedCase.setVerdict(null);
                        selectedCase.setCaseStatus(Status.inProcess);
                        
                        // Save changes
                        court.saveToFile();
                        
                        JOptionPane.showMessageDialog(this,
                            "Verdict deleted successfully.\nCase has been reopened.",
                            "Success",
                            JOptionPane.INFORMATION_MESSAGE);
                        refreshData();
                    } else {
                        JOptionPane.showMessageDialog(this,
                            "Failed to delete verdict.",
                            "Error",
                            JOptionPane.ERROR_MESSAGE);
                    }
                } else {
                    JOptionPane.showMessageDialog(this,
                        "Selected case does not have a verdict to delete.",
                        "No Verdict",
                        JOptionPane.WARNING_MESSAGE);
                }
                
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this,
                    "An error occurred while deleting the verdict:\n" + ex.getMessage(),
                    "Error",
                    JOptionPane.ERROR_MESSAGE);
                ex.printStackTrace();
            }
        }
    }

    public void refreshData() {
        loadCasesData();
    }

    private void loadCasesData() {
        // Clear existing data
        tableModel.setRowCount(0);
        
        // First, ensure case references are synchronized
        court.synchronizeCaseReferences();
        
        // Get all cases using the new helper method
        List<Case> allCases = currentJudge.getAllAssignedCases();
        
        // Remove any potential duplicates (shouldn't happen after synchronization, but just in case)
        Set<String> addedCaseCodes = new HashSet<>();
        
        for (Case caseObj : allCases) {
            if (caseObj != null && !addedCaseCodes.contains(caseObj.getCode())) {
                addedCaseCodes.add(caseObj.getCode());
                
                String caseCode = caseObj.getCode();
                String accusedName = (caseObj.getAccused() != null) ? 
                    caseObj.getAccused().getFirstName() + " " + caseObj.getAccused().getLastName() : "None";
                String caseType = (caseObj.getCaseType() != null) ? caseObj.getCaseType().toString() : "Unknown";
                String status = (caseObj.getCaseStatus() != null) ? caseObj.getCaseStatus().toString() : "Unknown";
                String openDate = (caseObj.getOpenDate() != null) ? 
                    dateFormat.format(caseObj.getOpenDate()) : "Unknown";
                String lawyerName = (caseObj.getLawyer() != null) ? 
                    caseObj.getLawyer().getFirstName() + " " + caseObj.getLawyer().getLastName() : "None";
                
                // Verdict info
                Verdict verdict = caseObj.getVerdict();
                String verdictSummary = (verdict != null) ? verdict.getVerdictSummary() : "No Verdict";
                String verdictDate = (verdict != null && verdict.getIssuedDate() != null) ? 
                    dateFormat.format(verdict.getIssuedDate()) : "-";
                
                // Add row to table
                tableModel.addRow(new Object[]{
                    caseCode, accusedName, caseType, status, openDate, lawyerName, verdictSummary, verdictDate
                });
            }
        }
        
        // Update status label
        statusLabel.setText("Total cases: " + tableModel.getRowCount());
        
        // Clear selection
        casesTable.clearSelection();
    }

    private void makeResponsive() {
        SwingUtilities.invokeLater(() -> {
            Container parent = getParent();
            if (parent != null) {
                Dimension parentSize = parent.getSize();
                int width = (int) (parentSize.width * 0.9);
                int height = (int) (parentSize.height * 0.8);
                setSize(Math.max(800, width), Math.max(600, height));
                setLocation((parentSize.width - getWidth()) / 2, 
                           (parentSize.height - getHeight()) / 2);
            } else {
                setSize(900, 700);
            }
        });
    }

    @Override
    public void addNotify() {
        super.addNotify();
        makeResponsive();
    }
}
