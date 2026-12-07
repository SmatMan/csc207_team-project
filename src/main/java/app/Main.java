package app;

import java.awt.Dimension;

import javax.swing.JFrame;
import javax.swing.SwingUtilities;

import view.theme.Theme;

/**
 * Starts Leftasty and opens its main window.
 */
public class Main {

    public static void main(String[] args) {
        // Set the look and feel before creating any Swing components.
        Theme.install();

        // Build and show the UI on Swing's event dispatch thread.
        SwingUtilities.invokeLater(() -> {
            final JFrame application = new AppBuilder()
                    .addPantryView()
                    .addAddIngredientView()
                    .addProfileView()
                    .addFavouritesView()
                    .addRecipeDetailView()
                    .addSidebarView()
                    .addRecipesView()
                    .addFindRecipesUseCase()
                    .addViewRecipeUseCase()
                    .addPantryUseCases()
                    .addFavouritesUseCases()
                    .addSearchIngredientsUseCase()
                    .addCreateProfileUseCase()
                    .addEditProfileUseCase()
                    .build();

            application.setSize(1100, 720);
            application.setMinimumSize(new Dimension(800, 520));
            application.setLocationRelativeTo(null); // Centre the window on the screen.
            application.setVisible(true);
        });
    }
}
