package use_case.load_favourites;

import java.util.List;

import data_access.InMemoryFavouritesDataAccessObject;
import org.junit.jupiter.api.Test;
import use_case.favourites.FavouriteRecipeData;
import use_case.favourites.FavouritesOutputData;

import static org.junit.jupiter.api.Assertions.*;

class LoadFavouritesInteractorTest {

    private static final class RecordingPresenter implements LoadFavouritesOutputBoundary {
        private FavouritesOutputData success;

        @Override
        public void prepareSuccessView(FavouritesOutputData outputData) {
            success = outputData;
        }
    }

    @Test
    void emptyFavouritesTest() {
        final RecordingPresenter presenter = new RecordingPresenter();

        new LoadFavouritesInteractor(new InMemoryFavouritesDataAccessObject(), presenter).execute();

        assertNotNull(presenter.success);
        assertTrue(presenter.success.getRecipes().isEmpty());
    }

    @Test
    void favouritesComeBackInTheOrderTheyWereAddedTest() {
        final InMemoryFavouritesDataAccessObject dao = new InMemoryFavouritesDataAccessObject();
        dao.getFavouriteList().addRecipeId(9);
        dao.saveRecipeDetails(new FavouriteRecipeData(9, "Stew", "http://img/9.jpg"));
        dao.getFavouriteList().addRecipeId(4);
        dao.saveRecipeDetails(new FavouriteRecipeData(4, "Tacos", ""));
        final RecordingPresenter presenter = new RecordingPresenter();

        new LoadFavouritesInteractor(dao, presenter).execute();

        assertEquals(List.of(new FavouriteRecipeData(9, "Stew", "http://img/9.jpg"),
                new FavouriteRecipeData(4, "Tacos", "")), presenter.success.getRecipes());
    }
}
