package data_access;

import java.util.HashSet;
import java.util.Set;

import entity.Ingredient;
import entity.Intolerance;
import entity.KnownIngredient;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Checks that every ingredient in the bundled intolerance catalogue also appears
 * in the catalogue used by the Ingredients tab.
 */
class CatalogueConsistencyTest {

    @Test
    void everyRestrictedFoodIsAKnownIngredient() {
        final Set<Ingredient> known = new HashSet<>();
        for (KnownIngredient ingredient
                : new FileIngredientCorpusDataAccessObject("/ingredients.json").getKnownIngredients()) {
            known.add(ingredient.getIngredient());
        }

        final FileIntoleranceCatalogue restrictions = new FileIntoleranceCatalogue("/restrictions.json");
        for (Intolerance intolerance : restrictions.getAvailableIntolerances()) {
            for (Ingredient ingredient : intolerance.getIngredients()) {
                assertTrue(known.contains(ingredient),
                        "\"" + ingredient + "\" is in restrictions.json but not in ingredients.json");
            }
        }
    }
}
