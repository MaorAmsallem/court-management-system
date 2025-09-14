package view.admin;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.Map;

import control.Court;
import model.Department;
import model.Judge;
import view.common.UIConstants;
import view.common.UIUtils;

/**
 * Internal frame for executing system queries.
 * Contains tabs for different types of queries based on user type.
 */
public class ExecuteQueriesFrame extends JInternalFrame {
    private static final long serialVersionUID = 1L;
    
    private final Court court = Court.getInstance();
    private final String userType;
    
    private JTabbedPane tabbedPane;

    public ExecuteQueriesFrame(String userType) {
        super("Execute Queries", true, true, true, true);
        this.userType = userType;
        
        setFrameIcon(null);
        setBorder(BorderFactory.createLineBorder(UIConstants.NAVY_BLUE, 2));
        getContentPane().setBackground(UIConstants.LIGHT_BACKGROUND);
        
        initializeComponents();
        setupLayout();
    }

    private void initializeComponents() {
        tabbedPane = new JTabbedPane();
        tabbedPane.setFont(UIConstants.DEFAULT_FONT);
        tabbedPane.setBackground(UIConstants.LIGHT_BACKGROUND);
        
        // Add admin queries tab
        addAdminQueriesTab();
    }

    private void setupLayout() {
        setLayout(new BorderLayout(12, 12));
        ((JComponent) getContentPane()).setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));
        
        // Header
        add(createHeader(), BorderLayout.NORTH);
        
        // Main content (tabbed pane)
        add(tabbedPane, BorderLayout.CENTER);
        
        // Set responsive size
        setSize(700, 500);
        setMinimumSize(new Dimension(600, 400));
    }

    private JComponent createHeader() {
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(UIConstants.NAVY_BLUE);
        header.setBorder(BorderFactory.createEmptyBorder(12, 16, 12, 16));
        
        JLabel title = new JLabel("Execute Queries");
        title.setFont(UIConstants.TITLE_FONT);
        title.setForeground(Color.WHITE);
        header.add(title, BorderLayout.WEST);
        
        return header;
    }

    private void addAdminQueriesTab() {
        JPanel adminPanel = new JPanel(new BorderLayout(16, 16));
        adminPanel.setBackground(UIConstants.LIGHT_BACKGROUND);
        adminPanel.setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));
        
        // Check if user is administrator
        if (!"Administrator".equalsIgnoreCase(userType)) {
            // Show access denied message for non-administrators
            JLabel accessDeniedLabel = new JLabel("<html><center>Access Denied<br>Administrator privileges required</center></html>");
            accessDeniedLabel.setFont(UIConstants.TITLE_FONT);
            accessDeniedLabel.setForeground(UIConstants.MUTED_TEXT);
            accessDeniedLabel.setHorizontalAlignment(SwingConstants.CENTER);
            adminPanel.add(accessDeniedLabel, BorderLayout.CENTER);
            tabbedPane.addTab("Admin Queries", adminPanel);
            return;
        }
        
        // Title section
        JPanel titlePanel = new JPanel(new BorderLayout());
        titlePanel.setOpaque(false);
        
        JLabel titleLabel = new JLabel("Administrative Operations");
        titleLabel.setFont(UIConstants.DEFAULT_BOLD_FONT);
        titleLabel.setForeground(UIConstants.NAVY_BLUE);
        titlePanel.add(titleLabel, BorderLayout.WEST);
        
        adminPanel.add(titlePanel, BorderLayout.NORTH);
        
        // Main content panel for appoint manager functionality
        JPanel contentPanel = createAppointManagerPanel();
        adminPanel.add(contentPanel, BorderLayout.CENTER);
        
        tabbedPane.addTab("Admin Queries", adminPanel);
    }

    private JPanel createAppointManagerPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setOpaque(false);
        panel.setBorder(BorderFactory.createTitledBorder(
            BorderFactory.createLineBorder(UIConstants.NAVY_BLUE, 1),
            "Appoint Department Manager",
            0, 0,
            UIConstants.DEFAULT_BOLD_FONT,
            UIConstants.NAVY_BLUE
        ));
        
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(12, 12, 12, 12);
        gbc.anchor = GridBagConstraints.WEST;
        
        // Department selection label
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.weightx = 0;
        gbc.fill = GridBagConstraints.NONE;
        
        JLabel departmentLabel = new JLabel("Select Department:");
        departmentLabel.setFont(UIConstants.DEFAULT_FONT);
        departmentLabel.setForeground(UIConstants.DARK_TEXT);
        panel.add(departmentLabel, gbc);
        
        // Department combo box
        gbc.gridx = 1;
        gbc.weightx = 1.0;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        
        JComboBox<Department> departmentCombo = new JComboBox<>();
        departmentCombo.setFont(UIConstants.DEFAULT_FONT);
        departmentCombo.setRenderer(new DepartmentComboRenderer());
        populateDepartmentCombo(departmentCombo);
        panel.add(departmentCombo, gbc);
        
        // Button panel
        gbc.gridx = 0;
        gbc.gridy = 1;
        gbc.gridwidth = 2;
        gbc.weightx = 0;
        gbc.fill = GridBagConstraints.NONE;
        gbc.anchor = GridBagConstraints.CENTER;
        
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 12, 0));
        buttonPanel.setOpaque(false);
        
        JButton appointButton = UIUtils.createPrimaryButton("Appoint New Manager");
        appointButton.addActionListener(new AppointManagerListener(departmentCombo));
        
        buttonPanel.add(appointButton);
        panel.add(buttonPanel, gbc);
        
        // Add some vertical space to center the content
        gbc.gridy = 2;
        gbc.weighty = 1.0;
        gbc.fill = GridBagConstraints.VERTICAL;
        panel.add(Box.createVerticalGlue(), gbc);
        
        return panel;
    }

    private void populateDepartmentCombo(JComboBox<Department> combo) {
        combo.removeAllItems();
        
        Map<Integer, Department> departments = court.getAllDepartments();
        for (Department department : departments.values()) {
            if (department != null) {
                combo.addItem(department);
            }
        }
        
        if (combo.getItemCount() == 0) {
            combo.addItem(null); // Add placeholder for no departments
        }
    }

    /**
     * Action listener for the appoint manager button
     */
    private class AppointManagerListener implements ActionListener {
        private final JComboBox<Department> departmentCombo;
        
        public AppointManagerListener(JComboBox<Department> departmentCombo) {
            this.departmentCombo = departmentCombo;
        }
        
        @Override
        public void actionPerformed(ActionEvent e) {
            Department selectedDepartment = (Department) departmentCombo.getSelectedItem();
            
            if (selectedDepartment == null) {
                JOptionPane.showMessageDialog(ExecuteQueriesFrame.this,
                    "Please select a department.",
                    "No Department Selected",
                    JOptionPane.WARNING_MESSAGE);
                return;
            }
            
            try {
                // Check if the most experienced judge is already the current manager
                Judge currentManager = selectedDepartment.getManager();
                Judge mostExperienced = findMostExperiencedJudge();
                
                if (mostExperienced != null && currentManager != null && currentManager.equals(mostExperienced)) {
                    // The most experienced judge is already the manager
                    String infoMessage = String.format(
                        "Judge %s %s is already the manager of Department %s. No changes were made.",
                        mostExperienced.getFirstName(),
                        mostExperienced.getLastName(),
                        selectedDepartment.getName()
                    );
                    
                    JOptionPane.showMessageDialog(ExecuteQueriesFrame.this,
                        infoMessage,
                        "Already Assigned",
                        JOptionPane.INFORMATION_MESSAGE);
                    return;
                }
                
                // Call the court method to appoint a new manager
                Judge newManager = court.appointANewManager(selectedDepartment);
                
                if (newManager == null) {
                    JOptionPane.showMessageDialog(ExecuteQueriesFrame.this,
                        "No eligible judge found to appoint as manager.",
                        "No Eligible Judge",
                        JOptionPane.ERROR_MESSAGE);
                } else {
                    String successMessage = String.format(
                        "Judge %s %s was appointed as the new manager of Department %s.\nSalary increased by 5,000 ₪.",
                        newManager.getFirstName(),
                        newManager.getLastName(),
                        selectedDepartment.getName()
                    );
                    
                    JOptionPane.showMessageDialog(ExecuteQueriesFrame.this,
                        successMessage,
                        "Manager Appointed Successfully",
                        JOptionPane.INFORMATION_MESSAGE);
                    
                    // Refresh departments data if ManageDepartmentsFrame is open
                    refreshDepartmentsData();
                    
                    // Refresh the combo box to reflect any changes
                    populateDepartmentCombo(departmentCombo);
                }
                
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(ExecuteQueriesFrame.this,
                    "An error occurred while appointing the manager:\n" + ex.getMessage(),
                    "Error",
                    JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    /**
     * Refresh ManageDepartmentsFrame if it's open
     */
    private void refreshDepartmentsData() {
        try {
            Container parent = getParent();
            if (parent instanceof JDesktopPane) {
                JDesktopPane desktop = (JDesktopPane) parent;
                JInternalFrame[] frames = desktop.getAllFrames();
                for (JInternalFrame frame : frames) {
                    if (frame instanceof ManageDepartmentsFrame) {
                        ((ManageDepartmentsFrame) frame).refreshData();
                        break;
                    }
                }
            }
        } catch (Exception e) {
            // If refresh fails, that's okay - user can manually refresh
            System.out.println("Could not auto-refresh ManageDepartmentsFrame: " + e.getMessage());
        }
    }

    /**
     * Helper method to find the most experienced judge (same logic as in Court.appointANewManager)
     */
    private Judge findMostExperiencedJudge() {
        Judge best = null;
        Map<Integer, Judge> allJudges = court.getAllJudges();
        for (Judge j : allJudges.values()) {
            if (j == null) continue;
            if (best == null || j.getExperienceYear() > best.getExperienceYear()) {
                best = j;
            }
        }
        return best;
    }

    /**
     * Custom renderer for Department combo box
     */
    private static class DepartmentComboRenderer extends DefaultListCellRenderer {
        @Override
        public Component getListCellRendererComponent(JList<?> list, Object value,
                int index, boolean isSelected, boolean cellHasFocus) {
            super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
            
            if (value == null) {
                setText("-- No departments available --");
                setForeground(isSelected ? Color.WHITE : Color.GRAY);
            } else if (value instanceof Department) {
                Department department = (Department) value;
                setText(String.format("Dept %d - %s", 
                    department.getNumber(), 
                    department.getName()));
                setForeground(isSelected ? Color.WHITE : Color.BLACK);
            }
            
            return this;
        }
    }

    @Override
    public void addNotify() {
        super.addNotify();
        // Center the frame inside the parent desktop pane
        SwingUtilities.invokeLater(() -> {
            Container parent = getParent();
            if (parent != null) {
                Dimension parentSize = parent.getSize();
                Dimension frameSize = getSize();
                
                // Center the frame
                int x = (parentSize.width - frameSize.width) / 2;
                int y = (parentSize.height - frameSize.height) / 2;
                setLocation(Math.max(0, x), Math.max(0, y));
                
                // Ensure frame is visible and selected
                setVisible(true);
                toFront();
                try { 
                    setSelected(true);
                    setIcon(false);
                } catch (Exception ignored) {}
            }
        });
    }
}
