package use_case.delete_profile;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.HashSet;
import java.util.Set;

import org.junit.jupiter.api.Test;

import use_case.profile_shared.ProfileStorageException;

class DeleteProfileInteractorTest {

    @Test
    void deletesAnExistingProfile() {
        final RecordingPresenter presenter = new RecordingPresenter();
        final FakeDataAccess dataAccess = new FakeDataAccess();
        dataAccess.stored.add("home");
        final DeleteProfileInputBoundary interactor = new DeleteProfileInteractor(dataAccess, presenter);

        interactor.execute(new DeleteProfileInputData("Home"));

        assertEquals("Home", presenter.success.getProfileName());
        assertTrue(dataAccess.stored.isEmpty());
    }

    @Test
    void rejectsBlankName() {
        final RecordingPresenter presenter = new RecordingPresenter();
        final DeleteProfileInputBoundary interactor = new DeleteProfileInteractor(new FakeDataAccess(), presenter);

        interactor.execute(new DeleteProfileInputData("   "));

        assertNull(presenter.success);
        assertEquals(true, presenter.failMessage != null);
    }

    @Test
    void failsForAnUnknownProfile() {
        final RecordingPresenter presenter = new RecordingPresenter();
        final DeleteProfileInputBoundary interactor = new DeleteProfileInteractor(new FakeDataAccess(), presenter);

        interactor.execute(new DeleteProfileInputData("Nobody"));

        assertNull(presenter.success);
        assertEquals(true, presenter.failMessage != null);
    }

    @Test
    void storageFailureProducesFailMessage() {
        final RecordingPresenter presenter = new RecordingPresenter();
        final FakeDataAccess dataAccess = new FakeDataAccess();
        dataAccess.stored.add("home");
        dataAccess.throwOnDelete = true;
        final DeleteProfileInputBoundary interactor = new DeleteProfileInteractor(dataAccess, presenter);

        interactor.execute(new DeleteProfileInputData("Home"));

        assertNull(presenter.success);
        assertEquals(true, presenter.failMessage != null);
    }

    private static final class RecordingPresenter implements DeleteProfileOutputBoundary {
        private DeleteProfileOutputData success;
        private String failMessage;

        @Override
        public void prepareSuccessView(DeleteProfileOutputData outputData) {
            this.success = outputData;
        }

        @Override
        public void prepareFailView(String message) {
            this.failMessage = message;
        }
    }

    private static final class FakeDataAccess implements DeleteProfileDataAccessInterface {
        private final Set<String> stored = new HashSet<>();
        private boolean throwOnDelete;

        @Override
        public boolean deleteIfExists(String normalizedName) throws ProfileStorageException {
            if (throwOnDelete) {
                throw new ProfileStorageException("storage failed", null);
            }
            return stored.remove(normalizedName);
        }
    }
}
