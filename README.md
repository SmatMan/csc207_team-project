# Leftasty

## Team Information

[Project Google Docs Link](https://docs.google.com/document/d/1_SdBBDG2W2mms3sfqU-FKWBU6JN7IfM8zoO38baLJZI/edit?usp=sharing)

### Team Members

- Dion Machado 

- Alex Davydenko

- Arjun Mehandiratta

- Michael Bayato

- Saihaan Selim 

---

## Project Description

### Domain

This project is an application where you can input ingredients that you have in your pantry, fridge, or house, and you can get custom recipes based on preferences such as dish type, cultural, dietary restrictions, and more. The application also allows you to store, favourite and delete recipes. 

---

## User Stories

### User Story 1

As a student with a half-empty fridge, I want to add, edit and remove the ingredients I have, so that the app knows what I can cook without me retyping everything each time.

*Expands into use cases: Creating items in, and modifying Pantry and Ingredient entities*

### User Story 2

As someone deciding what to cook tonight, I want recipes ranked by how few ingredients they need so I can cook without having to do a grocery run.

*Expands into use case: findByIngredients API call to Spoonacular*

### User Story 3

As someone with food allergies or dietary restrictions, I want to create, load, update, and delete saved profiles of ingredients I avoid so my household can keep separate restriction lists without re-selecting them every time.

*Expands into use case: creating, listing, loading, editing, and deleting `UserProfile` entities that store excluded `Ingredient` items grouped by `Intolerance` category*
### User Story 4

As someone who found a recipe I liked, I want to favourite it and delete it later, so that I can return to meals I know work for me instead of searching again.

*Expands into use cases: Storing recipes in lists, deleting recipes in lists*
### User Story 5

I have a lot of perishable ingredients in my fridge. I want to prioritize recipes that use up my expiring ingredients.

*Expands into use cases: Mark specific ingredients as expiring; Sort recipes by ones that use up the most expiring ingredients*

### User Story 6

I don't want to go through the effort of adding all the ingredients, I just want to use the app as a recipe searcher.

*Expands into use case: Search bar shows "search recipes" when no ingredients are in pantry*

---

## Use Cases

### Use Case 1
Goal: Add, remove and view the ingredients I have at home, and have them remembered the next time I open the app.

Lead: Arjun
### Use Case 2

Goal: Filter recipes from spoonacular with a `findByIngredients` API call passing `Ingredient` entities in `Pantry` entity.

Lead: Dio
### Use Case 3

Goal: Full CRUD for `UserProfile` entities (`create_profile`, `list_profiles`, `edit_profile`, `delete_profile`) so users can create named profiles, load saved profiles into the checklist, edit excluded `Ingredient` selections within `Intolerance` categories, and delete profiles they no longer need.

Lead: Saihaan 
> **Note:** the restriction categories and ingredients in `src/main/resources/restrictions.json` are a **placeholder**. More or fewer will be added once Dion's Spoonacular API calls produce the full list of ingredients, so the names match what the API uses.

### Use Case 4

Goal: Storing/saving/deleting `Recipe` entities in `RecipeList`

Lead: Michael
### Use Case 5

Goal: Creating/Deleting `RecipeList` entities

### Use Case 6

Goal: Mark ingredients that are about to go off, and see recipes that use them first.

Lead: Arjun

### Use Case 7

Goal: Search the known ingredients while adding to the pantry, matching what the user types to a `KnownIngredient` by exact name, prefix, alias (e.g. "prawns" → Shrimp, "basmati rice" → White rice) or misspelling (e.g. "brwn rice" → Brown rice).

Lead: Alex

> **Note:** the ingredient list in `src/main/resources/ingredients.json` is a **placeholder** until Dion's Spoonacular API calls produce the full list of ingredients.

---

## Minimal Viable Product (MVP)

| Team Member | MVP Use Case           |
| ----------- | ---------------------- |
| Arjun       | Use Case 1, Use Case 6 |
| Dio         | Use Case 2             |
| Saihaan        | Use Case 3; )      |
| Michael     | Use Case 4             |
| Alex        | Use Case 7; produce a front end independent from the data (theme, sidebar, views) |
|             |                        |
|             |                        |


---

## Entities

### Entity 1
### Entity 2

(Add additional entities as needed.)

---

## API Usage

**API Name:**

**Documentation:** [Link](https://spoonacular.com/food-api)

**How it is used in the program:**

---

## Design Diagrams

### UML Class Diagram

### Sequence Diagrams

---

## How to Run

[Instructions for running the program.]

---

## Notes

[Any additional project information.]

### Credits

- Icons (ingredients, and the star, timer and servings icons on recipe cards): [Fluent Emoji High Contrast](https://github.com/microsoft/fluentui-emoji) by Microsoft, MIT License (see `src/main/resources/icons/LICENSE.txt`).
- Font: [Poppins](https://github.com/itfoundry/Poppins), SIL Open Font License (see `src/main/resources/fonts/OFL.txt`).
Annotations
