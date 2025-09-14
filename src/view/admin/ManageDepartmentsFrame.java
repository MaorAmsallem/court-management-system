package view.admin;

import javax.swing.*;
import javax.swing.event.ListSelectionEvent;
import javax.swing.event.ListSelectionListener;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.Map;
import view.*;

import control.Court;
import model.Department;
import model.Judge;
import model.Lawyer;
import view.common.UIConstants;
import view.common.UIUtils;

/**
 * Internal frame for managing departments and their staff assignments.
 */
public class ManageDepartmentsFrame extends JInternalFrame {
    private static final long serialVersionUID = 1L;

    private final Court court = Court.getInstance();
    
    // Main components
    private JTable departmentsTable;
    private DefaultTableModel tableModel;
    private JSplitPane splitPane;
    private JTabbedPane staffTabbedPane;
    private JList<Judge> judgesList;
    private JList<Lawyer> lawyersList;
    private DefaultListModel<Judge> judgesListModel;
    private DefaultListModel<Lawyer> lawyersListModel;
    
    // Buttons
    private JButton addDeptButton, deleteButton, assignStaffButton, refreshButton, editButton;
    
    // Status
    private JLabel statusLabel;
    
    // Currently selected department
    private Department selectedDepartment;

    public ManageDepartmentsFrame() {
        super("Department Management", true, true, true, true);
        setBorder(BorderFactory.createLineBorder(UIConstants.NAVY_BLUE, 2));
        getContentPane().setBackground(UIConstants.LIGHT_BACKGROUND);
        setLayout(new BorderLayout(12, 12));
        ((JComponent) getContentPane()).setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));

        initializeComponents();
        layoutComponents();
        setupEventHandlers();
        loadDepartmentsData();
    }

    private void initializeComponents() {
        // Create table for departments
        String[] columnNames = {"Number", "Name", "Manager", "Building", "Specialization"};
        tableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        
        departmentsTable = new JTable(tableModel);
        departmentsTable.setFont(UIConstants.DEFAULT_FONT);
        departmentsTable.setRowHeight(25);
        departmentsTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        
        // Set column widths
        departmentsTable.getColumnModel().getColumn(0).setPreferredWidth(80);  // Number
        departmentsTable.getColumnModel().getColumn(1).setPreferredWidth(150); // Name
        departmentsTable.getColumnModel().getColumn(2).setPreferredWidth(150); // Manager
        departmentsTable.getColumnModel().getColumn(3).setPreferredWidth(100); // Building
        departmentsTable.getColumnModel().getColumn(4).setPreferredWidth(120); // Specialization
        
        // Create staff lists
        judgesListModel = new DefaultListModel<>();
        lawyersListModel = new DefaultListModel<>();
        
        judgesList = new JList<>(judgesListModel);
        judgesList.setFont(UIConstants.DEFAULT_FONT);
        judgesList.setCellRenderer(new JudgeListRenderer());
        judgesList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        
        lawyersList = new JList<>(lawyersListModel);
        lawyersList.setFont(UIConstants.DEFAULT_FONT);
        lawyersList.setCellRenderer(new LawyerListRenderer());
        lawyersList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        
        // Create tabbed pane for staff
        staffTabbedPane = new JTabbedPane();
        staffTabbedPane.setFont(UIConstants.DEFAULT_BOLD_FONT);
        staffTabbedPane.addTab("Judges", new JScrollPane(judgesList));
        staffTabbedPane.addTab("Lawyers", new JScrollPane(lawyersList));
        
        // Create buttons
        addDeptButton = UIUtils.createPrimaryButton("Add Department");
        editButton = UIUtils.createPrimaryButton("Edit Department");
        deleteButton = createWarningButton("Delete Selected");
        assignStaffButton = new JButton("Assign Staff");
        refreshButton = new JButton("Refresh");
        
        assignStaffButton.setFont(UIConstants.DEFAULT_BOLD_FONT);
        refreshButton.setFont(UIConstants.DEFAULT_FONT);
        
        // Initially disable buttons that require selection
        deleteButton.setEnabled(false);
        assignStaffButton.setEnabled(false);
        editButton.setEnabled(false);
        
        // Status label
        statusLabel = new JLabel();
        statusLabel.setFont(UIConstants.DEFAULT_FONT);
        statusLabel.setForeground(Color.WHITE);
    }

    private JButton createWarningButton(String text) {
        JButton button = new JButton(text);
        button.setFont(UIConstants.DEFAULT_BOLD_FONT);
        button.setBackground(new Color(220, 53, 69));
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

    private void layoutComponents() {
        // Header with title and buttons
        add(buildHeader(), BorderLayout.NORTH);
        
        // Center with split pane
        add(buildCenter(), BorderLayout.CENTER);
        
        // Status bar
        add(buildStatusBar(), BorderLayout.SOUTH);
    }

    private JComponent buildHeader() {
        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        
        // Title section
        JPanel titlePanel = new JPanel(new BorderLayout());
        titlePanel.setBackground(UIConstants.NAVY_BLUE);
        titlePanel.setBorder(BorderFactory.createEmptyBorder(12, 16, 12, 16));
        JLabel title = new JLabel("Department Management");
        title.setForeground(Color.WHITE);
        title.setFont(UIConstants.TITLE_FONT);
        titlePanel.add(title, BorderLayout.WEST);
        
        // Action buttons section
        JPanel buttonsPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 8));
        buttonsPanel.setOpaque(false);
        buttonsPanel.setBorder(BorderFactory.createEmptyBorder(8, 0, 8, 0));
        
        buttonsPanel.add(refreshButton);
        buttonsPanel.add(assignStaffButton);
        buttonsPanel.add(editButton);
        buttonsPanel.add(deleteButton);
        buttonsPanel.add(addDeptButton);
        
        header.add(titlePanel, BorderLayout.NORTH);
        header.add(buttonsPanel, BorderLayout.SOUTH);
        
        return header;
    }

    private JComponent buildCenter() {
        // Left side: Departments table
        JScrollPane tableScrollPane = new JScrollPane(departmentsTable);
        tableScrollPane.setPreferredSize(new Dimension(500, 400));
        
        // Right side: Staff tabs
        JPanel rightPanel = new JPanel(new BorderLayout());
        rightPanel.setBorder(BorderFactory.createTitledBorder(
            BorderFactory.createLineBorder(UIConstants.NAVY_BLUE, 1),
            "Department Staff",
            0, 0,
            UIConstants.DEFAULT_BOLD_FONT,
            UIConstants.NAVY_BLUE
        ));
        rightPanel.add(staffTabbedPane, BorderLayout.CENTER);
        
        // Create split pane
        splitPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, tableScrollPane, rightPanel);
        splitPane.setResizeWeight(0.6); // Give more space to table
        splitPane.setDividerLocation(500);
        splitPane.setBorder(null);
        
        return splitPane;
    }

    private JComponent buildStatusBar() {
        JPanel statusBar = new JPanel(new BorderLayout());
        statusBar.setBackground(UIConstants.NAVY_BLUE);
        statusBar.setBorder(BorderFactory.createEmptyBorder(8, 16, 8, 16));
        statusBar.add(statusLabel, BorderLayout.WEST);
        return statusBar;
    }

    private void setupEventHandlers() {
        // Table selection listener
        departmentsTable.getSelectionModel().addListSelectionListener(new ListSelectionListener() {
            @Override
            public void valueChanged(ListSelectionEvent e) {
                if (!e.getValueIsAdjusting()) {
                    updateSelection();
                }
            }
        });
        
        // Button actions
        addDeptButton.addActionListener(e -> openAddDepartmentFrame());
        editButton.addActionListener(e -> openEditDepartmentFrame());
        deleteButton.addActionListener(e -> deleteSelectedDepartment());
        assignStaffButton.addActionListener(e -> openAssignStaffFrame());
        refreshButton.addActionListener(e -> loadDepartmentsData());
    }

    private void updateSelection() {
        int selectedRow = departmentsTable.getSelectedRow();
        
        if (selectedRow == -1) {
            selectedDepartment = null;
            clearStaffLists();
            deleteButton.setEnabled(false);
            assignStaffButton.setEnabled(false);
            editButton.setEnabled(false);
        } else {
            // Get department number from table
            Integer deptNumber = (Integer) tableModel.getValueAt(selectedRow, 0);
            selectedDepartment = court.getAllDepartments().get(deptNumber);
            
            if (selectedDepartment != null) {
                updateStaffLists(selectedDepartment);
                deleteButton.setEnabled(true);
                assignStaffButton.setEnabled(true);
                editButton.setEnabled(true);
            }
        }
    }

    private void clearStaffLists() {
        judgesListModel.clear();
        lawyersListModel.clear();
        staffTabbedPane.setTitleAt(0, "Judges");
        staffTabbedPane.setTitleAt(1, "Lawyers");
    }

    private void updateStaffLists(Department department) {
        // Update judges list
        judgesListModel.clear();
        for (Judge judge : department.getJudgesList()) {
            judgesListModel.addElement(judge);
        }
        
        // Update lawyers list
        lawyersListModel.clear();
        for (Lawyer lawyer : department.getLawyersList()) {
            lawyersListModel.addElement(lawyer);
        }
        
        // Update tab titles with counts
        staffTabbedPane.setTitleAt(0, "Judges (" + department.getJudgesList().size() + ")");
        staffTabbedPane.setTitleAt(1, "Lawyers (" + department.getLawyersList().size() + ")");
    }

    private void openAddDepartmentFrame() {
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
        
        // Create and open the AddDepartmentFrame as internal frame
        AddDepartmentFrame addDepartmentFrame = new AddDepartmentFrame(this);
        if (parentFrame instanceof MainFrame) {
            ((MainFrame) parentFrame).openInternalFrame(addDepartmentFrame);
        } else {
            // Fallback: show directly
            addDepartmentFrame.setVisible(true);
        }
    }

    private void openAssignStaffFrame() {
        if (selectedDepartment == null) {
            JOptionPane.showMessageDialog(this, 
                "Please select a department first", 
                "No Selection", 
                JOptionPane.WARNING_MESSAGE);
            return;
        }
        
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
        
        // Create and open the AssignStaffFrame as internal frame
        AssignStaffFrame assignStaffFrame = new AssignStaffFrame(selectedDepartment, this);
        if (parentFrame instanceof MainFrame) {
            ((MainFrame) parentFrame).openInternalFrame(assignStaffFrame);
        } else {
            // Fallback: show directly
            assignStaffFrame.setVisible(true);
        }
    }

    private void openEditDepartmentFrame() {
        if (selectedDepartment == null) {
            JOptionPane.showMessageDialog(this,
                "Please select a department to edit.",
                "No Selection",
                JOptionPane.WARNING_MESSAGE);
            return;
        }

        EditDepartmentFrame editFrame = new EditDepartmentFrame(selectedDepartment, this);
        JDesktopPane desktopPane = getDesktopPane();
        if (desktopPane != null) {
            desktopPane.add(editFrame);
            editFrame.setVisible(true);
        } else {
            JOptionPane.showMessageDialog(this, "Could not find the main application window to open the edit frame.", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void deleteSelectedDepartment() {
        if (selectedDepartment == null) {
            JOptionPane.showMessageDialog(this, 
                "Please select a department to delete", 
                "No Selection", 
                JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        try {
            // Check if department has staff
            int totalStaff = selectedDepartment.getJudgesList().size() + selectedDepartment.getLawyersList().size();
            String warningMessage = String.format(
                "Are you sure you want to delete department '%s'?%s\nThis action cannot be undone.",
                selectedDepartment.getName(),
                totalStaff > 0 ? "\nWarning: This department has " + totalStaff + " staff members." : ""
            );
            
            int result = JOptionPane.showConfirmDialog(this,
                warningMessage,
                "Confirm Deletion",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE);
                
            if (result == JOptionPane.YES_OPTION) {
                if (court.removeDepartment(selectedDepartment)) {
                    JOptionPane.showMessageDialog(this, 
                        "Department deleted successfully", 
                        "Success", 
                        JOptionPane.INFORMATION_MESSAGE);
                    loadDepartmentsData();
                } else {
                    JOptionPane.showMessageDialog(this, 
                        "Failed to delete department", 
                        "Error", 
                        JOptionPane.ERROR_MESSAGE);
                }
            }
            
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, 
                "Error deleting department: " + ex.getMessage(), 
                "Error", 
                JOptionPane.ERROR_MESSAGE);
        }
    }

    private void loadDepartmentsData() {
        try {
            // Clear existing data
            tableModel.setRowCount(0);
            clearStaffLists();
            selectedDepartment = null;
            deleteButton.setEnabled(false);
            assignStaffButton.setEnabled(false);
            
            // Load all departments
            Map<Integer, Department> allDepartments = court.getAllDepartments();
            
            for (Map.Entry<Integer, Department> entry : allDepartments.entrySet()) {
                Department dept = entry.getValue();
                
                String managerName = "No Manager";
                if (dept.getManager() != null) {
                    Judge manager = dept.getManager();
                    managerName = manager.getFirstName() + " " + manager.getLastName();
                }
                
                tableModel.addRow(new Object[]{
                    dept.getNumber(),
                    dept.getName(),
                    managerName,
                    dept.getBuilding(),
                    dept.getSpecialization().toString()
                });
            }
            
            // Update status
            updateStatusBar(allDepartments.size());
            
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, 
                "Error loading departments data: " + ex.getMessage(), 
                "Error", 
                JOptionPane.ERROR_MESSAGE);
            updateStatusBar(0);
        }
    }

    private void updateStatusBar(int totalDepartments) {
        String status = String.format("Total Departments: %d", totalDepartments);
        if (selectedDepartment != null) {
            int totalStaff = selectedDepartment.getJudgesList().size() + selectedDepartment.getLawyersList().size();
            status += String.format(" | Selected: %s (%d staff members)", 
                                  selectedDepartment.getName(), totalStaff);
        }
        statusLabel.setText(status);
    }

    /**
     * Public method to refresh data from external classes
     */
    public void refreshData() {
        loadDepartmentsData();
    }

    /**
     * Custom renderer for Judge list
     */
    private static class JudgeListRenderer extends DefaultListCellRenderer {
        @Override
        public Component getListCellRendererComponent(JList<?> list, Object value,
                int index, boolean isSelected, boolean cellHasFocus) {
            super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
            
            if (value instanceof Judge) {
                Judge judge = (Judge) value;
                setText(String.format("%s %s - %s (Experience: %d years)", 
                    judge.getFirstName(), 
                    judge.getLastName(),
                    judge.getSpecialization().toString(),
                    judge.getExperienceYear()
                ));
            }
            
            return this;
        }
    }

    /**
     * Custom renderer for Lawyer list
     */
    private static class LawyerListRenderer extends DefaultListCellRenderer {
        @Override
        public Component getListCellRendererComponent(JList<?> list, Object value,
                int index, boolean isSelected, boolean cellHasFocus) {
            super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
            
            if (value instanceof Lawyer) {
                Lawyer lawyer = (Lawyer) value;
                setText(String.format("%s %s - %s (License: %d)", 
                    lawyer.getFirstName(), 
                    lawyer.getLastName(),
                    lawyer.getSpecialization().toString(),
                    lawyer.getLicenseNumber()
                ));
            }
            
            return this;
        }
    }

    @Override
    public void addNotify() {
        super.addNotify();
        SwingUtilities.invokeLater(() -> {
            Container parent = getParent();
            if (parent != null) {
                Dimension p = parent.getSize();
                int w = (int) (p.width * 0.85);
                int h = (int) (p.height * 0.85);
                setSize(w, h);
                setLocation((p.width - w) / 2, (p.height - h) / 2);
            }
        });
    }
}
