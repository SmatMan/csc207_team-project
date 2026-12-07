package interface_adapter.favourites;

import java.util.ArrayList;
import java.util.List;

import use_case.add_favourite.AddFavouriteOutputBoundary;
import use_case.favourites.FavouriteRecipeData;
import use_case.favourites.FavouritesOutputData;
import use_case.load_favourites.LoadFavouritesOutputBoundary;
import use_case.remove_favourite.RemoveFavouriteOutputBoundary;

/**
 * Turns the results of the favourites use cases into the favourites state, then tells the views.
 * One presenter serves all three use cases so they update the same state.
 */
public final class FavouritesPresenter implements LoadFavouritesOutputBoundary,
                                                  AddFavouriteOutputBoundary,
                                                  RemoveFavouriteOutputBoundary {
    private final FavouritesViewModel favouritesViewModel;

    public FavouritesPresenter(FavouritesViewModel viewModel) {
        this.favouritesViewModel = viewModel;
    }

    @Override
    public void prepareSuccessView(FavouritesOutputData response) {
        final FavouritesState state = favouritesViewModel.getState();
        final List<FavouritesState.Item> items = new ArrayList<>();
        for (FavouriteRecipeData recipe : response.getRecipes()) {
            items.add(new FavouritesState.Item(recipe.getId(), recipe.getName(), recipe.getImageUrl()));
        }
        state.setRecipes(items);
        state.setError(null);
        favouritesViewModel.notifyStateChanged();
    }

    @Override
    public void prepareFailView(String error) {
        final FavouritesState state = favouritesViewModel.getState();
        state.setError(error);
        favouritesViewModel.notifyStateChanged();
    }
}
