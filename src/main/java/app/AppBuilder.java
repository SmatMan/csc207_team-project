package app;

import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Image;
import java.awt.Taskbar;
import java.net.URL;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

import javax.swing.ImageIcon;
import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.WindowConstants;

import data_access.*;
import entity.KnownIngredient;
import interface_adapter.ViewManagerModel;
import interface_adapter.create_profile.CreateProfileController;
import interface_adapter.create_profile.CreateProfilePresenter;
import interface_adapter.create_profile.CreateProfileViewModel;
import interface_adapter.edit_profile.EditProfileController;
import interface_adapter.edit_profile.EditProfilePresenter;
import interface_adapter.edit_profile.EditProfileViewModel;
import interface_adapter.favourites.FavouritesController;
import interface_adapter.favourites.FavouritesPresenter;
import interface_adapter.favourites.FavouritesViewModel;
import interface_adapter.pantry.PantryController;
import interface_adapter.pantry.PantryPresenter;
import interface_adapter.pantry.PantryViewModel;
import interface_adapter.recipes.RecipesController;
import interface_adapter.recipe_detail.RecipeDetailController;
import interface_adapter.recipe_detail.RecipeDetailPresenter;
import interface_adapter.recipe_detail.RecipeDetailViewModel;
import interface_adapter.recipes.RecipesPresenter;
import interface_adapter.recipes.RecipesViewModel;
import interface_adapter.search_ingredients.SearchIngredientsController;
import interface_adapter.search_ingredients.SearchIngredientsPresenter;
import interface_adapter.search_ingredients.SearchIngredientsViewModel;
import use_case.add_favourite.AddFavouriteInputBoundary;
import use_case.add_favourite.AddFavouriteInteractor;
import use_case.add_ingredient.AddIngredientInputBoundary;
import use_case.add_ingredient.AddIngredientInteractor;
import use_case.create_profile.CreateProfileInputBoundary;
import use_case.create_profile.CreateProfileInteractor;
import use_case.delete_profile.DeleteProfileInputBoundary;
import use_case.delete_profile.DeleteProfileInteractor;
import use_case.edit_profile.EditProfileInputBoundary;
import use_case.edit_profile.EditProfileInteractor;
import use_case.find_recipes.FindRecipesDataAccessInterface;
import use_case.find_recipes.FindRecipesInputBoundary;
import use_case.find_recipes.FindRecipesInteractor;
import use_case.find_recipes.FindRecipesOutputBoundary;
import use_case.list_profiles.ListProfilesInputBoundary;
import use_case.list_profiles.ListProfilesInteractor;
import use_case.load_favourites.LoadFavouritesInputBoundary;
import use_case.load_favourites.LoadFavouritesInteractor;
import use_case.profile_shared.IntoleranceCatalogue;
import use_case.load_pantry.LoadPantryInputBoundary;
import use_case.load_pantry.LoadPantryInteractor;
import use_case.remove_favourite.RemoveFavouriteInputBoundary;
import use_case.remove_favourite.RemoveFavouriteInteractor;
import use_case.remove_ingredient.RemoveIngredientInputBoundary;
import use_case.remove_ingredient.RemoveIngredientInteractor;
import use_case.search_ingredients.SearchIngredientsInputBoundary;
import use_case.search_ingredients.SearchIngredientsInteractor;
import use_case.search_ingredients.SearchIngredientsOutputBoundary;
import use_case.set_expiring.SetExpiringInputBoundary;
import use_case.set_expiring.SetExpiringInteractor;
import use_case.view_recipe.ViewRecipeDataAccessInterface;
import use_case.view_recipe.ViewRecipeInputBoundary;
import use_case.view_recipe.ViewRecipeInteractor;
import use_case.view_recipe.ViewRecipeOutputBoundary;
import view.AddIngredientPanel;
import view.FavouritesPanel;
import view.ProfilePanel;
import view.PantryPanel;
import view.RecipeDetailView;
import view.RecipeIngredientsPanel;
import view.RecipesView;
import view.SidebarView;
import view.ViewManager;
import view.components.IngredientIcons;
import view.theme.Theme;

/**
 * Builds the application: creates the views and wires each use case's
 * controller, interactor and presenter together.
 */
public class AppBuilder {

    private static final String LOGO_RESOURCE = "/logo.png";

    private final JPanel cardPanel = new JPanel();
    private final CardLayout cardLayout = new CardLayout();
    final ViewManagerModel viewManagerModel = new ViewManagerModel();
    ViewManager viewManager = new ViewManager(cardPanel, cardLayout, viewManagerModel);

    // The app uses the bundled intolerance catalogue until the API ingredient list is ready.
    // Saved profiles go in profiles.json.
    final IntoleranceCatalogue intoleranceCatalogue = new FileIntoleranceCatalogue("/restrictions.json");
    final FileProfileDataAccessObject profileDataAccessObject =
            new FileProfileDataAccessObject("profiles.json");

