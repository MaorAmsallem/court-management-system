package view;

import control.Court;
import enums.Specialization;
import enums.Status;
import model.Case;
import model.Judge;
import model.Lawyer;
import model.Verdict;
import view.common.UIConstants;
import view.common.UIUtils;

import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;
import java.awt.*;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.List;
import java.util.concurrent.TimeUnit;

/**
 * Enhanced case management system with smart filtering, color-coded status, and automated alerts.
 */
public class SmartCaseManagementFrame extends JInternalFrame {
    
    private static final SimpleDateFormat DATE_FORMAT = new SimpleDateFormat("dd/MM/yyyy");
    
    // Search and filter components
    private JTextField searchField;
    private JComboBox<String> caseTypeFilter;
    private JTextField fromDateField;
    private JTextField toDateField;
    
    // Table components
    private JTable caseTable;
    private DefaultTableModel tableModel;
    private TableRowSorter<DefaultTableModel> sorter;
    
    // Statistics labels
    private JLabel totalCasesLabel;
    private JLabel urgentCasesLabel;
    private JLabel completedCasesLabel;
    
    // Data
    private java.util.List<Case> allCases;
    
    // Filter parameters for user-specific views
    private Integer filterUserId = null;
    private String filterUserType = null; // "JUDGE", "LAWYER", or null for admin
    
    public SmartCaseManagementFrame() {
        super("Smart Case Management System", true, true, true, true);
        initializeComponents();
        setupLayout();
        loadData();
        updateStatistics();
        checkUpcomingHearings();
        
        // Apply responsive sizing (95% of parent)
        UIUtils.makeInternalFrameResponsive(this, 0.95, 0.95, 1000, 700);
    }
    
    /**
     * Constructor for user-specific filtered view
     * @param userId ID of the user (judge or lawyer)
     * @param userType "JUDGE" or "LAWYER"
     */
    public SmartCaseManagementFrame(int userId, String userType) {
        super("Smart Case Management System - " + userType + " View", true, true, true, true);
        this.filterUserId = userId;
        this.filterUserType = userType;
        
        initializeComponents();
        setupLayout();
        loadData();
        updateStatistics();
        checkUpcomingHearings();
        
        // Apply responsive sizing (95% of parent)
        UIUtils.makeInternalFrameResponsive(this, 0.95, 0.95, 1000, 700);
    }
    
