package use_case.edit_profile;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import org.junit.jupiter.api.Test;

import entity.Ingredient;
import entity.Intolerance;
import entity.UserProfile;
import use_case.profile_shared.IntoleranceCatalogue;
import use_case.profile_shared.IntoleranceInputData;
import use_case.profile_shared.ProfileResultData;
import use_case.profile_shared.ProfileStorageException;
import use_case.profile_shared.ProfileSubmissionData;

class EditProfileInteractorTest {

    private static final List<Intolerance> CATALOGUE = List.of(
            new Intolerance("Dairy", List.of(new Ingredient("Milk"), new Ingredient("Butter"))),
            new Intolerance("Meat", List.of(new Ingredient("Beef"), new Ingredient("Chicken"))));

    private final IntoleranceCatalogue catalogue = () -> CATALOGUE;

    @Test
    void loadingAKnownProfilePresentsItsCurrentSelections() {
        final RecordingPresenter presenter = new RecordingPresenter();
        final FakeDataAccess dataAccess = new FakeDataAccess();
        dataAccess.stored.put("home", profileExcluding("Home", "Dairy", "Milk"));
        final EditProfileInputBoundary interactor = new EditProfileInteractor(catalogue, dataAccess, presenter);

        interactor.loadProfile("Home");

        assertEquals("Home", presenter.loaded.getProfileName());
        assertEquals(1, presenter.loaded.getIntolerances().size());
        assertEquals("Dairy", presenter.loaded.getIntolerances().get(0).getCategoryName());
        assertEquals(List.of("Milk"), presenter.loaded.getIntolerances().get(0).getIngredientNames());
    }

    @Test
    void loadingAnUnknownNameFails() {
        final RecordingPresenter presenter = new RecordingPresenter();
        final EditProfileInputBoundary interactor = new EditProfileInteractor(catalogue, new FakeDataAccess(), presenter);

        interactor.loadProfile("Nobody");

        assertNull(presenter.loaded);
        assertEquals(true, presenter.loadFailMessage != null);
    }

    @Test
    void loadingABlankNameFails() {
        final RecordingPresenter presenter = new RecordingPresenter();
        final EditProfileInputBoundary interactor = new EditProfileInteractor(catalogue, new FakeDataAccess(), presenter);

        interactor.loadProfile("  ");

        assertNull(presenter.loaded);
        assertEquals(true, presenter.loadFailMessage != null);
    }

    @Test
    void editingSavesNewSelectionsOverTheExistingProfile() {
        final RecordingPresenter presenter = new RecordingPresenter();
        final FakeDataAccess dataAccess = new FakeDataAccess();
        dataAccess.stored.put("home", profileExcluding("Home", "Dairy", "Milk"));
        final EditProfileInputBoundary interactor = new EditProfileInteractor(catalogue, dataAccess, presenter);

        interactor.editProfile(new ProfileSubmissionData("Home",
                List.of(new IntoleranceInputData("Meat", List.of("Beef")))));

        assertEquals("Home", presenter.success.getProfileName());
        final UserProfile saved = dataAccess.stored.get("home");
        assertTrue(saved.isExcluded(new Ingredient("Beef")));
        assertFalse(saved.isExcluded(new Ingredient("Milk")));
    }

    @Test
    void editingAnUnknownProfileFails() {
        final RecordingPresenter presenter = new RecordingPresenter();
        final EditProfileInputBoundary interactor =
                new EditProfileInteractor(catalogue, new FakeDataAccess(), presenter);

        interactor.editProfile(new ProfileSubmissionData("Nobody", List.of()));

        assertNull(presenter.success);
        assertEquals(true, presenter.failMessage != null);
    }

    @Test
    void editingRejectsInvalidSelectionsTheSameWayCreateDoes() {
        final RecordingPresenter presenter = new RecordingPresenter();
        final FakeDataAccess dataAccess = new FakeDataAccess();
        dataAccess.stored.put("home", profileExcluding("Home", "Dairy", "Milk"));
        final EditProfileInputBoundary interactor = new EditProfileInteractor(catalogue, dataAccess, presenter);

        interactor.editProfile(new ProfileSubmissionData("Home",
                List.of(new IntoleranceInputData("Dairy", List.of("Beef")))));

        assertNull(presenter.success);
        assertEquals(true, presenter.failMessage != null);
        // A validation failure should leave the previous profile in storage.
        assertTrue(dataAccess.stored.get("home").isExcluded(new Ingredient("Milk")));
    }

    @Test
    void storageFailureOnEditProducesFailMessage() {
        final RecordingPresenter presenter = new RecordingPresenter();
        final FakeDataAccess dataAccess = new FakeDataAccess();
        dataAccess.stored.put("home", profileExcluding("Home", "Dairy", "Milk"));
        dataAccess.throwOnReplace = true;
        final EditProfileInputBoundary interactor = new EditProfileInteractor(catalogue, dataAccess, presenter);

        interactor.editProfile(new ProfileSubmissionData("Home", List.of()));

        assertNull(presenter.success);
        assertEquals(true, presenter.failMessage != null);
    }

    private static UserProfile profileExcluding(String name, String category, String ingredientName) {
        final Intolerance intolerance = new Intolerance(category, List.of(new Ingredient(ingredientName)));
        final UserProfile profile = new UserProfile(name, List.of(intolerance));
        profile.exclude(new Ingredient(ingredientName));
        return profile;
    }

    private static final class RecordingPresenter implements EditProfileOutputBoundary {
        private EditProfileLoadResult loaded;
        private String loadFailMessage;
        private ProfileResultData success;
        private String failMessage;

        @Override
        public void presentLoadedProfile(EditProfileLoadResult result) {
            this.loaded = result;
        }

        @Override
        public void prepareLoadFailView(String message) {
            this.loadFailMessage = message;
        }

        @Override
        public void prepareSuccessView(ProfileResultData outputData) {
            this.success = outputData;
        }

        @Override
        public void prepareFailView(String message) {
            this.failMessage = message;
        }
    }

    private static final class FakeDataAccess implements EditProfileDataAccessInterface {
        private final java.util.Map<String, UserProfile> stored = new java.util.HashMap<>();
        private boolean throwOnReplace;

        @Override
        public UserProfile getByNormalizedName(String normalizedName) {
            return stored.get(normalizedName);
        }

        @Override
        public boolean replace(String normalizedName, UserProfile profile) throws ProfileStorageException {
            if (throwOnReplace) {
                throw new ProfileStorageException("storage failed", null);
            }
            if (!stored.containsKey(normalizedName)) {
                return false;
            }
            stored.put(normalizedName, profile);
            return true;
        }
    }
}