    // The user's pantry is saved to pantry.json.
    final FilePantryDataAccessObject pantryDataAccessObject = new FilePantryDataAccessObject("pantry.json");

    // The user's favourite recipes are saved to favourites.json.
    private final FileFavouritesDataAccessObject favouritesDataAccessObject =
            new FileFavouritesDataAccessObject("favourites.json");
    private final FavouritesViewModel favouritesViewModel = new FavouritesViewModel();
    private FavouritesController favouritesController;

    // Every ingredient the app knows about (a placeholder until the API's ingredient list is available).
    final FileIngredientCorpusDataAccessObject ingredientCorpusDataAccessObject =
            new FileIngredientCorpusDataAccessObject("/ingredients.json");

    // Recipes come from Spoonacular through the existing API call (use case 2), unless another
    // source is swapped in with useRecipeDataAccessObject (e.g. mock data). The same source both
    // finds recipes and looks up the ones it found when a recipe is opened.
    private final SpoonacularRecipeDataAccessObject spoonacularRecipes = new SpoonacularRecipeDataAccessObject();
    private FindRecipesDataAccessInterface recipeDataAccessObject = spoonacularRecipes;
    private ViewRecipeDataAccessInterface recipeLookupDataAccessObject = spoonacularRecipes;

    // How ingredients are drawn, shared by the pantry list and the add-ingredient search.
    private final IngredientIcons ingredientIcons = buildIngredientIcons();

    private RecipesViewModel recipesViewModel;
    private RecipesView recipesView;
    private RecipeDetailViewModel recipeDetailViewModel;
    private RecipeDetailView recipeDetailView;
    private RecipeIngredientsPanel recipeIngredientsPanel;
    private PantryViewModel pantryViewModel;
    private PantryPanel pantryPanel;
    private CreateProfileViewModel createProfileViewModel;
    private EditProfileViewModel editProfileViewModel;
    private ProfilePanel profilePanel;
    private FavouritesPanel favouritesPanel;
    private SearchIngredientsViewModel searchIngredientsViewModel;
    private AddIngredientPanel addIngredientPanel;
    private SidebarView sidebarView;

    public AppBuilder() {
        cardPanel.setLayout(cardLayout);
        cardPanel.setBackground(Theme.BACKGROUND);
    }

    /**
     * Adds the Ingredients tab. Must be called before {@link #addSidebarView()}.
     * @return this builder
     */
    public AppBuilder addPantryView() {
        pantryViewModel = new PantryViewModel();
        pantryPanel = new PantryPanel(pantryViewModel);
        pantryPanel.setIngredientIcons(ingredientIcons);
        return this;
    }

    /**
     * Adds the add-ingredient button and search. Must be called after {@link #addPantryView()}
     * and before {@link #addSidebarView()}.
     * @return this builder
     */
    public AppBuilder addAddIngredientView() {
        searchIngredientsViewModel = new SearchIngredientsViewModel();
        addIngredientPanel = new AddIngredientPanel(searchIngredientsViewModel, pantryViewModel, ingredientIcons);
        return this;
    }

    /**
     * Adds the Search Ingredients Use Case, used by the add-ingredient search.
     * @return this builder
     */
    public AppBuilder addSearchIngredientsUseCase() {
        final SearchIngredientsOutputBoundary searchIngredientsPresenter =
                new SearchIngredientsPresenter(searchIngredientsViewModel);
        final SearchIngredientsInputBoundary searchIngredientsInteractor =
                new SearchIngredientsInteractor(ingredientCorpusDataAccessObject, searchIngredientsPresenter);

        final SearchIngredientsController searchIngredientsController =
                new SearchIngredientsController(searchIngredientsInteractor);
        addIngredientPanel.setSearchIngredientsController(searchIngredientsController);
        return this;
    }

    /**
     * Builds the icon lookup for ingredient tiles. The view only gets plain name-to-category
     * maps from the corpus, so it never depends on entities or data access.
     * @return the icon lookup
     */
    private IngredientIcons buildIngredientIcons() {
        final Map<String, String> canonicalByTerm = new HashMap<>();
        final Map<String, String> categoryByName = new HashMap<>();
        for (KnownIngredient known : ingredientCorpusDataAccessObject.getKnownIngredients()) {
            categoryByName.put(known.getName(), known.getCategory());
            canonicalByTerm.put(known.getName().toLowerCase(Locale.ROOT), known.getName());
            for (String alias : known.getAliases()) {
                canonicalByTerm.putIfAbsent(alias.toLowerCase(Locale.ROOT), known.getName());
            }
        }
        return new IngredientIcons("/icons/ingredient-icons.json", canonicalByTerm, categoryByName);
    }

