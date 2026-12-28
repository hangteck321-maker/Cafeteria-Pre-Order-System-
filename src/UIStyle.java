import java.awt.Color;
import java.awt.Font;
import javax.swing.BorderFactory;
import javax.swing.border.Border;

/**
 * UIStyle holds shared colors, fonts, and padding helpers for the CPOS Swing
 * UI.
 */
public class UIStyle {
    public static final Color BG_MAIN = new Color(0xF8, 0xF5, 0xFF);
    public static final Color SIDEBAR_BG = new Color(0x2B, 0x23, 0x3D);
    public static final Color ACCENT = new Color(0x7C, 0x5C, 0xE6);
    public static final Color TEXT_DARK = new Color(0x23, 0x1D, 0x33);

    public static final Font BODY_FONT = new Font("SansSerif", Font.PLAIN, 14);
    public static final Font SUBTITLE_FONT = new Font("SansSerif", Font.PLAIN, 12);
    public static final Font TITLE_FONT = new Font("SansSerif", Font.BOLD, 20);

    /**
     * Returns standard outer padding for panels and sidebar.
     */
    public static Border panelPadding() {
        return BorderFactory.createEmptyBorder(12, 12, 12, 12);
    }
}
