package view.common;

import javax.swing.*;
import java.awt.*;

/**
 * Utility helpers to create consistently styled UI components.
 */
public final class UIUtils {
    private UIUtils() {}

    /**
     * Creates a JButton with consistent styling.
     * @param text button label
     * @return styled JButton
     */
    public static JButton createPrimaryButton(String text) {
        JButton btn = new JButton(text);
        stylePrimaryButton(btn);
        return btn;
    }

    /**
     * Applies primary styling to an existing button.
     */
    public static void stylePrimaryButton(AbstractButton button) {
        button.setFont(UIConstants.DEFAULT_BOLD_FONT);
        button.setBackground(UIConstants.NAVY_BLUE);
        button.setForeground(Color.WHITE);
        button.setFocusPainted(false);
        button.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(UIConstants.GOLD, 1),
                BorderFactory.createEmptyBorder(
                        UIConstants.PADDING_SMALL,
                        UIConstants.PADDING_MEDIUM,
                        UIConstants.PADDING_SMALL,
                        UIConstants.PADDING_MEDIUM)));
        button.setOpaque(true);
    }

    /**
     * Creates a JPanel with a standard BorderLayout and default padding.
     */
    public static JPanel createBorderPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(UIConstants.LIGHT_BACKGROUND);
        panel.setBorder(BorderFactory.createEmptyBorder(
                UIConstants.PADDING_LARGE,
                UIConstants.PADDING_LARGE,
                UIConstants.PADDING_LARGE,
                UIConstants.PADDING_LARGE));
        return panel;
    }

    /**
     * Creates a JPanel with GridBagLayout for form-like layouts. Provides sensible defaults.
     */
    public static JPanel createFormPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(UIConstants.LIGHT_BACKGROUND);
        return panel;
    }

    /**
     * Adds a labeled field row to a form panel using GridBagLayout constraints.
     */
    public static void addLabeledField(JPanel formPanel, String labelText, JComponent field, int row) {
        if (!(formPanel.getLayout() instanceof GridBagLayout)) {
            throw new IllegalArgumentException("Panel is not using GridBagLayout");
        }
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(UIConstants.PADDING_SMALL, UIConstants.PADDING_SMALL, UIConstants.PADDING_SMALL, UIConstants.PADDING_SMALL);
        gbc.gridy = row;

        // Label
        gbc.gridx = 0;
        gbc.anchor = GridBagConstraints.LINE_END;
        formPanel.add(new JLabel(labelText + ":"), gbc);

        // Field
        gbc.gridx = 1;
        gbc.anchor = GridBagConstraints.LINE_START;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;
        formPanel.add(field, gbc);
    }

    /**
     * Computes a responsive width based on screen size and desired base width.
     * It scales proportionally up to a max of 90% of screen width.
     * @param baseWidth desired base width (e.g., UIConstants.BASE_WIDTH_MEDIUM)
     * @return scaled width to use for components/windows
     */
    public static int responsiveWidth(int baseWidth) {
        Dimension screen = Toolkit.getDefaultToolkit().getScreenSize();
        int maxWidth = (int) (screen.width * 0.9);
        return Math.min((int) (baseWidth * scaleFactor(screen)), maxWidth);
    }

    /**
     * Computes a responsive height with similar logic to responsiveWidth.
     */
    public static int responsiveHeight(int baseHeight) {
        Dimension screen = Toolkit.getDefaultToolkit().getScreenSize();
        int maxHeight = (int) (screen.height * 0.9);
        return Math.min((int) (baseHeight * scaleFactor(screen)), maxHeight);
    }

    private static double scaleFactor(Dimension screen) {
        // Use 1920x1080 as reference; scale proportionally but keep >= 0.75
        double refWidth = 1920.0;
        double factor = screen.getWidth() / refWidth;
        if (factor < 0.75) factor = 0.75; // don't shrink too much
        if (factor > 1.25) factor = 1.25; // avoid huge scaling
        return factor;
    }
    
    /**
     * Applies responsive sizing and centering to a JInternalFrame.
     * Uses percentage-based sizing relative to parent container.
     * @param frame the internal frame to make responsive
     * @param widthRatio width as percentage of parent (0.0 to 1.0)
     * @param heightRatio height as percentage of parent (0.0 to 1.0)
     * @param minWidth minimum width in pixels
     * @param minHeight minimum height in pixels
     */
    public static void makeInternalFrameResponsive(JInternalFrame frame, 
                                                  double widthRatio, double heightRatio,
                                                  int minWidth, int minHeight) {
        SwingUtilities.invokeLater(() -> {
            Container parent = frame.getParent();
            if (parent != null) {
                Dimension parentSize = parent.getSize();
                int width = Math.max(minWidth, (int)(parentSize.width * widthRatio));
                int height = Math.max(minHeight, (int)(parentSize.height * heightRatio));
                frame.setSize(width, height);
                frame.setLocation(
                    Math.max(0, (parentSize.width - width) / 2),
                    Math.max(0, (parentSize.height - height) / 2)
                );
            } else {
                frame.setSize(minWidth, minHeight);
                // Center on screen if no parent
                centerOnScreen(frame);
            }
        });
    }
    
    /**
     * Applies responsive sizing for standard dialog frames (medium size).
     */
    public static void makeDialogResponsive(JInternalFrame frame) {
        makeInternalFrameResponsive(frame, 0.6, 0.7, UIConstants.BASE_WIDTH_MEDIUM, 500);
    }
    
    /**
     * Applies responsive sizing for profile update forms that need more space.
     */
    public static void makeProfileFormResponsive(JInternalFrame frame) {
        makeInternalFrameResponsive(frame, 0.65, 0.8, 680, 700);
    }
    
    /**
     * Applies responsive sizing for large content frames (like dashboards).
     */
    public static void makePanelResponsive(JInternalFrame frame) {
        makeInternalFrameResponsive(frame, 0.8, 0.8, UIConstants.BASE_WIDTH_LARGE, 600);
    }
    
    /**
     * Applies responsive sizing for small forms and input dialogs.
     */
    public static void makeFormResponsive(JInternalFrame frame) {
        makeInternalFrameResponsive(frame, 0.5, 0.6, UIConstants.BASE_WIDTH_SMALL, 400);
    }
    
    /**
     * Applies responsive sizing for table/list view frames.
     */
    public static void makeTableResponsive(JInternalFrame frame) {
        makeInternalFrameResponsive(frame, 0.7, 0.75, 700, 500);
    }
    
    /**
     * Centers a component on screen.
     */
    public static void centerOnScreen(Component component) {
        Dimension screenSize = Toolkit.getDefaultToolkit().getScreenSize();
        Dimension componentSize = component.getSize();
        component.setLocation(
            (screenSize.width - componentSize.width) / 2,
            (screenSize.height - componentSize.height) / 2
        );
    }
    
    /**
     * Creates a responsive internal frame with standard settings.
     * @param title frame title
     * @param resizable whether frame can be resized
     * @param closable whether frame can be closed
     * @param maximizable whether frame can be maximized
     * @param iconifiable whether frame can be iconified
     * @return configured JInternalFrame
     */
    public static JInternalFrame createResponsiveInternalFrame(String title, 
                                                              boolean resizable, 
                                                              boolean closable, 
                                                              boolean maximizable, 
                                                              boolean iconifiable) {
        JInternalFrame frame = new JInternalFrame(title, resizable, closable, maximizable, iconifiable);
        frame.setBackground(UIConstants.LIGHT_BACKGROUND);
        return frame;
    }
}