    /**
     * Adds the Favourites tab. Must be called before {@link #addSidebarView()}.
     * @return this builder
     */
    public AppBuilder addFavouritesView() {
        favouritesPanel = new FavouritesPanel(favouritesViewModel);
        return this;
    }

    /**
     * Build the Profile tab before calling {@link #addSidebarView()}.
     * @return this builder
     */
    public AppBuilder addProfileView() {
        createProfileViewModel = new CreateProfileViewModel();
        editProfileViewModel = new EditProfileViewModel();
        profilePanel = new ProfilePanel(createProfileViewModel, editProfileViewModel);
        return this;
    }

    /**
     * Builds the sidebar with tabs for Ingredients and Profile.
     * The add-ingredient search stays pinned at the bottom.
     * @return this builder
     */
    public AppBuilder addSidebarView() {
        sidebarView = new SidebarView(pantryPanel, profilePanel, favouritesPanel, addIngredientPanel,
                recipeIngredientsPanel, viewManagerModel);
        return this;
    }

    /**
     * Adds the pantry use cases (load pantry, add ingredient, remove ingredient and set expiring),
     * then loads the saved pantry into the Ingredients tab.
     * @return this builder
     */
    public AppBuilder addPantryUseCases() {
        final PantryPresenter pantryPresenter = new PantryPresenter(pantryViewModel);

        final LoadPantryInputBoundary loadPantryInteractor =
                new LoadPantryInteractor(pantryDataAccessObject, pantryPresenter);
        final AddIngredientInputBoundary addIngredientInteractor =
                new AddIngredientInteractor(pantryDataAccessObject, pantryPresenter);
        final RemoveIngredientInputBoundary removeIngredientInteractor =
                new RemoveIngredientInteractor(pantryDataAccessObject, pantryPresenter);
        final SetExpiringInputBoundary setExpiringInteractor =
                new SetExpiringInteractor(pantryDataAccessObject, pantryPresenter);

        final PantryController pantryController = new PantryController(
                loadPantryInteractor, addIngredientInteractor, removeIngredientInteractor, setExpiringInteractor);
        pantryPanel.setPantryController(pantryController);
        addIngredientPanel.setPantryController(pantryController);

        pantryController.loadPantry();
        return this;
    }

    /**
     * Adds the favourites use cases (load, add and remove), then loads the saved favourites.
     * @return this builder
     */
    public AppBuilder addFavouritesUseCases() {
        final FavouritesPresenter favouritesPresenter = new FavouritesPresenter(favouritesViewModel);

        final LoadFavouritesInputBoundary loadFavouritesInteractor =
                new LoadFavouritesInteractor(favouritesDataAccessObject, favouritesPresenter);
        final AddFavouriteInputBoundary addFavouriteInteractor =
                new AddFavouriteInteractor(favouritesDataAccessObject, favouritesPresenter);
        final RemoveFavouriteInputBoundary removeFavouriteInteractor =
                new RemoveFavouriteInteractor(favouritesDataAccessObject, favouritesPresenter);

        favouritesController = new FavouritesController(
                loadFavouritesInteractor, addFavouriteInteractor, removeFavouriteInteractor);
        favouritesPanel.setFavouritesController(favouritesController);
        recipesView.setFavouritesController(favouritesController);
        recipeDetailView.setFavouritesController(favouritesController);

        favouritesController.loadFavourites();
        return this;
    }

    /**
     * Connects the Profile tab to the create-profile use case.
     * @return this builder
     */
    public AppBuilder addCreateProfileUseCase() {
        final CreateProfilePresenter createProfilePresenter = new CreateProfilePresenter(createProfileViewModel);

        final CreateProfileInputBoundary createProfileInteractor =
                new CreateProfileInteractor(intoleranceCatalogue, profileDataAccessObject, createProfilePresenter);

        final CreateProfileController createProfileController =
                new CreateProfileController(createProfileInteractor, intoleranceCatalogue);
        profilePanel.setCreateProfileController(createProfileController);
        return this;
    }

    /**
     * Connects the Profile tab to the use cases for opening, editing, deleting and listing profiles.
     * @return this builder
     */
    public AppBuilder addEditProfileUseCase() {
        final EditProfilePresenter editProfilePresenter = new EditProfilePresenter(editProfileViewModel);

        final EditProfileInputBoundary editProfileInteractor =
                new EditProfileInteractor(intoleranceCatalogue, profileDataAccessObject, editProfilePresenter);
        final DeleteProfileInputBoundary deleteProfileInteractor =
                new DeleteProfileInteractor(profileDataAccessObject, editProfilePresenter);
        final ListProfilesInputBoundary listProfilesInteractor =
                new ListProfilesInteractor(profileDataAccessObject, editProfilePresenter);

        final EditProfileController editProfileController = new EditProfileController(
                editProfileInteractor, deleteProfileInteractor, listProfilesInteractor, intoleranceCatalogue);
        profilePanel.setEditProfileController(editProfileController);
        return this;
    }

