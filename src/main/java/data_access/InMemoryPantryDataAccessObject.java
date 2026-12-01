package data_access;

import java.util.ArrayList;
import java.util.List;

import entity.Ingredient;
import entity.Pantry;
import use_case.add_ingredient.AddIngredientDataAccessInterface;
import use_case.load_pantry.LoadPantryDataAccessInterface;
import use_case.prioritize_expiring.ExpiringIngredientsDataAccessInterface;
import use_case.remove_ingredient.RemoveIngredientDataAccessInterface;
import use_case.set_expiring.SetExpiringDataAccessInterface;

/**
 * In-memory implementation of the DAO for the user's pantry. This implementation
 * does NOT persist data between runs of the program.
 */
public class InMemoryPantryDataAccessObject implements LoadPantryDataAccessInterface,
                                                       AddIngredientDataAccessInterface,
                                                       RemoveIngredientDataAccessInterface,
                                                       SetExpiringDataAccessInterface,
                                                       ExpiringIngredientsDataAccessInterface {

    private Pantry pantry = new Pantry();

    @Override
    public Pantry getPantry() {
        return pantry;
    }

    @Override
    public List<String> getExpiringIngredientNames() {
        final List<String> names = new ArrayList<>();
        for (Ingredient ingredient : pantry.getExpiringIngredients()) {
            names.add(ingredient.getName());
        }
        return names;
    }

    @Override
    public void save(Pantry userPantry) {
        this.pantry = userPantry;
    }
}
