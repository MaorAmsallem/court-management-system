package view.common;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import view.LoginFrame;

/**
 * Custom window control buttons (minimize, maximize/restore, close)
 * that look like modern OS window controls
 */
public class WindowControlsPanel extends JPanel {
    private static final int BUTTON_SIZE = 46;
    private static final int BUTTON_SPACING = 0;
    
    // Colors for the buttons
    private static final Color CLOSE_COLOR = new Color(232, 17, 35);
    private static final Color CLOSE_HOVER_COLOR = new Color(241, 112, 122);
    private static final Color MAXIMIZE_COLOR = new Color(128, 128, 128);
    private static final Color MAXIMIZE_HOVER_COLOR = new Color(26, 115, 232);
    private static final Color MINIMIZE_COLOR = new Color(128, 128, 128);
    private static final Color MINIMIZE_HOVER_COLOR = new Color(26, 115, 232);
    
    private JFrame parentFrame;
    private boolean isMaximized = false;
    private Rectangle restoreBounds;
    
    private WindowControlButton minimizeBtn;
    private WindowControlButton maximizeBtn;
    private WindowControlButton closeBtn;
    
    public WindowControlsPanel(JFrame parentFrame) {
        this.parentFrame = parentFrame;
        setOpaque(false);
        setLayout(new FlowLayout(FlowLayout.RIGHT, BUTTON_SPACING, 0));
        
        initializeButtons();
        addButtons();
    }
    
    private void initializeButtons() {
        // Minimize button
        minimizeBtn = new WindowControlButton("−", MINIMIZE_COLOR, MINIMIZE_HOVER_COLOR);
        minimizeBtn.addActionListener(e -> minimizeWindow());
        
        // Maximize/Restore button
        maximizeBtn = new WindowControlButton("□", MAXIMIZE_COLOR, MAXIMIZE_HOVER_COLOR);
        maximizeBtn.addActionListener(e -> toggleMaximize());
        
        // Close button
        closeBtn = new WindowControlButton("×", CLOSE_COLOR, CLOSE_HOVER_COLOR);
        closeBtn.addActionListener(e -> closeWindow());
    }
    
    private void addButtons() {
        add(minimizeBtn);
        add(maximizeBtn);
        add(closeBtn);
    }
    
    private void minimizeWindow() {
        parentFrame.setExtendedState(JFrame.ICONIFIED);
    }
    
    private void toggleMaximize() {
        if (isMaximized) {
            // Restore
            if (restoreBounds != null) {
                parentFrame.setBounds(restoreBounds);
            }
            maximizeBtn.setText("□");
            isMaximized = false;
        } else {
            // Maximize
            restoreBounds = parentFrame.getBounds();
            GraphicsDevice gd = GraphicsEnvironment.getLocalGraphicsEnvironment().getDefaultScreenDevice();
            Rectangle screenBounds = gd.getDefaultConfiguration().getBounds();
            Insets screenInsets = Toolkit.getDefaultToolkit().getScreenInsets(gd.getDefaultConfiguration());
            
            Rectangle maxBounds = new Rectangle(
                screenBounds.x + screenInsets.left,
                screenBounds.y + screenInsets.top,
                screenBounds.width - screenInsets.left - screenInsets.right,
                screenBounds.height - screenInsets.top - screenInsets.bottom
            );
            
            parentFrame.setBounds(maxBounds);
            maximizeBtn.setText("❐");
            isMaximized = true;
        }
    }
    
    private void closeWindow() {
        parentFrame.dispose();
        if (parentFrame instanceof LoginFrame) {
            System.exit(0);
        }
    }
    
    /**
     * Custom button for window controls
     */
    private class WindowControlButton extends JButton {
        private Color normalColor;
        private Color hoverColor;
        private boolean isHovered = false;
        
        public WindowControlButton(String text, Color normalColor, Color hoverColor) {
            super(text);
            this.normalColor = normalColor;
            this.hoverColor = hoverColor;
            
            setPreferredSize(new Dimension(BUTTON_SIZE, BUTTON_SIZE));
            setFocusPainted(false);
            setBorderPainted(false);
            setContentAreaFilled(false);
            setOpaque(false);
            
            setFont(new Font("Segoe UI", Font.PLAIN, 16));
            setForeground(Color.WHITE);
            
            addMouseListener(new MouseAdapter() {
                @Override
                public void mouseEntered(MouseEvent e) {
                    isHovered = true;
                    repaint();
                }
                
                @Override
                public void mouseExited(MouseEvent e) {
                    isHovered = false;
                    repaint();
                }
            });
        }
        
        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2d = (Graphics2D) g.create();
            g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            
            if (isHovered) {
                g2d.setColor(hoverColor);
                g2d.fillRect(0, 0, getWidth(), getHeight());
            } else {
                g2d.setColor(normalColor);
                if (getText().equals("×")) {
                    // Only show red background on hover for close button
                    g2d.fillRect(0, 0, getWidth(), getHeight());
                }
            }
            
            g2d.dispose();
            super.paintComponent(g);
        }
    }
    
    @Override
    public Dimension getPreferredSize() {
        return new Dimension(BUTTON_SIZE * 3, BUTTON_SIZE);
    }
}
