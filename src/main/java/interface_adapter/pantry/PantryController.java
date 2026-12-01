package interface_adapter.pantry;

import use_case.add_ingredient.AddIngredientInputBoundary;
import use_case.add_ingredient.AddIngredientInputData;
import use_case.load_pantry.LoadPantryInputBoundary;
import use_case.remove_ingredient.RemoveIngredientInputBoundary;
import use_case.remove_ingredient.RemoveIngredientInputData;
import use_case.set_expiring.SetExpiringInputBoundary;
import use_case.set_expiring.SetExpiringInputData;

/**
 * The controller for the Ingredients tab: loading the pantry, adding or
 * removing single ingredients, and marking them as expiring soon.
 */
public class PantryController {

    private final LoadPantryInputBoundary loadPantryUseCaseInteractor;
    private final AddIngredientInputBoundary addIngredientUseCaseInteractor;
    private final RemoveIngredientInputBoundary removeIngredientUseCaseInteractor;
    private final SetExpiringInputBoundary setExpiringUseCaseInteractor;

    public PantryController(LoadPantryInputBoundary loadPantryUseCaseInteractor,
                            AddIngredientInputBoundary addIngredientUseCaseInteractor,
                            RemoveIngredientInputBoundary removeIngredientUseCaseInteractor,
                            SetExpiringInputBoundary setExpiringUseCaseInteractor) {
        this.loadPantryUseCaseInteractor = loadPantryUseCaseInteractor;
        this.addIngredientUseCaseInteractor = addIngredientUseCaseInteractor;
        this.removeIngredientUseCaseInteractor = removeIngredientUseCaseInteractor;
        this.setExpiringUseCaseInteractor = setExpiringUseCaseInteractor;
    }

    /**
     * Executes the Load Pantry Use Case.
     */
    public void loadPantry() {
        loadPantryUseCaseInteractor.execute();
    }

    /**
     * Executes the Add Ingredient Use Case.
     * @param ingredientName the ingredient to add
     */
    public void addIngredient(String ingredientName) {
        addIngredientUseCaseInteractor.execute(new AddIngredientInputData(ingredientName));
    }

    /**
     * Executes the Remove Ingredient Use Case.
     * @param ingredientName the ingredient to remove
     */
    public void removeIngredient(String ingredientName) {
        removeIngredientUseCaseInteractor.execute(new RemoveIngredientInputData(ingredientName));
    }

    /**
     * Executes the Set Expiring Use Case.
     * @param ingredientName the ingredient to mark or unmark
     * @param expiring true to mark it as expiring soon, false to clear the mark
     */
    public void setExpiring(String ingredientName, boolean expiring) {
        setExpiringUseCaseInteractor.execute(new SetExpiringInputData(ingredientName, expiring));
    }
}
