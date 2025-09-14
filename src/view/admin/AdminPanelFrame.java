package view.admin;

import javax.swing.*;
import java.awt.*;
import java.io.File;
import java.io.FileOutputStream;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Timer;
import java.util.TimerTask;
import javax.swing.filechooser.FileNameExtensionFilter;
import javax.swing.event.MenuEvent;
import javax.swing.event.MenuListener;
import java.awt.Desktop;
import view.*;
import control.Court;
import view.common.UIConstants;
import view.common.UIUtils;

// Apache POI imports - these will be resolved at runtime when JAR files are in classpath
// import org.apache.poi.xwpf.usermodel.XWPFDocument;
// import org.apache.poi.xwpf.usermodel.XWPFParagraph;
// import org.apache.poi.xwpf.usermodel.XWPFRun;
// import org.apache.poi.xwpf.usermodel.ParagraphAlignment;

/**
 * Administrator dashboard internal frame.
 */
public class AdminPanelFrame extends JInternalFrame {
    private static final long serialVersionUID = 1L;

    private final JLabel dateTimeLabel = new JLabel();
    private final JPanel statsPanel = new JPanel(new GridLayout(2,2,12,12));
    private final JPanel actionsPanel = new JPanel(new GridLayout(3,3,16,16));

    private final Court court = Court.getInstance();

    private Timer timer;

    public AdminPanelFrame() {
        super("Administrator Dashboard", true, true, true, true);
        setFrameIcon(null);
        setBorder(BorderFactory.createLineBorder(UIConstants.NAVY_BLUE, 2));
        getContentPane().setBackground(UIConstants.LIGHT_BACKGROUND);
        setLayout(new BorderLayout(16,16));
        ((JComponent)getContentPane()).setBorder(BorderFactory.createEmptyBorder(16,16,16,16));

        // Add menu bar for admin-specific features
        setJMenuBar(buildAdminMenuBar());
        
        add(buildHeader(), BorderLayout.NORTH);
        add(buildCenter(), BorderLayout.CENTER);

        // Don't set visible here - let the parent handle it
        startClock();
        refreshStats();
    }

    private JComponent buildHeader() {
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(UIConstants.NAVY_BLUE);
        header.setBorder(BorderFactory.createEmptyBorder(12,16,12,16));
        JLabel title = new JLabel("Administrator Dashboard");
        title.setForeground(Color.WHITE);
        title.setFont(UIConstants.TITLE_FONT);
        dateTimeLabel.setForeground(Color.WHITE);
        dateTimeLabel.setFont(UIConstants.DEFAULT_BOLD_FONT);
        header.add(title, BorderLayout.WEST);
        header.add(dateTimeLabel, BorderLayout.EAST);
        return header;
    }

    private JComponent buildCenter() {
        JPanel center = new JPanel(new BorderLayout(16,16));
        center.setOpaque(false);
        center.add(buildStatsSection(), BorderLayout.NORTH);
        center.add(buildActionsSection(), BorderLayout.CENTER);
        return center;
    }

    private JComponent buildStatsSection() {
        statsPanel.setOpaque(false);
        addStatCard("Total Lawyers", "0");
        addStatCard("Total Judges", "0");
        addStatCard("Total Cases", "0");
        addStatCard("Total Departments", "0");

        JPanel wrapper = new JPanel(new BorderLayout());
        wrapper.setOpaque(false);
        JLabel lbl = new JLabel("Quick Statistics");
        lbl.setFont(UIConstants.DEFAULT_BOLD_FONT);
        lbl.setForeground(UIConstants.DARK_TEXT);
        wrapper.add(lbl, BorderLayout.NORTH);
        wrapper.add(statsPanel, BorderLayout.CENTER);
        return wrapper;
    }

