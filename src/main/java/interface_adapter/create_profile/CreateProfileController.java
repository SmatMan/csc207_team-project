package interface_adapter.create_profile;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import entity.Intolerance;
import interface_adapter.IntoleranceOption;
import use_case.create_profile.CreateProfileInputBoundary;
import use_case.profile_shared.IntoleranceCatalogue;
import use_case.profile_shared.IntoleranceInputData;
import use_case.profile_shared.ProfileSubmissionData;

/**
 * Gives the Profile tab the categories for its checklist and forwards submissions
 * to the interactor. It handles the conversion between view data and use case data.
 */
public class CreateProfileController {

    private final CreateProfileInputBoundary createProfileUseCaseInteractor;
    private final IntoleranceCatalogue catalogue;

    public CreateProfileController(CreateProfileInputBoundary createProfileUseCaseInteractor,
                                    IntoleranceCatalogue catalogue) {
        this.createProfileUseCaseInteractor = createProfileUseCaseInteractor;
        this.catalogue = catalogue;
    }

    /**
     * Returns the categories and ingredient names for the checklist.
     * @return the available intolerance categories
     */
    public List<IntoleranceOption> getAvailableIntolerances() {
        final List<IntoleranceOption> options = new ArrayList<>();
        for (Intolerance intolerance : catalogue.getAvailableIntolerances()) {
            final List<String> ingredientNames = new ArrayList<>();
            intolerance.getIngredients().forEach(ingredient -> ingredientNames.add(ingredient.getName()));
            options.add(new IntoleranceOption(intolerance.getName(), ingredientNames));
        }
        return options;
    }

    /**
     * Converts the checked ingredients into {@link IntoleranceInputData} and sends
     * the submission to the interactor.
     * @param profileName the submitted profile name
     * @param selectionsByCategory each ticked category's name, mapped to its ticked ingredient names
     */
    public void createProfile(String profileName, Map<String, List<String>> selectionsByCategory) {
        final List<IntoleranceInputData> intolerances = new ArrayList<>();
        selectionsByCategory.forEach((category, ingredientNames) ->
                intolerances.add(new IntoleranceInputData(category, ingredientNames)));
        createProfileUseCaseInteractor.execute(new ProfileSubmissionData(profileName, intolerances));
    }
}
