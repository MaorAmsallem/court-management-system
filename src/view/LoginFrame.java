package view;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionListener;
import view.common.UIConstants;
import view.common.UIUtils;
import view.admin.AdminPanelFrame;
import view.judge.JudgePanelFrame;
import view.lawyer.LawyerPanelFrame;
import control.Court;
import model.*;
import enums.Specialization;
import enums.Gender;
import enums.Status;
import java.text.SimpleDateFormat;

public class LoginFrame extends JFrame {
    private static final long serialVersionUID = 1L;

    private JTextField employeeIdField;
    private JRadioButton adminRadio;
    private JRadioButton judgeRadio;
    private JRadioButton lawyerRadio;

    public LoginFrame() {
        super("HRS Court Management System - Login");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        applyResponsiveSize();

        add(createHeader(), BorderLayout.NORTH);
        add(createCenterPanel(), BorderLayout.CENTER);
        add(createButtonBar(), BorderLayout.SOUTH);

        setMinimumSize(new Dimension(800, 600));
        setLocationRelativeTo(null); // center
    }

    private JPanel createHeader() {
        JPanel header = new JPanel(new FlowLayout(FlowLayout.CENTER));
        header.setBackground(UIConstants.NAVY_BLUE);
        JLabel title = new JLabel("HRS Court Management System - Login");
        title.setFont(UIConstants.TITLE_FONT);
        title.setForeground(Color.WHITE);
        header.add(title);
        return header;
    }

