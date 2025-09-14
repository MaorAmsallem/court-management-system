package view.common;

import java.awt.Color;
import java.awt.Font;
import java.awt.Insets;

/**
 * Central place for look & feel constants used across the UI.
 */
public final class UIConstants {
    private UIConstants() {}

    // Color scheme
    public static final Color NAVY_BLUE = new Color(30, 58, 138);
    public static final Color GOLD = new Color(217, 151, 6);
    public static final Color LIGHT_BACKGROUND = new Color(245, 247, 250);
    public static final Color DARK_TEXT = new Color(30, 30, 30);
    public static final Color MUTED_TEXT = new Color(90, 90, 90);

    // Fonts
    public static final Font DEFAULT_FONT = new Font("Arial", Font.PLAIN, 14);
    public static final Font DEFAULT_BOLD_FONT = new Font("Arial", Font.BOLD, 14);
    public static final Font TITLE_FONT = new Font("Arial", Font.BOLD, 18);

    // Dimensions / Padding (in pixels)
    public static final int PADDING_X_SMALL = 4;
    public static final int PADDING_SMALL = 8;
    public static final int PADDING_MEDIUM = 12;
    public static final int PADDING_LARGE = 16;
    public static final int PADDING_X_LARGE = 24;

    public static final Insets DEFAULT_BUTTON_MARGIN = new Insets(4, 10, 4, 10);

    public static final int BUTTON_HEIGHT = 32;
    public static final int TEXTFIELD_HEIGHT = 28;

    // Responsive base widths
    public static final int BASE_WIDTH_SMALL = 400;   // small dialogs
    public static final int BASE_WIDTH_MEDIUM = 640;  // standard size
    public static final int BASE_WIDTH_LARGE = 880;   // large panels
}
