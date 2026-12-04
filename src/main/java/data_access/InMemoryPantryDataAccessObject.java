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
 * In-memory implementation of the DAO for the user's pantry. This
 * implementation does NOT persist data between runs of the program.
 *
 * <p>Tests may subclass it, e.g. to count saves.</p>
 */
public class InMemoryPantryDataAccessObject
        implements LoadPantryDataAccessInterface,
                   AddIngredientDataAccessInterface,
                   RemoveIngredientDataAccessInterface,
                   SetExpiringDataAccessInterface,
                   ExpiringIngredientsDataAccessInterface {

    /** The pantry held in memory. */
    private Pantry pantry = new Pantry();

    /**
     * Returns the pantry held in memory. Subclasses that override this
     * should return the pantry last passed to {@link #save}.
     * @return the pantry
     */
    @Override
    public Pantry getPantry() {
        return pantry;
    }

    /**
     * Returns the names of the expiring ingredients in the held pantry.
     * Subclasses should keep this consistent with {@link #getPantry}.
     * @return the expiring ingredient names
     */
    @Override
    public List<String> getExpiringIngredientNames() {
        final List<String> names = new ArrayList<>();
        for (Ingredient ingredient : pantry.getExpiringIngredients()) {
            names.add(ingredient.getName());
        }
        return names;
    }

    /**
     * Keeps the given pantry in memory. Subclasses that override this should
     * call {@code super.save} so later reads see the saved pantry.
     * @param userPantry the pantry to keep
     */
    @Override
    public void save(final Pantry userPantry) {
        this.pantry = userPantry;
    }
}
