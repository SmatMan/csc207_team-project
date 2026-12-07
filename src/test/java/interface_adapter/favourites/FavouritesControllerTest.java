package interface_adapter.favourites;

import data_access.InMemoryFavouritesDataAccessObject;
import org.junit.jupiter.api.Test;
import use_case.add_favourite.AddFavouriteInteractor;
import use_case.load_favourites.LoadFavouritesInteractor;
import use_case.remove_favourite.RemoveFavouriteInteractor;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Checks what a view sees: call the controller, then read the view model's state.
 */
class FavouritesControllerTest {

    private final InMemoryFavouritesDataAccessObject dao = new InMemoryFavouritesDataAccessObject();
    private final FavouritesViewModel viewModel = new FavouritesViewModel();
    private final FavouritesPresenter presenter = new FavouritesPresenter(viewModel);
    private final FavouritesController controller = new FavouritesController(
            new LoadFavouritesInteractor(dao, presenter),
            new AddFavouriteInteractor(dao, presenter),
            new RemoveFavouriteInteractor(dao, presenter));
    private int notifications;

    FavouritesControllerTest() {
        viewModel.addListener(() -> notifications++);
    }

    @Test
    void loadOnEmptyFavouritesShowsNothing() {
        controller.loadFavourites();

        assertEquals(1, notifications);
        assertTrue(viewModel.getState().getRecipes().isEmpty());
        assertNull(viewModel.getState().getError());
    }

    @Test
    void addThenRemoveUpdatesTheStateAndTellsTheView() {
        controller.addFavourite(42, "Pancakes", "http://img/42.jpg");

        assertEquals(1, notifications);
        assertTrue(viewModel.getState().isFavourite(42));
        assertEquals(1, viewModel.getState().getRecipes().size());
        assertEquals("Pancakes", viewModel.getState().getRecipes().get(0).getName());
        assertEquals("http://img/42.jpg", viewModel.getState().getRecipes().get(0).getImageUrl());

        controller.removeFavourite(42);

        assertEquals(2, notifications);
        assertFalse(viewModel.getState().isFavourite(42));
        assertTrue(viewModel.getState().getRecipes().isEmpty());
    }

    @Test
    void errorIsShownThenClearedByTheNextSuccess() {
        controller.addFavourite(42, "Pancakes", "");
        controller.addFavourite(42, "Pancakes", "");

        assertEquals("\"Pancakes\" is already in your favourites.", viewModel.getState().getError());
        // The recipe is still shown as a favourite after the error.
        assertTrue(viewModel.getState().isFavourite(42));

        controller.loadFavourites();

        assertNull(viewModel.getState().getError());
    }
}
