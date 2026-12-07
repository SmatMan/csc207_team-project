package use_case.remove_favourite;

import java.util.List;

import data_access.InMemoryFavouritesDataAccessObject;
import org.junit.jupiter.api.Test;
import use_case.favourites.FavouriteRecipeData;
import use_case.favourites.FavouritesOutputData;
import use_case.favourites.FavouritesStorageException;

import static org.junit.jupiter.api.Assertions.*;

class RemoveFavouriteInteractorTest {

    private static final class RecordingPresenter implements RemoveFavouriteOutputBoundary {
        private FavouritesOutputData success;
        private String error;

        @Override
        public void prepareSuccessView(FavouritesOutputData outputData) {
            success = outputData;
        }

        @Override
        public void prepareFailView(String errorMessage) {
            error = errorMessage;
        }
    }

    private static InMemoryFavouritesDataAccessObject daoWith(int... ids) {
        final InMemoryFavouritesDataAccessObject dao = new InMemoryFavouritesDataAccessObject();
        for (int id : ids) {
            dao.getFavouriteList().addRecipeId(id);
            dao.saveRecipeDetails(new FavouriteRecipeData(id, "Recipe " + id, ""));
        }
        return dao;
    }

    @Test
    void successTest() {
        final InMemoryFavouritesDataAccessObject dao = daoWith(1, 2, 3);
        final RecordingPresenter presenter = new RecordingPresenter();

        new RemoveFavouriteInteractor(dao, presenter).execute(new RemoveFavouriteInputData(2));

        assertNull(presenter.error);
        assertEquals(List.of(1, 3), presenter.success.getRecipes().stream().map(FavouriteRecipeData::getId).toList());
        assertFalse(dao.getFavouriteList().containsRecipeId(2));
    }

    @Test
    void failureNotInFavouritesTest() {
        final InMemoryFavouritesDataAccessObject dao = daoWith(1);
        final RecordingPresenter presenter = new RecordingPresenter();

        new RemoveFavouriteInteractor(dao, presenter).execute(new RemoveFavouriteInputData(99));

        assertNull(presenter.success);
        assertEquals("That recipe isn't in your favourites.", presenter.error);
        assertEquals(List.of(1), dao.getFavouriteList().getRecipeIds());
    }

    @Test
    void failureInvalidIdTest() {
        final InMemoryFavouritesDataAccessObject dao = daoWith(1);
        final RecordingPresenter presenter = new RecordingPresenter();

        new RemoveFavouriteInteractor(dao, presenter).execute(new RemoveFavouriteInputData(0));

        assertNull(presenter.success);
        assertEquals("No recipe was chosen.", presenter.error);
    }

    @Test
    void failureSaveErrorPutsTheRecipeBackTest() {
        final InMemoryFavouritesDataAccessObject dao = new InMemoryFavouritesDataAccessObject() {
            @Override
            public void save(entity.FavouriteList userFavourites) throws FavouritesStorageException {
                throw new FavouritesStorageException("disk full", null);
            }
        };
        dao.getFavouriteList().addRecipeId(7);
        dao.saveRecipeDetails(new FavouriteRecipeData(7, "Curry", ""));
        final RecordingPresenter presenter = new RecordingPresenter();

        new RemoveFavouriteInteractor(dao, presenter).execute(new RemoveFavouriteInputData(7));

        assertNull(presenter.success);
        assertEquals("Saving failed. Try again.", presenter.error);
        assertTrue(dao.getFavouriteList().containsRecipeId(7));
    }
}
