package use_case.add_favourite;

import java.util.List;

import data_access.InMemoryFavouritesDataAccessObject;
import org.junit.jupiter.api.Test;
import use_case.favourites.FavouriteRecipeData;
import use_case.favourites.FavouritesOutputData;
import use_case.favourites.FavouritesStorageException;

import static org.junit.jupiter.api.Assertions.*;

class AddFavouriteInteractorTest {

    private static final class RecordingPresenter implements AddFavouriteOutputBoundary {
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

    private static List<Integer> idsOf(FavouritesOutputData data) {
        return data.getRecipes().stream().map(FavouriteRecipeData::getId).toList();
    }

    @Test
    void successTest() {
        final InMemoryFavouritesDataAccessObject dao = new InMemoryFavouritesDataAccessObject();
        final RecordingPresenter presenter = new RecordingPresenter();

        new AddFavouriteInteractor(dao, presenter)
                .execute(new AddFavouriteInputData(42, "  Pancakes ", "http://img/42.jpg"));

        assertNull(presenter.error);
        assertEquals(List.of(42), idsOf(presenter.success));
        assertEquals("Pancakes", presenter.success.getRecipes().get(0).getName());
        assertEquals("http://img/42.jpg", presenter.success.getRecipes().get(0).getImageUrl());
        // The change was saved, not just reported.
        assertTrue(dao.getFavouriteList().containsRecipeId(42));
    }

    @Test
    void newFavouriteGoesAtTheEnd() {
        final InMemoryFavouritesDataAccessObject dao = new InMemoryFavouritesDataAccessObject();
        final RecordingPresenter presenter = new RecordingPresenter();
        final AddFavouriteInteractor interactor = new AddFavouriteInteractor(dao, presenter);

        interactor.execute(new AddFavouriteInputData(2, "Soup", ""));
        interactor.execute(new AddFavouriteInputData(1, "Salad", null));

        assertEquals(List.of(2, 1), idsOf(presenter.success));
    }

    @Test
    void failureDuplicateTest() {
        final InMemoryFavouritesDataAccessObject dao = new InMemoryFavouritesDataAccessObject();
        final RecordingPresenter presenter = new RecordingPresenter();
        final AddFavouriteInteractor interactor = new AddFavouriteInteractor(dao, presenter);
        interactor.execute(new AddFavouriteInputData(42, "Pancakes", ""));
        presenter.success = null;

        interactor.execute(new AddFavouriteInputData(42, "Pancakes", ""));

        assertNull(presenter.success);
        assertEquals("\"Pancakes\" is already in your favourites.", presenter.error);
        assertEquals(1, dao.getFavouriteList().getRecipeIds().size());
    }

    @Test
    void failureBlankNameTest() {
        final InMemoryFavouritesDataAccessObject dao = new InMemoryFavouritesDataAccessObject();
        final RecordingPresenter presenter = new RecordingPresenter();

        new AddFavouriteInteractor(dao, presenter).execute(new AddFavouriteInputData(42, "   ", ""));

        assertNull(presenter.success);
        assertEquals("That recipe can't be added to your favourites.", presenter.error);
        assertTrue(dao.getFavouriteList().isEmpty());
    }

    @Test
    void failureInvalidIdTest() {
        final InMemoryFavouritesDataAccessObject dao = new InMemoryFavouritesDataAccessObject();
        final RecordingPresenter presenter = new RecordingPresenter();

        new AddFavouriteInteractor(dao, presenter).execute(new AddFavouriteInputData(0, "Pancakes", ""));

        assertNull(presenter.success);
        assertEquals("That recipe can't be added to your favourites.", presenter.error);
        assertTrue(dao.getFavouriteList().isEmpty());
    }

    @Test
    void failureSaveErrorUndoesTheChangeTest() {
        final InMemoryFavouritesDataAccessObject dao = new InMemoryFavouritesDataAccessObject() {
            @Override
            public void save(entity.FavouriteList userFavourites) throws FavouritesStorageException {
                throw new FavouritesStorageException("disk full", null);
            }
        };
        final RecordingPresenter presenter = new RecordingPresenter();

        new AddFavouriteInteractor(dao, presenter).execute(new AddFavouriteInputData(42, "Pancakes", ""));

        assertNull(presenter.success);
        assertEquals("Saving failed. Try again.", presenter.error);
        assertFalse(dao.getFavouriteList().containsRecipeId(42));
    }
}
