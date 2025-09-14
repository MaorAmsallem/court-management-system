package view;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.util.ArrayList;
import java.util.List;
import view.common.UIConstants;
import control.Court;

/**
 * Main application frame with menu, status bar, and session management.
 */
public class MainFrame extends JFrame {
    private static final long serialVersionUID = 1L;

    private final String userType;
    private final String userId;
    private final JDesktopPane desktopPane = new JDesktopPane();
    private final JLabel statusLabel = new JLabel();

    public MainFrame(String userType, String userId) {
        super("HRS Court Management System - Main Application");
        this.userType = userType;
        this.userId = userId;
        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        addWindowListener(new WindowAdapter() {
            @Override public void windowClosing(WindowEvent e) { exitApplication(); }
        });

        buildUI();
        applyResponsiveSize();
        setLocationRelativeTo(null);
        
        // Register with VisitorAlertManager
        try {
            Class<?> managerClass = Class.forName("view.VisitorAlertManager");
            Object manager = managerClass.getMethod("getInstance").invoke(null);
            managerClass.getMethod("registerMainFrame", MainFrame.class).invoke(manager, this);
        } catch (Exception e) {
            // VisitorAlertManager not available, continue without it
        }
    }

    // Legacy placeholder constructor for any existing calls
    public MainFrame() { this("Unknown","-"); }

    private void buildUI() {
        setLayout(new BorderLayout());
        desktopPane.setBackground(UIConstants.LIGHT_BACKGROUND);
        add(desktopPane, BorderLayout.CENTER);
        add(buildStatusBar(), BorderLayout.SOUTH);
        setJMenuBar(buildMenuBar());
    }

    private JMenuBar buildMenuBar() {
        JMenuBar bar = new JMenuBar();
        bar.setBackground(UIConstants.NAVY_BLUE);
        bar.setBorder(BorderFactory.createEmptyBorder(2,2,2,2));

        bar.add(buildSystemMenu());
        
        // Add Alerts menu for all roles
        bar.add(buildAlertsMenu());
        
        bar.add(buildAboutMenu());

        for (int i=0;i<bar.getMenuCount();i++) {
            JMenu m = bar.getMenu(i);
            if (m!=null) {
                m.setForeground(Color.WHITE);
                m.setFont(UIConstants.DEFAULT_BOLD_FONT);
            }
        }
        return bar;
    }

    private JMenu buildSystemMenu() {
        JMenu sys = new JMenu("System");
        
        // Add Smart Case Management for all users (filtered by user type)
        JMenuItem smartCaseManagement = new JMenuItem(new AbstractAction("Smart Case Management") {
            @Override 
            public void actionPerformed(ActionEvent e) { 
                openSmartCaseManagement(); 
            }
        });
        smartCaseManagement.setFont(UIConstants.DEFAULT_FONT);
        sys.add(smartCaseManagement);
        
        // Add Alerts & Notifications for all users 
        JMenuItem alertsNotifications = new JMenuItem(new AbstractAction("Alerts & Notifications") {
            @Override 
            public void actionPerformed(ActionEvent e) { 
                showAlertsNotifications(); 
            }
        });
        alertsNotifications.setFont(UIConstants.DEFAULT_FONT);
        sys.add(alertsNotifications);
        
        sys.addSeparator(); // Add separator after features
        
        JMenuItem logout = new JMenuItem(new AbstractAction("Logout") {
            @Override public void actionPerformed(ActionEvent e) { logout(); }
        });
        logout.setFont(UIConstants.DEFAULT_FONT);
        
        JMenuItem exit = new JMenuItem(new AbstractAction("Exit") {
            @Override public void actionPerformed(ActionEvent e) { exitApplication(); }
        });
        exit.setFont(UIConstants.DEFAULT_FONT);
        
        sys.add(logout);
        sys.add(exit);
        return sys;
    }

    private JMenu buildAboutMenu() {
        JMenu about = new JMenu("About");
        JMenuItem aboutItem = new JMenuItem(new AbstractAction("About") {
            @Override public void actionPerformed(ActionEvent e) { showAboutDialog(); }
        });
        aboutItem.setFont(UIConstants.DEFAULT_FONT);
        about.add(aboutItem);
        return about;
    }

    private JMenu buildAlertsMenu() {
        JMenu alerts = new JMenu("Alerts");
        populateAlertsMenu(alerts);
        return alerts;
    }

