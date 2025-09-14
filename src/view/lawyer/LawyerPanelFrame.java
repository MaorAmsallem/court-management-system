package view.lawyer;

import javax.swing.*;
import java.awt.*;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Timer;
import java.util.TimerTask;

import control.Court;
import model.Case;
import model.Lawyer;
import view.common.UIConstants;
import view.common.UIUtils;

/**
 * Lawyer dashboard internal frame.
 */
public class LawyerPanelFrame extends JInternalFrame {
    private static final long serialVersionUID = 1L;

    private final Court court = Court.getInstance();
    private final Lawyer lawyer;

    private final JLabel dateTimeLabel = new JLabel();
    private final JPanel statsPanel = new JPanel(new GridLayout(2,2,12,12));
    private final JPanel actionsPanel = new JPanel(new GridLayout(1,4,16,16));

    private Timer timer;

    public LawyerPanelFrame(String lawyerIdStr) { this(Integer.parseInt(lawyerIdStr)); }

    public LawyerPanelFrame(int lawyerId) {
        super("Attorney Dashboard - " + buildLawyerName(Court.getInstance().getRealLawyer(lawyerId)), true, true, true, true);
        this.lawyer = court.getRealLawyer(lawyerId);
        setBorder(BorderFactory.createLineBorder(UIConstants.NAVY_BLUE,2));
        getContentPane().setBackground(UIConstants.LIGHT_BACKGROUND);
        setLayout(new BorderLayout(16,16));
        ((JComponent)getContentPane()).setBorder(BorderFactory.createEmptyBorder(16,16,16,16));

        add(buildHeader(), BorderLayout.NORTH);
        add(buildCenter(), BorderLayout.CENTER);

        pack();
        setVisible(true);
        startClock();
        refreshStats();
    }

    private static String buildLawyerName(Lawyer l) {
        if (l == null) return "Unknown";
        return l.getFirstName() + " " + l.getLastName();
    }

    private JComponent buildHeader() {
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(UIConstants.NAVY_BLUE);
        header.setBorder(BorderFactory.createEmptyBorder(12,16,12,16));
        JLabel title = new JLabel("Attorney Dashboard - " + buildLawyerName(lawyer));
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
        addStatCard("My Active Cases", "0");
        addStatCard("Specialization", "-");
        addStatCard("Department", "-");
        addStatCard("License Number", "-");

        JPanel wrapper = new JPanel(new BorderLayout());
        wrapper.setOpaque(false);
        JLabel lbl = new JLabel("Personal Statistics");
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
        actionsPanel.add(createActionButton("My Cases"));
        actionsPanel.add(createActionButton("Cases Before Date"));
        actionsPanel.add(createActionButton("Department Case Report"));
        actionsPanel.add(createActionButton("Update Profile"));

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
        btn.setPreferredSize(new Dimension(160,90));
        
        // Add specific action listeners for each button
        btn.addActionListener(e -> {
            switch (text) {
                case "My Cases":
                    openMyCases();
                    break;
                case "Cases Before Date":
                    openCasesBeforeDate();
                    break;
                case "Department Case Report":
                    openDepartmentCaseReport();
                    break;
                case "Update Profile":
                    openUpdateProfile();
                    break;
                default:
                    JOptionPane.showMessageDialog(this, text + " - Feature Coming Soon", "Info", JOptionPane.INFORMATION_MESSAGE);
                    break;
            }
        });
        
        return btn;
    }
    
