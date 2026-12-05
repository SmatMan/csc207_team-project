# Use Case 3: User Profiles (Create, List, Load, Edit, Delete)

Lead: Saihaan Selim

## Scope

User profiles let a user name a profile and save the intolerance categories and specific ingredients they want to exclude (for example, selecting `Milk` under `Dairy` while leaving `Butter` unselected, or creating a profile with no restrictions).

This use case covers:
- **Create** a new named profile (`use_case.create_profile`)
- **List** saved profile names for the picker (`use_case.list_profiles`)
- **Load and edit** an existing profile's excluded ingredients (`use_case.edit_profile`)
- **Delete** an existing profile (`use_case.delete_profile`)

Diet presets, meal plans, and saved or favourited recipes remain separate use cases.

## How It Works

### Validation & Profile Building (`use_case.profile_shared`)
1. **Normalize the profile name:** Reject a missing or blank name, trim surrounding whitespace, and lowercase with `Locale.ROOT` for storage keys (`Home` and `home` refer to the same profile while preserving `Home` for display).
2. **Validate selections (`IntoleranceSelectionValidator.buildIntolerances`):** Category names are matched case-insensitively against `IntoleranceCatalogue`. Each submitted category must exist, appear at most once, contain at least one ingredient, and only include ingredients that belong to that category. Case-insensitive duplicate ingredients within one category are rejected (`Ingredient` equality), while the same ingredient may appear under two different catalogue categories.
3. **Build the profile (`UserProfile.withAllExcluded`):** `new UserProfile(name, intolerances)` intentionally starts with no exclusions; `UserProfile.withAllExcluded(name, intolerances)` constructs the profile and marks every selected ingredient as excluded.

### Persistence (`FileProfileDataAccessObject`)
Profiles are persisted to `profiles.json` as a JSON object keyed by normalized lowercase name. Each profile use case depends only on its own small interface (ISP), all implemented by `FileProfileDataAccessObject`:
- `CreateProfileDataAccessInterface`: `saveIfNameAvailable(normalizedName, profile)` returns `false` if the name is already taken.
- `EditProfileDataAccessInterface`: `getByNormalizedName(normalizedName)` and `replace(normalizedName, profile)`.
- `DeleteProfileDataAccessInterface`: `deleteIfExists(normalizedName)`.
- `ListProfilesDataAccessInterface`: `listProfileNames()`.

Storage I/O failures throw the checked `ProfileStorageException`, which interactors catch and turn into user-facing error messages.

## Java Interfaces and Data

### Entities (`entity`)
- `UserProfile(String name, List<Intolerance> intolerances)` — stores trimmed display name and unmodifiable intolerances; `UserProfile.withAllExcluded(name, intolerances)` also marks all category ingredients excluded.
- `Intolerance(String name, List<Ingredient> ingredients)` — validates non-blank name, non-empty ingredient list, and no duplicate ingredients.

### Shared (`use_case.profile_shared`)
- `ProfileSubmissionData(String profileName, List<IntoleranceInputData> intolerances)`
- `IntoleranceInputData(String categoryName, List<String> ingredientNames)`
- `ProfileResultData(String profileName, List<IntoleranceInputData> intolerances)` (plus 1-arg constructor defaulting to `List.of()`)
- `IntoleranceCatalogue`: `List<Intolerance> getAvailableIntolerances()`
- `ProfileStorageException`

### Create (`use_case.create_profile`)
- `CreateProfileInputBoundary`: `void execute(ProfileSubmissionData inputData)` (`CreateProfileInteractor`)
- `CreateProfileOutputBoundary`: `prepareSuccessView(ProfileResultData)`, `prepareFailView(String)`

### Edit, Load, List, Delete
- `EditProfileInputBoundary`: `loadProfile(String profileName)`, `editProfile(ProfileSubmissionData inputData)` (`EditProfileInteractor`)
- `EditProfileOutputBoundary`: `presentLoadedProfile(EditProfileLoadResult)`, `prepareLoadFailView(String)`, `prepareSuccessView(ProfileResultData)`, `prepareFailView(String)`
- `ListProfilesInputBoundary`: `void execute()` (`ListProfilesInteractor`, sorts display names case-insensitively)
- `ListProfilesOutputBoundary`: `presentProfileList(List<String> profileNames)`
- `DeleteProfileInputBoundary`: `void execute(DeleteProfileInputData inputData)` (`DeleteProfileInteractor`)
- `DeleteProfileOutputBoundary`: `prepareSuccessView(DeleteProfileOutputData)`, `prepareFailView(String)`