    private void populateAlertsMenu(JMenu alertsMenu) {
        alertsMenu.removeAll(); // Clear existing items
        
        List<String> alertMessages = generateFakeAlerts();
        
        if (alertMessages.isEmpty()) {
            JMenuItem noAlerts = new JMenuItem("No new alerts");
            noAlerts.setEnabled(false);
            noAlerts.setFont(UIConstants.DEFAULT_FONT);
            alertsMenu.add(noAlerts);
        } else {
            for (String alertMessage : alertMessages) {
                JMenuItem alertItem = new JMenuItem(alertMessage);
                alertItem.setFont(UIConstants.DEFAULT_FONT);
                alertItem.addActionListener(e -> showAlertDetails(alertMessage));
                alertsMenu.add(alertItem);
            }
        }
    }

    private List<String> generateFakeAlerts() {
        List<String> alerts = new ArrayList<>();
        
        // Add visitor alerts first
        try {
            Class<?> managerClass = Class.forName("view.VisitorAlertManager");
            Object manager = managerClass.getMethod("getInstance").invoke(null);
            @SuppressWarnings("unchecked")
            List<String> visitorAlerts = (List<String>) managerClass.getMethod("getAlertsForUser", String.class, String.class)
                .invoke(manager, userType, userId);
            alerts.addAll(visitorAlerts);
        } catch (Exception e) {
            // VisitorAlertManager not available, continue without visitor alerts
        }
        
        // Add fake alerts based on user type
        switch (userType.toLowerCase()) {
            case "admin":
            case "administrator":
                alerts.add("⚠ Case C-101 – Important hearing tomorrow");
                alerts.add("⚠ Case C-205 – Document review deadline approaching");
                alerts.add("⚠ Case C-187 – Witness testimony scheduled for Friday");
                alerts.add("⚠ Case C-293 – Settlement conference next week");
                alerts.add("⚠ Case C-156 – Evidence submission due today");
                break;
                
            case "judge":
                alerts.add("⚠ Case J-" + userId + "-01 – Hearing scheduled for tomorrow 10:00 AM");
                alerts.add("⚠ Case J-" + userId + "-15 – Verdict submission deadline approaching");
                if (Math.random() > 0.5) { // 50% chance of third alert
                    alerts.add("⚠ Case J-" + userId + "-23 – Motion review required by Friday");
                }
                break;
                
            case "lawyer":
                alerts.add("⚠ Case L-" + userId + "-07 – Client meeting scheduled tomorrow");
                alerts.add("⚠ Case L-" + userId + "-12 – Brief filing deadline this week");
                if (Math.random() > 0.3) { // 70% chance of third alert
                    alerts.add("⚠ Case L-" + userId + "-19 – Discovery phase begins Monday");
                }
                break;
        }
        
        return alerts;
    }

