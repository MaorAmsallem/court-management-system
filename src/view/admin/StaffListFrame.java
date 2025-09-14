package view.admin;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.Map;

import control.Court;
import model.Judge;
import model.Lawyer;
import view.common.UIConstants;
import view.common.UIUtils;

/**
 * Internal frame for viewing and managing all staff members.
 */
public class StaffListFrame extends JInternalFrame {
    private static final long serialVersionUID = 1L;

    private final Court court = Court.getInstance();
    private JTabbedPane tabbedPane;
    private JTable judgesTable, lawyersTable;
    private DefaultTableModel judgesModel, lawyersModel;

    public StaffListFrame() {
        super("Staff Management", true, true, true, true);
        setBorder(BorderFactory.createLineBorder(UIConstants.NAVY_BLUE, 2));
        getContentPane().setBackground(UIConstants.LIGHT_BACKGROUND);
        setLayout(new BorderLayout(12, 12));
        ((JComponent) getContentPane()).setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));

        add(buildHeader(), BorderLayout.NORTH);
        add(buildCenter(), BorderLayout.CENTER);
        add(buildButtons(), BorderLayout.SOUTH);

        loadData();
    }

    private JComponent buildHeader() {
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(UIConstants.NAVY_BLUE);
        header.setBorder(BorderFactory.createEmptyBorder(12, 16, 12, 16));
        JLabel title = new JLabel("Staff Management");
        title.setForeground(Color.WHITE);
        title.setFont(UIConstants.TITLE_FONT);
        header.add(title, BorderLayout.WEST);
        return header;
    }

    private JComponent buildCenter() {
        tabbedPane = new JTabbedPane();
        tabbedPane.setFont(UIConstants.DEFAULT_BOLD_FONT);

        // Judges tab
        String[] judgeColumns = {"ID", "Name", "Specialization", "License", "Salary", "Experience", "Department"};
        judgesModel = new DefaultTableModel(judgeColumns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false; // Make table read-only
            }
        };
        judgesTable = new JTable(judgesModel);
        judgesTable.setFont(UIConstants.DEFAULT_FONT);
        judgesTable.getTableHeader().setFont(UIConstants.DEFAULT_FONT);
        judgesTable.getTableHeader().setBackground(UIConstants.NAVY_BLUE);
        judgesTable.getTableHeader().setForeground(Color.WHITE);
        judgesTable.setRowHeight(25);
        judgesTable.setGridColor(Color.LIGHT_GRAY);
        judgesTable.setSelectionBackground(UIConstants.GOLD);
        judgesTable.setSelectionForeground(UIConstants.DARK_TEXT);
        judgesTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        JScrollPane judgesScroll = new JScrollPane(judgesTable);
        judgesScroll.setPreferredSize(new Dimension(600, 300));

        // Lawyers tab
        String[] lawyerColumns = {"ID", "Name", "Specialization", "License", "Salary", "Department"};
        lawyersModel = new DefaultTableModel(lawyerColumns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false; // Make table read-only
            }
        };
        lawyersTable = new JTable(lawyersModel);
        lawyersTable.setFont(UIConstants.DEFAULT_FONT);
        lawyersTable.getTableHeader().setFont(UIConstants.DEFAULT_FONT);
        lawyersTable.getTableHeader().setBackground(UIConstants.NAVY_BLUE);
        lawyersTable.getTableHeader().setForeground(Color.WHITE);
        lawyersTable.setRowHeight(25);
        lawyersTable.setGridColor(Color.LIGHT_GRAY);
        lawyersTable.setSelectionBackground(UIConstants.GOLD);
        lawyersTable.setSelectionForeground(UIConstants.DARK_TEXT);
        lawyersTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        JScrollPane lawyersScroll = new JScrollPane(lawyersTable);
        lawyersScroll.setPreferredSize(new Dimension(600, 300));

        tabbedPane.addTab("Judges (" + court.getSelectableJudges().size() + ")", judgesScroll);
        tabbedPane.addTab("Lawyers (" + court.getAllLawyers().size() + ")", lawyersScroll);

        return tabbedPane;
    }

    private JComponent buildButtons() {
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        buttons.setOpaque(false);

        JButton editButton = UIUtils.createPrimaryButton("Edit Selected");
        JButton removeButton = createRemoveButton("Remove Selected Employee");
        JButton refreshButton = new JButton("Refresh");
        JButton closeButton = new JButton("Close");

        refreshButton.setFont(UIConstants.DEFAULT_FONT);
        closeButton.setFont(UIConstants.DEFAULT_FONT);

        editButton.addActionListener(e -> editSelectedEmployee());
        removeButton.addActionListener(e -> removeSelectedEmployee());
        refreshButton.addActionListener(e -> loadData());
        closeButton.addActionListener(e -> dispose());

        buttons.add(closeButton);
        buttons.add(refreshButton);
        buttons.add(editButton);
        buttons.add(removeButton);

        return buttons;
    }

    private void loadData() {
        // Clear existing data
        judgesModel.setRowCount(0);
        lawyersModel.setRowCount(0);

        // Load judges
        for (Map.Entry<Integer, Judge> entry : court.getSelectableJudges().entrySet()) {
            Judge judge = entry.getValue();
            String deptName = judge.getDepartment() != null ? judge.getDepartment().getName() : "Unassigned";
            judgesModel.addRow(new Object[]{
                    judge.getId(),
                    judge.getFirstName() + " " + judge.getLastName(),
                    judge.getSpecialization(),
                    judge.getLicenseNumber(),
                    String.format("%.2f", judge.getSalary()),
                    judge.getExperienceYear(),
                    deptName
            });
        }

        // Load lawyers
        for (Map.Entry<Integer, Lawyer> entry : court.getAllLawyers().entrySet()) {
            Lawyer lawyer = entry.getValue();
            String deptName = lawyer.getDepartment() != null ? lawyer.getDepartment().getName() : "Unassigned";
            lawyersModel.addRow(new Object[]{
                    lawyer.getId(),
                    lawyer.getFirstName() + " " + lawyer.getLastName(),
                    lawyer.getSpecialization(),
                    lawyer.getLicenseNumber(),
                    String.format("%.2f", lawyer.getSalary()),
                    deptName
            });
        }

        // Update tab titles with counts
        tabbedPane.setTitleAt(0, "Judges (" + court.getSelectableJudges().size() + ")");
        tabbedPane.setTitleAt(1, "Lawyers (" + court.getAllLawyers().size() + ")");
    }

    /**
     * Public method to refresh data from external classes
     */
    public void refreshData() {
        loadData();
    }

    private JButton createRemoveButton(String text) {
        JButton button = new JButton(text);
        button.setFont(UIConstants.DEFAULT_FONT);
        button.setBackground(new Color(220, 53, 69)); // Bootstrap danger color
        button.setForeground(Color.WHITE);
        button.setOpaque(true);
        button.setBorderPainted(false);
        button.setFocusPainted(false);
        return button;
    }

    private void removeSelectedEmployee() {
        int selectedTabIndex = tabbedPane.getSelectedIndex();
        
        if (selectedTabIndex == 0) {
            // Judges tab is active
            removeSelectedJudge();
        } else if (selectedTabIndex == 1) {
            // Lawyers tab is active
            removeSelectedLawyer();
        }
    }

    private void removeSelectedJudge() {
        int selectedRow = judgesTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this,
                "Please select a judge to remove.",
                "No Selection",
                JOptionPane.WARNING_MESSAGE);
            return;
        }

        // Get judge ID from selected row
        int judgeId = (Integer) judgesModel.getValueAt(selectedRow, 0);
        String judgeName = (String) judgesModel.getValueAt(selectedRow, 1);

        // Confirm removal
        int result = JOptionPane.showConfirmDialog(this,
            "Are you sure you want to remove " + judgeName + "?\n" +
            "This action cannot be undone and may affect related cases and departments.",
            "Confirm Removal",
            JOptionPane.YES_NO_OPTION,
            JOptionPane.WARNING_MESSAGE);

        if (result == JOptionPane.YES_OPTION) {
            try {
                // Find the judge object
                Judge judgeToRemove = null;
                Map<Integer, Judge> allJudges = court.getSelectableJudges();
                
                for (Judge judge : allJudges.values()) {
                    if (judge != null && judge.getId() == judgeId) {
                        judgeToRemove = judge;
                        break;
                    }
                }

                if (judgeToRemove != null) {
                    // Remove judge from court
                    boolean removed = court.removeJudge(judgeToRemove);
                    
                    if (removed) {
                        JOptionPane.showMessageDialog(this,
                            "Judge " + judgeName + " has been successfully removed.",
                            "Success",
                            JOptionPane.INFORMATION_MESSAGE);
                        
                        // Refresh the data
                        loadData();
                    } else {
                        JOptionPane.showMessageDialog(this,
                            "Failed to remove the judge. Please try again.",
                            "Error",
                            JOptionPane.ERROR_MESSAGE);
                    }
                } else {
                    JOptionPane.showMessageDialog(this,
                        "Judge not found in the system.",
                        "Error",
                        JOptionPane.ERROR_MESSAGE);
                }
                
            } catch (Exception e) {
                JOptionPane.showMessageDialog(this,
                    "An error occurred while removing the judge:\n" + e.getMessage(),
                    "Error",
                    JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void removeSelectedLawyer() {
        int selectedRow = lawyersTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this,
                "Please select a lawyer to remove.",
                "No Selection",
                JOptionPane.WARNING_MESSAGE);
            return;
        }

        // Get lawyer ID from selected row
        int lawyerId = (Integer) lawyersModel.getValueAt(selectedRow, 0);
        String lawyerName = (String) lawyersModel.getValueAt(selectedRow, 1);

        // Confirm removal
        int result = JOptionPane.showConfirmDialog(this,
            "Are you sure you want to remove " + lawyerName + "?\n" +
            "This action cannot be undone and may affect related cases and departments.",
            "Confirm Removal",
            JOptionPane.YES_NO_OPTION,
            JOptionPane.WARNING_MESSAGE);

        if (result == JOptionPane.YES_OPTION) {
            try {
                // Find the lawyer object
                Lawyer lawyerToRemove = null;
                Map<Integer, Lawyer> allLawyers = court.getAllLawyers();
                
                for (Lawyer lawyer : allLawyers.values()) {
                    if (lawyer != null && lawyer.getId() == lawyerId) {
                        lawyerToRemove = lawyer;
                        break;
                    }
                }

                if (lawyerToRemove != null) {
                    // Remove lawyer from court
                    boolean removed = court.removeLawyer(lawyerToRemove);
                    
                    if (removed) {
                        JOptionPane.showMessageDialog(this,
                            "Lawyer " + lawyerName + " has been successfully removed.",
                            "Success",
                            JOptionPane.INFORMATION_MESSAGE);
                        
                        // Refresh the data
                        loadData();
                    } else {
                        JOptionPane.showMessageDialog(this,
                            "Failed to remove the lawyer. Please try again.",
                            "Error",
                            JOptionPane.ERROR_MESSAGE);
                    }
                } else {
                    JOptionPane.showMessageDialog(this,
                        "Lawyer not found in the system.",
                        "Error",
                        JOptionPane.ERROR_MESSAGE);
                }
                
            } catch (Exception e) {
                JOptionPane.showMessageDialog(this,
                    "An error occurred while removing the lawyer:\n" + e.getMessage(),
                    "Error",
                    JOptionPane.ERROR_MESSAGE);
                e.printStackTrace();
            }
        }
    }

    private void editSelectedEmployee() {
        int selectedTabIndex = tabbedPane.getSelectedIndex();
        
        if (selectedTabIndex == 0) {
            // Judges tab is active
            editSelectedJudge();
        } else if (selectedTabIndex == 1) {
            // Lawyers tab is active
            editSelectedLawyer();
        }
    }

    private void editSelectedJudge() {
        int selectedRow = judgesTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this,
                "Please select a judge to edit.",
                "No Selection",
                JOptionPane.WARNING_MESSAGE);
            return;
        }

        // Get judge ID from selected row
        int judgeId = (Integer) judgesModel.getValueAt(selectedRow, 0);
        
        // Check if this is the admin user
        if (judgeId == 123456789) {
            JOptionPane.showMessageDialog(this,
                "The admin user cannot be edited.",
                "Edit Restricted",
                JOptionPane.WARNING_MESSAGE);
            return;
        }

        try {
            // Find the judge object
            Judge judgeToEdit = null;
            Map<Integer, Judge> allJudges = court.getAllJudges();
            
            for (Judge judge : allJudges.values()) {
                if (judge != null && judge.getId() == judgeId) {
                    judgeToEdit = judge;
                    break;
                }
            }

            if (judgeToEdit != null) {
                EditJudgeFrame editFrame = new EditJudgeFrame(judgeToEdit, this);
                JDesktopPane desktopPane = getDesktopPane();
                if (desktopPane != null) {
                    desktopPane.add(editFrame);
                    editFrame.setVisible(true);
                } else {
                    JOptionPane.showMessageDialog(this, "Could not find the main application window to open the edit frame.", "Error", JOptionPane.ERROR_MESSAGE);
                }
            } else {
                JOptionPane.showMessageDialog(this,
                    "Judge not found in the system.",
                    "Error",
                    JOptionPane.ERROR_MESSAGE);
            }
            
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this,
                "An error occurred while opening the edit window:\n" + e.getMessage(),
                "Error",
                JOptionPane.ERROR_MESSAGE);
            e.printStackTrace();
        }
    }

    private void editSelectedLawyer() {
        int selectedRow = lawyersTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this,
                "Please select a lawyer to edit.",
                "No Selection",
                JOptionPane.WARNING_MESSAGE);
            return;
        }

        // Get lawyer ID from selected row
        int lawyerId = (Integer) lawyersModel.getValueAt(selectedRow, 0);

        try {
            // Find the lawyer object
            Lawyer lawyerToEdit = null;
            Map<Integer, Lawyer> allLawyers = court.getAllLawyers();
            
            for (Lawyer lawyer : allLawyers.values()) {
                if (lawyer != null && lawyer.getId() == lawyerId) {
                    lawyerToEdit = lawyer;
                    break;
                }
            }

            if (lawyerToEdit != null) {
                EditLawyerFrame editFrame = new EditLawyerFrame(lawyerToEdit, this);
                JDesktopPane desktopPane = getDesktopPane();
                if (desktopPane != null) {
                    desktopPane.add(editFrame);
                    editFrame.setVisible(true);
                } else {
                    JOptionPane.showMessageDialog(this, "Could not find the main application window to open the edit frame.", "Error", JOptionPane.ERROR_MESSAGE);
                }
            } else {
                JOptionPane.showMessageDialog(this,
                    "Lawyer not found in the system.",
                    "Error",
                    JOptionPane.ERROR_MESSAGE);
            }
            
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this,
                "An error occurred while opening the edit window:\n" + e.getMessage(),
                "Error",
                JOptionPane.ERROR_MESSAGE);
            e.printStackTrace();
        }
    }

    @Override
    public void addNotify() {
        super.addNotify();
        // Apply responsive sizing using UIUtils
        UIUtils.makeTableResponsive(this);
    }
}
