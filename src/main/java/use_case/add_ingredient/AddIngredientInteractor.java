package use_case.add_ingredient;

import entity.Ingredient;
import entity.Pantry;
import use_case.pantry.PantryOutputData;

/**
 * The Add Ingredient Interactor.
 */
public final class AddIngredientInteractor
        implements AddIngredientInputBoundary {

    /** Where the pantry is loaded from and saved to. */
    private final AddIngredientDataAccessInterface pantryDataAccessObject;
    /** Where the result is reported. */
    private final AddIngredientOutputBoundary pantryPresenter;

    /**
     * Creates the interactor.
     * @param dataAccess where the pantry is loaded from and saved to
     * @param outputBoundary where the result is reported
     */
    public AddIngredientInteractor(
            final AddIngredientDataAccessInterface dataAccess,
            final AddIngredientOutputBoundary outputBoundary) {
        this.pantryDataAccessObject = dataAccess;
        this.pantryPresenter = outputBoundary;
    }

    @Override
    public void execute(final AddIngredientInputData inputData) {
        final String name = inputData.getIngredientName();
        if (name == null || name.isBlank()) {
            pantryPresenter.prepareFailView(
                    "Ingredient name cannot be empty.");
            return;
        }

        final Pantry pantry = pantryDataAccessObject.getPantry();
        final Ingredient ingredient = new Ingredient(name);
        if (!pantry.add(ingredient)) {
            pantryPresenter.prepareFailView("\"" + ingredient.getName()
                    + "\" is already in your pantry.");
        } else {
            pantryDataAccessObject.save(pantry);
            pantryPresenter.prepareSuccessView(new PantryOutputData(pantry));
        }
    }
}
