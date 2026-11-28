package use_case.create_profile;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.Locale;

import org.junit.jupiter.api.Test;

import entity.Ingredient;
import entity.Intolerance;
import entity.UserProfile;
import use_case.profile_shared.IntoleranceCatalogue;
import use_case.profile_shared.IntoleranceInputData;
import use_case.profile_shared.ProfileResultData;
import use_case.profile_shared.ProfileStorageException;
import use_case.profile_shared.ProfileSubmissionData;

class CreateProfileInteractorTest {

    // Use a fixed catalogue supplied through the IntoleranceCatalogue lambda.
    private static final List<Intolerance> CATALOGUE = List.of(
            new Intolerance("Dairy", List.of(new Ingredient("Milk"), new Ingredient("Butter"))),
            new Intolerance("Meat", List.of(new Ingredient("Beef"), new Ingredient("Chicken"))));

    private final IntoleranceCatalogue catalogue = () -> CATALOGUE;

    // Tick Milk and leave Butter unchecked. The saved profile should exclude Milk only.
    @Test
    void createsProfileWithSelectedIngredientsExcluded() {
        final RecordingPresenter presenter = new RecordingPresenter();
        final FakeDataAccess dataAccess = new FakeDataAccess();
        final CreateProfileInputBoundary interactor = new CreateProfileInteractor(catalogue, dataAccess, presenter);

        interactor.execute(new ProfileSubmissionData("Home",
                List.of(new IntoleranceInputData("Dairy", List.of("Milk")))));

        assertEquals("Home", presenter.successData.getProfileName());
        assertNull(presenter.failMessage);
        assertEquals("Home", dataAccess.savedProfile.getName());
        assertTrue(dataAccess.savedProfile.isExcluded(new Ingredient("Milk")));
        assertFalse(dataAccess.savedProfile.isExcluded(new Ingredient("Butter")));
    }

    // Accept a named profile with no ingredients checked.
    @Test
    void allowsNoIntolerances() {
        final RecordingPresenter presenter = new RecordingPresenter();
        final FakeDataAccess dataAccess = new FakeDataAccess();
        final CreateProfileInputBoundary interactor = new CreateProfileInteractor(catalogue, dataAccess, presenter);

        interactor.execute(new ProfileSubmissionData("Home", List.of()));

        assertEquals("Home", presenter.successData.getProfileName());
        assertTrue(dataAccess.savedProfile.getIntolerances().isEmpty());
    }

    // Select Egg in both A and B.
    // The catalogue lists it in both categories, so the submission is valid.
    @Test
    void sameIngredientMayBeSelectedUnderTwoDifferentCategoriesIfCatalogueAllowsIt() {
        final List<Intolerance> catalogueWithOverlap = List.of(
                new Intolerance("A", List.of(new Ingredient("Egg"))),
                new Intolerance("B", List.of(new Ingredient("Egg"))));
        final IntoleranceCatalogue overlapCatalogue = () -> catalogueWithOverlap;
        final RecordingPresenter presenter = new RecordingPresenter();
        final FakeDataAccess dataAccess = new FakeDataAccess();
        final CreateProfileInputBoundary interactor =
                new CreateProfileInteractor(overlapCatalogue, dataAccess, presenter);

        interactor.execute(new ProfileSubmissionData("Home",
                List.of(new IntoleranceInputData("A", List.of("Egg")), new IntoleranceInputData("B", List.of("Egg")))));

        assertNull(presenter.failMessage);
        assertTrue(dataAccess.savedProfile.isExcluded(new Ingredient("Egg")));
    }

    // For validation failures, check that the presenter receives no success.
    // Also check that the interactor skips the save.
    @Test
    void rejectsBlankName() {
        final RecordingPresenter presenter = new RecordingPresenter();
        final FakeDataAccess dataAccess = new FakeDataAccess();
        final CreateProfileInputBoundary interactor = new CreateProfileInteractor(catalogue, dataAccess, presenter);

        interactor.execute(new ProfileSubmissionData("   ", List.of()));

        assertNull(presenter.successData);
        assertEquals(true, presenter.failMessage != null);
        assertFalse(dataAccess.saveWasCalled);
    }

    // Submit Shellfish, which the fixture catalogue omits.
    @Test
    void rejectsUnknownCategory() {
        final RecordingPresenter presenter = new RecordingPresenter();
        final FakeDataAccess dataAccess = new FakeDataAccess();
        final CreateProfileInputBoundary interactor = new CreateProfileInteractor(catalogue, dataAccess, presenter);

        interactor.execute(new ProfileSubmissionData("Home",
                List.of(new IntoleranceInputData("Shellfish", List.of("Shrimp")))));

        assertNull(presenter.successData);
        assertFalse(dataAccess.saveWasCalled);
    }