    private void openMyCases() {
        if (lawyer == null) {
            JOptionPane.showMessageDialog(this, "Lawyer information not available", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        try {
            LawyerMyCasesFrame myCasesFrame = new LawyerMyCasesFrame(lawyer);
            
            // Get the MainFrame to open the internal frame
            Container parent = this.getParent();
            while (parent != null && !(parent instanceof JDesktopPane)) {
                parent = parent.getParent();
            }
            
            if (parent instanceof JDesktopPane) {
                JDesktopPane desktop = (JDesktopPane) parent;
                
                // Find MainFrame
                Container mainFrameContainer = desktop.getParent();
                while (mainFrameContainer != null && !(mainFrameContainer instanceof view.MainFrame)) {
                    mainFrameContainer = mainFrameContainer.getParent();
                }
                
                if (mainFrameContainer instanceof view.MainFrame) {
                    view.MainFrame mainFrame = (view.MainFrame) mainFrameContainer;
                    mainFrame.openInternalFrame(myCasesFrame);
                } else {
                    // Fallback - add directly to desktop
                    desktop.add(myCasesFrame);
                    myCasesFrame.setVisible(true);
                }
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, 
                "Error opening My Cases: " + ex.getMessage(), 
                "Error", 
                JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private void openCasesBeforeDate() {
        if (lawyer == null) {
            JOptionPane.showMessageDialog(this, "Lawyer information not available", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        try {
            LawyerCasesBeforeDateFrame casesBeforeDateFrame = new LawyerCasesBeforeDateFrame(lawyer);
            
            // Get the MainFrame to open the internal frame
            Container parent = this.getParent();
            while (parent != null && !(parent instanceof JDesktopPane)) {
                parent = parent.getParent();
            }
            
            if (parent instanceof JDesktopPane) {
                JDesktopPane desktop = (JDesktopPane) parent;
                
                // Find MainFrame
                Container mainFrameContainer = desktop.getParent();
                while (mainFrameContainer != null && !(mainFrameContainer instanceof view.MainFrame)) {
                    mainFrameContainer = mainFrameContainer.getParent();
                }
                
                if (mainFrameContainer instanceof view.MainFrame) {
                    view.MainFrame mainFrame = (view.MainFrame) mainFrameContainer;
                    mainFrame.openInternalFrame(casesBeforeDateFrame);
                } else {
                    // Fallback - add directly to desktop
                    desktop.add(casesBeforeDateFrame);
                    casesBeforeDateFrame.setVisible(true);
                }
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, 
                "Error opening Cases Before Date: " + ex.getMessage(), 
                "Error", 
                JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private void openDepartmentCaseReport() {
        if (lawyer == null) {
            JOptionPane.showMessageDialog(this, "Lawyer information not available", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        try {
            LawyerDepartmentCaseReportFrame reportFrame = new LawyerDepartmentCaseReportFrame(lawyer);
            
            // Get the MainFrame to open the internal frame
            Container parent = this.getParent();
            while (parent != null && !(parent instanceof JDesktopPane)) {
                parent = parent.getParent();
            }
            
            if (parent instanceof JDesktopPane) {
                JDesktopPane desktop = (JDesktopPane) parent;
                
                // Find MainFrame
                Container mainFrameContainer = desktop.getParent();
                while (mainFrameContainer != null && !(mainFrameContainer instanceof view.MainFrame)) {
                    mainFrameContainer = mainFrameContainer.getParent();
                }
                
                if (mainFrameContainer instanceof view.MainFrame) {
                    view.MainFrame mainFrame = (view.MainFrame) mainFrameContainer;
                    mainFrame.openInternalFrame(reportFrame);
                } else {
                    // Fallback - add directly to desktop
                    desktop.add(reportFrame);
                    reportFrame.setVisible(true);
                }
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, 
                "Error opening Department Case Report: " + ex.getMessage(), 
                "Error", 
                JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private void openUpdateProfile() {
        if (lawyer == null) {
            JOptionPane.showMessageDialog(this, "Lawyer information not available", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        try {
            UpdateLawyerProfileFrame updateFrame = new UpdateLawyerProfileFrame(lawyer, this);
            
            // Get the MainFrame to open the internal frame
            Container parent = this.getParent();
            while (parent != null && !(parent instanceof JDesktopPane)) {
                parent = parent.getParent();
            }
            
            if (parent instanceof JDesktopPane) {
                JDesktopPane desktop = (JDesktopPane) parent;
                
                // Find MainFrame
                Container mainFrameContainer = desktop.getParent();
                while (mainFrameContainer != null && !(mainFrameContainer instanceof view.MainFrame)) {
                    mainFrameContainer = mainFrameContainer.getParent();
                }
                
                if (mainFrameContainer instanceof view.MainFrame) {
                    view.MainFrame mainFrame = (view.MainFrame) mainFrameContainer;
                    mainFrame.openInternalFrame(updateFrame);
                } else {
                    // Fallback - add directly to desktop
                    desktop.add(updateFrame);
                    updateFrame.setVisible(true);
                }
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, 
                "Error opening Update Profile: " + ex.getMessage(), 
                "Error", 
                JOptionPane.ERROR_MESSAGE);
        }
    }

    private void refreshStats() {
        if (lawyer == null) return;
        
        // Synchronize case references to ensure accurate counts
        court.synchronizeCaseReferences();
        
        // Calculate active cases count from the source of truth (Court.getAllCases())
        int activeCasesCount = 0;
        for (Case caseObj : court.getAllCases().values()) {
            if (caseObj != null && caseObj.getLawyer() != null && caseObj.getLawyer().equals(lawyer)) {
                // Count as active if no verdict exists
                if (caseObj.getVerdict() == null) {
                    activeCasesCount++;
                }
            }
        }
        
        Component[] cards = statsPanel.getComponents();
        if (cards.length >= 4) {
            setCardValue(cards[0], activeCasesCount); // Use calculated count instead of lawyer.getCasesHandled().size()
            setCardValue(cards[1], lawyer.getSpecialization());
            setCardValue(cards[2], lawyer.getDepartment() != null ? lawyer.getDepartment().getName() : "-");
            setCardValue(cards[3], lawyer.getLicenseNumber());
        }
    }

    private void setCardValue(Component cardComp, Object value) {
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
    
    /**
     * Refreshes the lawyer profile display after updates.
     * Called when the lawyer's profile information is updated.
     */
    public void refreshProfile() {
        // Get the latest lawyer data from Court
        Lawyer updatedLawyer = court.getRealLawyer(lawyer.getId());
        if (updatedLawyer != null) {
            // Refresh the stats panel to show updated information
            refreshStats();
            
            // Update the frame title
            setTitle("Attorney Dashboard - " + buildLawyerName(updatedLawyer));
            
            // Repaint the entire panel
            revalidate();
            repaint();
        }
    }

    @Override
    public void addNotify() {
        super.addNotify();
        // Apply responsive sizing using UIUtils
        UIUtils.makePanelResponsive(this);
    }

    @Override
    public void dispose() {
        if (timer != null) timer.cancel();
        super.dispose();
    }
}
