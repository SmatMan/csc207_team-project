package interface_adapter.edit_profile;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import org.junit.jupiter.api.Test;

import interface_adapter.IntoleranceOption;
import use_case.delete_profile.DeleteProfileOutputData;
import use_case.edit_profile.EditProfileLoadResult;
import use_case.profile_shared.IntoleranceInputData;
import use_case.profile_shared.ProfileResultData;

class EditProfilePresenterTest {

    @Test
    void prepareSuccessViewUpdatesLoadedIntolerancesAfterEdit() {
        final EditProfileViewModel viewModel = new EditProfileViewModel();
        final EditProfilePresenter presenter = new EditProfilePresenter(viewModel);

        presenter.presentLoadedProfile(new EditProfileLoadResult("Home",
                List.of(new IntoleranceInputData("Dairy", List.of("Milk")))));
        final List<IntoleranceOption> beforeEdit = viewModel.getState().getLoadedIntolerances();

        presenter.prepareSuccessView(new ProfileResultData("Home",
                List.of(new IntoleranceInputData("Meat", List.of("Beef")))));

        final EditProfileState state = viewModel.getState();
        assertFalse(state.isError());
        assertEquals(1, state.getLoadedIntolerances().size());
        assertEquals("Meat", state.getLoadedIntolerances().get(0).getCategoryName());
        assertEquals(List.of("Beef"), state.getLoadedIntolerances().get(0).getIngredientNames());
        assertFalse(beforeEdit == state.getLoadedIntolerances());
    }

    @Test
    void prepareFailViewPreservesLoadedProfileAndSelections() {
        final EditProfileViewModel viewModel = new EditProfileViewModel();
        final EditProfilePresenter presenter = new EditProfilePresenter(viewModel);

        presenter.presentLoadedProfile(new EditProfileLoadResult("Home",
                List.of(new IntoleranceInputData("Dairy", List.of("Milk")))));
        final List<IntoleranceOption> loadedBeforeFail = viewModel.getState().getLoadedIntolerances();

        presenter.prepareFailView("Saving failed. Try saving again.");

        final EditProfileState state = viewModel.getState();
        assertTrue(state.isError());
        assertEquals("Home", state.getLoadedProfileName());
        assertSame(loadedBeforeFail, state.getLoadedIntolerances());
    }

    @Test
    void prepareSuccessViewForDeleteClearsLoadedProfileAndUpdatesProfileList() {
        final EditProfileViewModel viewModel = new EditProfileViewModel();
        final EditProfilePresenter presenter = new EditProfilePresenter(viewModel);
        presenter.presentProfileList(List.of("Home", "Work"));
        presenter.presentLoadedProfile(new EditProfileLoadResult("Home",
                List.of(new IntoleranceInputData("Dairy", List.of("Milk")))));

        presenter.prepareSuccessView(new DeleteProfileOutputData("Home"));

        final EditProfileState state = viewModel.getState();
        assertFalse(state.isError());
        assertNull(state.getLoadedProfileName());
        assertNull(state.getLoadedIntolerances());
        assertEquals(List.of("Work"), state.getProfileNames());
    }
}
