package view;

import java.awt.Color;
import java.awt.Font;
import java.awt.GraphicsEnvironment;

/**
 * The colours, fonts and sizes shared by every view, matching the presentation's theme.
 * Views take their colours from here instead of hard-coding them.
 */
public final class Theme {

    /** Cream page background. */
    public static final Color BACKGROUND = new Color(0xFBF7F0);
    /** Warm background of cards and panels. */
    public static final Color CARD = new Color(0xF1E7D8);
    /** Border around cards. */
    public static final Color CARD_BORDER = new Color(0xE4D6C3);
    /** Dark brown header and navigation bar. */
    public static final Color HEADER = new Color(0x2B2118);
    /** Header background under the mouse. */
    public static final Color HEADER_HOVER = new Color(0x40332A);
    /** Text on the header. */
    public static final Color HEADER_TEXT = new Color(0xFBF7F0);
    /** Burnt orange accent for main buttons, the selected tab and titles. */
    public static final Color ACCENT = new Color(0xB8401F);
    /** Accent under the mouse. */
    public static final Color ACCENT_HOVER = new Color(0x9C3519);
    /** Accent while pressed. */
    public static final Color ACCENT_PRESSED = new Color(0x832C14);
    /** Accent of a disabled button. */
    public static final Color ACCENT_DISABLED = new Color(0xD9A08C);
    /** Orange tint of a selected list row. */
    public static final Color SELECTION = new Color(0xF6DCCF);
    /** Main body text. */
    public static final Color TEXT = new Color(0x2B2118);
    /** Secondary, quieter text. */
    public static final Color TEXT_SECONDARY = new Color(0x5A4A3D);
    /** Background of text fields. */
    public static final Color FIELD = new Color(0xFFFDF9);
    /** Success text. */
    public static final Color SUCCESS = new Color(0x2F5D3A);
    /** Success banner background. */
    public static final Color SUCCESS_BACKGROUND = new Color(0xDDEEDC);
    /** Error text. */
    public static final Color ERROR = new Color(0xA3271A);
    /** Error banner background. */
    public static final Color ERROR_BACKGROUND = new Color(0xF7DCE0);

    /** Serif family for headings: Georgia when installed. */
    public static final String SERIF_FAMILY = pickSerifFamily();
    /** Screen titles. */
    public static final Font TITLE_FONT = new Font(SERIF_FAMILY, Font.BOLD, 24);
    /** The app name in the header. */
    public static final Font BRAND_FONT = new Font(SERIF_FAMILY, Font.BOLD, 22);
    /** Body text. */
    public static final Font BODY_FONT = new Font(Font.SANS_SERIF, Font.PLAIN, 15);
    /** Bold body text, for buttons and list titles. */
    public static final Font BODY_BOLD_FONT = BODY_FONT.deriveFont(Font.BOLD);
    /** Small secondary text. */
    public static final Font SMALL_FONT = new Font(Font.SANS_SERIF, Font.PLAIN, 13);

    /** Corner roundness of buttons, fields, lists and cards. */
    public static final int ARC = 12;
    /** Padding around each screen. */
    public static final int PADDING = 24;
    /** Space between related components. */
    public static final int GAP = 12;
    /** Width of split pane dividers. */
    public static final int DIVIDER_SIZE = 8;
    /** Font size of the recipe title in a details card. */
    public static final int DETAILS_TITLE_SIZE = 22;
    /** Font size of section headings in a details card. */
    public static final int DETAILS_HEADING_SIZE = 17;
    /** Extra line spacing of recipe details, as a fraction of the line height. */
    public static final float DETAILS_LINE_SPACING = 0.3f;

    private static final int RGB_MASK = 0xFFFFFF;
    private static final String GEORGIA = "Georgia";

    private Theme() {
    }

    /**
     * Writes a colour as a hex string such as "#B8401F", for FlatLaf style properties.
     *
     * @param color the colour
     * @return its hex form
     */
    public static String hex(Color color) {
        return String.format("#%06X", color.getRGB() & RGB_MASK);
    }

    private static String pickSerifFamily() {
        String family = Font.SERIF;
        for (String available : GraphicsEnvironment.getLocalGraphicsEnvironment().getAvailableFontFamilyNames()) {
            if (GEORGIA.equals(available)) {
                family = GEORGIA;
            }
        }
        return family;
    }
}