    private void initializeComponents() {
        // Search and filter components
        searchField = new JTextField(20);
        searchField.setFont(UIConstants.DEFAULT_FONT);
        
        // Case type filter - add "All Types" option
        String[] caseTypes = new String[Specialization.values().length + 1];
        caseTypes[0] = "All Types";
        for (int i = 0; i < Specialization.values().length; i++) {
            caseTypes[i + 1] = Specialization.values()[i].toString();
        }
        caseTypeFilter = new JComboBox<>(caseTypes);
        caseTypeFilter.setFont(UIConstants.DEFAULT_FONT);
        
        fromDateField = new JTextField(10);
        fromDateField.setFont(UIConstants.DEFAULT_FONT);
        fromDateField.setToolTipText("dd/MM/yyyy");
        
        toDateField = new JTextField(10);
        toDateField.setFont(UIConstants.DEFAULT_FONT);
        toDateField.setToolTipText("dd/MM/yyyy");
        
        // Table setup
        String[] columnNames = {
            "Case Code", "Accused Name", "Lawyer Name", "Judge Name", "Open Date", "Status"
        };
        tableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false; // Make table read-only
            }
        };
        
        caseTable = new JTable(tableModel);
        caseTable.setFont(UIConstants.DEFAULT_FONT);
        caseTable.setRowHeight(25);
        caseTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        
        // Setup table sorting
        sorter = new TableRowSorter<>(tableModel);
        caseTable.setRowSorter(sorter);
        
        // Custom cell renderers
        setupTableRenderers();
        
        // Statistics labels
        totalCasesLabel = new JLabel("Total Cases: 0");
        totalCasesLabel.setFont(UIConstants.DEFAULT_BOLD_FONT);
        
        urgentCasesLabel = new JLabel("Urgent Cases: 0");
        urgentCasesLabel.setFont(UIConstants.DEFAULT_BOLD_FONT);
        urgentCasesLabel.setForeground(Color.RED);
        
        completedCasesLabel = new JLabel("Completed: 0");
        completedCasesLabel.setFont(UIConstants.DEFAULT_BOLD_FONT);
        completedCasesLabel.setForeground(new Color(0, 128, 0));
        
        // Add real-time filtering listeners
        setupFilterListeners();
    }
    
    private void setupTableRenderers() {
        // Status column renderer with color coding
        caseTable.getColumnModel().getColumn(5).setCellRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, 
                    boolean hasFocus, int row, int column) {
                Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                
                if (!isSelected && value != null) {
                    String status = value.toString();
                    switch (status.toLowerCase()) {
                        case "inprocess":
                            c.setBackground(Color.ORANGE);
                            c.setForeground(Color.BLACK);
                            break;
                        case "finished":
                            c.setBackground(Color.GREEN);
                            c.setForeground(Color.WHITE);
                            break;
                        case "open":
                            c.setBackground(Color.BLUE);
                            c.setForeground(Color.WHITE);
                            break;
                        default:
                            c.setBackground(table.getBackground());
                            c.setForeground(table.getForeground());
                    }
                } else if (isSelected) {
                    c.setBackground(table.getSelectionBackground());
                    c.setForeground(table.getSelectionForeground());
                }
                
                return c;
            }
        });
    }
    
    private void setupFilterListeners() {
        // Real-time search filtering
        searchField.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
            @Override
            public void insertUpdate(javax.swing.event.DocumentEvent e) { applyFilters(); }
            @Override
            public void removeUpdate(javax.swing.event.DocumentEvent e) { applyFilters(); }
            @Override
            public void changedUpdate(javax.swing.event.DocumentEvent e) { applyFilters(); }
        });
        
        // Combo box listeners
        caseTypeFilter.addActionListener(e -> applyFilters());
        
        // Date field listeners for real-time filtering
        fromDateField.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
            @Override
            public void insertUpdate(javax.swing.event.DocumentEvent e) { applyFilters(); }
            @Override
            public void removeUpdate(javax.swing.event.DocumentEvent e) { applyFilters(); }
            @Override
            public void changedUpdate(javax.swing.event.DocumentEvent e) { applyFilters(); }
        });
        
        toDateField.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
            @Override
            public void insertUpdate(javax.swing.event.DocumentEvent e) { applyFilters(); }
            @Override
            public void removeUpdate(javax.swing.event.DocumentEvent e) { applyFilters(); }
            @Override
            public void changedUpdate(javax.swing.event.DocumentEvent e) { applyFilters(); }
        });
    }
    
    private void setupLayout() {
        setLayout(new BorderLayout());
        setBackground(UIConstants.LIGHT_BACKGROUND);
        
        // TOP PANEL - Smart Search & Filters
        JPanel topPanel = createTopPanel();
        add(topPanel, BorderLayout.NORTH);
        
        // CENTER PANEL - Enhanced Case Table
        JPanel centerPanel = createCenterPanel();
        add(centerPanel, BorderLayout.CENTER);
        
        // BOTTOM PANEL - Actions and Stats
        JPanel bottomPanel = createBottomPanel();
        add(bottomPanel, BorderLayout.SOUTH);
    }
    
    private JPanel createTopPanel() {
        JPanel topPanel = new JPanel(new GridBagLayout());
        topPanel.setBackground(UIConstants.LIGHT_BACKGROUND);
        topPanel.setBorder(BorderFactory.createTitledBorder(
            BorderFactory.createLineBorder(UIConstants.NAVY_BLUE, 2),
            "Smart Search & Filters",
            0, 0, UIConstants.TITLE_FONT, UIConstants.NAVY_BLUE
        ));
        
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.anchor = GridBagConstraints.WEST;
        
        // First row - Search and Type filter
        gbc.gridx = 0; gbc.gridy = 0;
        topPanel.add(new JLabel("Search by Accused:"), gbc);
        gbc.gridx = 1;
        topPanel.add(searchField, gbc);
        
        gbc.gridx = 2;
        topPanel.add(new JLabel("Case Type:"), gbc);
        gbc.gridx = 3;
        topPanel.add(caseTypeFilter, gbc);
        
        // Second row - Date range filters
        gbc.gridx = 0; gbc.gridy = 1;
        topPanel.add(new JLabel("From Date:"), gbc);
        gbc.gridx = 1;
        topPanel.add(fromDateField, gbc);
        
        gbc.gridx = 2;
        topPanel.add(new JLabel("To Date:"), gbc);
        gbc.gridx = 3;
        topPanel.add(toDateField, gbc);
        
        // Third row - Buttons
        gbc.gridx = 0; gbc.gridy = 2;
        gbc.gridwidth = 2;
        JButton applyButton = UIUtils.createPrimaryButton("Apply Filters");
        applyButton.addActionListener(e -> applyFilters());
        topPanel.add(applyButton, gbc);
        
        gbc.gridx = 2;
        JButton clearButton = UIUtils.createPrimaryButton("Clear Filters");
        clearButton.addActionListener(e -> clearFilters());
        topPanel.add(clearButton, gbc);
        
        return topPanel;
    }
    
    private JPanel createCenterPanel() {
        JPanel centerPanel = new JPanel(new BorderLayout());
        centerPanel.setBackground(UIConstants.LIGHT_BACKGROUND);
        centerPanel.setBorder(BorderFactory.createTitledBorder(
            BorderFactory.createLineBorder(UIConstants.NAVY_BLUE, 2),
            "Case Table",
            0, 0, UIConstants.TITLE_FONT, UIConstants.NAVY_BLUE
        ));
        
        JScrollPane scrollPane = new JScrollPane(caseTable);
        scrollPane.setPreferredSize(new Dimension(800, 400));
        centerPanel.add(scrollPane, BorderLayout.CENTER);
        
        return centerPanel;
    }
    
    private JPanel createBottomPanel() {
        JPanel bottomPanel = new JPanel(new BorderLayout());
        bottomPanel.setBackground(UIConstants.LIGHT_BACKGROUND);
        bottomPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        // Action buttons panel
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        buttonPanel.setBackground(UIConstants.LIGHT_BACKGROUND);
        
        JButton viewDetailsButton = UIUtils.createPrimaryButton("View Details");
        
        // Add action listeners
        viewDetailsButton.addActionListener(e -> showCaseDetails());
        
        buttonPanel.add(viewDetailsButton);
        
        // Statistics panel
        JPanel statsPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        statsPanel.setBackground(UIConstants.LIGHT_BACKGROUND);
        statsPanel.add(totalCasesLabel);
        statsPanel.add(Box.createHorizontalStrut(20));
        statsPanel.add(urgentCasesLabel);
        statsPanel.add(Box.createHorizontalStrut(20));
        statsPanel.add(completedCasesLabel);
        
        bottomPanel.add(buttonPanel, BorderLayout.WEST);
        bottomPanel.add(statsPanel, BorderLayout.EAST);
        
        return bottomPanel;
    }
    
    private void loadData() {
        Court court = Court.getInstance();
        java.util.Collection<Case> allCourtCases = court.getAllCases().values();
        
        // Filter cases based on user type and ID
        if (filterUserId != null && filterUserType != null) {
            allCases = new ArrayList<>();
            for (Case caseItem : allCourtCases) {
                boolean shouldInclude = false;
                
                if ("JUDGE".equals(filterUserType)) {
                    // Include cases where this judge is assigned through verdict
                    Verdict verdict = caseItem.getVerdict();
                    if (verdict != null) {
                        Judge caseJudge = verdict.getJudge();
                        if (caseJudge != null && caseJudge.getId() == filterUserId) {
                            shouldInclude = true;
                        }
                    }
                } else if ("LAWYER".equals(filterUserType)) {
                    // Include cases where this lawyer is assigned
                    Lawyer caseLawyer = caseItem.getLawyer();
                    if (caseLawyer != null && caseLawyer.getId() == filterUserId) {
                        shouldInclude = true;
                    }
                }
                
                if (shouldInclude) {
                    allCases.add(caseItem);
                }
            }
        } else {
            // Admin view - show all cases
            allCases = new ArrayList<>(allCourtCases);
        }
        
        refreshTable();
    }
    
    private void refreshTable() {
        tableModel.setRowCount(0); // Clear existing rows
        
        for (Case caseItem : allCases) {
            Object[] row = createTableRow(caseItem);
            tableModel.addRow(row);
        }
        
        updateStatistics();
    }
    
    private Object[] createTableRow(Case caseItem) {
        String caseCode = caseItem.getCode();
        String accused = (caseItem.getAccused() != null) ? 
            caseItem.getAccused().getFirstName() + " " + caseItem.getAccused().getLastName() : "N/A";
        String lawyer = (caseItem.getLawyer() != null) ? 
            caseItem.getLawyer().getFirstName() + " " + caseItem.getLawyer().getLastName() : "N/A";
        String judge = getJudgeForCase(caseItem);
        String openDate = DATE_FORMAT.format(caseItem.getOpenDate());
        String status = mapStatusForDisplay(caseItem.getStatus());
        
        return new Object[]{caseCode, accused, lawyer, judge, openDate, status};
    }
    
    private String getJudgeForCase(Case caseItem) {
        // Try to find judge from verdict
        if (caseItem.getVerdict() != null) {
            // Note: In the current model, we don't have direct access to judge from verdict
            // This would need to be implemented in the Court system
            return "Assigned"; // Placeholder
        }
        return "Not Assigned";
    }
    
    private String mapStatusForDisplay(Status status) {
        switch (status) {
            case inProcess: return "In Process";
            case finished: return "Finished";
            case canceled: return "Open"; // Map canceled to "Open" for display
            default: return status.toString();
        }
    }
    
    private long calculateDaysOpen(Date openDate) {
        long diffInMillies = Math.abs(new Date().getTime() - openDate.getTime());
        return TimeUnit.DAYS.convert(diffInMillies, TimeUnit.MILLISECONDS);
    }
    
    private void applyFilters() {
        List<RowFilter<Object, Object>> filters = new ArrayList<>();
        
        // Search filter by accused name
        String searchText = searchField.getText().trim();
        if (!searchText.isEmpty()) {
            filters.add(RowFilter.regexFilter("(?i)" + searchText, 1)); // Filter by accused name (column 1)
        }
        
        // Case type filter
        String selectedType = (String) caseTypeFilter.getSelectedItem();
        if (selectedType != null && !selectedType.equals("All Types")) {
            // Filter by case type - need to check against the actual case data
            filters.add(new RowFilter<Object, Object>() {
                @Override
                public boolean include(Entry<? extends Object, ? extends Object> entry) {
                    String caseCode = (String) entry.getValue(0);
                    // Find the case and check its type
                    Case caseItem = allCases.stream()
                        .filter(c -> c.getCode().equals(caseCode))
                        .findFirst()
                        .orElse(null);
                    if (caseItem != null) {
                        return caseItem.getCaseType().toString().equals(selectedType);
                    }
                    return false;
                }
            });
        }
        
        // Date range filters
        addDateRangeFilter(filters);
        
        // Apply combined filters
        if (!filters.isEmpty()) {
            sorter.setRowFilter(RowFilter.andFilter(filters));
        } else {
            sorter.setRowFilter(null);
        }
        
        updateStatistics();
    }
    
    private void addDateRangeFilter(List<RowFilter<Object, Object>> filters) {
        String fromDateText = fromDateField.getText().trim();
        String toDateText = toDateField.getText().trim();
        
        if (!fromDateText.isEmpty() || !toDateText.isEmpty()) {
            try {
                Date fromDate = fromDateText.isEmpty() ? null : DATE_FORMAT.parse(fromDateText);
                Date toDate = toDateText.isEmpty() ? null : DATE_FORMAT.parse(toDateText);
                
                filters.add(new RowFilter<Object, Object>() {
                    @Override
                    public boolean include(Entry<? extends Object, ? extends Object> entry) {
                        try {
                            String dateStr = (String) entry.getValue(4); // Open date column
                            Date entryDate = DATE_FORMAT.parse(dateStr);
                            
                            if (fromDate != null && entryDate.before(fromDate)) {
                                return false;
                            }
                            if (toDate != null && entryDate.after(toDate)) {
                                return false;
                            }
                            return true;
                        } catch (ParseException e) {
                            return true; // Include if parsing fails
                        }
                    }
                });
            } catch (ParseException e) {
                JOptionPane.showMessageDialog(this, 
                    "Invalid date format. Please use dd/MM/yyyy", 
                    "Date Format Error", 
                    JOptionPane.ERROR_MESSAGE);
            }
        }
    }
    
    private void clearFilters() {
        searchField.setText("");
        caseTypeFilter.setSelectedIndex(0);
        fromDateField.setText("");
        toDateField.setText("");
        sorter.setRowFilter(null);
        updateStatistics();
    }
    
    private void updateStatistics() {
        int totalVisible = caseTable.getRowCount();
        int inProcessCount = 0;
        int completedCount = 0;
        
        for (int i = 0; i < totalVisible; i++) {
            String status = (String) caseTable.getValueAt(i, 5); // Status column
            
            if ("In Process".equals(status)) {
                inProcessCount++;
            }
            if ("Finished".equals(status)) {
                completedCount++;
            }
        }
        
        totalCasesLabel.setText("Total Cases: " + totalVisible);
        urgentCasesLabel.setText("In Process: " + inProcessCount);
        completedCasesLabel.setText("Completed: " + completedCount);
    }
    
    private void showCaseDetails() {
        int selectedRow = caseTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, 
                "Please select a case to view details.", 
                "No Selection", 
                JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        
        // Convert view row to model row in case of sorting/filtering
        int modelRow = caseTable.convertRowIndexToModel(selectedRow);
        String caseId = (String) tableModel.getValueAt(modelRow, 0);
        
        // Find the actual case object
        Case selectedCase = allCases.stream()
            .filter(c -> c.getCode().equals(caseId))
            .findFirst()
            .orElse(null);
        
        if (selectedCase != null) {
            showCaseDetailsDialog(selectedCase);
        }
    }
    
    private void showCaseDetailsDialog(Case caseItem) {
        StringBuilder details = new StringBuilder();
        details.append("Case ID: ").append(caseItem.getCode()).append("\n");
        details.append("Accused: ").append(caseItem.getAccused() != null ? 
            caseItem.getAccused().getFirstName() + " " + caseItem.getAccused().getLastName() : "N/A").append("\n");
        details.append("Type: ").append(caseItem.getCaseType()).append("\n");
        details.append("Status: ").append(caseItem.getStatus()).append("\n");
        details.append("Open Date: ").append(DATE_FORMAT.format(caseItem.getOpenDate())).append("\n");
        details.append("Days Open: ").append(calculateDaysOpen(caseItem.getOpenDate())).append("\n");
        details.append("Lawyer: ").append(caseItem.getLawyer() != null ? 
            caseItem.getLawyer().getFirstName() + " " + caseItem.getLawyer().getLastName() : "N/A").append("\n");
        if (caseItem.getVerdict() != null) {
            details.append("Verdict: ").append(caseItem.getVerdict().toString()).append("\n");
        }
        
        JOptionPane.showMessageDialog(this, 
            details.toString(), 
            "Case Details", 
            JOptionPane.INFORMATION_MESSAGE);
    }
    
    
    /**
     * Checks for cases with hearings within 7 days and shows notifications.
     * This is a placeholder implementation since the current model doesn't have hearing dates.
     */
    private void checkUpcomingHearings() {
        List<Case> upcomingCases = new ArrayList<>();
        
        // Check for cases that are in process and have been open for a while
        // This is a simplified implementation - in a real system, you'd have hearing dates
        for (Case caseItem : allCases) {
            if (caseItem.getStatus() == Status.inProcess) {
                long daysOpen = calculateDaysOpen(caseItem.getOpenDate());
                // Simulate upcoming hearings for cases that have been open for 30, 60, or 90 days
                if (daysOpen % 30 == 0 && daysOpen > 0) {
                    upcomingCases.add(caseItem);
                }
            }
        }
        
        if (!upcomingCases.isEmpty()) {
            showHearingAlerts(upcomingCases);
        }
    }
    
    private void showHearingAlerts(List<Case> upcomingCases) {
        StringBuilder message = new StringBuilder();
        message.append("Upcoming Hearing Alerts:\n\n");
        
        for (Case caseItem : upcomingCases) {
            message.append("Case: ").append(caseItem.getCode()).append("\n");
            message.append("Accused: ").append(caseItem.getAccused() != null ? 
                caseItem.getAccused().getFirstName() + " " + caseItem.getAccused().getLastName() : "N/A").append("\n");
            message.append("Lawyer: ").append(caseItem.getLawyer() != null ? 
                caseItem.getLawyer().getFirstName() + " " + caseItem.getLawyer().getLastName() : "N/A").append("\n");
            message.append("Days Open: ").append(calculateDaysOpen(caseItem.getOpenDate())).append("\n");
            message.append("---\n");
        }
        
        JOptionPane.showMessageDialog(this, 
            message.toString(), 
            "Hearing Alerts", 
            JOptionPane.WARNING_MESSAGE);
    }
}