    private void addStatCard(String title, String value) {
        JPanel card = new JPanel(new BorderLayout());
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(UIConstants.NAVY_BLUE,1),
                BorderFactory.createEmptyBorder(12,12,12,12)));
        JLabel t = new JLabel(title);
        t.setFont(UIConstants.DEFAULT_FONT);
        t.setForeground(UIConstants.MUTED_TEXT);
        JLabel v = new JLabel(value, SwingConstants.RIGHT);
        v.setFont(UIConstants.TITLE_FONT);
        v.setForeground(UIConstants.NAVY_BLUE);
        card.add(t, BorderLayout.NORTH);
        card.add(v, BorderLayout.CENTER);
        statsPanel.add(card);
    }

    private JComponent buildActionsSection() {
        actionsPanel.setOpaque(false);
        actionsPanel.add(createActionButton("Add New Employee"));
        actionsPanel.add(createActionButton("Manage Staff"));
        actionsPanel.add(createActionButton("Manage Cases"));
        actionsPanel.add(createActionButton("Manage Departments"));
        actionsPanel.add(createActionButton("Manage Verdicts"));
        actionsPanel.add(createActionButton("View All Data"));
        actionsPanel.add(createActionButton("Execute Queries"));
        actionsPanel.add(createActionButton("Manage Accuseds"));

        JPanel wrapper = new JPanel(new BorderLayout());
        wrapper.setOpaque(false);
        JLabel lbl = new JLabel("Actions");
        lbl.setFont(UIConstants.DEFAULT_BOLD_FONT);
        lbl.setForeground(UIConstants.DARK_TEXT);
        wrapper.add(lbl, BorderLayout.NORTH);
        wrapper.add(actionsPanel, BorderLayout.CENTER);
        return wrapper;
    }

    private JButton createActionButton(String text) {
        JButton btn = UIUtils.createPrimaryButton(text);
        btn.setPreferredSize(new Dimension(180,100));
        btn.addActionListener(e -> {
            if ("Add New Employee".equals(text)) {
                AddEmployeeFrame addEmployeeFrame = new AddEmployeeFrame();
                Container parent = this.getParent();
                while (parent != null && !(parent instanceof MainFrame)) {
                    parent = parent.getParent();
                }
                if (parent instanceof MainFrame) {
                    ((MainFrame) parent).openInternalFrame(addEmployeeFrame);
                } else {
                    // Fallback: show directly
                    addEmployeeFrame.setVisible(true);
                }
            } else if ("Manage Staff".equals(text)) {
                StaffListFrame staffListFrame = new StaffListFrame();
                Container parent = this.getParent();
                while (parent != null && !(parent instanceof MainFrame)) {
                    parent = parent.getParent();
                }
                if (parent instanceof MainFrame) {
                    ((MainFrame) parent).openInternalFrame(staffListFrame);
                } else {
                    // Fallback: show directly
                    staffListFrame.setVisible(true);
                }
            } else if ("Manage Cases".equals(text)) {
                ManageCasesFrame manageCasesFrame = new ManageCasesFrame();
                Container parent = this.getParent();
                while (parent != null && !(parent instanceof MainFrame)) {
                    parent = parent.getParent();
                }
                if (parent instanceof MainFrame) {
                    ((MainFrame) parent).openInternalFrame(manageCasesFrame);
                } else {
                    // Fallback: show directly
                    manageCasesFrame.setVisible(true);
                }
            } else if ("Manage Departments".equals(text)) {
                ManageDepartmentsFrame manageDepartmentsFrame = new ManageDepartmentsFrame();
                Container parent = this.getParent();
                while (parent != null && !(parent instanceof MainFrame)) {
                    parent = parent.getParent();
                }
                if (parent instanceof MainFrame) {
                    ((MainFrame) parent).openInternalFrame(manageDepartmentsFrame);
                } else {
                    // Fallback: show directly
                    manageDepartmentsFrame.setVisible(true);
                }
            } else if ("View All Data".equals(text)) {
                ViewAllDataFrame viewDataFrame = new ViewAllDataFrame();
                Container parent = this.getParent();
                while (parent != null && !(parent instanceof MainFrame)) {
                    parent = parent.getParent();
                }
                if (parent instanceof MainFrame) {
                    ((MainFrame) parent).openInternalFrame(viewDataFrame);
                } else {
                    // Fallback: show directly
                    viewDataFrame.setVisible(true);
                }
            } else if ("Manage Verdicts".equals(text)) {
                ManageVerdictsFrame manageVerdictsFrame = new ManageVerdictsFrame();
                Container parent = this.getParent();
                while (parent != null && !(parent instanceof MainFrame)) {
                    parent = parent.getParent();
                }
                if (parent instanceof MainFrame) {
                    ((MainFrame) parent).openInternalFrame(manageVerdictsFrame);
                } else {
                    // Fallback: show directly
                    manageVerdictsFrame.setVisible(true);
                }
            } else if ("Manage Accuseds".equals(text)) {
                ManageAccusedsFrame manageAccusedsFrame = new ManageAccusedsFrame();
                Container parent = this.getParent();
                while (parent != null && !(parent instanceof MainFrame)) {
                    parent = parent.getParent();
                }
                if (parent instanceof MainFrame) {
                    ((MainFrame) parent).openInternalFrame(manageAccusedsFrame);
                } else {
                    // Fallback: show directly
                    manageAccusedsFrame.setVisible(true);
                }
            } else if ("Execute Queries".equals(text)) {
                // Get the user type from MainFrame
                Container parent = this.getParent();
                while (parent != null && !(parent instanceof MainFrame)) {
                    parent = parent.getParent();
                }
                if (parent instanceof MainFrame) {
                    String userType = ((MainFrame) parent).getUserType();
                    ExecuteQueriesFrame executeQueriesFrame = new ExecuteQueriesFrame(userType);
                    ((MainFrame) parent).openInternalFrame(executeQueriesFrame);
                } else {
                    // Fallback: create with unknown user type
                    ExecuteQueriesFrame executeQueriesFrame = new ExecuteQueriesFrame("Unknown");
                    executeQueriesFrame.setVisible(true);
                }
            } else {
                JOptionPane.showMessageDialog(this, text + " - Coming Soon", "Info", JOptionPane.INFORMATION_MESSAGE);
            }
        });
        return btn;
    }

    private void refreshStats() {
        Component[] cards = statsPanel.getComponents();
        if (cards.length >= 4) {
            setCardValue(cards[0], court.getAllLawyers().size());
            setCardValue(cards[1], court.getAllJudges().size());
            setCardValue(cards[2], court.getAllCases().size());
            setCardValue(cards[3], court.getAllDepartments().size());
        }
    }

    private void setCardValue(Component cardComp, int value) {
        if (cardComp instanceof JPanel) {
            JPanel card = (JPanel) cardComp;
            for (Component c : card.getComponents()) {
                if (c instanceof JLabel) {
                    JLabel l = (JLabel) c;
                    if (l.getFont().equals(UIConstants.TITLE_FONT)) {
                        l.setText(String.valueOf(value));
                    }
                }
            }
        }
    }

    private void startClock() {
        timer = new Timer(true);
        SimpleDateFormat fmt = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        timer.scheduleAtFixedRate(new TimerTask() {
            @Override public void run() {
                SwingUtilities.invokeLater(() -> dateTimeLabel.setText(fmt.format(new Date())));
            }
        }, 0, 1000);
    }

    @Override
    public void addNotify() {
        super.addNotify();
        // Apply responsive sizing using UIUtils
        UIUtils.makePanelResponsive(this);
        // Ensure frame is visible and selected
        setVisible(true);
        toFront();
        try { 
            setSelected(true);
            setIcon(false);
        } catch (Exception ignored) {}
    }

    /**
     * Builds the admin menu bar with specialized admin features
     */
    private JMenuBar buildAdminMenuBar() {
        JMenuBar menuBar = new JMenuBar();
        menuBar.setBackground(UIConstants.NAVY_BLUE);
        menuBar.setBorder(BorderFactory.createEmptyBorder(2, 2, 2, 2));

        // Export to Word Menu with direct functionality
        JMenu smartCaseMenu = new JMenu("Export to Word");
        smartCaseMenu.setForeground(Color.WHITE);
        smartCaseMenu.setFont(UIConstants.DEFAULT_BOLD_FONT);
        
        // Add MenuListener to open dialog directly when menu is clicked
        smartCaseMenu.addMenuListener(new MenuListener() {
            @Override
            public void menuSelected(MenuEvent e) {
                // Open accused selection dialog directly
                openExportAccusedDialog();
            }

            @Override
            public void menuDeselected(MenuEvent e) {}

            @Override
            public void menuCanceled(MenuEvent e) {}
        });
        
        menuBar.add(smartCaseMenu);
        return menuBar;
    }

    /**
     * Opens dialog for selecting and exporting accused details to Word document
     */
    private void openExportAccusedDialog() {
        AccusedSelectionDialog dialog = new AccusedSelectionDialog(this);
        dialog.setVisible(true);
    }

    /**
     * Simple dialog for selecting an accused to export to Word document
     */
    private class AccusedSelectionDialog extends JDialog {
        private JList<String> accusedList;
        private DefaultListModel<String> listModel;
        private java.util.List<model.Accused> allAccused;
        
        public AccusedSelectionDialog(JInternalFrame parent) {
            super((Frame) SwingUtilities.getAncestorOfClass(Frame.class, parent), "Select Accused to Export", true);
            initializeComponents();
            setupLayout();
            loadAccusedList();
            
            setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);
            pack();
            setLocationRelativeTo(parent);
        }
        
        private void initializeComponents() {
            listModel = new DefaultListModel<>();
            accusedList = new JList<>(listModel);
            accusedList.setFont(UIConstants.DEFAULT_FONT);
            accusedList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
            allAccused = new java.util.ArrayList<>();
        }
        
        private void setupLayout() {
            setLayout(new BorderLayout(10, 10));
            ((JComponent) getContentPane()).setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
            
            // Top label
            JLabel titleLabel = new JLabel("Select an accused person to export:");
            titleLabel.setFont(UIConstants.DEFAULT_BOLD_FONT);
            add(titleLabel, BorderLayout.NORTH);
            
            // Center - list
            JScrollPane scrollPane = new JScrollPane(accusedList);
            scrollPane.setPreferredSize(new Dimension(400, 300));
            add(scrollPane, BorderLayout.CENTER);
            
            // Bottom - buttons
            JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
            JButton exportButton = UIUtils.createPrimaryButton("Export to Word");
            JButton cancelButton = new JButton("Cancel");
            
            exportButton.addActionListener(e -> exportSelectedAccused());
            cancelButton.addActionListener(e -> dispose());
            
            buttonPanel.add(cancelButton);
            buttonPanel.add(exportButton);
            add(buttonPanel, BorderLayout.SOUTH);
        }
        
        private void loadAccusedList() {
            listModel.clear();
            allAccused.clear();
            
            Court court = Court.getInstance();
            for (model.Accused accused : court.getAllAccused().values()) {
                allAccused.add(accused);
                String displayText = accused.getFirstName() + " " + accused.getLastName() + 
                                   " (ID: " + accused.getId() + ")";
                listModel.addElement(displayText);
            }
            
            if (listModel.isEmpty()) {
                listModel.addElement("No accused persons found in the system");
                accusedList.setEnabled(false);
            }
        }
        
        private void exportSelectedAccused() {
            int selectedIndex = accusedList.getSelectedIndex();
            if (selectedIndex == -1) {
                JOptionPane.showMessageDialog(this, 
                    "Please select an accused person to export.", 
                    "No Selection", 
                    JOptionPane.WARNING_MESSAGE);
                return;
            }
            
            if (allAccused.isEmpty()) {
                JOptionPane.showMessageDialog(this, 
                    "No accused persons available for export.", 
                    "No Data", 
                    JOptionPane.WARNING_MESSAGE);
                return;
            }
            
            model.Accused selectedAccused = allAccused.get(selectedIndex);
            
            // Show file chooser for Word document
            JFileChooser fileChooser = new JFileChooser();
            fileChooser.setDialogTitle("Save Accused Details as Word Document");
            String filename = "AccusedReport_" + selectedAccused.getFirstName() + "_" + 
                             selectedAccused.getLastName() + ".doc";
            fileChooser.setSelectedFile(new java.io.File(filename));
            
            int result = fileChooser.showSaveDialog(this);
            if (result == JFileChooser.APPROVE_OPTION) {
                java.io.File file = fileChooser.getSelectedFile();
                if (!file.getName().toLowerCase().endsWith(".doc")) {
                    file = new java.io.File(file.getAbsolutePath() + ".doc");
                }
                
                try {
                    // Load Apache POI classes using reflection
                    Class<?> xwpfDocClass = Class.forName("org.apache.poi.xwpf.usermodel.XWPFDocument");
                    Class<?> xwpfParagraphClass = Class.forName("org.apache.poi.xwpf.usermodel.XWPFParagraph");
                    Class<?> xwpfRunClass = Class.forName("org.apache.poi.xwpf.usermodel.XWPFRun");
                    Class<?> paragraphAlignmentClass = Class.forName("org.apache.poi.xwpf.usermodel.ParagraphAlignment");
                    
                    // Create document instance
                    Object document = xwpfDocClass.getDeclaredConstructor().newInstance();
                    
                    try {
                        // Document header
                        Object headerParagraph = xwpfDocClass.getMethod("createParagraph").invoke(document);
                        Object centerAlignment = paragraphAlignmentClass.getField("CENTER").get(null);
                        xwpfParagraphClass.getMethod("setAlignment", paragraphAlignmentClass).invoke(headerParagraph, centerAlignment);
                        
                        Object headerRun = xwpfParagraphClass.getMethod("createRun").invoke(headerParagraph);
                        xwpfRunClass.getMethod("setBold", boolean.class).invoke(headerRun, true);
                        xwpfRunClass.getMethod("setFontSize", int.class).invoke(headerRun, 16);
                        xwpfRunClass.getMethod("setText", String.class).invoke(headerRun, "ACCUSED PERSON DETAILED REPORT");
                        
                        // Add spacing
                        xwpfDocClass.getMethod("createParagraph").invoke(document);
                        
                        // Personal Information Section
                        addSectionHeaderToDoc(document, "PERSONAL INFORMATION");
                        addFieldToDoc(document, "Full Name", selectedAccused.getFirstName() + " " + selectedAccused.getLastName());
                        addFieldToDoc(document, "ID Number", String.valueOf(selectedAccused.getId()));
                        addFieldToDoc(document, "Address", selectedAccused.getAddress() != null ? selectedAccused.getAddress() : "Not specified");
                        addFieldToDoc(document, "Phone Number", selectedAccused.getPhoneNumber() != null ? selectedAccused.getPhoneNumber() : "Not specified");
                        addFieldToDoc(document, "Email", selectedAccused.getEmail() != null ? selectedAccused.getEmail() : "Not specified");
                        addFieldToDoc(document, "Gender", selectedAccused.getGender() != null ? String.valueOf(selectedAccused.getGender()) : "Not specified");
                        
                        // Birth date
                        String birthDateStr = "Not specified";
                        if (selectedAccused.getBirthdate() != null) {
                            try {
                                birthDateStr = new SimpleDateFormat("dd/MM/yyyy").format(selectedAccused.getBirthdate());
                            } catch (Exception e) {
                                birthDateStr = "Date format error";
                            }
                        }
                        addFieldToDoc(document, "Birth Date", birthDateStr);
                        
                        // Add spacing
                        xwpfDocClass.getMethod("createParagraph").invoke(document);
                        
                        // Legal Cases Section
                        addSectionHeaderToDoc(document, "ASSOCIATED LEGAL CASES");
                        
                        Court court = Court.getInstance();
                        java.util.List<model.Case> accusedCases = new java.util.ArrayList<>();
                        
                        // Find all cases for this accused
                        for (model.Case caseObj : court.getAllCases().values()) {
                            if (caseObj.getAccused() != null && caseObj.getAccused().getId() == selectedAccused.getId()) {
                                accusedCases.add(caseObj);
                            }
                        }
                        
                        if (accusedCases.isEmpty()) {
                            Object noCasesParagraph = xwpfDocClass.getMethod("createParagraph").invoke(document);
                            Object noCasesRun = xwpfParagraphClass.getMethod("createRun").invoke(noCasesParagraph);
                            xwpfRunClass.getMethod("setText", String.class).invoke(noCasesRun, "No legal cases found for this accused person.");
                        } else {
                            addFieldToDoc(document, "Total Cases", String.valueOf(accusedCases.size()));
                            xwpfDocClass.getMethod("createParagraph").invoke(document);
                            
                            // Add each case
                            for (int i = 0; i < accusedCases.size(); i++) {
                                model.Case caseObj = accusedCases.get(i);
                                
                                // Case header
                                Object caseHeaderParagraph = xwpfDocClass.getMethod("createParagraph").invoke(document);
                                Object caseHeaderRun = xwpfParagraphClass.getMethod("createRun").invoke(caseHeaderParagraph);
                                xwpfRunClass.getMethod("setBold", boolean.class).invoke(caseHeaderRun, true);
                                xwpfRunClass.getMethod("setFontSize", int.class).invoke(caseHeaderRun, 12);
                                xwpfRunClass.getMethod("setText", String.class).invoke(caseHeaderRun, "CASE #" + (i + 1));
                                
                                // Case details
                                addFieldToDoc(document, "Case Code", caseObj.getCode() != null ? String.valueOf(caseObj.getCode()) : "Not specified");
                                addFieldToDoc(document, "Case Type", caseObj.getCaseType() != null ? String.valueOf(caseObj.getCaseType()) : "Not specified");
                                addFieldToDoc(document, "Current Status", caseObj.getStatus() != null ? String.valueOf(caseObj.getStatus()) : "Not specified");
                                
                                // Open date
                                String openDateStr = "Not specified";
                                if (caseObj.getOpenDate() != null) {
                                    try {
                                        openDateStr = new SimpleDateFormat("dd/MM/yyyy").format(caseObj.getOpenDate());
                                    } catch (Exception e) {
                                        openDateStr = "Date format error";
                                    }
                                }
                                addFieldToDoc(document, "Open Date", openDateStr);
                                
                                // Lawyer
                                if (caseObj.getLawyer() != null) {
                                    addFieldToDoc(document, "Defense Lawyer", caseObj.getLawyer().getFirstName() + " " + caseObj.getLawyer().getLastName());
                                }
                                
                                // Verdict section
                                Object verdictHeaderParagraph = xwpfDocClass.getMethod("createParagraph").invoke(document);
                                Object verdictHeaderRun = xwpfParagraphClass.getMethod("createRun").invoke(verdictHeaderParagraph);
                                xwpfRunClass.getMethod("setBold", boolean.class).invoke(verdictHeaderRun, true);
                                xwpfRunClass.getMethod("setText", String.class).invoke(verdictHeaderRun, "VERDICT DETAILS:");
                                
                                if (caseObj.getVerdict() != null) {
                                    addFieldToDoc(document, "Status", "Verdict Issued");
                                    addFieldToDoc(document, "Verdict ID", String.valueOf(caseObj.getVerdict().getVerdictID()));
                                    
                                    if (caseObj.getVerdict().getJudge() != null) {
                                        addFieldToDoc(document, "Presiding Judge", caseObj.getVerdict().getJudge().getFirstName() + " " + caseObj.getVerdict().getJudge().getLastName());
                                    }
                                    
                                    if (caseObj.getVerdict().getIssuedDate() != null) {
                                        String issueDateStr = "Date format error";
                                        try {
                                            issueDateStr = new SimpleDateFormat("dd/MM/yyyy").format(caseObj.getVerdict().getIssuedDate());
                                        } catch (Exception e) {
                                            issueDateStr = "Date format error";
                                        }
                                        addFieldToDoc(document, "Issue Date", issueDateStr);
                                    }
                                    
                                    // Verdict summary
                                    Object summaryHeaderParagraph = xwpfDocClass.getMethod("createParagraph").invoke(document);
                                    Object summaryHeaderRun = xwpfParagraphClass.getMethod("createRun").invoke(summaryHeaderParagraph);
                                    xwpfRunClass.getMethod("setBold", boolean.class).invoke(summaryHeaderRun, true);
                                    xwpfRunClass.getMethod("setText", String.class).invoke(summaryHeaderRun, "Verdict Summary:");
                                    
                                    String summary = caseObj.getVerdict().getVerdictSummary();
                                    if (summary != null && !summary.trim().isEmpty()) {
                                        Object summaryParagraph = xwpfDocClass.getMethod("createParagraph").invoke(document);
                                        Object summaryRun = xwpfParagraphClass.getMethod("createRun").invoke(summaryParagraph);
                                        xwpfRunClass.getMethod("setText", String.class).invoke(summaryRun, String.valueOf(summary));
                                    } else {
                                        Object noSummaryParagraph = xwpfDocClass.getMethod("createParagraph").invoke(document);
                                        Object noSummaryRun = xwpfParagraphClass.getMethod("createRun").invoke(noSummaryParagraph);
                                        xwpfRunClass.getMethod("setText", String.class).invoke(noSummaryRun, "No summary available");
                                    }
                                } else {
                                    addFieldToDoc(document, "Status", "Verdict not yet issued");
                                    Object noteParagraph = xwpfDocClass.getMethod("createParagraph").invoke(document);
                                    Object noteRun = xwpfParagraphClass.getMethod("createRun").invoke(noteParagraph);
                                    xwpfRunClass.getMethod("setText", String.class).invoke(noteRun, "Note: Case is still under judicial review");
                                }
                                
                                // Add separator between cases
                                if (i < accusedCases.size() - 1) {
                                    xwpfDocClass.getMethod("createParagraph").invoke(document);
                                    Object separatorParagraph = xwpfDocClass.getMethod("createParagraph").invoke(document);
                                    Object centerAlignment2 = paragraphAlignmentClass.getField("CENTER").get(null);
                                    xwpfParagraphClass.getMethod("setAlignment", paragraphAlignmentClass).invoke(separatorParagraph, centerAlignment2);
                                    Object separatorRun = xwpfParagraphClass.getMethod("createRun").invoke(separatorParagraph);
                                    xwpfRunClass.getMethod("setText", String.class).invoke(separatorRun, "*** CASE SEPARATOR ***");
                                    xwpfDocClass.getMethod("createParagraph").invoke(document);
                                }
                            }
                        }
                        
                        // Document footer
                        xwpfDocClass.getMethod("createParagraph").invoke(document);
                        Object separatorLine = xwpfDocClass.getMethod("createParagraph").invoke(document);
                        Object centerAlignment3 = paragraphAlignmentClass.getField("CENTER").get(null);
                        xwpfParagraphClass.getMethod("setAlignment", paragraphAlignmentClass).invoke(separatorLine, centerAlignment3);
                        Object separatorRun = xwpfParagraphClass.getMethod("createRun").invoke(separatorLine);
                        xwpfRunClass.getMethod("setText", String.class).invoke(separatorRun, "=====================================");
                        
                        Object footerHeaderParagraph = xwpfDocClass.getMethod("createParagraph").invoke(document);
                        Object centerAlignment4 = paragraphAlignmentClass.getField("CENTER").get(null);
                        xwpfParagraphClass.getMethod("setAlignment", paragraphAlignmentClass).invoke(footerHeaderParagraph, centerAlignment4);
                        Object footerHeaderRun = xwpfParagraphClass.getMethod("createRun").invoke(footerHeaderParagraph);
                        xwpfRunClass.getMethod("setBold", boolean.class).invoke(footerHeaderRun, true);
                        xwpfRunClass.getMethod("setText", String.class).invoke(footerHeaderRun, "DOCUMENT INFORMATION");
                        
                        // Document info
                        String currentDate = new SimpleDateFormat("dd/MM/yyyy HH:mm:ss").format(new Date());
                        addFieldToDoc(document, "Generated on", currentDate);
                        addFieldToDoc(document, "Generated by", "HRS Court Management System");
                        addFieldToDoc(document, "Document Type", "Administrator Export - Accused Person Details");
                        addFieldToDoc(document, "Format", "Microsoft Word Document (.doc)");
                        
                        Object endSeparatorLine = xwpfDocClass.getMethod("createParagraph").invoke(document);
                        Object centerAlignment5 = paragraphAlignmentClass.getField("CENTER").get(null);
                        xwpfParagraphClass.getMethod("setAlignment", paragraphAlignmentClass).invoke(endSeparatorLine, centerAlignment5);
                        Object endSeparatorRun = xwpfParagraphClass.getMethod("createRun").invoke(endSeparatorLine);
                        xwpfRunClass.getMethod("setText", String.class).invoke(endSeparatorRun, "=====================================");

                        // Write the document to file
                        try (FileOutputStream out = new FileOutputStream(file)) {
                            xwpfDocClass.getMethod("write", java.io.OutputStream.class).invoke(document, out);
                            out.flush();
                        } catch (Exception writeEx) {
                            System.err.println("❌ Error writing file: " + writeEx.getMessage());
                            throw writeEx;
                        }
                        
                    } finally {
                        // Close document properly
                        try {
                            xwpfDocClass.getMethod("close").invoke(document);
                        } catch (Exception e) {
                            // Ignore close errors
                        }
                    }
                    
                    // Check if file was created successfully
                    if (file.exists() && file.length() > 0) {
                        JOptionPane.showMessageDialog(this, 
                            "Accused details successfully exported to Word document!\n" +
                            "File: " + file.getName() + "\n" +
                            "Location: " + file.getAbsolutePath() + "\n" +
                            "Size: " + file.length() + " bytes\n\n" +
                            "The document is ready to open in Microsoft Word.", 
                            "Export Successful", 
                            JOptionPane.INFORMATION_MESSAGE);
                        
                        // Try to open the file automatically
                        try {
                            Desktop.getDesktop().open(file);
                        } catch (Exception ex) {
                            // Could not open file automatically
                        }
                        dispose();
                    } else {
                        JOptionPane.showMessageDialog(this, 
                            "File creation failed or file is empty.", 
                            "Export Error", 
                            JOptionPane.ERROR_MESSAGE);
                    }
                    
                } catch (Exception ex) {
                    System.err.println("❌ Export failed: " + ex.getMessage());
                    JOptionPane.showMessageDialog(this, 
                        "Error exporting Word document:\n" + ex.getMessage(), 
                        "Export Error", 
                        JOptionPane.ERROR_MESSAGE);
                }
            }
        }
    }

    /**
     * Helper method to add section header to document
     */
    private void addSectionHeaderToDoc(Object document, String headerText) throws Exception {
        Class<?> xwpfDocClass = document.getClass();
        Class<?> xwpfParagraphClass = Class.forName("org.apache.poi.xwpf.usermodel.XWPFParagraph");
        Class<?> xwpfRunClass = Class.forName("org.apache.poi.xwpf.usermodel.XWPFRun");
        
        Object paragraph = xwpfDocClass.getMethod("createParagraph").invoke(document);
        Object run = xwpfParagraphClass.getMethod("createRun").invoke(paragraph);
        xwpfRunClass.getMethod("setBold", boolean.class).invoke(run, true);
        xwpfRunClass.getMethod("setFontSize", int.class).invoke(run, 14);
        xwpfRunClass.getMethod("setText", String.class).invoke(run, headerText);
        
        // Add spacing
        xwpfDocClass.getMethod("createParagraph").invoke(document);
    }

    /**
     * Helper method to add field with label and value to document
     */
    private void addFieldToDoc(Object document, String label, String value) throws Exception {
        Class<?> xwpfDocClass = document.getClass();
        Class<?> xwpfParagraphClass = Class.forName("org.apache.poi.xwpf.usermodel.XWPFParagraph");
        Class<?> xwpfRunClass = Class.forName("org.apache.poi.xwpf.usermodel.XWPFRun");
        
        Object paragraph = xwpfDocClass.getMethod("createParagraph").invoke(document);
        
        // Bold label
        Object labelRun = xwpfParagraphClass.getMethod("createRun").invoke(paragraph);
        xwpfRunClass.getMethod("setBold", boolean.class).invoke(labelRun, true);
        xwpfRunClass.getMethod("setText", String.class).invoke(labelRun, label + ": ");
        
        // Normal value
        Object valueRun = xwpfParagraphClass.getMethod("createRun").invoke(paragraph);
        xwpfRunClass.getMethod("setBold", boolean.class).invoke(valueRun, false);
        xwpfRunClass.getMethod("setText", String.class).invoke(valueRun, value);
    }

    // Word export functionality now fully integrated

    @Override
    public void dispose() {
        if (timer != null) timer.cancel();
        super.dispose();
    }
}
