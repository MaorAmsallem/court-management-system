package view;

import control.Court;
import enums.Specialization;
import enums.Status;
import model.Verdict;
import model.Case;
import view.common.UIConstants;
import view.common.UIUtils;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

/**
 * Frame for displaying and managing public verdicts.
 * Allows filtering by category, keyword search, and downloading verdict text files.
 */
public class PublicVerdictsFrame extends JFrame {
    private static final long serialVersionUID = 1L;
    private static final SimpleDateFormat DATE_FORMAT = new SimpleDateFormat("dd/MM/yyyy");
    
    // Components
    private JComboBox<String> categoryFilter;
    private JTextField keywordField;
    private JTable verdictsTable;
    private DefaultTableModel tableModel;
    private TableRowSorter<DefaultTableModel> sorter;
    private JButton refreshButton;
    
    // Data
    private List<Verdict> allPublicVerdicts;
    
    public PublicVerdictsFrame() {
        super("Public Verdicts Viewer");
        initializeComponents();
        setupLayout();
        loadPublicVerdicts();
        refreshTable();
        
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setSize(1000, 700);
        setLocationRelativeTo(null);
    }
    
    private void initializeComponents() {
        // Category filter
        String[] categories = {"All Categories", "criminal", "family", "damages", "contractLaw"};
        categoryFilter = new JComboBox<>(categories);
        categoryFilter.setFont(UIConstants.DEFAULT_FONT);
        categoryFilter.addActionListener(e -> applyFilters());
        
        // Keyword search field
        keywordField = new JTextField(20);
        keywordField.setFont(UIConstants.DEFAULT_FONT);
        keywordField.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
            @Override
            public void insertUpdate(javax.swing.event.DocumentEvent e) { applyFilters(); }
            @Override
            public void removeUpdate(javax.swing.event.DocumentEvent e) { applyFilters(); }
            @Override
            public void changedUpdate(javax.swing.event.DocumentEvent e) { applyFilters(); }
        });
        
        // Table setup
        String[] columnNames = {
            "Verdict ID", "Case Code", "Judge Name", "Issue Date", "Short Description", "Action"
        };
        tableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return column == 5; // Only the Action column is editable (for buttons)
            }
        };
        
        verdictsTable = new JTable(tableModel);
        verdictsTable.setFont(UIConstants.DEFAULT_FONT);
        verdictsTable.setRowHeight(30);
        verdictsTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        
        // Setup table sorting
        sorter = new TableRowSorter<>(tableModel);
        verdictsTable.setRowSorter(sorter);
        
        // Setup custom renderer and editor for download buttons
        setupDownloadColumn();
        
        // Refresh button
        refreshButton = UIUtils.createPrimaryButton("Refresh");
        refreshButton.addActionListener(e -> {
            loadPublicVerdicts();
            refreshTable();
        });
    }
    
    private void setupDownloadColumn() {
        // Custom button renderer for the Action column
        verdictsTable.getColumnModel().getColumn(5).setCellRenderer(new javax.swing.table.TableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected,
                    boolean hasFocus, int row, int column) {
                JButton button = new JButton("Download");
                button.setFont(UIConstants.DEFAULT_FONT);
                return button;
            }
        });
        
        // Custom button editor for the Action column
        verdictsTable.getColumnModel().getColumn(5).setCellEditor(new javax.swing.DefaultCellEditor(new JCheckBox()) {
            private JButton button;
            private String verdictId;
            
            @Override
            public Component getTableCellEditorComponent(JTable table, Object value, boolean isSelected,
                    int row, int column) {
                button = new JButton("Download");
                button.setFont(UIConstants.DEFAULT_FONT);
                verdictId = (String) table.getValueAt(row, 0); // Get Verdict ID
                
                button.addActionListener(e -> {
                    downloadVerdict(verdictId);
                    fireEditingStopped();
                });
                
                return button;
            }
            
            @Override
            public Object getCellEditorValue() {
                return "Download";
            }
        });
    }
    
    private void setupLayout() {
        setLayout(new BorderLayout());
        getContentPane().setBackground(UIConstants.LIGHT_BACKGROUND);
        
        // TOP PANEL - Filters
        JPanel topPanel = createFilterPanel();
        add(topPanel, BorderLayout.NORTH);
        
        // CENTER PANEL - Table
        JPanel centerPanel = createTablePanel();
        add(centerPanel, BorderLayout.CENTER);
        
        // BOTTOM PANEL - Status and actions
        JPanel bottomPanel = createBottomPanel();
        add(bottomPanel, BorderLayout.SOUTH);
    }
    
    private JPanel createFilterPanel() {
        JPanel filterPanel = new JPanel(new GridBagLayout());
        filterPanel.setBackground(UIConstants.LIGHT_BACKGROUND);
        filterPanel.setBorder(BorderFactory.createTitledBorder(
            BorderFactory.createLineBorder(UIConstants.NAVY_BLUE, 2),
            "Search & Filter Public Verdicts",
            0, 0, UIConstants.TITLE_FONT, UIConstants.NAVY_BLUE
        ));
        
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.anchor = GridBagConstraints.WEST;
        
        // Category filter
        gbc.gridx = 0; gbc.gridy = 0;
        filterPanel.add(new JLabel("Category:"), gbc);
        gbc.gridx = 1;
        filterPanel.add(categoryFilter, gbc);
        
        // Keyword search
        gbc.gridx = 2;
        filterPanel.add(new JLabel("Keyword Search:"), gbc);
        gbc.gridx = 3;
        filterPanel.add(keywordField, gbc);
        
        // Clear filters button
        gbc.gridx = 4;
        JButton clearButton = new JButton("Clear Filters");
        clearButton.setFont(UIConstants.DEFAULT_FONT);
        clearButton.addActionListener(e -> clearFilters());
        filterPanel.add(clearButton, gbc);
        
        return filterPanel;
    }
    
    private JPanel createTablePanel() {
        JPanel tablePanel = new JPanel(new BorderLayout());
        tablePanel.setBackground(UIConstants.LIGHT_BACKGROUND);
        tablePanel.setBorder(BorderFactory.createTitledBorder(
            BorderFactory.createLineBorder(UIConstants.NAVY_BLUE, 2),
            "Public Verdicts",
            0, 0, UIConstants.TITLE_FONT, UIConstants.NAVY_BLUE
        ));
        
        JScrollPane scrollPane = new JScrollPane(verdictsTable);
        scrollPane.setPreferredSize(new Dimension(950, 400));
        tablePanel.add(scrollPane, BorderLayout.CENTER);
        
        return tablePanel;
    }
    
    private JPanel createBottomPanel() {
        JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        bottomPanel.setBackground(UIConstants.LIGHT_BACKGROUND);
        bottomPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        bottomPanel.add(refreshButton);
        
        // Status label showing number of verdicts
        JLabel statusLabel = new JLabel("Total public verdicts: 0");
        statusLabel.setFont(UIConstants.DEFAULT_BOLD_FONT);
        bottomPanel.add(Box.createHorizontalStrut(20));
        bottomPanel.add(statusLabel);
        
        return bottomPanel;
    }
    
    private void loadPublicVerdicts() {
        allPublicVerdicts = new ArrayList<>();
        Court court = Court.getInstance();
        
        // Get all verdicts from the court system
        for (Verdict verdict : court.getAllVerdicts().values()) {
            // Consider a verdict public if it has a case with finished status
            if (verdict.getCaseObj() != null && 
                verdict.getCaseObj().getStatus() == Status.finished) {
                allPublicVerdicts.add(verdict);
            }
        }
    }
    
    private void refreshTable() {
        tableModel.setRowCount(0); // Clear existing rows
        
        for (Verdict verdict : allPublicVerdicts) {
            Object[] row = createTableRow(verdict);
            tableModel.addRow(row);
        }
        
        updateStatusLabel();
    }
    
    private Object[] createTableRow(Verdict verdict) {
        String verdictId = String.valueOf(verdict.getVerdictID());
        String caseCode = verdict.getCaseObj() != null ? verdict.getCaseObj().getCode() : "N/A";
        String judgeName = verdict.getJudge() != null ? 
            verdict.getJudge().getFirstName() + " " + verdict.getJudge().getLastName() : "N/A";
        String issueDate = verdict.getIssuedDate() != null ? 
            DATE_FORMAT.format(verdict.getIssuedDate()) : "N/A";
        String shortDescription = getShortDescription(verdict.getVerdictSummary());
        String action = "Download"; // This will be replaced by button
        
        return new Object[]{verdictId, caseCode, judgeName, issueDate, shortDescription, action};
    }
    
    private String getShortDescription(String fullDescription) {
        if (fullDescription == null || fullDescription.trim().isEmpty()) {
            return "No description available";
        }
        
        String trimmed = fullDescription.trim();
        if (trimmed.length() <= 50) {
            return trimmed;
        }
        
        return trimmed.substring(0, 50) + "...";
    }
    
    private void applyFilters() {
        List<javax.swing.RowFilter<Object, Object>> filters = new ArrayList<>();
        
        // Category filter
        String selectedCategory = (String) categoryFilter.getSelectedItem();
        if (selectedCategory != null && !selectedCategory.equals("All Categories")) {
            filters.add(new javax.swing.RowFilter<Object, Object>() {
                @Override
                public boolean include(javax.swing.RowFilter.Entry<? extends Object, ? extends Object> entry) {
                    String caseCode = (String) entry.getValue(1); // Case Code column
                    // Find the verdict by case code and check its case type
                    for (Verdict verdict : allPublicVerdicts) {
                        if (verdict.getCaseObj() != null && 
                            caseCode.equals(verdict.getCaseObj().getCode())) {
                            return verdict.getCaseObj().getCaseType().toString().equals(selectedCategory);
                        }
                    }
                    return false;
                }
            });
        }
        
        // Keyword filter
        String keyword = keywordField.getText().trim();
        if (!keyword.isEmpty()) {
            filters.add(javax.swing.RowFilter.regexFilter("(?i)" + keyword)); // Case insensitive search across all columns
        }
        
        // Apply combined filters
        if (!filters.isEmpty()) {
            sorter.setRowFilter(javax.swing.RowFilter.andFilter(filters));
        } else {
            sorter.setRowFilter(null);
        }
        
        updateStatusLabel();
    }
    
    private void clearFilters() {
        categoryFilter.setSelectedIndex(0);
        keywordField.setText("");
        sorter.setRowFilter(null);
        updateStatusLabel();
    }
    
    private void updateStatusLabel() {
        int visibleRows = verdictsTable.getRowCount();
        // Find status label and update it
        Component[] components = ((JPanel) getContentPane().getComponent(2)).getComponents();
        for (Component comp : components) {
            if (comp instanceof JLabel && ((JLabel) comp).getText().startsWith("Total")) {
                ((JLabel) comp).setText("Total public verdicts: " + visibleRows);
                break;
            }
        }
    }
    
    private void downloadVerdict(String verdictId) {
        try {
            // Find the verdict by ID
            Verdict verdict = findVerdictById(verdictId);
            if (verdict == null) {
                JOptionPane.showMessageDialog(this, 
                    "Verdict not found!", 
                    "Error", 
                    JOptionPane.ERROR_MESSAGE);
                return;
            }
            
            // Create filename
            String caseCode = verdict.getCaseObj() != null ? verdict.getCaseObj().getCode() : "UNKNOWN";
            String filename = "Verdict_" + verdictId + "_Case_" + caseCode + ".txt";
            
            // Choose save location
            JFileChooser fileChooser = new JFileChooser();
            fileChooser.setSelectedFile(new File(filename));
            fileChooser.setDialogTitle("Save Verdict");
            
            int result = fileChooser.showSaveDialog(this);
            if (result == JFileChooser.APPROVE_OPTION) {
                File file = fileChooser.getSelectedFile();
                writeVerdictToFile(verdict, file);
                
                JOptionPane.showMessageDialog(this, 
                    "Verdict downloaded successfully to:\n" + file.getAbsolutePath(), 
                    "Success", 
                    JOptionPane.INFORMATION_MESSAGE);
            }
            
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, 
                "Error downloading verdict: " + e.getMessage(), 
                "Error", 
                JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private Verdict findVerdictById(String verdictId) {
        for (Verdict verdict : allPublicVerdicts) {
            if (String.valueOf(verdict.getVerdictID()).equals(verdictId)) {
                return verdict;
            }
        }
        return null;
    }
    
    private void writeVerdictToFile(Verdict verdict, File file) throws IOException {
        try (FileWriter writer = new FileWriter(file)) {
            writer.write("=".repeat(60) + "\n");
            writer.write("           OFFICIAL COURT VERDICT\n");
            writer.write("=".repeat(60) + "\n\n");
            
            writer.write("Verdict ID: " + verdict.getVerdictID() + "\n");
            
            if (verdict.getCaseObj() != null) {
                writer.write("Case Code: " + verdict.getCaseObj().getCode() + "\n");
                writer.write("Case Type: " + verdict.getCaseObj().getCaseType() + "\n");
                
                if (verdict.getCaseObj().getAccused() != null) {
                    writer.write("Accused: " + verdict.getCaseObj().getAccused().getFirstName() + 
                               " " + verdict.getCaseObj().getAccused().getLastName() + "\n");
                }
            }
            
            if (verdict.getJudge() != null) {
                writer.write("Presiding Judge: " + verdict.getJudge().getFirstName() + 
                           " " + verdict.getJudge().getLastName() + "\n");
            }
            
            writer.write("Issue Date: " + (verdict.getIssuedDate() != null ? 
                        DATE_FORMAT.format(verdict.getIssuedDate()) : "Not specified") + "\n");
            
            writer.write("\n" + "-".repeat(60) + "\n");
            writer.write("VERDICT SUMMARY:\n");
            writer.write("-".repeat(60) + "\n\n");
            
            String summary = verdict.getVerdictSummary();
            if (summary != null && !summary.trim().isEmpty()) {
                writer.write(summary + "\n");
            } else {
                writer.write("No verdict summary available.\n");
            }
            
            writer.write("\n" + "=".repeat(60) + "\n");
            writer.write("Generated on: " + DATE_FORMAT.format(new Date()) + "\n");
            writer.write("HRS Court Management System\n");
            writer.write("=".repeat(60) + "\n");
        }
    }
}
