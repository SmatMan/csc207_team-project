package use_case.set_expiring;

import entity.Ingredient;
import entity.Pantry;
import use_case.pantry.PantryOutputData;

/**
 * The Set Expiring Interactor: marks or unmarks a pantry ingredient as expiring soon.
 */
public class SetExpiringInteractor implements SetExpiringInputBoundary {
    private final SetExpiringDataAccessInterface pantryDataAccessObject;
    private final SetExpiringOutputBoundary pantryPresenter;

    public SetExpiringInteractor(SetExpiringDataAccessInterface pantryDataAccessInterface,
                                 SetExpiringOutputBoundary setExpiringOutputBoundary) {
        this.pantryDataAccessObject = pantryDataAccessInterface;
        this.pantryPresenter = setExpiringOutputBoundary;
    }

    @Override
    public void execute(SetExpiringInputData setExpiringInputData) {
        final String name = setExpiringInputData.getIngredientName();
        if (name == null || name.isBlank()) {
            pantryPresenter.prepareFailView("No ingredient was chosen.");
            return;
        }

        final Pantry pantry = pantryDataAccessObject.getPantry();
        final Ingredient ingredient = new Ingredient(name);
        if (!pantry.setExpiring(ingredient, setExpiringInputData.isExpiring())) {
            pantryPresenter.prepareFailView("\"" + ingredient.getName() + "\" is not in your pantry.");
        }
        else {
            pantryDataAccessObject.save(pantry);
            pantryPresenter.prepareSuccessView(new PantryOutputData(pantry));
        }
    }
}
