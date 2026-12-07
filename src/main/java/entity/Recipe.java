package entity;
import java.util.List;
import java.util.ArrayList;


public class Recipe {
    private final int id;
    private final String name;
    private final String imageURL;
    private final int readyInMinutes;
    private final List<String> diets;
    private final List<Ingredient> ingredients;
    private final List<Ingredient> missingIngredients;
    private final List<Ingredient> usedIngredients;
    private final List<String> instructions;

    public Recipe(int id, String name, String imageURL,
                  int readyInMinutes, List<String> diets,
                  List<Ingredient> ingredients,
                  List<Ingredient> missingIngredients,
                  List<Ingredient> usedIngredients,
                   List<String> instructions) {

        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Recipe name cannot be empty");
        }
        if (id <= 0) {
            throw new IllegalArgumentException("Recipe id must be positive");
        }
        if (ingredients == null) {
            throw new IllegalArgumentException("Ingredients list cannot be null");
        }
        if (readyInMinutes < 0) {
            throw new IllegalArgumentException("Ready time cannot be negative");
        }

        this.id = id;
        this.name = name;
        this.imageURL = imageURL == null ? "" : imageURL;
        this.readyInMinutes = readyInMinutes;
        this.diets = diets == null ? new ArrayList<>() : diets;
        this.ingredients = ingredients;
        this.missingIngredients = missingIngredients == null ? new ArrayList<>() : missingIngredients;
        this.usedIngredients = usedIngredients == null ? new ArrayList<>() : usedIngredients;
        this.instructions = instructions == null ? new ArrayList<>() : instructions;
    }

    public int getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getImage() {
        return imageURL;
    }

    public int getReadyInMinutes() {
        return readyInMinutes;
    }

    public List<String> getInstructions() {
        return instructions;
    }

    public List<String> getDiets() {
        return diets;
    }

    public List<Ingredient> getIngredients() {
        return ingredients;
    }

    public List<Ingredient> getMissingIngredients() {
        return missingIngredients;
    }

    public List<Ingredient> getUsedIngredients() {
        return usedIngredients;
    }

    @Override
    public String toString() {
        return "Recipe{" +
                "id=" + id +
                ", name='" + name + '\'' +
                ", imageURL='" + imageURL + '\'' +
                ", readyInMinutes=" + readyInMinutes +
                ", diet=" + diets  +
                ", ingredients=" + ingredients +
                ", missingIngredients=" + missingIngredients +
                ", usedIngredients=" + usedIngredients +
                ", instructions=" + instructions.size() + " steps" +
                '}';
    }

}