    // Submit Dairy twice to exercise the duplicate category check.
    @Test
    void rejectsDuplicateCategoryInSubmission() {
        final RecordingPresenter presenter = new RecordingPresenter();
        final FakeDataAccess dataAccess = new FakeDataAccess();
        final CreateProfileInputBoundary interactor = new CreateProfileInteractor(catalogue, dataAccess, presenter);

        interactor.execute(new ProfileSubmissionData("Home",
                List.of(new IntoleranceInputData("Dairy", List.of("Milk")),
                        new IntoleranceInputData("Dairy", List.of("Butter")))));

        assertNull(presenter.successData);
        assertFalse(dataAccess.saveWasCalled);
    }

    // Submit Dairy with an empty ingredient list.
    @Test
    void rejectsEmptyIngredientListForACategory() {
        final RecordingPresenter presenter = new RecordingPresenter();
        final FakeDataAccess dataAccess = new FakeDataAccess();
        final CreateProfileInputBoundary interactor = new CreateProfileInteractor(catalogue, dataAccess, presenter);

        interactor.execute(new ProfileSubmissionData("Home",
                List.of(new IntoleranceInputData("Dairy", List.of()))));

        assertNull(presenter.successData);
        assertFalse(dataAccess.saveWasCalled);
    }

    // Submit "Milk" and "milk" together to check case-insensitive duplicate detection.
    @Test
    void rejectsDuplicateIngredientWithinOneCategoryCaseInsensitively() {
        final RecordingPresenter presenter = new RecordingPresenter();
        final FakeDataAccess dataAccess = new FakeDataAccess();
        final CreateProfileInputBoundary interactor = new CreateProfileInteractor(catalogue, dataAccess, presenter);

        interactor.execute(new ProfileSubmissionData("Home",
                List.of(new IntoleranceInputData("Dairy", List.of("Milk", "milk")))));

        assertNull(presenter.successData);
        assertFalse(dataAccess.saveWasCalled);
    }

    // Submit Beef under Dairy even though the catalogue puts it under Meat.
    @Test
    void rejectsIngredientNotInTheSubmittedCategory() {
        final RecordingPresenter presenter = new RecordingPresenter();
        final FakeDataAccess dataAccess = new FakeDataAccess();
        final CreateProfileInputBoundary interactor = new CreateProfileInteractor(catalogue, dataAccess, presenter);

        interactor.execute(new ProfileSubmissionData("Home",
                List.of(new IntoleranceInputData("Dairy", List.of("Beef")))));

        assertNull(presenter.successData);
        assertFalse(dataAccess.saveWasCalled);
    }

    // Storage reports the duplicate during the save attempt.
    // The presenter should ask the user to pick a different name.
    @Test
    void duplicateNameProducesFailMessageAskingForAnotherName() {
        final RecordingPresenter presenter = new RecordingPresenter();
        final FakeDataAccess dataAccess = new FakeDataAccess();
        dataAccess.nameTaken = true;
        final CreateProfileInputBoundary interactor = new CreateProfileInteractor(catalogue, dataAccess, presenter);

        interactor.execute(new ProfileSubmissionData("Home", List.of()));

        assertNull(presenter.successData);
        assertTrue(dataAccess.saveWasCalled);
        assertEquals(true, presenter.failMessage.toLowerCase(Locale.ROOT).contains("name"));
    }

    // A storage exception should produce a retry message.
    @Test
    void storageFailureProducesFailMessageAskingToTryAgain() {
        final RecordingPresenter presenter = new RecordingPresenter();
        final FakeDataAccess dataAccess = new FakeDataAccess();
        dataAccess.throwOnSave = true;
        final CreateProfileInputBoundary interactor = new CreateProfileInteractor(catalogue, dataAccess, presenter);

        interactor.execute(new ProfileSubmissionData("Home", List.of()));

        assertNull(presenter.successData);
        assertEquals(true, presenter.failMessage.toLowerCase(Locale.ROOT).contains("try"));
    }

    // The fake presenter records the result for assertions.
    private static final class RecordingPresenter implements CreateProfileOutputBoundary {
        private ProfileResultData successData;
        private String failMessage;

        @Override
        public void prepareSuccessView(ProfileResultData outputData) {
            this.successData = outputData;
        }

        @Override
        public void prepareFailView(String message) {
            this.failMessage = message;
        }
    }

    // nameTaken and throwOnSave simulate the two save failures.
    // saveWasCalled and savedProfile record what was sent to storage.
    private static final class FakeDataAccess implements CreateProfileDataAccessInterface {
        private boolean nameTaken;
        private boolean throwOnSave;
        private boolean saveWasCalled;
        private UserProfile savedProfile;

        @Override
        public boolean saveIfNameAvailable(String normalizedName, UserProfile profile) throws ProfileStorageException {
            saveWasCalled = true;
            if (throwOnSave) {
                throw new ProfileStorageException("storage failed", null);
            }
            if (nameTaken) {
                return false;
            }
            this.savedProfile = profile;
            return true;
        }
    }
}