    private JComponent createCenterPanel() {
        JPanel formPanel = UIUtils.createFormPanel();
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(UIConstants.PADDING_SMALL, UIConstants.PADDING_SMALL, UIConstants.PADDING_SMALL, UIConstants.PADDING_SMALL);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;

        int row = 0;
        
        // Visitors and Public Verdicts buttons - positioned at the top with extra spacing
        gbc.gridx = 0; gbc.gridy = row; gbc.gridwidth = 2; gbc.anchor = GridBagConstraints.CENTER;
        gbc.insets = new Insets(20, UIConstants.PADDING_SMALL, 30, UIConstants.PADDING_SMALL); // Extra top and bottom padding
        
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 0)); // 15px spacing between buttons
        buttonPanel.setBackground(UIConstants.LIGHT_BACKGROUND);
        
        JButton visitorsBtn = new JButton("Visitors");
        visitorsBtn.setFont(UIConstants.DEFAULT_FONT);
        visitorsBtn.addActionListener(e -> openVisitorCheckIn());
        
        JButton publicVerdictsBtn = new JButton("Public Verdicts");
        publicVerdictsBtn.setFont(UIConstants.DEFAULT_FONT);
        publicVerdictsBtn.addActionListener(e -> openPublicVerdicts());
        
        buttonPanel.add(visitorsBtn);
        buttonPanel.add(publicVerdictsBtn);
        formPanel.add(buttonPanel, gbc);
        
        row++;
        
        // Reset gridwidth and insets for following components
        gbc.gridwidth = 1;
        gbc.insets = new Insets(UIConstants.PADDING_SMALL, UIConstants.PADDING_SMALL, UIConstants.PADDING_SMALL, UIConstants.PADDING_SMALL);
        
        // Employee ID
        gbc.gridx = 0; gbc.gridy = row; gbc.anchor = GridBagConstraints.LINE_END; gbc.weightx = 0; gbc.fill = GridBagConstraints.NONE;
        JLabel idLabel = new JLabel("Employee ID:");
        idLabel.setFont(UIConstants.DEFAULT_FONT);
        formPanel.add(idLabel, gbc);

        employeeIdField = new JTextField();
        employeeIdField.setFont(UIConstants.DEFAULT_FONT);
        gbc.gridx = 1; gbc.gridy = row; gbc.anchor = GridBagConstraints.LINE_START; gbc.weightx = 1; gbc.fill = GridBagConstraints.HORIZONTAL;
        formPanel.add(employeeIdField, gbc);

        // Role selection label
        row++;
        gbc.gridx = 0; gbc.gridy = row; gbc.anchor = GridBagConstraints.FIRST_LINE_END; gbc.weightx = 0; gbc.fill = GridBagConstraints.NONE;
        JLabel roleLabel = new JLabel("Role:");
        roleLabel.setFont(UIConstants.DEFAULT_FONT);
        formPanel.add(roleLabel, gbc);

        // Radio buttons panel
        adminRadio = new JRadioButton("Administrator");
        judgeRadio = new JRadioButton("Judge");
        lawyerRadio = new JRadioButton("Lawyer");
        ButtonGroup group = new ButtonGroup();
        group.add(adminRadio); group.add(judgeRadio); group.add(lawyerRadio);
        adminRadio.setSelected(true);
        for (AbstractButton b : new AbstractButton[]{adminRadio, judgeRadio, lawyerRadio}) {
            b.setFont(UIConstants.DEFAULT_FONT);
            b.setBackground(UIConstants.LIGHT_BACKGROUND);
        }
        JPanel radiosPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        radiosPanel.setBackground(UIConstants.LIGHT_BACKGROUND);
        radiosPanel.add(adminRadio); radiosPanel.add(judgeRadio); radiosPanel.add(lawyerRadio);

        gbc.gridx = 1; gbc.gridy = row; gbc.anchor = GridBagConstraints.LINE_START; gbc.weightx = 1; gbc.fill = GridBagConstraints.HORIZONTAL;
        formPanel.add(radiosPanel, gbc);

        return wrapCenter(formPanel);
    }

    private JComponent wrapCenter(JPanel inner) {
        JPanel wrapper = new JPanel(new GridBagLayout());
        wrapper.setBackground(UIConstants.LIGHT_BACKGROUND);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0; gbc.gridy = 0; gbc.weightx = 1; gbc.weighty = 1; gbc.fill = GridBagConstraints.NONE;
        wrapper.add(inner, gbc);
        return new JScrollPane(wrapper);
    }

    private JComponent createButtonBar() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        panel.setBackground(UIConstants.LIGHT_BACKGROUND);

        JButton loginBtn = UIUtils.createPrimaryButton("Login");
        JButton exitBtn = new JButton("Exit");
        
        exitBtn.setFont(UIConstants.DEFAULT_FONT);
        
        exitBtn.addActionListener(e -> System.exit(0));
        loginBtn.addActionListener(loginAction());

        panel.add(exitBtn);
        panel.add(loginBtn);
        return panel;
    }

    private ActionListener loginAction() {
        return e -> {
            String enteredId = employeeIdField.getText().trim();
            if (authenticate(enteredId)) {
                String role = adminRadio.isSelected() ? "Administrator" : judgeRadio.isSelected() ? "Judge" : "Lawyer";
                SwingUtilities.invokeLater(() -> {
                    // Create MainFrame with user info
                    MainFrame mainFrame = new MainFrame(role, enteredId);
                    mainFrame.setVisible(true);

                    // Create and open the appropriate dashboard
                    JInternalFrame dashboard = null;
                    if ("Administrator".equals(role)) {
                        dashboard = new AdminPanelFrame();
                    } else if ("Judge".equals(role)) {
                        dashboard = new JudgePanelFrame(enteredId);
                    } else if ("Lawyer".equals(role)) {
                        dashboard = new LawyerPanelFrame(enteredId);
                    }

                    // Open dashboard inside MainFrame
                    if (dashboard != null) {
                        mainFrame.openInternalFrame(dashboard);
                    }

                    // Close login window
                    dispose();
                });
            } else {
                JOptionPane.showMessageDialog(this, "Invalid credentials", "Login Failed", JOptionPane.ERROR_MESSAGE);
            }
        };
    }

    private boolean authenticate(String id) {
        Court court = Court.getInstance();
        
        if (adminRadio.isSelected()) {
            // Admin authentication - keep hardcoded for now
            boolean isAdmin = "123456789".equals(id);
            return isAdmin;
        } else if (judgeRadio.isSelected()) {
            try {
                // Parse ID as integer and check if judge exists
                int judgeId = Integer.parseInt(id);
                Judge judge = court.getRealJudge(judgeId);
                boolean judgeExists = judge != null;
                return judgeExists;
            } catch (NumberFormatException e) {
                return false;
            }
        } else if (lawyerRadio.isSelected()) {
            try {
                // Parse ID as integer and check if lawyer exists
                int lawyerId = Integer.parseInt(id);
                Lawyer lawyer = court.getRealLawyer(lawyerId);
                boolean lawyerExists = lawyer != null;
                return lawyerExists;
            } catch (NumberFormatException e) {
                return false;
            }
        }
        return false;
    }

    private void applyResponsiveSize() {
        Dimension screen = Toolkit.getDefaultToolkit().getScreenSize();
        int width = (int) Math.max(800, Math.min(screen.width * 0.5, 1100));
        int height = (int) Math.max(600, Math.min(screen.height * 0.6, 800));
        setSize(width, height);
    }

    public static void main(String[] args) {
        // Initialize sample data
        initializeSampleData();
        
        SwingUtilities.invokeLater(() -> new LoginFrame().setVisible(true));
    }
    
    /**
     * Initialize sample data for the UI
     */
    private static void initializeSampleData() {
        Court court = Court.getInstance();
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
        
        // ===== 1. ENSURE DEFAULT USERS (handled by Court.ensureDefaultUsers()) =====
        // These are created automatically: Admin (123456789), Judge (1234), Lawyer (4321)
        
        // ===== 2. CREATE SAMPLE JUDGES =====
        try {
            Judge judge1 = new Judge(1001, "David", "Levi", sdf.parse("1975-05-10"), "1 Main St", "555-0101", "d.levi@court.gov", Gender.M, Specialization.criminal, 5001, 25000.0, 15);
            court.addJudge(judge1);
        } catch (Exception e) {
            // Exists
        }
        try {
            Judge judge2 = new Judge(1002, "Sarah", "Cohen", sdf.parse("1980-08-22"), "2 Oak Ave", "555-0102", "s.cohen@court.gov", Gender.F, Specialization.family, 5002, 28000.0, 12);
            court.addJudge(judge2);
        } catch (Exception e) {
            // Exists
        }
        try {
            Judge judge3 = new Judge(1003, "Moshe", "Mizrahi", sdf.parse("1968-11-10"), "3 Pine Rd", "555-0103", "m.mizrahi@court.gov", Gender.M, Specialization.damages, 5003, 32000.0, 20);
            court.addJudge(judge3);
        } catch (Exception e) {
            // Exists
        }
        try {
            Judge judge4 = new Judge(1004, "Fatima", "Hassan", sdf.parse("1972-02-28"), "4 Elm St", "555-0104", "f.hassan@court.gov", Gender.F, Specialization.contractLaw, 5004, 30000.0, 18);
            court.addJudge(judge4);
        } catch (Exception e) {
            // Exists
        }
        try {
            Judge judge5 = new Judge(1005, "Yosef", "Peretz", sdf.parse("1965-07-15"), "5 Birch Blvd", "555-0105", "y.peretz@court.gov", Gender.M, Specialization.criminal, 5005, 35000.0, 25);
            court.addJudge(judge5);
        } catch (Exception e) {
            // Exists
        }

        // ===== 3. CREATE SAMPLE LAWYERS =====
        try {
            Lawyer lawyer1 = new Lawyer(2001, "Rachel", "Shapiro", sdf.parse("1985-07-20"), "11 Legal Ave", "555-0201", "r.shapiro@law.com", Gender.F, Specialization.criminal, 6001, 15000.0);
            court.addLawyer(lawyer1);
        } catch (Exception e) {
            // Exists
        }
        try {
            Lawyer lawyer2 = new Lawyer(2002, "Avi", "Katz", sdf.parse("1983-12-05"), "22 Justice St", "555-0202", "a.katz@law.com", Gender.M, Specialization.family, 6002, 16000.0);
            court.addLawyer(lawyer2);
        } catch (Exception e) {
            // Exists
        }
        try {
            Lawyer lawyer3 = new Lawyer(2003, "Hila", "Friedman", sdf.parse("1988-03-18"), "33 Law Plaza", "555-0203", "h.friedman@law.com", Gender.F, Specialization.damages, 6003, 14000.0);
            court.addLawyer(lawyer3);
        } catch (Exception e) {
            // Exists
        }
        try {
            Lawyer lawyer4 = new Lawyer(2004, "Ben", "Azoulay", sdf.parse("1981-09-01"), "44 Gavel Rd", "555-0204", "b.azoulay@law.com", Gender.M, Specialization.contractLaw, 6004, 17000.0);
            court.addLawyer(lawyer4);
        } catch (Exception e) {
            // Exists
        }
        try {
            Lawyer lawyer5 = new Lawyer(2005, "Tamar", "Biton", sdf.parse("1990-01-25"), "55 Briefcase Ln", "555-0205", "t.biton@law.com", Gender.F, Specialization.criminal, 6005, 13000.0);
            court.addLawyer(lawyer5);
        } catch (Exception e) {
            // Exists
        }

        // ===== 4. CREATE ACCUSED PERSONS =====
        try {
            Accused accused1 = new Accused(3001, "Yossi", "Malka", sdf.parse("1990-03-12"), "99 Any St", "555-0301", "y.malka@email.com", Gender.M, "Plumber");
            court.addAccused(accused1);
        } catch (Exception e) {
            // Exists
        }
        try {
            Accused accused2 = new Accused(3002, "Shira", "Gabai", sdf.parse("1988-09-25"), "88 Main Ave", "555-0302", "s.gabai@email.com", Gender.F, "Artist");
            court.addAccused(accused2);
        } catch (Exception e) {
            // Exists
        }
        try {
            Accused accused3 = new Accused(3003, "Dan", "Ohayon", sdf.parse("1995-02-18"), "77 Side St", "555-0303", "d.ohayon@email.com", Gender.M, "Student");
            court.addAccused(accused3);
        } catch (Exception e) {
            // Exists
        }
        try {
            Accused accused4 = new Accused(3004, "Noa", "Dahan", sdf.parse("1985-11-30"), "66 Back Rd", "555-0304", "n.dahan@email.com", Gender.F, "Doctor");
            court.addAccused(accused4);
        } catch (Exception e) {
            // Exists
        }
        try {
            Accused accused5 = new Accused(3005, "Lior", "Atias", sdf.parse("1992-06-20"), "55 Center Ct", "555-0305", "l.atias@email.com", Gender.M, "Engineer");
            court.addAccused(accused5);
        } catch (Exception e) {
            // Exists
        }

        // ===== 5. CREATE DEPARTMENTS =====
        try {
            Department dept1 = new Department(4001, "Criminal", court.getRealJudge(1001), "Building A, Floor 1", Specialization.criminal);
            court.addDepartment(dept1);
        } catch (Exception e) {
            // Exists
        }
        try {
            Department dept2 = new Department(4002, "Civil", court.getRealJudge(1002), "Building A, Floor 2", Specialization.family);
            court.addDepartment(dept2);
        } catch (Exception e) {
            // Exists
        }
        try {
            Department dept3 = new Department(4003, "Family", null, "Building B, Floor 1", Specialization.family);
            court.addDepartment(dept3);
        } catch (Exception e) {
            // Exists
        }
        try {
            Department dept4 = new Department(4004, "Labor", court.getRealJudge(1004), "Building B, Floor 2", Specialization.contractLaw);
            court.addDepartment(dept4);
        } catch (Exception e) {
            // Exists
        }
        try {
            Department dept5 = new Department(4005, "Appeals", null, "Building C, Floor 1", Specialization.criminal);
            court.addDepartment(dept5);
        } catch (Exception e) {
            // Exists
        }

        // ===== 6. CREATE CASES =====
        try {
            Case case1 = new Case(court.getRealAccused(3001), sdf.parse("2023-01-15"), Status.inProcess, Specialization.criminal, court.getRealLawyer(2001));
            case1.setCode("C-101");
            // Assign judge based on specialization - criminal case to criminal judge
            Judge assignedJudge1 = court.getRealJudge(1001); // David Levi - criminal specialization
            if (assignedJudge1 != null) {
                assignedJudge1.addCase(case1);
            }
            court.addCase(case1);
        } catch (Exception e) {
            // Exists
        }
        try {
            Case case2 = new Case(court.getRealAccused(3002), sdf.parse("2023-02-20"), Status.inProcess, Specialization.family, court.getRealLawyer(2002));
            case2.setCode("C-102");
            // Assign judge based on specialization - family case to family judge
            Judge assignedJudge2 = court.getRealJudge(1002); // Sarah Cohen - family specialization
            if (assignedJudge2 != null) {
                assignedJudge2.addCase(case2);
            }
            court.addCase(case2);
        } catch (Exception e) {
            // Exists
        }
        try {
            Case case3 = new Case(court.getRealAccused(3003), sdf.parse("2023-03-10"), Status.inProcess, Specialization.damages, court.getRealLawyer(2003));
            case3.setCode("C-103");
            // Assign judge based on specialization - damages case to damages judge
            Judge assignedJudge3 = court.getRealJudge(1003); // Moshe Mizrahi - damages specialization
            if (assignedJudge3 != null) {
                assignedJudge3.addCase(case3);
            }
            court.addCase(case3);
        } catch (Exception e) {
            // Exists
        }
        try {
            Case case4 = new Case(court.getRealAccused(3004), sdf.parse("2023-04-05"), Status.inProcess, Specialization.contractLaw, court.getRealLawyer(2004));
            case4.setCode("C-104");
            // Assign judge based on specialization - contract law case to contract law judge
            Judge assignedJudge4 = court.getRealJudge(1004); // Fatima Hassan - contractLaw specialization
            if (assignedJudge4 != null) {
                assignedJudge4.addCase(case4);
            }
            court.addCase(case4);
        } catch (Exception e) {
            // Exists
        }
        try {
            Case case5 = new Case(court.getRealAccused(3005), sdf.parse("2023-05-22"), Status.inProcess, Specialization.criminal, court.getRealLawyer(2005));
            case5.setCode("C-105");
            // Assign judge based on specialization - criminal case to criminal judge
            Judge assignedJudge5 = court.getRealJudge(1005); // Yosef Peretz - criminal specialization
            if (assignedJudge5 != null) {
                assignedJudge5.addCase(case5);
            }
            court.addCase(case5);
        } catch (Exception e) {
            // Exists
        }
         // ===== 7. CREATE VERDICTS =====
        try {
            Case targetCase1 = court.getRealCase("C-101");
            if (targetCase1 != null && targetCase1.getStatus() != Status.finished) {
                Verdict verdict1 = new Verdict("Accused found guilty. Sentenced to 2 years.", sdf.parse("2024-05-01"), court.getRealJudge(1001), targetCase1);
                court.addVerdict(verdict1);
                targetCase1.setVerdict(verdict1); // This should update status to finished
            }
        } catch (Exception e) {
            // Exists
        }
        try {
            Case targetCase2 = court.getRealCase("C-102");
            if (targetCase2 != null && targetCase2.getStatus() != Status.finished) {
                Verdict verdict2 = new Verdict("Case dismissed due to lack of evidence.", sdf.parse("2024-06-10"), court.getRealJudge(1002), targetCase2);
                court.addVerdict(verdict2);
                targetCase2.setVerdict(verdict2);
            }
        } catch (Exception e) {
            // Exists
        }

       
        
        // ===== 8. ASSIGN STAFF TO DEPARTMENTS =====
        // This ensures all judges and lawyers belong to exactly one department
        try {
            // Get departments
            Department criminalDept = court.getAllDepartments().get(4001); // Criminal
            Department civilDept = court.getAllDepartments().get(4002);    // Civil  
            Department familyDept = court.getAllDepartments().get(4003);   // Family
            Department laborDept = court.getAllDepartments().get(4004);    // Labor
            Department appealsDept = court.getAllDepartments().get(4005);  // Appeals
            
            // Assign judges to departments based on specialization
            Judge judge1 = court.getRealJudge(1001); // David Levi - criminal
            if (judge1 != null && criminalDept != null) {
                criminalDept.addJudge(judge1);
                judge1.setDepartment(criminalDept);
            }
            
            Judge judge2 = court.getRealJudge(1002); // Sarah Cohen - family
            if (judge2 != null && familyDept != null) {
                familyDept.addJudge(judge2);
                judge2.setDepartment(familyDept);
            }
            
            Judge judge3 = court.getRealJudge(1003); // Moshe Mizrahi - damages
            if (judge3 != null && civilDept != null) {
                civilDept.addJudge(judge3);
                judge3.setDepartment(civilDept);
            }
            
            Judge judge4 = court.getRealJudge(1004); // Fatima Hassan - contractLaw
            if (judge4 != null && laborDept != null) {
                laborDept.addJudge(judge4);
                judge4.setDepartment(laborDept);
            }
            
            Judge judge5 = court.getRealJudge(1005); // Yosef Peretz - criminal
            if (judge5 != null && appealsDept != null) {
                appealsDept.addJudge(judge5);
                judge5.setDepartment(appealsDept);
            }
            
            // Assign lawyers to departments based on specialization
            Lawyer lawyer1 = court.getRealLawyer(2001); // Rachel Goldstein - criminal
            if (lawyer1 != null && criminalDept != null) {
                criminalDept.addLawyer(lawyer1);
                lawyer1.setDepartment(criminalDept);
            }
            
            Lawyer lawyer2 = court.getRealLawyer(2002); // Michael Johnson - family
            if (lawyer2 != null && familyDept != null) {
                familyDept.addLawyer(lawyer2);
                lawyer2.setDepartment(familyDept);
            }
            
            Lawyer lawyer3 = court.getRealLawyer(2003); // Amal Khoury - damages
            if (lawyer3 != null && civilDept != null) {
                civilDept.addLawyer(lawyer3);
                lawyer3.setDepartment(civilDept);
            }
            
            Lawyer lawyer4 = court.getRealLawyer(2004); // Vladimir Petrov - contractLaw
            if (lawyer4 != null && laborDept != null) {
                laborDept.addLawyer(lawyer4);
                lawyer4.setDepartment(laborDept);
            }
            
            Lawyer lawyer5 = court.getRealLawyer(2005); // Ana Rodriguez - criminal
            if (lawyer5 != null && appealsDept != null) {
                appealsDept.addLawyer(lawyer5);
                lawyer5.setDepartment(appealsDept);
            }
            
        } catch (Exception e) {
            System.err.println("Error assigning staff to departments: " + e.getMessage());
        }
    }
    
    /**
     * Opens the visitor check-in dialog
     */
    private void openVisitorCheckIn() {
        VisitorCheckInDialog dialog = new VisitorCheckInDialog(this);
        dialog.setVisible(true);
    }
    
    /**
     * Opens the public verdicts viewer
     */
    private void openPublicVerdicts() {
        PublicVerdictsFrame publicVerdictsFrame = new PublicVerdictsFrame();
        publicVerdictsFrame.setVisible(true);
    }
    
    /**
     * Dialog for visitor check-in system
     */
    private class VisitorCheckInDialog extends JDialog {
        private JTextField visitorNameField;
        private JComboBox<String> targetComboBox;
        private JComboBox<String> specificTargetComboBox;
        private String selectedTargetType;
        
        public VisitorCheckInDialog(JFrame parent) {
            super(parent, "Visitor Check-In", true);
            initializeComponents();
            setupLayout();
            setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);
            pack();
            setLocationRelativeTo(parent);
        }
        
        private void initializeComponents() {
            visitorNameField = new JTextField(20);
            visitorNameField.setFont(UIConstants.DEFAULT_FONT);
            
            // Target type selection (Department or Judge)
            String[] targetTypes = {"Department", "Judge"};
            targetComboBox = new JComboBox<>(targetTypes);
            targetComboBox.setFont(UIConstants.DEFAULT_FONT);
            targetComboBox.addActionListener(e -> updateSpecificTargets());
            
            specificTargetComboBox = new JComboBox<>();
            specificTargetComboBox.setFont(UIConstants.DEFAULT_FONT);
            
            // Initialize with departments by default
            updateSpecificTargets();
        }
        
        private void setupLayout() {
            setLayout(new GridBagLayout());
            GridBagConstraints gbc = new GridBagConstraints();
            gbc.insets = new Insets(10, 10, 10, 10);
            gbc.anchor = GridBagConstraints.WEST;
            
            // Visitor name
            gbc.gridx = 0; gbc.gridy = 0;
            add(new JLabel("Visitor Name:"), gbc);
            gbc.gridx = 1;
            add(visitorNameField, gbc);
            
            // Target type
            gbc.gridx = 0; gbc.gridy = 1;
            add(new JLabel("Target Type:"), gbc);
            gbc.gridx = 1;
            add(targetComboBox, gbc);
            
            // Specific target
            gbc.gridx = 0; gbc.gridy = 2;
            add(new JLabel("Select Target:"), gbc);
            gbc.gridx = 1;
            add(specificTargetComboBox, gbc);
            
            // Buttons
            gbc.gridx = 0; gbc.gridy = 3;
            gbc.gridwidth = 2;
            gbc.fill = GridBagConstraints.HORIZONTAL;
            
            JPanel buttonPanel = new JPanel(new FlowLayout());
            JButton reportButton = UIUtils.createPrimaryButton("Report Arrival");
            JButton cancelButton = new JButton("Cancel");
            
            reportButton.addActionListener(e -> reportVisitorArrival());
            cancelButton.addActionListener(e -> dispose());
            
            buttonPanel.add(cancelButton);
            buttonPanel.add(reportButton);
            add(buttonPanel, gbc);
        }
        
        private void updateSpecificTargets() {
            specificTargetComboBox.removeAllItems();
            selectedTargetType = (String) targetComboBox.getSelectedItem();
            
            Court court = Court.getInstance();
            
            if ("Department".equals(selectedTargetType)) {
                // Add departments
                for (Department dept : court.getAllDepartments().values()) {
                    specificTargetComboBox.addItem(dept.getName());
                }
            } else if ("Judge".equals(selectedTargetType)) {
                // Add judges
                for (Judge judge : court.getAllJudges().values()) {
                    String judgeName = judge.getFirstName() + " " + judge.getLastName() + " (ID: " + judge.getId() + ")";
                    specificTargetComboBox.addItem(judgeName);
                }
            }
        }
        
        private void reportVisitorArrival() {
            String visitorName = visitorNameField.getText().trim();
            String selectedTarget = (String) specificTargetComboBox.getSelectedItem();
            
            if (visitorName.isEmpty()) {
                JOptionPane.showMessageDialog(this, 
                    "Please enter visitor name.", 
                    "Missing Information", 
                    JOptionPane.WARNING_MESSAGE);
                return;
            }
            
            if (selectedTarget == null) {
                JOptionPane.showMessageDialog(this, 
                    "Please select a target.", 
                    "Missing Information", 
                    JOptionPane.WARNING_MESSAGE);
                return;
            }
            
            // Add alerts based on target type
            if ("Department".equals(selectedTargetType)) {
                addDepartmentAlert(visitorName, selectedTarget);
            } else if ("Judge".equals(selectedTargetType)) {
                addJudgeAlert(visitorName, selectedTarget);
            }
            
            JOptionPane.showMessageDialog(this, 
                "Visitor arrival reported successfully!", 
                "Success", 
                JOptionPane.INFORMATION_MESSAGE);
                
            dispose();
        }
        
        private void addDepartmentAlert(String visitorName, String departmentName) {
            // Add alert to VisitorAlertManager for the department
            String alertMessage = "⚠ Visitor " + visitorName + " has arrived at Department " + departmentName;
            VisitorAlertManager.getInstance().addDepartmentAlert(departmentName, alertMessage);
        }
        
        private void addJudgeAlert(String visitorName, String judgeInfo) {
            // Extract judge ID from the selection (format: "Name (ID: 1001)")
            String judgeId = judgeInfo.substring(judgeInfo.indexOf("ID: ") + 4, judgeInfo.indexOf(")"));
            String alertMessage = "⚠ Visitor " + visitorName + " has arrived to meet you";
            VisitorAlertManager.getInstance().addJudgeAlert(judgeId, alertMessage);
        }
    }
}

