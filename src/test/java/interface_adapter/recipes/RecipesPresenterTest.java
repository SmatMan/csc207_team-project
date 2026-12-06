package interface_adapter.recipes;

import java.util.List;

import org.junit.jupiter.api.Test;
import use_case.find_recipes.FindRecipesOutputData;
import use_case.find_recipes.FoundRecipe;
import use_case.find_recipes.RecipeDetails;

import static org.junit.jupiter.api.Assertions.*;

class RecipesPresenterTest {

    private final RecipesViewModel viewModel = new RecipesViewModel();
    private final RecipesPresenter presenter = new RecipesPresenter(viewModel);

    private static FoundRecipe recipe(int id) {
        return new FoundRecipe(id, "Recipe " + id, "", List.of("Eggs"), List.of());
    }

    private static FoundRecipe missingSalt(int id) {
        return new FoundRecipe(id, "Recipe " + id, "", List.of("Eggs"), List.of("Salt"));
    }

    private static FoundRecipe missingSaltAndPepper(int id) {
        return new FoundRecipe(id, "Recipe " + id, "", List.of("Eggs"), List.of("Salt", "Pepper"));
    }

    @Test
    void recipesMissingMoreThanOneAreHiddenButCountedForPaging() {
        presenter.prepareSuccessView(new FindRecipesOutputData(1,
                List.of(recipe(1), missingSaltAndPepper(2), missingSalt(3)), 0, true));

        // Missing nothing or one ingredient is shown; missing two is not.
        final List<RecipesState.RecipeCard> cards = viewModel.getState().getRecipes();
        assertEquals(List.of(1, 3), List.of(cards.get(0).getId(), cards.get(1).getId()));
        // The next page starts after all three recipes received, not the two shown.
        assertEquals(3, viewModel.getState().getFetchedCount());

        presenter.prepareSuccessView(new FindRecipesOutputData(1, List.of(missingSaltAndPepper(4)), 3, true));
        assertEquals(2, viewModel.getState().getRecipes().size());
        assertEquals(4, viewModel.getState().getFetchedCount());
    }

    @Test
    void laterPagesAreAddedWithoutRepeats() {
        presenter.prepareSuccessView(new FindRecipesOutputData(1, List.of(recipe(1), recipe(2)), 0, true));
        presenter.prepareSuccessView(new FindRecipesOutputData(1, List.of(recipe(2), recipe(3)), 2, false));

        final List<RecipesState.RecipeCard> cards = viewModel.getState().getRecipes();
        assertEquals(List.of(1, 2, 3), List.of(cards.get(0).getId(), cards.get(1).getId(), cards.get(2).getId()));
        assertFalse(viewModel.getState().isMoreAvailable());
    }

    @Test
    void firstPageReplacesEarlierResults() {
        presenter.prepareSuccessView(new FindRecipesOutputData(1, List.of(recipe(1), recipe(2)), 0, true));
        presenter.prepareSuccessView(new FindRecipesOutputData(2, List.of(recipe(9)), 0, false));

        assertEquals(1, viewModel.getState().getRecipes().size());
        assertEquals(9, viewModel.getState().getRecipes().get(0).getId());
    }

    @Test
    void detailsAreFormattedForTheCard() {
        presenter.prepareSuccessView(new FindRecipesOutputData(1, List.of(
                new FoundRecipe(5, "Kappa Maki", "", List.of("White rice", "Nori"), List.of(),
                        new RecipeDetails(73.48, 19.6, 1234, 75, 8, List.of("gluten free")))), 0, false));

        final RecipesState.RecipeCard card = viewModel.getState().getRecipes().get(0);
        assertEquals("73", card.getRatingText());
        assertEquals("20", card.getHealthText());
        assertEquals("1 h 15 min", card.getTimeText());
        assertEquals("Serves 8", card.getServingsText());
    }

    @Test
    void missingDetailsStayEmpty() {
        presenter.prepareSuccessView(new FindRecipesOutputData(1, List.of(recipe(1)), 0, false));

        final RecipesState.RecipeCard card = viewModel.getState().getRecipes().get(0);
        assertNull(card.getRatingText());
        assertNull(card.getHealthText());
        assertNull(card.getTimeText());
        assertNull(card.getServingsText());
    }

    @Test
    void numberFormatting() {
        assertEquals("45 min", RecipesPresenter.time(45));
        assertEquals("2 h", RecipesPresenter.time(120));
        assertEquals("100", RecipesPresenter.outOf100(100.0));
        assertEquals("7", RecipesPresenter.outOf100(6.8));
        assertEquals("0", RecipesPresenter.outOf100(-3.0));
    }
}
