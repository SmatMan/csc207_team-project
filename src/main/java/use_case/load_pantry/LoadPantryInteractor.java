package use_case.load_pantry;

import use_case.pantry.PantryOutputData;

/**
 * The Load Pantry Interactor.
 */
public final class LoadPantryInteractor implements LoadPantryInputBoundary {

    /** Where the saved pantry is loaded from. */
    private final LoadPantryDataAccessInterface pantryDataAccessObject;
    /** Where the pantry is reported. */
    private final LoadPantryOutputBoundary pantryPresenter;

    /**
     * Creates the interactor.
     * @param dataAccess where the saved pantry is loaded from
     * @param outputBoundary where the pantry is reported
     */
    public LoadPantryInteractor(
            final LoadPantryDataAccessInterface dataAccess,
            final LoadPantryOutputBoundary outputBoundary) {
        this.pantryDataAccessObject = dataAccess;
        this.pantryPresenter = outputBoundary;
    }

    @Override
    public void execute() {
        pantryPresenter.prepareSuccessView(
                new PantryOutputData(pantryDataAccessObject.getPantry()));
    }
}
