package view.admin;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableColumn;
import java.awt.*;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.text.SimpleDateFormat;
import java.util.Map;

import control.Court;
import model.*;
import view.common.UIConstants;
import view.common.UIUtils;

/**
 * Comprehensive data viewer frame for administrators.
 * Displays all system data in organized tabs with refresh capabilities.
 */
public class ViewAllDataFrame extends JInternalFrame {
    private static final long serialVersionUID = 1L;
    
    private Court court;
    private JTabbedPane tabbedPane;
    private SimpleDateFormat dateFormat;
    
    // Tables for each tab
    private JTable lawyersTable;
    private JTable judgesTable;
    private JTable casesTable;
    private JTable departmentsTable;
    private JTable verdictsTable;
    
    // Table models for each tab
    private DefaultTableModel lawyersModel;
    private DefaultTableModel judgesModel;
    private DefaultTableModel casesModel;
    private DefaultTableModel departmentsModel;
    private DefaultTableModel verdictsModel;
    
    // Status labels for record counts
    private JLabel lawyersStatusLabel;
    private JLabel judgesStatusLabel;
    private JLabel casesStatusLabel;
    private JLabel departmentsStatusLabel;
    private JLabel verdictsStatusLabel;

    public ViewAllDataFrame() {
        super("System Data Viewer", true, true, true, true);
        this.court = Court.getInstance();
        this.dateFormat = new SimpleDateFormat("yyyy-MM-dd");
        
        initializeComponents();
        setupLayout();
        loadAllData();
        makeResponsive();
        
        setDefaultCloseOperation(JInternalFrame.HIDE_ON_CLOSE);
    }

    private void initializeComponents() {
        tabbedPane = new JTabbedPane();
        tabbedPane.setFont(UIConstants.DEFAULT_FONT);
        
        // Create all tabs
        createLawyersTab();
        createJudgesTab();
        createCasesTab();
        createDepartmentsTab();
        createVerdictsTab();
    }

    private void setupLayout() {
        setLayout(new BorderLayout());
        add(tabbedPane, BorderLayout.CENTER);
        
        // Add a title panel
        JPanel titlePanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        titlePanel.setBackground(UIConstants.NAVY_BLUE);
        JLabel titleLabel = new JLabel("System Data Viewer");
        titleLabel.setFont(UIConstants.TITLE_FONT);
        titleLabel.setForeground(Color.WHITE);
        titlePanel.add(titleLabel);
        add(titlePanel, BorderLayout.NORTH);
    }

    private void createLawyersTab() {
        // Create table model
        String[] columnNames = {"ID", "Name", "Specialization", "License", "Salary", "Department"};
        lawyersModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        
        lawyersTable = new JTable(lawyersModel);
        setupTable(lawyersTable);
        
        // Create tab panel
        JPanel lawyersPanel = createTabPanel(lawyersTable, "lawyers");
        lawyersStatusLabel = createStatusLabel();
        addButtonsToPanel(lawyersPanel, lawyersStatusLabel, this::refreshLawyersData);
        
        tabbedPane.addTab("Lawyers", lawyersPanel);
    }

    private void createJudgesTab() {
        // Create table model
        String[] columnNames = {"ID", "Name", "Specialization", "License", "Salary", "Experience", "Department", "Assigned Cases"};
        judgesModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        
        judgesTable = new JTable(judgesModel);
        setupTable(judgesTable);
        
        // Create tab panel
        JPanel judgesPanel = createTabPanel(judgesTable, "judges");
        judgesStatusLabel = createStatusLabel();
        addButtonsToPanel(judgesPanel, judgesStatusLabel, this::refreshJudgesData);
        
        tabbedPane.addTab("Judges", judgesPanel);
    }

    private void createCasesTab() {
        // Create table model
        String[] columnNames = {"ID", "Accused", "Type", "Status", "Open Date", "Lawyer", "Assigned Judge"};
        casesModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        
        casesTable = new JTable(casesModel);
        setupTable(casesTable);
        
        // Create tab panel
        JPanel casesPanel = createTabPanel(casesTable, "cases");
        casesStatusLabel = createStatusLabel();
        addButtonsToPanel(casesPanel, casesStatusLabel, this::refreshCasesData);
        
        tabbedPane.addTab("Cases", casesPanel);
    }

    private void createDepartmentsTab() {
        // Create table model
        String[] columnNames = {"Number", "Name", "Manager", "Building", "Specialization", "Staff Count"};
        departmentsModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        
        departmentsTable = new JTable(departmentsModel);
        setupTable(departmentsTable);
        
        // Create tab panel
        JPanel departmentsPanel = createTabPanel(departmentsTable, "departments");
        departmentsStatusLabel = createStatusLabel();
        addButtonsToPanel(departmentsPanel, departmentsStatusLabel, this::refreshDepartmentsData);
        
        tabbedPane.addTab("Departments", departmentsPanel);
    }

