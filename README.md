# Leftasty

## Team Information

[Archived Project Google Docs Link](https://docs.google.com/document/d/1_SdBBDG2W2mms3sfqU-FKWBU6JN7IfM8zoO38baLJZI/edit?usp=sharing)

### Team Members

- Dion Machado
- Alex Davydenko
- Arjun Mehandiratta
- Michael Bayato
- Saihaan Selim

---

## Project Description

### Domain

Food and cooking.

Leftasty is a desktop app for deciding what to cook with what you already have. You keep a pantry of the ingredients at home, flag the ones that are about to go off, and search for recipes that use what's in the pantry, ranked so the ones needing the fewest extra groceries come first. Recipes can be narrowed by dish type and cuisine, and opening one shows its steps and ingredient amounts. You can also save named dietary profiles listing the foods you avoid, grouped by intolerance (e.g. dairy, gluten), so a household can keep separate restriction lists.

---

## User Stories

### User Story 1

As a student with a half-empty fridge, I want to add and remove the ingredients I have, so that the app knows what I can cook without me retyping everything each time.

*Expands into use cases: Creating items in, and modifying Pantry and Ingredient entities*

### User Story 2

As someone deciding what to cook tonight, I want recipes ranked by how few extra ingredients they need, so that I can cook without a grocery run.

### User Story 3

As someone with food allergies or dietary restrictions, I want to save, update and delete profiles of the foods I avoid, so that my household can keep separate restriction lists without re-selecting them every time.

### User Story 4

As someone who found a recipe I liked, I want to add it to my favourites and remove it later, so that I can return to meals I know work for me instead of searching again.

### User Story 5

As someone with perishable food in my fridge, I want to mark ingredients that are about to go off, so that I can prioritize recipes that use them up.

### User Story 6

I would like to use an app which is well designed and pleasant to look at.

### User Story 7

As someone adding ingredients quickly, I want the app to recognize what I type even with a misspelling or a different name for the food, so that I can find the right ingredient without exact spelling.

---

## Use Cases

### Use Case 1: Manage my pantry

- **Lead:** Arjun
- **Primary actor:** User
- **Preconditions:** None. The pantry may be empty.
- **Trigger:** The user asks to add an ingredient to, or remove one from, their pantry.
- **Success outcome:** The pantry shows the updated list of ingredients, and the same list is there the next time the app is opened.

**Main success scenario:**

1. The app opens and shows the ingredients saved from last time.
2. The user chooses an ingredient to add.
3. The system adds it to the pantry, saves the pantry and shows the updated list.
4. The user asks to remove an ingredient.
5. The system removes it, clears any "expiring" mark on it, saves the pantry and shows the updated list.

**Extensions:**

- 2a. No ingredient name was given: the system shows a message and the pantry is unchanged.
- 3a. The ingredient is already in the pantry: the system says so and the pantry is unchanged.
- 4a. The ingredient is not in the pantry: the system says so and the pantry is unchanged.

### Use Case 2: Find recipes from my pantry

- **Lead:** Dion
- **Primary actor:** User
- **Supporting actor:** Spoonacular recipe service
- **Preconditions:** The pantry contains at least one ingredient.
- **Trigger:** The user opens the recipes screen, changes the dish-type or cuisine filter, or changes their pantry (the results update automatically).
- **Success outcome:** The user sees recipes that use their pantry ingredients, ordered so the ones missing the fewest ingredients come first, each showing which ingredients they already have and which they would need to buy.

**Main success scenario:**

1. The user optionally picks a dish type and/or a cuisine.
2. The system asks the recipe service for recipes that use the pantry's ingredients and match the filters.
3. The system shows the recipes, fewest missing ingredients first.
4. The user scrolls down and the system shows more results.
5. The user opens a recipe and the system shows its summary, ingredient amounts and steps.

**Extensions:**

- 2a. The pantry is empty: the system shows no recipes and does not contact the recipe service.
- 2b. The recipe service can't be reached or refuses the request (e.g. the daily quota is used up): the system shows "Couldn't load recipes. Check your connection, or try again later."
- 5a. The recipe is no longer available: the system says so and asks the user to search again.

### Use Case 3: Manage dietary profiles

- **Lead:** Saihaan
- **Primary actor:** User
- **Preconditions:** None.
- **Trigger:** The user asks to create, load, edit or delete a named dietary profile.
- **Success outcome:** The saved profiles reflect the change, and they are still there the next time the app is opened.

**Main success scenario:**

1. The user enters a profile name and selects foods to avoid, grouped by intolerance.
2. The user asks to save the profile.
3. The system saves it and shows it in the list of saved profiles.
4. Later, the user loads the profile, changes the selected foods, and saves; the system stores the update.
5. The user deletes a profile they no longer need; the system removes it from the list.

**Extensions:**

- 2a. No name was entered: the system asks for one and nothing is saved.
- 2b. The selection is not valid for the chosen intolerances: the system explains the problem and nothing is saved.
- 3a. A profile with that name already exists: the system asks for another name.
- 3b. / 4a. / 5a. Saving or deleting fails: the system asks the user to try again and the saved profiles are unchanged.
- 4b. The profile was deleted in the meantime: the system asks the user to load it again.

### Use Case 4: Save recipes to my favourites

- **Lead:** Michael
- **Primary actor:** User
- **Trigger:** The user asks to add a recipe they are viewing to their favourites, or to remove it.
- **Success outcome:** The favourites list contains, or no longer contains, the recipe.

### Use Case 5: Use a well-designed, pleasant app

- **Lead:** Alex
- **Primary actor:** User
- **Trigger:** The user opens the app and moves between their pantry, profiles and recipes.
- **Success outcome:** Every screen shares one consistent look, responds straight away and always shows what to do next.

**Main success scenario:**

1. The app opens with one theme throughout: the same colours, fonts, spacing and icons on every screen.
2. The sidebar holds the Ingredients and Profile tabs; the main area shows recipes as a grid of cards with photos.
3. The user hovers over a recipe card and sees a preview; clicking it opens the recipe, and the sidebar switches to that recipe's ingredients.
4. Slow work (searching for recipes, loading photos) runs in the background, so the window never freezes, and more recipes load as the user scrolls.

**Extensions:**

- 1a. There is nothing to show yet (an empty pantry, no recipes found): the screen explains why and what to do next instead of staying blank.
- 4a. Recipes can't be loaded: the system shows a clear message and a way to try again, keeping anything already shown.

### Use Case 6: Mark ingredients as expiring

- **Lead:** Arjun
- **Primary actor:** User
- **Preconditions:** The ingredient is in the user's pantry.
- **Trigger:** The user marks or unmarks an ingredient as expiring soon.
- **Success outcome:** The ingredient is shown as expiring (or no longer expiring), and the mark is still there the next time the app is opened.

**Main success scenario:**

1. The user marks a pantry ingredient as expiring soon.
2. The system records the mark, saves the pantry, and shows the ingredient tagged as expiring.
3. Later, the user unmarks it; the system clears the mark and saves.

**Extensions:**

- 1a. The ingredient is not in the pantry: the system says so and nothing changes.
- 1b. The user marks an ingredient that is already marked: nothing changes.

*Next step:* recipe search will list recipes that use more of the expiring ingredients first. The ordering rule is built and tested but not yet connected to recipe search (see Known Limitations).

### Use Case 7: Search for an ingredient to add

- **Lead:** Alex
- **Primary actor:** User
- **Trigger:** The user types part of an ingredient's name while adding to the pantry.
- **Success outcome:** The user sees matching ingredients and can pick one to add (continuing in Use Case 1).

**Main success scenario:**

1. The user types a name, such as "brwn rice" or "prawns".
2. The system shows the best-matching known ingredients, from exact matches through alternative names (e.g. "prawns" → Shrimp) to likely misspellings (e.g. "brwn rice" → Brown rice).
3. The user picks one and it is added to the pantry.

**Extensions:**

- 2a. Nothing matches: the system says no ingredient matches what was typed.

---

## Minimal Viable Product (MVP)

| Team Member | MVP Use Case |
| ----------- | ------------ |
| Arjun | Use Case 1, Use Case 6 |
| Dion | Use Case 2 |
| Saihaan | Use Case 3 |
| Michael | Use Case 4 |
| Alex | Use Case 5, Use Case 7; the front end shared by all use cases (theme, sidebar, views) |

---

## Entities

- **Ingredient**: a food, identified by its name (matched without regard to capitalization). Immutable.
- **Pantry**: the ingredients the user has at home, in the order they were added, plus which of them are marked as expiring soon. An ingredient can only be marked as expiring if it is in the pantry.
- **KnownIngredient**: an ingredient the app recognizes when searching, with its category (e.g. "Grains") and alternative names (e.g. "prawns" for Shrimp).
- **Intolerance**: a named group of foods to avoid, such as Dairy or Gluten.
- **UserProfile**: a named dietary profile: the intolerances it covers and the specific foods excluded.
- **Recipe**: a recipe found by search: name, photo, cooking time, diets, all its ingredients, which of them the user already has (used) and which they would need (missing), and its steps.
- **RecipeList**: a named list of saved recipes, stored by recipe id.
- **FavouriteList**: a special recipe list for favourites.

```mermaid
classDiagram
    class Ingredient {
        -String name
    }
    class Pantry {
        -Set~Ingredient~ ingredients
        -Set~Ingredient~ expiring
        +add(Ingredient) boolean
        +remove(Ingredient) boolean
        +setExpiring(Ingredient, boolean) boolean
    }
    class KnownIngredient {
        -String category
        -List~String~ aliases
    }
    class Intolerance {
        -String name
    }
    class UserProfile {
        -String name
        -Set~Ingredient~ excluded
    }
    class Recipe {
        -int id
        -String name
        -int readyInMinutes
        -List~String~ instructions
    }
    class RecipeList {
        -String name
        -List~String~ recipeIds
    }
    class FavouriteList
    Pantry o-- Ingredient
    KnownIngredient --> Ingredient
    Intolerance o-- Ingredient
    UserProfile o-- Intolerance
    UserProfile o-- Ingredient : excluded
    Recipe o-- Ingredient : used / missing
    RecipeList --> Recipe : by id
    FavouriteList --|> RecipeList
```

---

## API Usage

**API Name:** Spoonacular Food API (`complexSearch` endpoint)

**Documentation:** [https://spoonacular.com/food-api/docs](https://spoonacular.com/food-api/docs)

**How it is used in the program:**

- **Recipe search (Use Case 2):** one `GET https://api.spoonacular.com/recipes/complexSearch` request per search. It sends the pantry's ingredient names (`includeIngredients`), the optional dish type (`type`) and cuisine filters, and `sort=min-missing-ingredients`. It also asks for the full recipe information, ingredient amounts and steps in the same response, so opening a recipe needs no second call.
- **Paging:** one search fetches a batch of 20 recipes. Scrolling serves later pages from that saved batch, so it uses no extra API quota. Changing the ingredients or a filter starts a new search.
- **Ingredient list:** the app's list of known ingredients (`src/main/resources/ingredients.json`, 1,120 entries) combines hand-written entries with names collected from Spoonacular recipe results, so the names match what the API uses.
- **Failures:** network errors and non-success responses (including an exhausted daily quota) are reported to the user as a message instead of crashing.

---

## Design Diagrams

### UML Class Diagram

The entity class diagram is in [Entities](#entities). The Clean Architecture class diagram for Use Case 6 (marking an ingredient as expiring), with the call order numbered across the layers, is shown below.

![Clean Architecture diagram for Use Case 6](docs/images/uc6-clean-architecture.png)

### Sequence Diagrams

- Add an ingredient (Use Case 1) and mark an ingredient as expiring (Use Case 6): [docs/pantry-use-case.md](docs/pantry-use-case.md)
- Dietary profiles (Use Case 3): [docs/profile-use-case.md](docs/profile-use-case.md)

---

## How to Run

**Requirements:** JDK 11 or newer. Maven is not needed, because the repo includes the Maven wrapper (`mvnw`).

```bash
./mvnw compile exec:java          # run the app (Windows: mvnw.cmd compile exec:java)
./mvnw test                       # run the unit tests
./mvnw checkstyle:check           # style report using checkstyle.xml (warnings only; does not fail the build)
```

You can also open the project in IntelliJ IDEA and run `app.Main`.

**Spoonacular API key:** the key is currently a constant in `src/main/java/data_access/SpoonacularRecipeDataAccessObject.java`. The free plan has a small daily quota. If searches fail with "Couldn't load recipes", the quota has probably run out for the day. Replace the key with a new one from [spoonacular.com/food-api](https://spoonacular.com/food-api).

**Demo without the API:** to run the full app with saved recipe data instead of live API calls:

```bash
./mvnw test-compile exec:java -Dexec.mainClass=app.MockRecipesDemo -Dexec.classpathScope=test
```

It always returns the same 30 recipes. The "you have / you need" lists match a pantry of eggs, onion, garlic and tomatoes.

**Saved data:** the pantry and dietary profiles are saved to `pantry.json` and `profiles.json` in the directory you run the app from. Both are git-ignored. Delete them to start fresh.

---

## Notes


### Credits

- Icons (ingredients, and the star, timer and servings icons on recipe cards): [Fluent Emoji High Contrast](https://github.com/microsoft/fluentui-emoji) by Microsoft, MIT License (see `src/main/resources/icons/LICENSE.txt`).
- Font: [Poppins](https://github.com/itfoundry/Poppins), SIL Open Font License (see `src/main/resources/fonts/OFL.txt`).
- Recipe data: [Spoonacular API](https://spoonacular.com/food-api).
