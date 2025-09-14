package view.admin;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import control.Court;
import model.Department;
import model.Judge;
import model.Lawyer;
import view.common.UIConstants;
import view.common.UIUtils;

/**
 * Internal frame for assigning and removing staff to/from departments.
 * Handles validation rules for department assignments.
 */
public class AssignStaffFrame extends JInternalFrame {
    private static final long serialVersionUID = 1L;

    private final Court court = Court.getInstance();
    private final Department department;
    private final ManageDepartmentsFrame parentFrame;
    
    // UI Components
    private JTabbedPane tabbedPane;
    private JTable availableJudgesTable, assignedJudgesTable;
    private JTable availableLawyersTable, assignedLawyersTable;
    private DefaultTableModel availableJudgesModel, assignedJudgesModel;
    private DefaultTableModel availableLawyersModel, assignedLawyersModel;
    
    private JButton assignJudgeBtn, removeJudgeBtn;
    private JButton assignLawyerBtn, removeLawyerBtn;
    private JButton saveButton, cancelButton;
    
    private JLabel statusLabel;
    
    // Track changes before saving
    private boolean hasUnsavedChanges = false;

    public AssignStaffFrame(Department department, ManageDepartmentsFrame parentFrame) {
        super("Assign Staff - " + department.getName(), true, true, true, true);
        this.department = department;
        this.parentFrame = parentFrame;
        
        setBorder(BorderFactory.createLineBorder(UIConstants.NAVY_BLUE, 2));
        getContentPane().setBackground(UIConstants.LIGHT_BACKGROUND);
        setLayout(new BorderLayout(12, 12));
        ((JComponent) getContentPane()).setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));

        // Set minimum size to ensure buttons are always visible
        setMinimumSize(new Dimension(1000, 650));

        initializeComponents();
        layoutComponents();
        setupEventHandlers();
        loadData();
    }

    private void initializeComponents() {
        // Create tabbed pane
        tabbedPane = new JTabbedPane();
        tabbedPane.setFont(UIConstants.DEFAULT_BOLD_FONT);
        
        // Initialize judge tables
        initializeJudgesTables();
        
        // Initialize lawyer tables
        initializeLawyersTables();
        
        // Create tabs
        tabbedPane.addTab("Judges", buildJudgesPanel());
        tabbedPane.addTab("Lawyers", buildLawyersPanel());
        
        // Action buttons
        saveButton = UIUtils.createPrimaryButton("Save Changes");
        cancelButton = new JButton("Cancel");
        cancelButton.setFont(UIConstants.DEFAULT_FONT);
        
        // Status label
        statusLabel = new JLabel("Ready");
        statusLabel.setFont(UIConstants.DEFAULT_FONT);
        statusLabel.setForeground(UIConstants.NAVY_BLUE);
    }

    private void initializeJudgesTables() {
        // Available judges table
        String[] judgeColumns = {"ID", "Name", "Specialization", "Experience", "Current Department"};
        availableJudgesModel = new DefaultTableModel(judgeColumns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        availableJudgesTable = new JTable(availableJudgesModel);
        availableJudgesTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        
        // Assigned judges table  
        String[] assignedJudgeColumns = {"ID", "Name", "Specialization", "Experience"};
        assignedJudgesModel = new DefaultTableModel(assignedJudgeColumns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        assignedJudgesTable = new JTable(assignedJudgesModel);
        assignedJudgesTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        
        // Style tables
        styleTable(availableJudgesTable);
        styleTable(assignedJudgesTable);
        
        // Create buttons
        assignJudgeBtn = new JButton("Assign →");
        removeJudgeBtn = new JButton("← Remove");
        styleButton(assignJudgeBtn);
        styleButton(removeJudgeBtn);
        
        // Initially disable buttons
        assignJudgeBtn.setEnabled(false);
        removeJudgeBtn.setEnabled(false);
    }

    private void initializeLawyersTables() {
        // Available lawyers table
        String[] lawyerColumns = {"ID", "Name", "Specialization", "License", "Current Department"};
        availableLawyersModel = new DefaultTableModel(lawyerColumns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        availableLawyersTable = new JTable(availableLawyersModel);
        availableLawyersTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        
        // Assigned lawyers table
        String[] assignedLawyerColumns = {"ID", "Name", "Specialization", "License"};
        assignedLawyersModel = new DefaultTableModel(assignedLawyerColumns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        assignedLawyersTable = new JTable(assignedLawyersModel);
        assignedLawyersTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        
        // Style tables
        styleTable(availableLawyersTable);
        styleTable(assignedLawyersTable);
        
        // Create buttons
        assignLawyerBtn = new JButton("Assign →");
        removeLawyerBtn = new JButton("← Remove");
        styleButton(assignLawyerBtn);
        styleButton(removeLawyerBtn);
        
        // Initially disable buttons
        assignLawyerBtn.setEnabled(false);
        removeLawyerBtn.setEnabled(false);
    }

    private void styleTable(JTable table) {
        table.setFont(UIConstants.DEFAULT_FONT);
        table.setRowHeight(25);
        table.getTableHeader().setFont(UIConstants.DEFAULT_BOLD_FONT);
        table.setGridColor(UIConstants.NAVY_BLUE);
    }

    private void styleButton(JButton button) {
        button.setFont(UIConstants.DEFAULT_BOLD_FONT);
        button.setBackground(UIConstants.NAVY_BLUE);
        button.setForeground(Color.WHITE);
        button.setFocusPainted(false);
        button.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(UIConstants.NAVY_BLUE.darker(), 1),
            BorderFactory.createEmptyBorder(8, 16, 8, 16)
        ));
    }

    private JPanel buildJudgesPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setOpaque(false);
        
        // Available judges panel
        JPanel availablePanel = new JPanel(new BorderLayout());
        availablePanel.setBorder(BorderFactory.createTitledBorder("Available Judges"));
        availablePanel.add(new JScrollPane(availableJudgesTable), BorderLayout.CENTER);
        availablePanel.setPreferredSize(new Dimension(400, 300));  // Set preferred size
        
        // Assigned judges panel
        JPanel assignedPanel = new JPanel(new BorderLayout());
        assignedPanel.setBorder(BorderFactory.createTitledBorder("Assigned to " + department.getName()));
        assignedPanel.add(new JScrollPane(assignedJudgesTable), BorderLayout.CENTER);
        assignedPanel.setPreferredSize(new Dimension(400, 300));  // Set preferred size
        
        // Center buttons panel
        JPanel buttonsPanel = new JPanel(new GridBagLayout());
        buttonsPanel.setOpaque(false);
        buttonsPanel.setPreferredSize(new Dimension(150, 100));  // Ensure buttons have space
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.gridx = 0;
        gbc.gridy = 0;
        buttonsPanel.add(assignJudgeBtn, gbc);
        gbc.gridy = 1;
        buttonsPanel.add(removeJudgeBtn, gbc);
        
        // Layout
        panel.add(availablePanel, BorderLayout.WEST);
        panel.add(buttonsPanel, BorderLayout.CENTER);
        panel.add(assignedPanel, BorderLayout.EAST);
        
        return panel;
    }

    private JPanel buildLawyersPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setOpaque(false);
        
        // Available lawyers panel
        JPanel availablePanel = new JPanel(new BorderLayout());
        availablePanel.setBorder(BorderFactory.createTitledBorder("Available Lawyers"));
        availablePanel.add(new JScrollPane(availableLawyersTable), BorderLayout.CENTER);
        availablePanel.setPreferredSize(new Dimension(400, 300));  // Set preferred size
        
        // Assigned lawyers panel
        JPanel assignedPanel = new JPanel(new BorderLayout());
        assignedPanel.setBorder(BorderFactory.createTitledBorder("Assigned to " + department.getName()));
        assignedPanel.add(new JScrollPane(assignedLawyersTable), BorderLayout.CENTER);
        assignedPanel.setPreferredSize(new Dimension(400, 300));  // Set preferred size
        
        // Center buttons panel
        JPanel buttonsPanel = new JPanel(new GridBagLayout());
        buttonsPanel.setOpaque(false);
        buttonsPanel.setPreferredSize(new Dimension(150, 100));  // Ensure buttons have space
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.gridx = 0;
        gbc.gridy = 0;
        buttonsPanel.add(assignLawyerBtn, gbc);
        gbc.gridy = 1;
        buttonsPanel.add(removeLawyerBtn, gbc);
        
        // Layout
        panel.add(availablePanel, BorderLayout.WEST);
        panel.add(buttonsPanel, BorderLayout.CENTER);
        panel.add(assignedPanel, BorderLayout.EAST);
        
        return panel;
    }

    private void layoutComponents() {
        // Header
        add(buildHeader(), BorderLayout.NORTH);
        
        // Center with tabs
        add(tabbedPane, BorderLayout.CENTER);
        
        // Bottom buttons and status
        add(buildBottomPanel(), BorderLayout.SOUTH);
    }

    private JComponent buildHeader() {
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(UIConstants.NAVY_BLUE);
        header.setBorder(BorderFactory.createEmptyBorder(12, 16, 12, 16));
        
        JLabel title = new JLabel("Staff Assignment - " + department.getName());
        title.setForeground(Color.WHITE);
        title.setFont(UIConstants.TITLE_FONT);
        
        // Department info
        String deptInfo = String.format("Building: %s | Specialization: %s", 
            department.getBuilding(), department.getSpecialization());
        JLabel infoLabel = new JLabel(deptInfo);
        infoLabel.setForeground(Color.WHITE);
        infoLabel.setFont(UIConstants.DEFAULT_FONT);
        
        header.add(title, BorderLayout.NORTH);
        header.add(infoLabel, BorderLayout.SOUTH);
        
        return header;
    }

    private JComponent buildBottomPanel() {
        JPanel bottomPanel = new JPanel(new BorderLayout());
        bottomPanel.setOpaque(false);
        bottomPanel.setBorder(BorderFactory.createEmptyBorder(10, 0, 0, 0));
        
        // Status label
        JPanel statusPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        statusPanel.setOpaque(false);
        statusPanel.add(statusLabel);
        
        // Action buttons
        JPanel buttonsPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 8));
        buttonsPanel.setOpaque(false);
        buttonsPanel.add(cancelButton);
        buttonsPanel.add(saveButton);
        
        bottomPanel.add(statusPanel, BorderLayout.WEST);
        bottomPanel.add(buttonsPanel, BorderLayout.EAST);
        
        return bottomPanel;
    }

    private void setupEventHandlers() {
        // Table selection listeners
        availableJudgesTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                assignJudgeBtn.setEnabled(availableJudgesTable.getSelectedRow() != -1);
            }
        });
        
        assignedJudgesTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                removeJudgeBtn.setEnabled(assignedJudgesTable.getSelectedRow() != -1);
            }
        });
        
        availableLawyersTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                assignLawyerBtn.setEnabled(availableLawyersTable.getSelectedRow() != -1);
            }
        });
        
        assignedLawyersTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                removeLawyerBtn.setEnabled(assignedLawyersTable.getSelectedRow() != -1);
            }
        });
        
        // Button actions
        assignJudgeBtn.addActionListener(new AssignJudgeAction());
        removeJudgeBtn.addActionListener(new RemoveJudgeAction());
        assignLawyerBtn.addActionListener(new AssignLawyerAction());
        removeLawyerBtn.addActionListener(new RemoveLawyerAction());
        
        saveButton.addActionListener(new SaveChangesAction());
        cancelButton.addActionListener(e -> closeFrame());
    }

    private void loadData() {
        loadJudgesData();
        loadLawyersData();
        checkDepartmentManagerWarning();
    }

    private void loadJudgesData() {
        // Clear tables
        availableJudgesModel.setRowCount(0);
        assignedJudgesModel.setRowCount(0);
        
        Map<Integer, Judge> allJudges = court.getSelectableJudges();
        
        for (Judge judge : allJudges.values()) {
            if (department.getJudgesList().contains(judge)) {
                // Judge is assigned to this department
                assignedJudgesModel.addRow(new Object[]{
                    "J-" + judge.getId(),
                    judge.getFirstName() + " " + judge.getLastName(),
                    judge.getSpecialization().toString(),
                    judge.getExperienceYear() + " years"
                });
            } else {
                // Judge is available for assignment
                String currentDept = "None";
                if (judge.getDepartment() != null) {
                    currentDept = judge.getDepartment().getName();
                }
                
                availableJudgesModel.addRow(new Object[]{
                    "J-" + judge.getId(),
                    judge.getFirstName() + " " + judge.getLastName(),
                    judge.getSpecialization().toString(),
                    judge.getExperienceYear() + " years",
                    currentDept
                });
            }
        }
    }

    private void loadLawyersData() {
        // Clear tables
        availableLawyersModel.setRowCount(0);
        assignedLawyersModel.setRowCount(0);
        
        Map<Integer, Lawyer> allLawyers = court.getAllLawyers();
        
        for (Lawyer lawyer : allLawyers.values()) {
            if (department.getLawyersList().contains(lawyer)) {
                // Lawyer is assigned to this department
                assignedLawyersModel.addRow(new Object[]{
                    "L-" + lawyer.getId(),
                    lawyer.getFirstName() + " " + lawyer.getLastName(),
                    lawyer.getSpecialization().toString(),
                    String.valueOf(lawyer.getLicenseNumber())
                });
            } else {
                // Lawyer is available for assignment
                String currentDept = "None";
                if (lawyer.getDepartment() != null) {
                    currentDept = lawyer.getDepartment().getName();
                }
                
                availableLawyersModel.addRow(new Object[]{
                    "L-" + lawyer.getId(),
                    lawyer.getFirstName() + " " + lawyer.getLastName(),
                    lawyer.getSpecialization().toString(),
                    String.valueOf(lawyer.getLicenseNumber()),
                    currentDept
                });
            }
        }
    }

    private void checkDepartmentManagerWarning() {
        if (department.getManager() == null) {
            statusLabel.setText("⚠ Warning: Department has no manager assigned!");
            statusLabel.setForeground(new Color(255, 140, 0)); // Orange warning
        } else {
            statusLabel.setText("Ready");
            statusLabel.setForeground(UIConstants.NAVY_BLUE);
        }
    }

    private Judge getSelectedJudgeFromTable(JTable table, DefaultTableModel model) {
        int selectedRow = table.getSelectedRow();
        if (selectedRow == -1) return null;
        
        String judgeIdStr = (String) model.getValueAt(selectedRow, 0);
        int judgeId = Integer.parseInt(judgeIdStr.substring(2)); // Remove "J-" prefix
        
        return court.getSelectableJudges().get(judgeId);
    }

    private Lawyer getSelectedLawyerFromTable(JTable table, DefaultTableModel model) {
        int selectedRow = table.getSelectedRow();
        if (selectedRow == -1) return null;
        
        String lawyerIdStr = (String) model.getValueAt(selectedRow, 0);
        int lawyerId = Integer.parseInt(lawyerIdStr.substring(2)); // Remove "L-" prefix
        
        return court.getAllLawyers().get(lawyerId);
    }

    private void markUnsavedChanges() {
        hasUnsavedChanges = true;
        setTitle("Staff Assignment - " + department.getName() + " *");
        statusLabel.setText("Unsaved changes");
        statusLabel.setForeground(new Color(255, 140, 0));
    }

    private void closeFrame() {
        if (hasUnsavedChanges) {
            int result = JOptionPane.showConfirmDialog(this,
                "You have unsaved changes. Do you want to save before closing?",
                "Unsaved Changes",
                JOptionPane.YES_NO_CANCEL_OPTION,
                JOptionPane.WARNING_MESSAGE);
                
            if (result == JOptionPane.YES_OPTION) {
                if (saveChanges()) {
                    dispose();
                }
            } else if (result == JOptionPane.NO_OPTION) {
                dispose();
            }
            // Cancel - do nothing
        } else {
            dispose();
        }
    }

    // Action classes
    private class AssignJudgeAction implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            Judge selectedJudge = getSelectedJudgeFromTable(availableJudgesTable, availableJudgesModel);
            if (selectedJudge == null) return;
            
            try {
                // Check if judge is already in another department
                if (selectedJudge.getDepartment() != null && selectedJudge.getDepartment() != department) {
                    int result = JOptionPane.showConfirmDialog(AssignStaffFrame.this,
                        String.format("Judge %s %s is currently assigned to %s.\nDo you want to reassign them to %s?",
                            selectedJudge.getFirstName(), selectedJudge.getLastName(),
                            selectedJudge.getDepartment().getName(), department.getName()),
                        "Reassign Judge",
                        JOptionPane.YES_NO_OPTION,
                        JOptionPane.QUESTION_MESSAGE);
                    
                    if (result != JOptionPane.YES_OPTION) return;
                    
                    // Remove from old department
                    selectedJudge.getDepartment().removeJudge(selectedJudge);
                }
                
                // Add to new department
                department.addJudge(selectedJudge);
                selectedJudge.setDepartment(department);
                
                // Refresh tables
                loadJudgesData();
                markUnsavedChanges();
                
                statusLabel.setText("Judge assigned successfully");
                statusLabel.setForeground(new Color(34, 139, 34)); // Green
                
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(AssignStaffFrame.this,
                    "Error assigning judge: " + ex.getMessage(),
                    "Error",
                    JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private class RemoveJudgeAction implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            Judge selectedJudge = getSelectedJudgeFromTable(assignedJudgesTable, assignedJudgesModel);
            if (selectedJudge == null) return;
            
            try {
                // Confirm removal
                int result = JOptionPane.showConfirmDialog(AssignStaffFrame.this,
                    String.format("Remove Judge %s %s from department %s?",
                        selectedJudge.getFirstName(), selectedJudge.getLastName(),
                        department.getName()),
                    "Remove Judge",
                    JOptionPane.YES_NO_OPTION,
                    JOptionPane.QUESTION_MESSAGE);
                
                if (result == JOptionPane.YES_OPTION) {
                    department.removeJudge(selectedJudge);
                    selectedJudge.setDepartment(null);
                    
                    // Refresh tables
                    loadJudgesData();
                    markUnsavedChanges();
                    
                    statusLabel.setText("Judge removed successfully");
                    statusLabel.setForeground(new Color(34, 139, 34)); // Green
                }
                
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(AssignStaffFrame.this,
                    "Error removing judge: " + ex.getMessage(),
                    "Error",
                    JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private class AssignLawyerAction implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            Lawyer selectedLawyer = getSelectedLawyerFromTable(availableLawyersTable, availableLawyersModel);
            if (selectedLawyer == null) return;
            
            try {
                // Check if lawyer is already in another department
                if (selectedLawyer.getDepartment() != null && selectedLawyer.getDepartment() != department) {
                    int result = JOptionPane.showConfirmDialog(AssignStaffFrame.this,
                        String.format("Lawyer %s %s is currently assigned to %s.\nDo you want to reassign them to %s?",
                            selectedLawyer.getFirstName(), selectedLawyer.getLastName(),
                            selectedLawyer.getDepartment().getName(), department.getName()),
                        "Reassign Lawyer",
                        JOptionPane.YES_NO_OPTION,
                        JOptionPane.QUESTION_MESSAGE);
                    
                    if (result != JOptionPane.YES_OPTION) return;
                    
                    // Remove from old department
                    selectedLawyer.getDepartment().removeLawyer(selectedLawyer);
                }
                
                // Add to new department
                department.addLawyer(selectedLawyer);
                selectedLawyer.setDepartment(department);
                
                // Refresh tables
                loadLawyersData();
                markUnsavedChanges();
                
                statusLabel.setText("Lawyer assigned successfully");
                statusLabel.setForeground(new Color(34, 139, 34)); // Green
                
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(AssignStaffFrame.this,
                    "Error assigning lawyer: " + ex.getMessage(),
                    "Error",
                    JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private class RemoveLawyerAction implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            Lawyer selectedLawyer = getSelectedLawyerFromTable(assignedLawyersTable, assignedLawyersModel);
            if (selectedLawyer == null) return;
            
            try {
                // Confirm removal
                int result = JOptionPane.showConfirmDialog(AssignStaffFrame.this,
                    String.format("Remove Lawyer %s %s from department %s?\n\nWarning: Every lawyer must belong to exactly one department.",
                        selectedLawyer.getFirstName(), selectedLawyer.getLastName(),
                        department.getName()),
                    "Remove Lawyer",
                    JOptionPane.YES_NO_OPTION,
                    JOptionPane.WARNING_MESSAGE);
                
                if (result == JOptionPane.YES_OPTION) {
                    department.removeLawyer(selectedLawyer);
                    selectedLawyer.setDepartment(null);
                    
                    // Refresh tables
                    loadLawyersData();
                    markUnsavedChanges();
                    
                    statusLabel.setText("⚠ Lawyer removed - MUST assign to another department!");
                    statusLabel.setForeground(new Color(255, 69, 0)); // Red-orange
                }
                
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(AssignStaffFrame.this,
                    "Error removing lawyer: " + ex.getMessage(),
                    "Error",
                    JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private class SaveChangesAction implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            if (saveChanges()) {
                dispose();
            }
        }
    }

    private boolean saveChanges() {
        try {
            // Validate that all lawyers belong to exactly one department
            List<String> unassignedLawyers = new ArrayList<>();
            Map<Integer, Lawyer> allLawyers = court.getAllLawyers();
            
            for (Lawyer lawyer : allLawyers.values()) {
                if (lawyer.getDepartment() == null) {
                    unassignedLawyers.add(lawyer.getFirstName() + " " + lawyer.getLastName());
                }
            }
            
            if (!unassignedLawyers.isEmpty()) {
                JOptionPane.showMessageDialog(this,
                    "Cannot save: The following lawyers are not assigned to any department:\n" +
                    String.join("\n", unassignedLawyers) + 
                    "\n\nEvery lawyer must belong to exactly one department.",
                    "Validation Error",
                    JOptionPane.ERROR_MESSAGE);
                return false;
            }
            
            // Validate that all judges belong to exactly one department  
            List<String> unassignedJudges = new ArrayList<>();
            Map<Integer, Judge> allJudges = court.getSelectableJudges();
            
            for (Judge judge : allJudges.values()) {
                if (judge.getDepartment() == null) {
                    unassignedJudges.add(judge.getFirstName() + " " + judge.getLastName());
                }
            }
            
            if (!unassignedJudges.isEmpty()) {
                JOptionPane.showMessageDialog(this,
                    "Cannot save: The following judges are not assigned to any department:\n" +
                    String.join("\n", unassignedJudges) + 
                    "\n\nEvery judge must belong to exactly one department.",
                    "Validation Error",
                    JOptionPane.ERROR_MESSAGE);
                return false;
            }
            
            // Save changes (Court automatically saves on modification)
            court.saveToFile();
            
            // Refresh parent frame
            if (parentFrame != null) {
                parentFrame.refreshData();
            }
            
            // Success message
            JOptionPane.showMessageDialog(this,
                "Staff assignments saved successfully!",
                "Success",
                JOptionPane.INFORMATION_MESSAGE);
                
            hasUnsavedChanges = false;
            return true;
            
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this,
                "Error saving changes: " + ex.getMessage(),
                "Error",
                JOptionPane.ERROR_MESSAGE);
            return false;
        }
    }

    @Override
    public void addNotify() {
        super.addNotify();
        SwingUtilities.invokeLater(() -> {
            Container parent = getParent();
            if (parent != null) {
                Dimension p = parent.getSize();
                // Increased size to ensure buttons are visible
                int w = Math.min(1200, (int) (p.width * 0.95));  // Increased from 1000 to 1200
                int h = Math.min(800, (int) (p.height * 0.9));   // Increased from 700 to 800
                setSize(w, h);
                setLocation((p.width - w) / 2, (p.height - h) / 2);
            }
        });
    }
}
