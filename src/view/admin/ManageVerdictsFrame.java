package view.admin;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.text.SimpleDateFormat;
import java.util.Map;
import view.*;

import control.Court;
import model.*;
import enums.Status;
import view.common.UIConstants;
import view.common.UIUtils;

/**
 * Internal frame for managing verdicts in the court system.
 * Allows viewing, adding, and deleting verdicts.
 */
public class ManageVerdictsFrame extends JInternalFrame {
    private static final long serialVersionUID = 1L;
    
    private Court court;
    private SimpleDateFormat dateFormat;
    
    // UI Components
    private JTable verdictsTable;
    private DefaultTableModel tableModel;
    private JButton addButton;
    private JButton editButton;
    private JButton deleteButton;
    private JButton refreshButton;
    private JLabel statusLabel;

    public ManageVerdictsFrame() {
        super("Verdict Management", true, true, true, true);
        this.court = Court.getInstance();
        this.dateFormat = new SimpleDateFormat("dd/MM/yyyy");
        
        initializeComponents();
        setupLayout();
        setupEventHandlers();
        loadVerdictsData();
        makeResponsive();
        
        setDefaultCloseOperation(JInternalFrame.HIDE_ON_CLOSE);
    }

    private void initializeComponents() {
        // Create table model
        String[] columnNames = {
            "Verdict ID", "Case ID", "Accused Name", "Judge Name", "Issue Date", "Status"
        };
        tableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        
        // Create table
        verdictsTable = new JTable(tableModel);
        setupTable();
        
        // Create buttons
        addButton = UIUtils.createPrimaryButton("Add New Verdict");
        editButton = new JButton("Edit Selected");
        editButton.setFont(UIConstants.DEFAULT_FONT);
        editButton.setBackground(UIConstants.GOLD);
        editButton.setForeground(UIConstants.DARK_TEXT);
        editButton.setOpaque(true);
        editButton.setBorderPainted(false);
        editButton.setFocusPainted(false);
        deleteButton = createWarningButton("Delete Selected");
        refreshButton = new JButton("Refresh");
        refreshButton.setFont(UIConstants.DEFAULT_FONT);
        
        // Create status label
        statusLabel = new JLabel("Total verdicts: 0");
        statusLabel.setFont(UIConstants.DEFAULT_FONT);
        statusLabel.setForeground(UIConstants.DARK_TEXT);
    }

    private void setupTable() {
        verdictsTable.setFont(UIConstants.DEFAULT_FONT);
        verdictsTable.getTableHeader().setFont(UIConstants.DEFAULT_FONT);
        verdictsTable.getTableHeader().setBackground(UIConstants.NAVY_BLUE);
        verdictsTable.getTableHeader().setForeground(Color.WHITE);
        verdictsTable.setRowHeight(25);
        verdictsTable.setGridColor(Color.LIGHT_GRAY);
        verdictsTable.setSelectionBackground(UIConstants.GOLD);
        verdictsTable.setSelectionForeground(UIConstants.DARK_TEXT);
        verdictsTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        
        // Set column widths
        verdictsTable.getColumnModel().getColumn(0).setPreferredWidth(80);   // Verdict ID
        verdictsTable.getColumnModel().getColumn(1).setPreferredWidth(80);   // Case ID
        verdictsTable.getColumnModel().getColumn(2).setPreferredWidth(150);  // Accused Name
        verdictsTable.getColumnModel().getColumn(3).setPreferredWidth(150);  // Judge Name
        verdictsTable.getColumnModel().getColumn(4).setPreferredWidth(100);  // Issue Date
        verdictsTable.getColumnModel().getColumn(5).setPreferredWidth(80);   // Status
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
        
        panel.add(addButton);
        panel.add(Box.createHorizontalStrut(10));
        panel.add(editButton);
        panel.add(Box.createHorizontalStrut(10));
        panel.add(deleteButton);
        panel.add(Box.createHorizontalStrut(10));
        panel.add(refreshButton);
        
        return panel;
    }

