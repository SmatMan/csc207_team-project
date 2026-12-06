package use_case.set_expiring;

import entity.Ingredient;
import entity.Pantry;
import use_case.pantry.PantryOutputData;

/**
 * The Set Expiring Interactor: marks or unmarks a pantry ingredient as
 * expiring soon.
 */
public final class SetExpiringInteractor implements SetExpiringInputBoundary {

    /** Where the pantry is loaded from and saved to. */
    private final SetExpiringDataAccessInterface pantryDataAccessObject;
    /** Where the result is reported. */
    private final SetExpiringOutputBoundary pantryPresenter;

    /**
     * Creates the interactor.
     * @param dataAccess where the pantry is loaded from and saved to
     * @param outputBoundary where the result is reported
     */
    public SetExpiringInteractor(
            final SetExpiringDataAccessInterface dataAccess,
            final SetExpiringOutputBoundary outputBoundary) {
        this.pantryDataAccessObject = dataAccess;
        this.pantryPresenter = outputBoundary;
    }

    @Override
    public void execute(final SetExpiringInputData inputData) {
        final String name = inputData.getIngredientName();
        if (name == null || name.isBlank()) {
            pantryPresenter.prepareFailView("No ingredient was chosen.");
            return;
        }

        final Pantry pantry = pantryDataAccessObject.getPantry();
        final Ingredient ingredient = new Ingredient(name);
        if (!pantry.setExpiring(ingredient, inputData.isExpiring())) {
            pantryPresenter.prepareFailView("\"" + ingredient.getName()
                    + "\" is not in your pantry.");
        } else {
            pantryDataAccessObject.save(pantry);
            pantryPresenter.prepareSuccessView(new PantryOutputData(pantry));
        }
    }
}
