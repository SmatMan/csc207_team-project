package interface_adapter.pantry;

import java.util.ArrayList;

import use_case.add_ingredient.AddIngredientOutputBoundary;
import use_case.load_pantry.LoadPantryOutputBoundary;
import use_case.pantry.PantryOutputData;
import use_case.remove_ingredient.RemoveIngredientOutputBoundary;
import use_case.set_expiring.SetExpiringOutputBoundary;

/**
 * The Presenter for the pantry use cases (load pantry, add ingredient, remove
 * ingredient and set expiring). They all report the same pantry snapshot,
 * which is shown in the Ingredients tab.
 */
public final class PantryPresenter implements LoadPantryOutputBoundary,
                                              AddIngredientOutputBoundary,
                                              RemoveIngredientOutputBoundary,
                                              SetExpiringOutputBoundary {

    /** The view model this presenter updates. */
    private final PantryViewModel pantryViewModel;

    /**
     * Creates the presenter.
     * @param viewModel the view model to update
     */
    public PantryPresenter(final PantryViewModel viewModel) {
        this.pantryViewModel = viewModel;
    }

    @Override
    public void prepareSuccessView(final PantryOutputData response) {
        final PantryState state = pantryViewModel.getState();
        state.setIngredients(new ArrayList<>(response.getIngredientNames()));
        state.setExpiringIngredients(
                new ArrayList<>(response.getExpiringIngredientNames()));
        state.setError(null);
        pantryViewModel.notifyStateChanged();
    }

    @Override
    public void prepareFailView(final String error) {
        final PantryState state = pantryViewModel.getState();
        state.setError(error);
        pantryViewModel.notifyStateChanged();
    }
}
