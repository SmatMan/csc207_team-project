package use_case.list_profiles;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import org.junit.jupiter.api.Test;

class ListProfilesInteractorTest {

    @Test
    void listsEveryStoredNameSortedCaseInsensitively() {
        final RecordingPresenter presenter = new RecordingPresenter();
        final FakeDataAccess dataAccess = new FakeDataAccess();
        dataAccess.names.add("work");
        dataAccess.names.add("Home");
        final ListProfilesInputBoundary interactor = new ListProfilesInteractor(dataAccess, presenter);

        interactor.execute();

        assertEquals(List.of("Home", "work"), presenter.profileNames);
    }

    @Test
    void listingWhenNoneAreSavedReturnsAnEmptyList() {
        final RecordingPresenter presenter = new RecordingPresenter();
        final ListProfilesInputBoundary interactor = new ListProfilesInteractor(new FakeDataAccess(), presenter);

        interactor.execute();

        assertTrue(presenter.profileNames.isEmpty());
    }

    private static final class RecordingPresenter implements ListProfilesOutputBoundary {
        private List<String> profileNames;

        @Override
        public void presentProfileList(List<String> profileNames) {
            this.profileNames = profileNames;
        }
    }

    private static final class FakeDataAccess implements ListProfilesDataAccessInterface {
        private final List<String> names = new java.util.ArrayList<>();

        @Override
        public List<String> listProfileNames() {
            return names;
        }
    }
}