    /**
     * Adds the recipe results to the main area. Must be called after {@link #addPantryView()},
     * since the recipes follow the pantry.
     * @return this builder
     */
    public AppBuilder addRecipesView() {
        recipesViewModel = new RecipesViewModel();
        recipesView = new RecipesView(recipesViewModel, pantryViewModel, favouritesViewModel);
        cardPanel.add(recipesView, RecipesViewModel.VIEW_NAME);
        return this;
    }

    /**
     * Uses a different recipe source instead of Spoonacular, e.g. mock data for demos and tests.
     * Must be called before {@link #addFindRecipesUseCase()}.
     * @param recipeSource where recipes come from
     * @return this builder
     */
    public <T extends FindRecipesDataAccessInterface & ViewRecipeDataAccessInterface> AppBuilder
            useRecipeDataAccessObject(T recipeSource) {
        this.recipeDataAccessObject = recipeSource;
        this.recipeLookupDataAccessObject = recipeSource;
        return this;
    }

    /**
     * Adds the recipe screen (one recipe in full) to the main area, and the sidebar panel
     * listing its ingredients. Must be called before {@link #addSidebarView()}.
     * @return this builder
     */
    public AppBuilder addRecipeDetailView() {
        recipeDetailViewModel = new RecipeDetailViewModel();
        recipeDetailView = new RecipeDetailView(recipeDetailViewModel, favouritesViewModel);
        recipeIngredientsPanel = new RecipeIngredientsPanel(recipeDetailViewModel, ingredientIcons);
        cardPanel.add(recipeDetailView, RecipeDetailViewModel.VIEW_NAME);
        return this;
    }

    /**
     * Adds the View Recipe Use Case: clicking a recipe opens it in full.
     * Must be called after {@link #addRecipesView()} and {@link #addRecipeDetailView()}.
     * @return this builder
     */
    public AppBuilder addViewRecipeUseCase() {
        final ViewRecipeOutputBoundary recipeDetailPresenter =
                new RecipeDetailPresenter(viewManagerModel, recipeDetailViewModel);
        final ViewRecipeInputBoundary viewRecipeInteractor =
                new ViewRecipeInteractor(recipeLookupDataAccessObject, recipeDetailPresenter);

        final RecipeDetailController recipeDetailController =
                new RecipeDetailController(viewRecipeInteractor, viewManagerModel);
        recipesView.setRecipeDetailController(recipeDetailController);
        recipeDetailView.setRecipeDetailController(recipeDetailController);
        favouritesPanel.setRecipeDetailController(recipeDetailController);
        return this;
    }

    /**
     * Adds the Find Recipes Use Case, which searches for recipes with the pantry's ingredients.
     * @return this builder
     */
    public AppBuilder addFindRecipesUseCase() {
        final FindRecipesOutputBoundary recipesPresenter = new RecipesPresenter(recipesViewModel);
        final FindRecipesInputBoundary findRecipesInteractor =
                new FindRecipesInteractor(recipeDataAccessObject, recipesPresenter);

        final RecipesController recipesController = new RecipesController(findRecipesInteractor);
        recipesView.setRecipesController(recipesController);
        return this;
    }

    /**
     * Creates the application window: the sidebar on the left and the
     * main view area filling the rest.
     * @return the application window
     */
    public JFrame build() {
        final JFrame application = new JFrame("Leftasty");
        application.setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
        setAppIcon(application);

        final JPanel root = new JPanel(new BorderLayout());
        root.add(sidebarView, BorderLayout.WEST);
        root.add(cardPanel, BorderLayout.CENTER);
        application.setContentPane(root);

        viewManagerModel.setState(RecipesViewModel.VIEW_NAME);
        viewManagerModel.notifyViewChanged();

        return application;
    }

    /**
     * Shows the logo in the window's title bar or taskbar, and in the Dock on macOS.
     * @param application the application window
     * @throws RuntimeException if the logo resource is missing
     */
    private static void setAppIcon(JFrame application) {
        final URL logoUrl = AppBuilder.class.getResource(LOGO_RESOURCE);
        if (logoUrl == null) {
            throw new RuntimeException("Missing resource: " + LOGO_RESOURCE);
        }
        final Image logo = new ImageIcon(logoUrl).getImage();
        application.setIconImage(logo);

        // The window icon isn't used for the Dock on macOS, so set it there too where supported.
        if (Taskbar.isTaskbarSupported() && Taskbar.getTaskbar().isSupported(Taskbar.Feature.ICON_IMAGE)) {
            Taskbar.getTaskbar().setIconImage(logo);
        }
    }
}