/**
 * Singleton class to manage visitor alerts across the application
 */
class VisitorAlertManager {
    private static VisitorAlertManager instance;
    private java.util.Map<String, java.util.List<String>> judgeAlerts;
    private java.util.Map<String, java.util.List<String>> departmentAlerts;
    private java.util.List<MainFrame> activeMainFrames;
    
    private VisitorAlertManager() {
        judgeAlerts = new java.util.HashMap<>();
        departmentAlerts = new java.util.HashMap<>();
        activeMainFrames = new java.util.ArrayList<>();
    }
    
    public static VisitorAlertManager getInstance() {
        if (instance == null) {
            instance = new VisitorAlertManager();
        }
        return instance;
    }
    
    public void registerMainFrame(MainFrame mainFrame) {
        if (!activeMainFrames.contains(mainFrame)) {
            activeMainFrames.add(mainFrame);
        }
    }
    
    public void unregisterMainFrame(MainFrame mainFrame) {
        activeMainFrames.remove(mainFrame);
    }
    
    public void addJudgeAlert(String judgeId, String alertMessage) {
        judgeAlerts.computeIfAbsent(judgeId, k -> new java.util.ArrayList<>()).add(alertMessage);
        refreshAlertsForUser("Judge", judgeId);
    }
    
    public void addDepartmentAlert(String departmentName, String alertMessage) {
        departmentAlerts.computeIfAbsent(departmentName, k -> new java.util.ArrayList<>()).add(alertMessage);
        
        // Find all judges and lawyers in this department and add alerts
        Court court = Court.getInstance();
        Department dept = court.getAllDepartments().values().stream()
            .filter(d -> d.getName().equals(departmentName))
            .findFirst()
            .orElse(null);
            
        if (dept != null) {
            // Add alerts for judges in department
            for (Judge judge : dept.getJudgesList()) {
                judgeAlerts.computeIfAbsent(String.valueOf(judge.getId()), k -> new java.util.ArrayList<>()).add(alertMessage);
                refreshAlertsForUser("Judge", String.valueOf(judge.getId()));
            }
            
            // Add alerts for lawyers in department  
            for (Lawyer lawyer : dept.getLawyersList()) {
                judgeAlerts.computeIfAbsent(String.valueOf(lawyer.getId()), k -> new java.util.ArrayList<>()).add(alertMessage);
                refreshAlertsForUser("Lawyer", String.valueOf(lawyer.getId()));
            }
        }
    }
    
    public java.util.List<String> getAlertsForUser(String userType, String userId) {
        return judgeAlerts.getOrDefault(userId, new java.util.ArrayList<>());
    }
    
    private void refreshAlertsForUser(String userType, String userId) {
        // Find active MainFrame for this user and refresh alerts
        for (MainFrame mainFrame : activeMainFrames) {
            if (mainFrame.getUserType().equals(userType) && mainFrame.getCurrentUser().equals(userId)) {
                SwingUtilities.invokeLater(() -> mainFrame.refreshAlerts());
            }
        }
    }
}