    private void createVerdictsTab() {
        // Create table model
        String[] columnNames = {"ID", "Case ID", "Judge", "Summary", "Issue Date"};
        verdictsModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        
        verdictsTable = new JTable(verdictsModel);
        setupTable(verdictsTable);
        
        // Create tab panel
        JPanel verdictsPanel = createTabPanel(verdictsTable, "verdicts");
        verdictsStatusLabel = createStatusLabel();
        addButtonsToPanel(verdictsPanel, verdictsStatusLabel, this::refreshVerdictsData);
        
        tabbedPane.addTab("Verdicts", verdictsPanel);
    }

    private void setupTable(JTable table) {
        table.setFont(UIConstants.DEFAULT_FONT);
        table.getTableHeader().setFont(UIConstants.DEFAULT_FONT);
        table.getTableHeader().setBackground(UIConstants.NAVY_BLUE);
        table.getTableHeader().setForeground(Color.WHITE);
        table.setRowHeight(25);
        table.setGridColor(Color.LIGHT_GRAY);
        table.setSelectionBackground(UIConstants.GOLD);
        table.setSelectionForeground(UIConstants.DARK_TEXT);
        
        // Auto-resize columns
        table.setAutoResizeMode(JTable.AUTO_RESIZE_ALL_COLUMNS);
    }

    private JPanel createTabPanel(JTable table, String tabName) {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        // Add scrollable table
        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setPreferredSize(new Dimension(800, 400));
        panel.add(scrollPane, BorderLayout.CENTER);
        
        return panel;
    }

    private JLabel createStatusLabel() {
        JLabel label = new JLabel("Records: 0");
        label.setFont(UIConstants.DEFAULT_FONT);
        label.setForeground(UIConstants.DARK_TEXT);
        return label;
    }

    private void addButtonsToPanel(JPanel panel, JLabel statusLabel, Runnable refreshAction) {
        // Create button panel
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        
        // Refresh button
        JButton refreshButton = UIUtils.createPrimaryButton("Refresh");
        refreshButton.addActionListener(e -> refreshAction.run());
        
        buttonPanel.add(refreshButton);
        buttonPanel.add(Box.createHorizontalStrut(20));
        buttonPanel.add(statusLabel);
        
        panel.add(buttonPanel, BorderLayout.SOUTH);
    }

    private void loadAllData() {
        refreshLawyersData();
        refreshJudgesData();
        refreshCasesData();
        refreshDepartmentsData();
        refreshVerdictsData();
    }

    private void refreshLawyersData() {
        lawyersModel.setRowCount(0);
        Map<Integer, Lawyer> lawyers = court.getAllLawyers();
        
        for (Lawyer lawyer : lawyers.values()) {
            if (lawyer != null) {
                Object[] row = {
                    lawyer.getId(),
                    lawyer.getFirstName() + " " + lawyer.getLastName(),
                    lawyer.getSpecialization(),
                    lawyer.getLicenseNumber(),
                    String.format("$%.2f", lawyer.getSalary()),
                    lawyer.getDepartment() != null ? lawyer.getDepartment().getName() : "None"
                };
                lawyersModel.addRow(row);
            }
        }
        
        lawyersStatusLabel.setText("Records: " + lawyersModel.getRowCount());
    }

    private void refreshJudgesData() {
        judgesModel.setRowCount(0);
        Map<Integer, Judge> judges = court.getSelectableJudges();
        
        for (Judge judge : judges.values()) {
            if (judge != null) {
                // Build cases handled list - casesHandled now contains ALL assigned cases
                StringBuilder casesHandled = new StringBuilder();
                if (judge.getCasesHandled() != null && !judge.getCasesHandled().isEmpty()) {
                    for (int i = 0; i < judge.getCasesHandled().size(); i++) {
                        Case c = judge.getCasesHandled().get(i);
                        if (c != null && c.getCode() != null) {
                            casesHandled.append(c.getCode());
                            if (i < judge.getCasesHandled().size() - 1) {
                                casesHandled.append(", ");
                            }
                        }
                    }
                } else {
                    casesHandled.append("None");
                }
                
                Object[] row = {
                    judge.getId(),
                    judge.getFirstName() + " " + judge.getLastName(),
                    judge.getSpecialization(),
                    judge.getLicenseNumber(),
                    String.format("$%.2f", judge.getSalary()),
                    judge.getExperienceYear() + " years",
                    judge.getDepartment() != null ? judge.getDepartment().getName() : "None",
                    casesHandled.toString()
                };
                judgesModel.addRow(row);
            }
        }
        
        judgesStatusLabel.setText("Records: " + judgesModel.getRowCount());
    }

