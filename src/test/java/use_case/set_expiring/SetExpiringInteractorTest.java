package use_case.set_expiring;

import java.util.List;

import data_access.InMemoryPantryDataAccessObject;
import entity.Ingredient;
import entity.Pantry;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import use_case.pantry.PantryOutputData;

import static org.junit.jupiter.api.Assertions.*;

class SetExpiringInteractorTest {

    /** Records what the interactor reported, so each test can check the presenter was really called. */
    private static class RecordingPresenter implements SetExpiringOutputBoundary {
        private PantryOutputData success;
        private String error;

        @Override
        public void prepareSuccessView(PantryOutputData outputData) {
            success = outputData;
        }

        @Override
        public void prepareFailView(String errorMessage) {
            error = errorMessage;
        }
    }

    /** An in-memory DAO that counts saves. */
    private static class CountingPantryDataAccessObject extends InMemoryPantryDataAccessObject {
        private int saves;

        @Override
        public void save(Pantry pantry) {
            saves++;
            super.save(pantry);
        }
    }

    private CountingPantryDataAccessObject pantryRepository;
    private RecordingPresenter presenter;
    private SetExpiringInputBoundary interactor;

    @BeforeEach
    void setUp() {
        pantryRepository = new CountingPantryDataAccessObject();
        pantryRepository.getPantry().add(new Ingredient("Rice"));
        pantryRepository.getPantry().add(new Ingredient("Milk"));
        presenter = new RecordingPresenter();
        interactor = new SetExpiringInteractor(pantryRepository, presenter);
    }

    @Test
    void markTest() {
        interactor.execute(new SetExpiringInputData("milk", true));

        assertNull(presenter.error);
        assertEquals(List.of("Rice", "Milk"), presenter.success.getIngredientNames());
        assertEquals(List.of("Milk"), presenter.success.getExpiringIngredientNames());
    }

    @Test
    void unmarkTest() {
        pantryRepository.getPantry().setExpiring(new Ingredient("Milk"), true);

        interactor.execute(new SetExpiringInputData("Milk", false));

        assertNull(presenter.error);
        assertTrue(presenter.success.getExpiringIngredientNames().isEmpty());
        assertFalse(pantryRepository.getPantry().isExpiring(new Ingredient("Milk")));
    }

    @Test
    void markIsATargetStateNotAToggle() {
        interactor.execute(new SetExpiringInputData("Milk", true));
        interactor.execute(new SetExpiringInputData("Milk", true));

        assertEquals(List.of("Milk"), presenter.success.getExpiringIngredientNames());
    }

    @Test
    void savedToDataAccessObjectTest() {
        interactor.execute(new SetExpiringInputData("Rice", true));

        assertEquals(1, pantryRepository.saves);
        assertTrue(pantryRepository.getPantry().isExpiring(new Ingredient("rice")));
    }

    @Test
    void failureNotInPantryTest() {
        interactor.execute(new SetExpiringInputData("Eggs", true));

        assertNull(presenter.success);
        assertEquals("\"Eggs\" is not in your pantry.", presenter.error);
        assertEquals(0, pantryRepository.saves);
        assertTrue(pantryRepository.getPantry().getExpiringIngredients().isEmpty());
    }

    @Test
    void failureBlankNameTest() {
        interactor.execute(new SetExpiringInputData("   ", true));

        assertNull(presenter.success);
        assertEquals("No ingredient was chosen.", presenter.error);
        assertEquals(0, pantryRepository.saves);
    }

    @Test
    void failureNullNameTest() {
        interactor.execute(new SetExpiringInputData(null, true));

        assertNull(presenter.success);
        assertEquals("No ingredient was chosen.", presenter.error);
    }
}
