# Use Cases 1 and 6: Pantry and expiring ingredients

Lead: Arjun Mehandiratta

## The build

**Use Case 1** lets the user add, remove and view the ingredients they have at home. The pantry is saved to
`pantry.json`, so it is still there the next time the app opens.

**Use Case 6** lets the user mark ingredients that are about to go off, so recipes that use them come first.
Each pantry row has a small clock toggle beside the remove button. Clicking it marks the ingredient, and the row
shows an "Expiring" tag. Clicking again unmarks it. Marks are saved with the pantry. A separate ordering rule,
`ExpiringFirstOrdering`, sorts recipes that use more expiring ingredients to the top. It will plug into recipe
search (Use Case 7, PR #20) once that is merged.

![The Ingredients tab with Milk marked as expiring](images/pantry-expiring.png)

## Flow: add an ingredient (Use Case 1)

```mermaid
sequenceDiagram
    actor User
    participant View as PantryPanel / AddIngredientPanel
    participant C as PantryController
    participant I as AddIngredientInteractor
    participant E as Pantry (entity)
    participant D as FilePantryDataAccessObject
    participant P as PantryPresenter
    participant VM as PantryViewModel

    User->>View: picks "Eggs"
    View->>C: addIngredient("Eggs")
    C->>I: execute(AddIngredientInputData)
    alt name is blank
        I->>P: prepareFailView("Ingredient name cannot be empty.")
    else
        I->>D: getPantry()
        I->>E: add(new Ingredient("Eggs"))
        alt already in the pantry
            E-->>I: false
            I->>P: prepareFailView("Eggs is already in your pantry.")
        else added
            E-->>I: true
            I->>D: save(pantry) → pantry.json
            I->>P: prepareSuccessView(PantryOutputData)
        end
    end
    P->>VM: update PantryState, notifyStateChanged()
    VM->>View: stateChanged() → redraw rows / error
```

## Flow: mark an ingredient as expiring (Use Case 6)

```mermaid
sequenceDiagram
    actor User
    participant View as PantryPanel
    participant C as PantryController
    participant I as SetExpiringInteractor
    participant E as Pantry (entity)
    participant D as FilePantryDataAccessObject
    participant P as PantryPresenter
    participant VM as PantryViewModel

    User->>View: clicks the clock on "Milk"
    Note over View: asks for the opposite of what the<br/>view model shows (target state, not "toggle")
    View->>C: setExpiring("Milk", true)
    C->>I: execute(SetExpiringInputData("Milk", true))
    alt name is blank
        I->>P: prepareFailView("No ingredient was chosen.")
    else
        I->>D: getPantry()
        I->>E: setExpiring(Milk, true)
        alt Milk is not in the pantry
            E-->>I: false
            I->>P: prepareFailView("Milk is not in your pantry.")
        else marked
            E-->>I: true
            I->>D: save(pantry) → pantry.json gains "expiring": ["Milk"]
            I->>P: prepareSuccessView(PantryOutputData with expiring names)
        end
    end
    P->>VM: update PantryState (ingredients + expiring names)
    VM->>View: stateChanged() → "Expiring" tag, filled clock
```

## Flow: expiring-first ordering (Use Case 6, part 2)

```mermaid
flowchart LR
    S[Recipe search interactor] -->|getExpiringIngredientNames| X[ExpiringIngredientsDataAccessInterface]
    X -.implemented by.-> D[FilePantryDataAccessObject]
    S -->|"new ExpiringFirstOrdering(names)"| O["ExpiringFirstOrdering<br/>(Comparator of Recipe)"]
    O -->|"thenComparing(existing order)"| R[Sorted recipes → presenter]
```

## Classes

| Layer | Use Case 1 | Use Case 6 |
|---|---|---|
| Entity | `Pantry` (uses `Ingredient`) | `Pantry`: expiring set, `setExpiring`, `isExpiring`, `getExpiringIngredients` |
| Use case | `load_pantry`, `add_ingredient`, `remove_ingredient`; shared `pantry/PantryOutputData` | `set_expiring` (boundary, data, interactor, output boundary, DAI); `prioritize_expiring/ExpiringFirstOrdering` + `ExpiringIngredientsDataAccessInterface` |
| Interface adapters | `PantryController`, `PantryPresenter`, `PantryState`, `PantryViewModel` | same classes: `setExpiring`, expiring names in state |
| Data access | `FilePantryDataAccessObject` (`pantry.json`), `InMemoryPantryDataAccessObject` | both implement the two new DAIs; `"expiring"` array in the file |
| View | `PantryPanel` | clock toggle + "Expiring" tag in `PantryPanel` |

## Decisions and alternatives

| Decision | Why | Alternative considered |
|---|---|---|
| `Pantry` is an ordered set of the existing `Ingredient` entity | Reuses the team's entity; duplicates are rejected case-insensitively through `Ingredient.equals`. Order of adding is kept for display. | A new pantry-item class duplicating `Ingredient`. |
| Separate `load_pantry` use case | The saved pantry shows on startup through the same presenter path as everything else (mirrors `load_profile`). | Having the view read the file, which breaks the Dependency Rule. |
| One shared `PantryOutputData` of plain strings | All pantry use cases report the same snapshot; the presenter never touches entities. | Passing `Pantry` to the presenter, which leaks an entity outward. |
| One shared `PantryPresenter` implementing every pantry output boundary | They all update the same screen; each use case still has its own boundary interface (ISP). | One presenter per use case, all identical. |
| Failures go to `prepareFailView`, never exceptions | Blank names, duplicates and "not in pantry" are normal user situations; the view shows a message. | Throwing, which forces try/catch into the UI. |
| Expiring marks live in `Pantry` as a set, not a field on `Ingredient` | "Expiring" is a fact about *my* pantry, not about the food. `Ingredient` stays an immutable value object, and `Pantry` enforces "expiring ⊆ pantry" in one place (marking a missing item returns false; removing clears the mark; loading drops stale marks). | `Ingredient.expiring`: mutates a shared value type, and two equal ingredients could disagree. |
| A boolean "expiring soon", not an expiry date | The goal is prioritising, not date tracking. No date entry, validation or clock-dependent tests. | Storing a date and computing "soon". |
| `set_expiring` takes an explicit target state | Idempotent: repeating "mark Milk" (e.g. a double click) gives the same result. | A `toggle(name)` whose result depends on hidden state. |
| A new use case rather than extending add/remove | **Open/Closed**: the existing use cases are untouched. **SRP**: one interactor per user goal. | A flag on add-ingredient. |
| Old `pantry.json` files still load | A missing `"expiring"` key means nothing is marked; no migration step. | Requiring the key, which breaks existing users' files. |
| `ExpiringFirstOrdering` is a `Comparator<Recipe>` (**Strategy**) | A swappable ordering rule: search code can chain it (`expiringFirst.thenComparing(existing)`) without changing (Open/Closed), and it is tested alone. | Sorting code written inside the search interactor. |
| Ties compare as 0 and rely on a stable sort | Expiring-first is only the primary key; it never scrambles the API's or the search's existing order. | Tie-breaking by name or id. |
| Search gets names through a one-method `ExpiringIngredientsDataAccessInterface` | **Interface Segregation + Dependency Inversion**: the search depends on one question, not on the pantry DAO or the `Pantry` entity. | Passing the pantry DAO or `Pantry` into the search. |
| The view only calls the controller and redraws from the view model | Keeps all decisions in the use case; the view is easy to swap or restyle. | Letting the view edit the pantry directly. |
| Expiring toggle always visible; remove still appears on hover | The shared `HoverRow` component reveals one child; it was left untouched and the toggle doubles as the state indicator. | Changing a teammate's component. |

## Testing and evidence

- Tests: `PantryTest`, `LoadPantryInteractorTest`, `AddIngredientInteractorTest`, `RemoveIngredientInteractorTest`,
  `SetExpiringInteractorTest`, `ExpiringFirstOrderingTest`, `FilePantryDataAccessObjectTest` (temp files, including
  an old `pantry.json` without `"expiring"`).
- Line coverage (JaCoCo 0.8.16): 100% for `Pantry` and every class in `load_pantry`, `add_ingredient`,
  `remove_ingredient`, `pantry`, `set_expiring` and `prioritize_expiring`.
  ```
  ./mvnw clean org.jacoco:jacoco-maven-plugin:0.8.16:prepare-agent test org.jacoco:jacoco-maven-plugin:0.8.16:report
  # → target/site/jacoco/index.html
  ```
- Checkstyle (`sun_checks.xml`, report goal): the only warnings left in these files are the team-wide package
  names (`use_case`, `interface_adapter`, `data_access` contain `_`) and the shared `data_access` package-info.
  ```
  ./mvnw org.apache.maven.plugins:maven-checkstyle-plugin:3.6.0:checkstyle -Dcheckstyle.config.location=sun_checks.xml
  # → target/reports/checkstyle.html
  ```
