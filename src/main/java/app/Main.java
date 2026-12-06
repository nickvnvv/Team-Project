package app;

import java.awt.Dimension;

import javax.swing.JFrame;

/**
 * The entry point of the Recipe Organizer application.
 */
public class Main {

    private static final int MIN_WIDTH = 900;
    private static final int MIN_HEIGHT = 600;

    /**
     * Builds and shows the application window.
     *
     * @param args unused
     */
    public static void main(String[] args) {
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
        application.pack();
        application.setLocationRelativeTo(null);
        application.setVisible(true);
    }
}
