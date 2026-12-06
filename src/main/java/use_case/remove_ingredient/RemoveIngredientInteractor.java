package use_case.remove_ingredient;

import entity.Ingredient;
import entity.Pantry;
import use_case.pantry.PantryOutputData;

/**
 * The Remove Ingredient Interactor.
 */
public final class RemoveIngredientInteractor
        implements RemoveIngredientInputBoundary {

    /** Where the pantry is loaded from and saved to. */
    private final RemoveIngredientDataAccessInterface pantryDataAccessObject;
    /** Where the result is reported. */
    private final RemoveIngredientOutputBoundary pantryPresenter;

    /**
     * Creates the interactor.
     * @param dataAccess where the pantry is loaded from and saved to
     * @param outputBoundary where the result is reported
     */
    public RemoveIngredientInteractor(
            final RemoveIngredientDataAccessInterface dataAccess,
            final RemoveIngredientOutputBoundary outputBoundary) {
        this.pantryDataAccessObject = dataAccess;
        this.pantryPresenter = outputBoundary;
    }

    @Override
    public void execute(final RemoveIngredientInputData inputData) {
        final String name = inputData.getIngredientName();
        if (name == null || name.isBlank()) {
            pantryPresenter.prepareFailView("No ingredient was chosen.");
            return;
        }

        final Pantry pantry = pantryDataAccessObject.getPantry();
        final Ingredient ingredient = new Ingredient(name);
        if (!pantry.remove(ingredient)) {
            pantryPresenter.prepareFailView("\"" + ingredient.getName()
                    + "\" is not in your pantry.");
        } else {
            pantryDataAccessObject.save(pantry);
            pantryPresenter.prepareSuccessView(new PantryOutputData(pantry));
        }
    }
}
