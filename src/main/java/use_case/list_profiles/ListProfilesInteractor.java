package use_case.list_profiles;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

/**
 * Sorts saved display names without regard to case before sending them to the picker.
 * Keeping the sort here lets storage return names in whatever order it has them.
 */
public class ListProfilesInteractor implements ListProfilesInputBoundary {

    private final ListProfilesDataAccessInterface dataAccess;
    private final ListProfilesOutputBoundary presenter;

    public ListProfilesInteractor(ListProfilesDataAccessInterface dataAccess, ListProfilesOutputBoundary presenter) {
        this.dataAccess = dataAccess;
        this.presenter = presenter;
    }

    @Override
    public void execute() {
        final List<String> names = new ArrayList<>(dataAccess.listProfileNames());
        names.sort(Comparator.comparing(name -> name.toLowerCase(Locale.ROOT)));
        presenter.presentProfileList(names);
    }
}