    private void openSmartCaseManagement() {
        try {
            // Create appropriate Smart Case Management frame based on user type
            SmartCaseManagementFrame smartFrame = null;
            
            if ("Administrator".equalsIgnoreCase(userType) || "Admin".equalsIgnoreCase(userType)) {
                // Admin sees all cases
                smartFrame = new SmartCaseManagementFrame();
            } else if ("Judge".equalsIgnoreCase(userType)) {
                // Judge sees only their cases
                smartFrame = new SmartCaseManagementFrame(Integer.parseInt(userId), "JUDGE");
            } else if ("Lawyer".equalsIgnoreCase(userType)) {
                // Lawyer sees only their cases
                smartFrame = new SmartCaseManagementFrame(Integer.parseInt(userId), "LAWYER");
            } else {
                // Default to admin view for unknown user types
                smartFrame = new SmartCaseManagementFrame();
            }
            
            // Show the admin alert message when opening Smart Case Management
            showSmartCaseAlertMessage();
            
            openInternalFrame(smartFrame);
            updateStatus("Opened Smart Case Management System");
            
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, 
                "Smart Case Management System is not available: " + ex.getMessage(), 
                "Feature Not Available", 
                JOptionPane.WARNING_MESSAGE);
        }
    }
    
    /**
     * Shows the alert message that Admin used to get when clicking Smart Cases
     */
    private void showSmartCaseAlertMessage() {
        String alertMessage = "🔔 System Alert\n\n" +
                            "📋 Smart Case Management System Features:\n" +
                            "• Advanced case filtering and search\n" +
                            "• Real-time case status monitoring\n" +
                            "• Automated hearing reminders\n" +
                            "• Performance analytics dashboard\n\n" +
                            "📊 Current system status:\n" +
                            "• Total active cases: " + Court.getInstance().getAllCases().size() + "\n" +
                            "• System uptime: Excellent\n" +
                            "• Database connection: Stable\n\n" +
                            "⚡ Welcome to the enhanced case management experience!";

        JOptionPane.showMessageDialog(this, alertMessage, "Smart Case Management - System Alert", JOptionPane.INFORMATION_MESSAGE);
    }

    private void showAlertDetails(String alertMessage) {
        JOptionPane.showMessageDialog(this, 
            "Alert Details:\n\n" + alertMessage + "\n\nThis is a demonstration alert.", 
            "Alert Information", 
            JOptionPane.INFORMATION_MESSAGE);
    }

    /**
     * Shows alerts and notifications for the current user based on their type
     */
    private void showAlertsNotifications() {
        String alertMessage;
        String title;
        
        control.Court court = control.Court.getInstance();
        
        // Customize alert based on user type
        if ("ADMIN".equals(userType)) {
            alertMessage = "🔔 Administrator Alert System\n\n" +
                          "📋 Current system notifications:\n" +
                          "• New employee registrations pending approval\n" +
                          "• System maintenance scheduled for this weekend\n" +
                          "• Database backup completed successfully\n" +
                          "• Performance monitoring reports available\n\n" +
                          "📊 System statistics:\n" +
                          "• Total employees: " + (court.getAllJudges().size() + court.getAllLawyers().size()) + "\n" +
                          "• Total cases: " + court.getAllCases().size() + "\n" +
                          "• Total departments: " + court.getAllDepartments().size() + "\n\n" +
                          "⚡ Smart Case Management System is fully operational!\n" +
                          "All advanced features are available for enhanced productivity.";
            title = "Administrator Alerts & Notifications";
        } else if ("JUDGE".equals(userType)) {
            alertMessage = "🔔 Judge Alert System\n\n" +
                          "📋 Current notifications:\n" +
                          "• New case assignments pending review\n" +
                          "• Urgent hearing schedule updates\n" +
                          "• Verdict deadlines approaching\n" +
                          "• Case documentation requires attention\n\n" +
                          "📊 Your case statistics:\n" +
                          "• Active cases requiring verdicts: " + court.getAllCases().values().stream()
                              .filter(c -> c.getStatus() == enums.Status.inProcess)
                              .filter(c -> c.getVerdict() == null)
                              .count() + "\n" +
                          "• Total cases in system: " + court.getAllCases().size() + "\n\n" +
                          "⚡ Smart features available in Smart Case Management system!";
            title = "Judge Alerts & Notifications";
        } else if ("LAWYER".equals(userType)) {
            alertMessage = "🔔 Lawyer Alert System\n\n" +
                          "📋 Current notifications:\n" +
                          "• New case assignments available\n" +
                          "• Court hearing reminders\n" +
                          "• Client consultation requests\n" +
                          "• Document deadlines approaching\n\n" +
                          "📊 Your case statistics:\n" +
                          "• Active cases in system: " + court.getAllCases().size() + "\n" +
                          "• Available departments: " + court.getAllDepartments().size() + "\n\n" +
                          "⚡ Smart features available in Smart Case Management system!";
            title = "Lawyer Alerts & Notifications";
        } else {
            alertMessage = "🔔 System Alert\n\n" +
                          "📋 General notifications:\n" +
                          "• System is operational\n" +
                          "• Please contact administrator for assistance\n\n" +
                          "⚡ Smart Case Management available!";
            title = "System Alerts & Notifications";
        }

        JOptionPane.showMessageDialog(this, alertMessage, title, JOptionPane.INFORMATION_MESSAGE);
    }

    private void showAboutDialog() {
        String message = "HRS Court Management System\n" +
                        "Version 1.0\n" +
                        "Developed for Advanced OOP Course\n" +
                        "© 2024";
        
        JOptionPane.showMessageDialog(this, 
                                    message, 
                                    "About", 
                                    JOptionPane.INFORMATION_MESSAGE);
    }

    private JPanel buildStatusBar() {
        JPanel status = new JPanel(new BorderLayout());
        status.setBorder(BorderFactory.createEmptyBorder(4,8,4,8));
        status.setBackground(UIConstants.NAVY_BLUE);
        statusLabel.setFont(UIConstants.DEFAULT_FONT);
        statusLabel.setForeground(Color.WHITE);
        updateStatus("Ready");
        status.add(statusLabel, BorderLayout.WEST);
        return status;
    }

    private void updateStatus(String msg) {
        statusLabel.setText(String.format("User: %s (%s) | %s", userId, userType, msg));
    }

    private void exitApplication() {
        int opt = JOptionPane.showConfirmDialog(this, "Are you sure you want to exit?", "Exit", JOptionPane.YES_NO_OPTION);
        if (opt == JOptionPane.YES_OPTION) {
            // Unregister from VisitorAlertManager
            try {
                Class<?> managerClass = Class.forName("view.VisitorAlertManager");
                Object manager = managerClass.getMethod("getInstance").invoke(null);
                managerClass.getMethod("unregisterMainFrame", MainFrame.class).invoke(manager, this);
            } catch (Exception e) {
                // VisitorAlertManager not available, continue
            }
            dispose();
            System.exit(0);
        }
    }

    private void logout() {
        int opt = JOptionPane.showConfirmDialog(this, "Logout and return to login screen?", "Logout", JOptionPane.YES_NO_OPTION);
        if (opt == JOptionPane.YES_OPTION) {
            // Unregister from VisitorAlertManager
            try {
                Class<?> managerClass = Class.forName("view.VisitorAlertManager");
                Object manager = managerClass.getMethod("getInstance").invoke(null);
                managerClass.getMethod("unregisterMainFrame", MainFrame.class).invoke(manager, this);
            } catch (Exception e) {
                // VisitorAlertManager not available, continue
            }
            SwingUtilities.invokeLater(() -> {
                dispose();
                new LoginFrame().setVisible(true); // LoginFrame internally centers itself
            });
        }
    }

    private void applyResponsiveSize() {
        Dimension screen = Toolkit.getDefaultToolkit().getScreenSize();
        int width = Math.max(1024, (int)(screen.width * 0.85));
        int height = Math.max(768, (int)(screen.height * 0.85));
        setSize(width, height);
        if (width >= screen.width * 0.95 && height >= screen.height * 0.95) {
            setExtendedState(getExtendedState() | JFrame.MAXIMIZED_BOTH);
        }
    }

    public void openInternalFrame(JInternalFrame frame) {
        // Add to desktop pane if not already added
        if (frame.getParent() == null) {
            desktopPane.add(frame);
        }
        
        // Show the frame
        frame.setVisible(true);
        
        // Center it
        Dimension dSize = desktopPane.getSize();
        Dimension fSize = frame.getSize();
        frame.setLocation(Math.max(0,(dSize.width - fSize.width)/2), Math.max(0,(dSize.height - fSize.height)/2));
        
        // Bring to front and select
        frame.toFront();
        try { 
            frame.setSelected(true); 
            frame.setIcon(false);
        } catch (Exception ignored) {}
        
        // Repaint to ensure visibility
        desktopPane.repaint();
        desktopPane.revalidate();
        
        updateStatus("Opened " + frame.getTitle());
    }

    public String getCurrentUser() { return userId; }
    public String getUserType() { return userType; }
    
    /**
     * Refreshes the alerts menu with new notifications.
     * Can be called when login state changes or new alerts arrive.
     */
    public void refreshAlerts() {
        JMenuBar menuBar = getJMenuBar();
        if (menuBar != null) {
            // Find the Alerts menu and refresh it
            for (int i = 0; i < menuBar.getMenuCount(); i++) {
                JMenu menu = menuBar.getMenu(i);
                if (menu != null && "Alerts".equals(menu.getText())) {
                    populateAlertsMenu(menu);
                    menuBar.revalidate();
                    menuBar.repaint();
                    break;
                }
            }
        }
    }
    
    /**
     * Opens dialog for exporting accused details to Word document
     */
    private void openExportAccusedDialog() {
        try {
            // Use reflection to open the export dialog from AdminPanelFrame
            Class<?> adminPanelClass = Class.forName("view.AdminPanelFrame");
            java.lang.reflect.Constructor<?> constructor = adminPanelClass.getDeclaredConstructor();
            JInternalFrame adminPanel = (JInternalFrame) constructor.newInstance();
            
            // Access the private method using reflection
            java.lang.reflect.Method method = adminPanelClass.getDeclaredMethod("openExportAccusedDialog");
            method.setAccessible(true);
            method.invoke(adminPanel);
            
        } catch (Exception ex) {
            // Fallback: Create a simple export dialog
            createSimpleExportDialog();
        }
    }
    
    /**
     * Fallback method to create a simple export dialog
     */
    private void createSimpleExportDialog() {
        SwingUtilities.invokeLater(() -> {
            ExportAccusedDialog dialog = new ExportAccusedDialog(this);
            dialog.setVisible(true);
        });
    }
    
    /**
     * Simple export dialog for accused details
     */
    private class ExportAccusedDialog extends JDialog {
        private JList<String> accusedList;
        private DefaultListModel<String> listModel;
        private java.util.List<model.Accused> allAccused;
        
        public ExportAccusedDialog(JFrame parent) {
            super(parent, "Export Accused to Word", true);
            initComponents();
            setupLayout();
            loadAccusedData();
            
            setDefaultCloseOperation(DISPOSE_ON_CLOSE);
            pack();
            setLocationRelativeTo(parent);
        }
        
        private void initComponents() {
            listModel = new DefaultListModel<>();
            accusedList = new JList<>(listModel);
            accusedList.setFont(UIConstants.DEFAULT_FONT);
            accusedList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
            allAccused = new java.util.ArrayList<>();
        }
        
        private void setupLayout() {
            setLayout(new BorderLayout(10, 10));
            ((JComponent) getContentPane()).setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
            
            JLabel titleLabel = new JLabel("Select an accused person to export:");
            titleLabel.setFont(UIConstants.DEFAULT_BOLD_FONT);
            add(titleLabel, BorderLayout.NORTH);
            
            JScrollPane scrollPane = new JScrollPane(accusedList);
            scrollPane.setPreferredSize(new Dimension(400, 300));
            add(scrollPane, BorderLayout.CENTER);
            
            JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
            JButton exportButton = new JButton("Export to Word");
            exportButton.setFont(UIConstants.DEFAULT_FONT);
            JButton cancelButton = new JButton("Cancel");
            cancelButton.setFont(UIConstants.DEFAULT_FONT);
            
            exportButton.addActionListener(e -> exportSelected());
            cancelButton.addActionListener(e -> dispose());
            
            buttonPanel.add(cancelButton);
            buttonPanel.add(exportButton);
            add(buttonPanel, BorderLayout.SOUTH);
        }
        
        private void loadAccusedData() {
            try {
                control.Court court = control.Court.getInstance();
                for (model.Accused accused : court.getAllAccused().values()) {
                    allAccused.add(accused);
                    String displayText = accused.getFirstName() + " " + accused.getLastName() + 
                                       " (ID: " + accused.getId() + ")";
                    listModel.addElement(displayText);
                }
                
                if (allAccused.isEmpty()) {
                    listModel.addElement("No accused persons found");
                    accusedList.setEnabled(false);
                }
            } catch (Exception e) {
                listModel.addElement("Error loading data: " + e.getMessage());
                accusedList.setEnabled(false);
            }
        }
        
        private void exportSelected() {
            int selectedIndex = accusedList.getSelectedIndex();
            if (selectedIndex == -1 || allAccused.isEmpty()) {
                JOptionPane.showMessageDialog(this, 
                    "Please select an accused person to export.", 
                    "No Selection", 
                    JOptionPane.WARNING_MESSAGE);
                return;
            }
            
            model.Accused selectedAccused = allAccused.get(selectedIndex);
            
            JFileChooser fileChooser = new JFileChooser();
            fileChooser.setDialogTitle("Save Accused Details");
            String filename = "Accused_" + selectedAccused.getFirstName() + "_" + 
                             selectedAccused.getLastName() + "_Details.doc";
            fileChooser.setSelectedFile(new java.io.File(filename));
            
            int result = fileChooser.showSaveDialog(this);
            if (result == JFileChooser.APPROVE_OPTION) {
                java.io.File file = fileChooser.getSelectedFile();
                if (!file.getName().toLowerCase().endsWith(".doc")) {
                    file = new java.io.File(file.getAbsolutePath() + ".doc");
                }
                
                try {
                    exportToFile(selectedAccused, file);
                    JOptionPane.showMessageDialog(this, 
                        "Accused details successfully exported to Word.", 
                        "Export Successful", 
                        JOptionPane.INFORMATION_MESSAGE);
                    dispose();
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(this, 
                        "Error exporting: " + ex.getMessage(), 
                        "Export Error", 
                        JOptionPane.ERROR_MESSAGE);
                }
            }
        }
        
        private void exportToFile(model.Accused accused, java.io.File file) throws Exception {
            try (java.io.FileWriter writer = new java.io.FileWriter(file)) {
                writer.write("ACCUSED PERSON DETAILED REPORT\n");
                writer.write("=".repeat(50) + "\n\n");
                
                writer.write("PERSONAL INFORMATION:\n");
                writer.write("-".repeat(25) + "\n");
                writer.write("Name: " + accused.getFirstName() + " " + accused.getLastName() + "\n");
                writer.write("ID: " + accused.getId() + "\n");
                writer.write("Address: " + (accused.getAddress() != null ? accused.getAddress() : "Not specified") + "\n");
                writer.write("Phone: " + (accused.getPhoneNumber() != null ? accused.getPhoneNumber() : "Not specified") + "\n");
                writer.write("Email: " + (accused.getEmail() != null ? accused.getEmail() : "Not specified") + "\n");
                writer.write("Gender: " + (accused.getGender() != null ? accused.getGender() : "Not specified") + "\n");
                
                if (accused.getBirthdate() != null) {
                    writer.write("Birth Date: " + new java.text.SimpleDateFormat("dd/MM/yyyy").format(accused.getBirthdate()) + "\n");
                }
                writer.write("\n");
                
                writer.write("ASSOCIATED CASES:\n");
                writer.write("-".repeat(20) + "\n");
                
                control.Court court = control.Court.getInstance();
                java.util.List<model.Case> accusedCases = new java.util.ArrayList<>();
                
                for (model.Case caseObj : court.getAllCases().values()) {
                    if (caseObj.getAccused() != null && caseObj.getAccused().getId() == accused.getId()) {
                        accusedCases.add(caseObj);
                    }
                }
                
                if (accusedCases.isEmpty()) {
                    writer.write("No cases found for this accused person.\n\n");
                } else {
                    for (int i = 0; i < accusedCases.size(); i++) {
                        model.Case caseObj = accusedCases.get(i);
                        writer.write("Case #" + (i + 1) + ":\n");
                        writer.write("  Case Code: " + caseObj.getCode() + "\n");
                        writer.write("  Case Type: " + caseObj.getCaseType() + "\n");
                        writer.write("  Status: " + caseObj.getStatus() + "\n");
                        writer.write("  Open Date: " + new java.text.SimpleDateFormat("dd/MM/yyyy").format(caseObj.getOpenDate()) + "\n");
                        
                        if (caseObj.getLawyer() != null) {
                            writer.write("  Lawyer: " + caseObj.getLawyer().getFirstName() + " " + caseObj.getLawyer().getLastName() + "\n");
                        }
                        
                        if (caseObj.getVerdict() != null) {
                            writer.write("  VERDICT:\n");
                            writer.write("    Verdict ID: " + caseObj.getVerdict().getVerdictID() + "\n");
                            if (caseObj.getVerdict().getJudge() != null) {
                                writer.write("    Judge: " + caseObj.getVerdict().getJudge().getFirstName() + " " + 
                                           caseObj.getVerdict().getJudge().getLastName() + "\n");
                            }
                            if (caseObj.getVerdict().getIssuedDate() != null) {
                                writer.write("    Issue Date: " + new java.text.SimpleDateFormat("dd/MM/yyyy").format(
                                    caseObj.getVerdict().getIssuedDate()) + "\n");
                            }
                            writer.write("    Summary: " + (caseObj.getVerdict().getVerdictSummary() != null ? 
                                        caseObj.getVerdict().getVerdictSummary() : "No summary available") + "\n");
                        }
                        writer.write("\n");
                    }
                }
                
                writer.write("\n" + "=".repeat(50) + "\n");
                writer.write("Report generated on: " + new java.text.SimpleDateFormat("dd/MM/yyyy HH:mm:ss").format(new java.util.Date()) + "\n");
                writer.write("HRS Court Management System - Administrator Export\n");
            }
        }
    }
}