    private JPanel createCenterPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        
        // Create table with scroll pane
        JScrollPane scrollPane = new JScrollPane(verdictsTable);
        scrollPane.setPreferredSize(new Dimension(800, 400));
        scrollPane.setBorder(BorderFactory.createTitledBorder(
            BorderFactory.createEtchedBorder(),
            "Verdicts List",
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
        addButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                openAddVerdictDialog();
            }
        });
        
        editButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                editSelectedVerdict();
            }
        });
        
        deleteButton.addActionListener(new ActionListener() {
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
        
        // Enable/disable edit and delete buttons based on selection
        verdictsTable.getSelectionModel().addListSelectionListener(e -> {
            boolean hasSelection = verdictsTable.getSelectedRow() != -1;
            editButton.setEnabled(hasSelection);
            deleteButton.setEnabled(hasSelection);
        });
        
        // Initially disable edit and delete buttons
        editButton.setEnabled(false);
        deleteButton.setEnabled(false);
    }

    private void openAddVerdictDialog() {
        AddVerdictFrame addVerdictFrame = new AddVerdictFrame();
        MainFrame parentFrame = (MainFrame) SwingUtilities.getAncestorOfClass(MainFrame.class, this);
        if (parentFrame != null) {
            parentFrame.openInternalFrame(addVerdictFrame);
        } else {
            // Fallback: show directly
            addVerdictFrame.setVisible(true);
        }
        
        // Refresh data after dialog closes
        refreshData();
    }

    private void editSelectedVerdict() {
        int selectedRow = verdictsTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this,
                "Please select a verdict to edit.",
                "No Selection",
                JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        // Get verdict ID from selected row
        int verdictId = (Integer) tableModel.getValueAt(selectedRow, 0);
        
        try {
            // Find the verdict in court data
            Verdict verdictToEdit = null;
            Map<Integer, Verdict> allVerdicts = court.getAllVerdicts();
            
            for (Verdict verdict : allVerdicts.values()) {
                if (verdict != null && verdict.getVerdictID() == verdictId) {
                    verdictToEdit = verdict;
                    break;
                }
            }
            
            if (verdictToEdit != null) {
                // Open edit dialog
                EditVerdictFrame editVerdictFrame = new EditVerdictFrame(verdictToEdit, this);
                MainFrame parentFrame = (MainFrame) SwingUtilities.getAncestorOfClass(MainFrame.class, this);
                if (parentFrame != null) {
                    parentFrame.openInternalFrame(editVerdictFrame);
                } else {
                    // Fallback: show directly
                    editVerdictFrame.setVisible(true);
                }
            } else {
                JOptionPane.showMessageDialog(this,
                    "Selected verdict not found.",
                    "Error",
                    JOptionPane.ERROR_MESSAGE);
            }
            
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this,
                "An error occurred while opening edit dialog:\n" + e.getMessage(),
                "Error",
                JOptionPane.ERROR_MESSAGE);
            e.printStackTrace();
        }
    }

    private void deleteSelectedVerdict() {
        int selectedRow = verdictsTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this,
                "Please select a verdict to delete.",
                "No Selection",
                JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        // Get verdict ID from selected row
        int verdictId = (Integer) tableModel.getValueAt(selectedRow, 0);
        
        // Confirm deletion
        int result = JOptionPane.showConfirmDialog(this,
            "Deleting this verdict will reopen the case.\n" +
            "The case status will return to 'In Process'.\n\n" +
            "Are you sure you want to continue?",
            "Confirm Deletion",
            JOptionPane.YES_NO_OPTION,
            JOptionPane.WARNING_MESSAGE);
        
        if (result == JOptionPane.YES_OPTION) {
            try {
                // Find the verdict in court data
                Verdict verdictToDelete = null;
                Map<Integer, Verdict> allVerdicts = court.getAllVerdicts();
                
                for (Verdict verdict : allVerdicts.values()) {
                    if (verdict != null && verdict.getVerdictID() == verdictId) {
                        verdictToDelete = verdict;
                        break;
                    }
                }
                
                if (verdictToDelete != null) {
                    // Get associated case and reset its status
                    Case associatedCase = verdictToDelete.getCaseObj();
                    if (associatedCase != null) {
                        associatedCase.setVerdict(null);
                        associatedCase.setCaseStatus(Status.inProcess);
                    }
                    
                    // Remove verdict from court
                    boolean deleted = court.removeVerdict(verdictToDelete);
                    
                    if (deleted) {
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
                        "Verdict not found.",
                        "Error",
                        JOptionPane.ERROR_MESSAGE);
                }
                
            } catch (Exception e) {
                JOptionPane.showMessageDialog(this,
                    "An error occurred while deleting the verdict:\n" + e.getMessage(),
                    "Error",
                    JOptionPane.ERROR_MESSAGE);
                e.printStackTrace();
            }
        }
    }

    public void refreshData() {
        loadVerdictsData();
    }

    private void loadVerdictsData() {
        // Clear existing data
        tableModel.setRowCount(0);
        
        // Load verdicts from court
        Map<Integer, Verdict> verdicts = court.getAllVerdicts();
        
        for (Verdict verdict : verdicts.values()) {
            if (verdict != null) {
                String accusedName = "Unknown";
                String caseStatus = "Unknown";
                
                if (verdict.getCaseObj() != null) {
                    Case caseObj = verdict.getCaseObj();
                    if (caseObj.getAccused() != null) {
                        accusedName = caseObj.getAccused().getFirstName() + " " + 
                                    caseObj.getAccused().getLastName();
                    }
                    caseStatus = caseObj.getCaseStatus().toString();
                }
                
                String judgeName = "Unknown";
                if (verdict.getJudge() != null) {
                    judgeName = verdict.getJudge().getFirstName() + " " + 
                              verdict.getJudge().getLastName();
                }
                
                String issueDate = "Unknown";
                if (verdict.getIssuedDate() != null) {
                    issueDate = dateFormat.format(verdict.getIssuedDate());
                }
                
                Object[] row = {
                    verdict.getVerdictID(),
                    verdict.getCaseObj() != null ? verdict.getCaseObj().getCode() : "Unknown",
                    accusedName,
                    judgeName,
                    issueDate,
                    caseStatus
                };
                
                tableModel.addRow(row);
            }
        }
        
        // Update status label
        statusLabel.setText("Total verdicts: " + tableModel.getRowCount());
        
        // Clear selection
        verdictsTable.clearSelection();
    }

    private void makeResponsive() {
        addComponentListener(new ComponentAdapter() {
            @Override
            public void componentResized(ComponentEvent e) {
                adjustTableColumns();
            }
        });
        
        // Set initial size to 85% of parent
        SwingUtilities.invokeLater(() -> {
            Container parent = getParent();
            if (parent != null) {
                Dimension parentSize = parent.getSize();
                int width = (int) (parentSize.width * 0.85);
                int height = (int) (parentSize.height * 0.85);
                setSize(Math.max(700, width), Math.max(500, height));
                setLocation((parentSize.width - getWidth()) / 2, 
                           (parentSize.height - getHeight()) / 2);
            } else {
                setSize(800, 600);
            }
            adjustTableColumns();
        });
    }

    private void adjustTableColumns() {
        if (verdictsTable != null && verdictsTable.getColumnModel().getColumnCount() > 0) {
            int totalWidth = verdictsTable.getParent().getWidth() - 20;
            
            verdictsTable.getColumnModel().getColumn(0).setPreferredWidth(totalWidth * 10 / 100); // Verdict ID
            verdictsTable.getColumnModel().getColumn(1).setPreferredWidth(totalWidth * 10 / 100); // Case ID
            verdictsTable.getColumnModel().getColumn(2).setPreferredWidth(totalWidth * 25 / 100); // Accused Name
            verdictsTable.getColumnModel().getColumn(3).setPreferredWidth(totalWidth * 25 / 100); // Judge Name
            verdictsTable.getColumnModel().getColumn(4).setPreferredWidth(totalWidth * 15 / 100); // Issue Date
            verdictsTable.getColumnModel().getColumn(5).setPreferredWidth(totalWidth * 15 / 100); // Status
        }
    }

    @Override
    public void addNotify() {
        super.addNotify();
        makeResponsive();
    }
}
