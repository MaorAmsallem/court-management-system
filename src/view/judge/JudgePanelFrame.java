package view.judge;

import javax.swing.*;
import java.awt.*;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Timer;
import java.util.TimerTask;

import control.Court;
import model.Judge;
import view.MainFrame;
import view.common.UIConstants;
import view.common.UIUtils;

/**
 * Judge dashboard internal frame.
 */
public class JudgePanelFrame extends JInternalFrame {
    private static final long serialVersionUID = 1L;

    private final Court court = Court.getInstance();
    private final Judge judge;

    private final JLabel dateTimeLabel = new JLabel();
    private final JPanel statsPanel = new JPanel(new GridLayout(2,2,12,12));
    private final JPanel actionsPanel = new JPanel(new GridLayout(1,4,16,16));

    private Timer timer;

    public JudgePanelFrame(String judgeID) {
        this(Integer.parseInt(judgeID));
    }

    public JudgePanelFrame(int judgeId) {
        super("Judge Dashboard - " + buildJudgeName(Court.getInstance().getRealJudge(judgeId)), true, true, true, true);
        this.judge = court.getRealJudge(judgeId);
        
        // Check if judge was found
        if (this.judge == null) {
            JOptionPane.showMessageDialog(this, "Judge not found with ID: " + judgeId, "Error", JOptionPane.ERROR_MESSAGE);
            dispose();
            return;
        }
        
        // Ensure data integrity - synchronize case references
        court.synchronizeCaseReferences();
        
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

    private static String buildJudgeName(Judge j) {
        if (j == null) return "Unknown";
        return j.getFirstName() + " " + j.getLastName();
    }

    private JComponent buildHeader() {
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(UIConstants.NAVY_BLUE);
        header.setBorder(BorderFactory.createEmptyBorder(12,16,12,16));
        JLabel title = new JLabel("Judge Dashboard - " + buildJudgeName(judge));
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
        addStatCard("My Completed Cases", "0");
        addStatCard("Years of Experience", "0");
        addStatCard("Department", "-");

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
        actionsPanel.add(createActionButton("Manage Verdict"));
        actionsPanel.add(createActionButton("Case Duration Analysis"));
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
                case "Manage Verdict":
                    openManageVerdicts();
                    break;
                case "Case Duration Analysis":
                    openCaseAnalysis();
                    break;
                case "Update Profile":
                    openUpdateProfile();
                    break;
                case "Add Verdict":
                default:
                    JOptionPane.showMessageDialog(this, text + " - Feature Coming Soon", "Info", JOptionPane.INFORMATION_MESSAGE);
                    break;
            }
        });
        
        return btn;
    }
    
    private void openMyCases() {
        if (judge == null) {
            JOptionPane.showMessageDialog(this, "Judge information not available", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        try {
            MyCasesFrame myCasesFrame = new MyCasesFrame(judge);
            
            // Get the MainFrame to open the internal frame
            Container parent = this.getParent();
            while (parent != null && !(parent instanceof JDesktopPane)) {
                parent = parent.getParent();
            }
            
            if (parent instanceof JDesktopPane) {
                JDesktopPane desktop = (JDesktopPane) parent;
                
                // Find MainFrame
                Container mainFrameContainer = desktop.getParent();
                while (mainFrameContainer != null && !(mainFrameContainer instanceof MainFrame)) {
                    mainFrameContainer = mainFrameContainer.getParent();
                }
                
                if (mainFrameContainer instanceof MainFrame) {
                    MainFrame mainFrame = (MainFrame) mainFrameContainer;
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
    
    private void openManageVerdicts() {
        if (judge == null) {
            JOptionPane.showMessageDialog(this, "Judge information not available", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        try {
            ManageJudgeVerdictsFrame manageVerdictsFrame = new ManageJudgeVerdictsFrame(judge);
            
            // Get the MainFrame to open the internal frame
            Container parent = this.getParent();
            while (parent != null && !(parent instanceof JDesktopPane)) {
                parent = parent.getParent();
            }
            
            if (parent instanceof JDesktopPane) {
                JDesktopPane desktop = (JDesktopPane) parent;
                
                // Find MainFrame
                Container mainFrameContainer = desktop.getParent();
                while (mainFrameContainer != null && !(mainFrameContainer instanceof MainFrame)) {
                    mainFrameContainer = mainFrameContainer.getParent();
                }
                
                if (mainFrameContainer instanceof MainFrame) {
                    MainFrame mainFrame = (MainFrame) mainFrameContainer;
                    mainFrame.openInternalFrame(manageVerdictsFrame);
                } else {
                    // Fallback - add directly to desktop
                    desktop.add(manageVerdictsFrame);
                    manageVerdictsFrame.setVisible(true);
                }
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, 
                "Error opening Manage Verdicts: " + ex.getMessage(), 
                "Error", 
                JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private void openCaseAnalysis() {
        if (judge == null) {
            JOptionPane.showMessageDialog(this, "Judge information not available", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        try {
            LawyerCaseAnalysisFrame analysisFrame = new LawyerCaseAnalysisFrame(judge);
            
            // Get the MainFrame to open the internal frame
            Container parent = this.getParent();
            while (parent != null && !(parent instanceof JDesktopPane)) {
                parent = parent.getParent();
            }
            
            if (parent instanceof JDesktopPane) {
                JDesktopPane desktop = (JDesktopPane) parent;
                
                // Find MainFrame
                Container mainFrameContainer = desktop.getParent();
                while (mainFrameContainer != null && !(mainFrameContainer instanceof MainFrame)) {
                    mainFrameContainer = mainFrameContainer.getParent();
                }
                
                if (mainFrameContainer instanceof MainFrame) {
                    MainFrame mainFrame = (MainFrame) mainFrameContainer;
                    mainFrame.openInternalFrame(analysisFrame);
                } else {
                    // Fallback - add directly to desktop
                    desktop.add(analysisFrame);
                    analysisFrame.setVisible(true);
                }
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, 
                "Error opening Case Analysis: " + ex.getMessage(), 
                "Error", 
                JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private void openUpdateProfile() {
        if (judge == null) {
            JOptionPane.showMessageDialog(this, "Judge information not available", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        try {
            UpdateJudgeProfileFrame updateProfileFrame = new UpdateJudgeProfileFrame(judge);
            
            // Get the MainFrame to open the internal frame
            Container parent = this.getParent();
            while (parent != null && !(parent instanceof JDesktopPane)) {
                parent = parent.getParent();
            }
            
            if (parent instanceof JDesktopPane) {
                JDesktopPane desktop = (JDesktopPane) parent;
                
                // Find MainFrame
                Container mainFrameContainer = desktop.getParent();
                while (mainFrameContainer != null && !(mainFrameContainer instanceof MainFrame)) {
                    mainFrameContainer = mainFrameContainer.getParent();
                }
                
                if (mainFrameContainer instanceof MainFrame) {
                    MainFrame mainFrame = (MainFrame) mainFrameContainer;
                    mainFrame.openInternalFrame(updateProfileFrame);
                } else {
                    // Fallback - add directly to desktop
                    desktop.add(updateProfileFrame);
                    updateProfileFrame.setVisible(true);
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
        if (judge == null) return;
        Component[] cards = statsPanel.getComponents();
        if (cards.length >= 4) {
            setCardValue(cards[0], judge.getCasesHandled().size());
            setCardValue(cards[1], judge.getCasesPresided().size());
            setCardValue(cards[2], judge.getExperienceYear());
            setCardValue(cards[3], judge.getDepartment() != null ? judge.getDepartment().getName() : "-");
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
