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
public final class PantryController {

    /** The Load Pantry use case. */
    private final LoadPantryInputBoundary loadPantryInteractor;
    /** The Add Ingredient use case. */
    private final AddIngredientInputBoundary addIngredientInteractor;
    /** The Remove Ingredient use case. */
    private final RemoveIngredientInputBoundary removeIngredientInteractor;
    /** The Set Expiring use case. */
    private final SetExpiringInputBoundary setExpiringInteractor;

    /**
     * Creates the controller.
     * @param loadPantry the Load Pantry use case
     * @param addIngredient the Add Ingredient use case
     * @param removeIngredient the Remove Ingredient use case
     * @param setExpiring the Set Expiring use case
     */
    public PantryController(final LoadPantryInputBoundary loadPantry,
                            final AddIngredientInputBoundary addIngredient,
                            final RemoveIngredientInputBoundary
                                    removeIngredient,
                            final SetExpiringInputBoundary setExpiring) {
        this.loadPantryInteractor = loadPantry;
        this.addIngredientInteractor = addIngredient;
        this.removeIngredientInteractor = removeIngredient;
        this.setExpiringInteractor = setExpiring;
    }

    /**
     * Executes the Load Pantry Use Case.
     */
    public void loadPantry() {
        loadPantryInteractor.execute();
    }

    /**
     * Executes the Add Ingredient Use Case.
     * @param ingredientName the ingredient to add
     */
    public void addIngredient(final String ingredientName) {
        addIngredientInteractor.execute(
                new AddIngredientInputData(ingredientName));
    }

    /**
     * Executes the Remove Ingredient Use Case.
     * @param ingredientName the ingredient to remove
     */
    public void removeIngredient(final String ingredientName) {
        removeIngredientInteractor.execute(
                new RemoveIngredientInputData(ingredientName));
    }

    /**
     * Executes the Set Expiring Use Case.
     * @param ingredientName the ingredient to mark or unmark
     * @param expiring true to mark it as expiring soon, false to clear the
     *     mark
     */
    public void setExpiring(final String ingredientName,
                            final boolean expiring) {
        setExpiringInteractor.execute(
                new SetExpiringInputData(ingredientName, expiring));
    }
}
