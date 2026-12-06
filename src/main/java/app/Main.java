package app;

import java.awt.Dimension;
import java.awt.Insets;

import javax.swing.JFrame;
import javax.swing.UIManager;
import javax.swing.UnsupportedLookAndFeelException;

import com.formdev.flatlaf.FlatLightLaf;
import view.Theme;

/**
 * The entry point of the Recipe Organizer application.
 */
public class Main {

    private static final int WIDTH = 1280;
    private static final int HEIGHT = 800;
    private static final int MIN_WIDTH = 1024;
    private static final int MIN_HEIGHT = 680;
    private static final int SCROLL_BAR_WIDTH = 10;
    private static final int PILL_ARC = 999;

    /**
     * Builds and shows the application window.
     *
     * @param args unused
     */
    public static void main(String[] args) {
        installLookAndFeel();
        final JFrame application = new AppBuilder()
                .addSearchRecipesView()
                .addSearchRecipesUseCase()
                .addDiscoverRecipesView()
                .addDiscoverRecipesUseCase()
                .addAddRecipeView()
                .addAddRecipeUseCase()
                .addCategorizeRecipeView()
                .addCategorizeRecipeUseCase()
                .build();

        application.setMinimumSize(new Dimension(MIN_WIDTH, MIN_HEIGHT));
        application.setSize(WIDTH, HEIGHT);
        application.setLocationRelativeTo(null);
        application.setVisible(true);
    }

    /**
     * Uses FlatLaf with the app's theme, falling back to the cross-platform look and feel
     * (with the same colours) if FlatLaf cannot be set up.
     */
    private static void installLookAndFeel() {
        if (!FlatLightLaf.setup()) {
            try {
                UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
            }
            catch (ClassNotFoundException | InstantiationException | IllegalAccessException
                    | UnsupportedLookAndFeelException exception) {
                System.err.println("Using the default look and feel: " + exception.getMessage());
            }
        }
        UIManager.put("defaultFont", Theme.BODY_FONT);
        UIManager.put("Button.arc", Theme.ARC);
        UIManager.put("Component.arc", Theme.ARC);
        UIManager.put("TextComponent.arc", Theme.ARC);
        UIManager.put("ScrollPane.arc", Theme.ARC);
        UIManager.put("Component.focusColor", Theme.ACCENT_DISABLED);
        UIManager.put("Component.focusedBorderColor", Theme.ACCENT);
        UIManager.put("Component.borderColor", Theme.CARD_BORDER);
        UIManager.put("Panel.background", Theme.BACKGROUND);
        UIManager.put("Label.foreground", Theme.TEXT);
        UIManager.put("TextField.background", Theme.FIELD);
        UIManager.put("TextArea.background", Theme.FIELD);
        UIManager.put("TextComponent.selectionBackground", Theme.SELECTION);
        UIManager.put("TextComponent.selectionForeground", Theme.TEXT);
        UIManager.put("List.background", Theme.BACKGROUND);
        UIManager.put("List.selectionBackground", Theme.SELECTION);
        UIManager.put("List.selectionForeground", Theme.TEXT);
        UIManager.put("SplitPane.background", Theme.BACKGROUND);
        UIManager.put("SplitPane.dividerSize", Theme.DIVIDER_SIZE);
        UIManager.put("SplitPaneDivider.style", "plain");
        UIManager.put("ScrollBar.width", SCROLL_BAR_WIDTH);
        UIManager.put("ScrollBar.thumbArc", PILL_ARC);
        UIManager.put("ScrollBar.thumbInsets", new Insets(2, 2, 2, 2));
        UIManager.put("ToolTip.background", Theme.CARD);
    }
}
