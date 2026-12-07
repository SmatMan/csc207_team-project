# Favourites

Lets the user favourite a recipe and remove it later (User Story 4). Favourites are saved to `favourites.json`, so
they are still there the next time the app opens. There is one favourites list for the whole app, like the pantry.

## What the front end gets

Everything a view needs is in `interface_adapter.favourites`. A view never touches use cases or storage.

**`FavouritesController`**: call these from buttons.

| Method | What it does |
| --- | --- |
| `loadFavourites()` | Loads the saved favourites into the view model. `AppBuilder` already calls this at startup. |
| `addFavourite(int recipeId, String recipeName, String imageUrl)` | Adds a recipe. |
| `removeFavourite(int recipeId)` | Removes a recipe. |

The controller returns nothing. Results arrive through the view model.

**`FavouritesViewModel`**: call `addListener(...)`; the listener's `stateChanged()` fires after every call above,
whether it worked or not. Then read `getState()`:

| `FavouritesState` | Meaning |
| --- | --- |
| `getRecipes()` | The favourites, in the order they were added. Each `Item` has `getId()`, `getName()`, `getImageUrl()`. |
| `isFavourite(int recipeId)` | Whether a recipe is a favourite. Use it to fill in or empty a heart icon. |
| `getError()` | A message such as `"Pancakes" is already in your favourites.`, or `null` if the last call worked. |

## Examples

A heart button on a recipe card or the recipe screen (`RecipeCard` and `RecipeDetailState` both have `getId()`,
`getTitle()` and `getImageUrl()`):

```java
heart.addActionListener(evt -> {
    if (favouritesViewModel.getState().isFavourite(recipe.getId())) {
        favouritesController.removeFavourite(recipe.getId());
    } else {
        favouritesController.addFavourite(recipe.getId(), recipe.getTitle(), recipe.getImageUrl());
    }
});
```

Redrawing hearts and a favourites list whenever something changes:

```java
favouritesViewModel.addListener(() -> {
    final FavouritesState state = favouritesViewModel.getState();
    heart.setSelected(state.isFavourite(recipe.getId()));        // every heart
    for (FavouritesState.Item item : state.getRecipes()) { ... } // the favourites panel
    if (state.getError() != null) { ... }                        // show the message
});
```

Call `setFavouritesController(...)` on your views the same way `PantryPanel.setPantryController(...)` works.

## Wiring (AppBuilder and Main)

`AppBuilder` fields:

```java
private final FileFavouritesDataAccessObject favouritesDataAccessObject =
        new FileFavouritesDataAccessObject("favourites.json");
private final FavouritesViewModel favouritesViewModel = new FavouritesViewModel();
private FavouritesController favouritesController;
```

`favouritesViewModel` is created up front, so a view can take it in its constructor in any order.

`AppBuilder` method (imports: `data_access.FileFavouritesDataAccessObject`, the three `interface_adapter.favourites`
classes, and the `Input Boundary`/`Interactor` of `add_favourite`, `remove_favourite` and `load_favourites`):

```java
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
    // TODO (front end): hand favouritesController to the favourites panel and the heart buttons here, e.g.
    // recipesView.setFavouritesController(favouritesController);

    favouritesController.loadFavourites();
    return this;
}
```

In `Main`, add `.addFavouritesUseCases()` after the views are built (for example after `.addPantryUseCases()`), so the
views already exist and are listening when the saved favourites load.

## Design notes

- **Why name and image URL are passed in.** A recipe can only be looked up by id if it was in the latest search, so the
  favourites screen can't re-fetch a recipe saved last week. Instead each favourite is saved with its title and
  picture. The ids live in `FavouriteList`; the title and picture live in the data access object.
- **`favourites.json`:** `{"favourites": [{"id": 1, "name": "Pancakes", "imageUrl": "..."}]}`, in the order added.
  Broken entries (bad id, blank name, repeats) are skipped when the file is read.
- **Failed saves** are reported as `"Saving failed. Try again."` and the change is undone, so the screen never shows a
  favourite that wasn't saved.
- **Tests:** one test class per use case, plus entity, file storage and controller-to-state tests. The controller test
  shows what a view sees.