    private void refreshCasesData() {
        casesModel.setRowCount(0);
        Map<String, Case> cases = court.getAllCases();
        Map<Integer, Judge> judges = court.getSelectableJudges();
        
        for (Case caseObj : cases.values()) {
            if (caseObj != null) {
                
                // Get case details
                String caseCode = caseObj.getCode();
                String accusedName = caseObj.getAccused() != null ? 
                    caseObj.getAccused().getFirstName() + " " + caseObj.getAccused().getLastName() : "Unknown";
                String caseType = caseObj.getCaseType() != null ? caseObj.getCaseType().toString() : "Unknown";
                String caseStatus = caseObj.getCaseStatus() != null ? caseObj.getCaseStatus().toString() : "Unknown";
                String openDate = caseObj.getOpenDate() != null ? dateFormat.format(caseObj.getOpenDate()) : "Unknown";
                String lawyerName = caseObj.getLawyer() != null ? 
                    caseObj.getLawyer().getFirstName() + " " + caseObj.getLawyer().getLastName() : "None";
                
                // Find the judge assigned to this case - Only check casesHandled
                // (casesPresided is now a subset of casesHandled)
                Judge assignedJudge = null;
                for (Judge judge : judges.values()) {
                    if (judge != null && judge.getCasesHandled() != null) {
                        if (judge.getCasesHandled().contains(caseObj)) {
                            assignedJudge = judge;
                            break;
                        }
                    }
                }
                
                String assignedJudgeText;
                if (assignedJudge == null) {
                    assignedJudgeText = "No Judge Assigned";
                } else {
                    assignedJudgeText = assignedJudge.getFirstName() + " " + assignedJudge.getLastName();
                }
                
                Object[] row = {
                    caseCode,
                    accusedName,
                    caseType,
                    caseStatus,
                    openDate,
                    lawyerName,
                    assignedJudgeText
                };
                casesModel.addRow(row);
            }
        }
        
        casesStatusLabel.setText("Records: " + casesModel.getRowCount());
    }

    private void refreshDepartmentsData() {
        departmentsModel.setRowCount(0);
        Map<Integer, Department> departments = court.getAllDepartments();
        
        for (Department dept : departments.values()) {
            if (dept != null) {
                int staffCount = 0;
                if (dept.getJudgesList() != null) staffCount += dept.getJudgesList().size();
                if (dept.getLawyersList() != null) staffCount += dept.getLawyersList().size();
                
                Object[] row = {
                    dept.getNumber(),
                    dept.getName(),
                    dept.getManager() != null ? 
                        dept.getManager().getFirstName() + " " + dept.getManager().getLastName() : "None",
                    dept.getBuilding(),
                    dept.getSpecialization(),
                    staffCount
                };
                departmentsModel.addRow(row);
            }
        }
        
        departmentsStatusLabel.setText("Records: " + departmentsModel.getRowCount());
    }

    private void refreshVerdictsData() {
        verdictsModel.setRowCount(0);
        Map<Integer, Verdict> verdicts = court.getAllVerdicts();
        
        for (Verdict verdict : verdicts.values()) {
            if (verdict != null) {
                Object[] row = {
                    verdict.getVerdictID(),
                    verdict.getCaseObj() != null ? verdict.getCaseObj().getCode() : "Unknown",
                    verdict.getJudge() != null ? 
                        verdict.getJudge().getFirstName() + " " + verdict.getJudge().getLastName() : "Unknown",
                    verdict.getVerdictSummary(),
                    verdict.getIssuedDate() != null ? dateFormat.format(verdict.getIssuedDate()) : "Unknown"
                };
                verdictsModel.addRow(row);
            }
        }
        
        verdictsStatusLabel.setText("Records: " + verdictsModel.getRowCount());
    }

    private void makeResponsive() {
        addComponentListener(new ComponentAdapter() {
            @Override
            public void componentResized(ComponentEvent e) {
                adjustColumnWidths();
            }
        });
        
        // Set initial size to 90% of parent
        SwingUtilities.invokeLater(() -> {
            Container parent = getParent();
            if (parent != null) {
                Dimension parentSize = parent.getSize();
                int width = (int) (parentSize.width * 0.9);
                int height = (int) (parentSize.height * 0.9);
                setSize(Math.max(800, width), Math.max(600, height));
                setLocation((parentSize.width - getWidth()) / 2, 
                           (parentSize.height - getHeight()) / 2);
            } else {
                setSize(900, 700);
            }
            adjustColumnWidths();
        });
    }

    private void adjustColumnWidths() {
        adjustTableColumnWidths(lawyersTable);
        adjustTableColumnWidths(judgesTable);
        adjustTableColumnWidths(casesTable);
        adjustTableColumnWidths(departmentsTable);
        adjustTableColumnWidths(verdictsTable);
    }

    private void adjustTableColumnWidths(JTable table) {
        if (table != null && table.getColumnModel().getColumnCount() > 0) {
            int totalWidth = table.getParent().getWidth() - 20;
            int columnCount = table.getColumnCount();
            
            // Set specific widths for different column types
            for (int i = 0; i < columnCount; i++) {
                TableColumn column = table.getColumnModel().getColumn(i);
                String columnName = table.getColumnName(i);
                
                if (columnName.equals("ID") || columnName.equals("Number")) {
                    column.setPreferredWidth(totalWidth * 8 / 100);
                } else if (columnName.equals("Name") || columnName.equals("Accused")) {
                    column.setPreferredWidth(totalWidth * 20 / 100);
                } else if (columnName.equals("Summary")) {
                    column.setPreferredWidth(totalWidth * 25 / 100);
                } else {
                    column.setPreferredWidth(totalWidth * 15 / 100);
                }
            }
        }
    }

    @Override
    public void addNotify() {
        super.addNotify();
        makeResponsive();
    }
}
