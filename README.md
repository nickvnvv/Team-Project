# Recipe Organizer

## Team Information

### Team Members
- Nick Vatev
- Ali Ismail
- Vedant Kansara

---

## Project Description

### Domain
Home cooks collect recipes from many places (family notes, websites, cookbooks) and then
struggle to find them again. **Recipe Organizer** is a Java Swing desktop app that keeps a
personal recipe collection in one place. Users can save their own recipes, search them by
name or ingredient, organize them into categories, and discover new meals from the free
[TheMealDB](https://www.themealdb.com/api.php) recipe database. The collection is stored
locally in `recipes.json`, so it is still there the next time the app starts.

The code follows **Clean Architecture** and **SOLID**: business rules (entities and use
cases) know nothing about Swing, files or the network.

---

## User Stories

| # | User Story | Owner |
|---|------------|-------|
| 1 | **Save Recipes:** As a user, I want to create and save my own recipes so that I can easily access them in the future. | Nick Vatev |
| 2 | **Search Recipes:** As a user, I want to search for recipes by name or ingredient so that I can quickly find something I want to cook. | Ali Ismail |
| 3 | **Organize Recipes:** As a user, I want to categorize my recipes so that I can keep my collection organized. | Vedant Kansara |
| 4 | **Discover Recipes:** As a user, I want to find new recipes using an external recipe database so that I can discover meals I haven't tried before. | Ali Ismail |
| 5 | **Edit Recipes:** As a user, I want to edit or delete saved recipes so that I can keep my collection up to date. | TBD (post-MVP) |
| 6 | **View Recipe Details:** As a user, I want to view a recipe's ingredients, instructions, and preparation time so that I can follow it while cooking. | Ali Ismail (details panel in Search and Discover) |

---

## Use Cases

### Use Case 1: Add Recipe (Nick Vatev, issue #1)
**Actor:** User
**Description:** Allows the user to create and save a recipe.

Main Flow:
1. The user selects the option to add a recipe.
2. The application displays a form for recipe information.
3. The user enters the recipe name, ingredients, instructions, and preparation time.
4. The user submits the form.
5. The application validates and saves the recipe.
6. The application confirms that the recipe was saved.

Alternative Flow: If required fields are missing, the application displays an error message.

Validation: name, at least one ingredient line (e.g. `2 cup flour`) and instructions are
required; the preparation time must be a positive whole number of minutes; the name must not
already be used (ignoring case). Category is optional. Saved recipes get source `User`.

### Use Case 2: Search Recipes (Ali Ismail, issue #4)
**Actor:** User
**Description:** Allows the user to search their saved recipes.

Main Flow:
1. The user enters a recipe name or ingredient.
2. The application searches the saved recipe collection.
3. The application displays matching recipes.
4. The user selects a recipe to view its details.

Alternative Flow: If no matching recipes are found, the application displays an appropriate message.

### Use Case 3: Categorize Recipes (Vedant Kansara, issue #2)
**Actor:** User
**Description:** Allows the user to assign categories to saved recipes.

Main Flow:
1. The user selects a saved recipe.
2. The user chooses a category.
3. The application updates the recipe's category.
4. The user can filter recipes by category.

### Use Case 4: Discover Recipes (Ali Ismail, issue #5)
**Actor:** User
**Description:** Allows the user to discover recipes using an external API.

Main Flow:
1. The user enters a keyword or ingredient.
2. The application sends a request to the external recipe API.
3. The API returns matching recipes.
4. The application displays the results.
5. The user selects a recipe to view additional information.

Alternative Flow: If the API is unavailable, the application displays an error message.

### Use Case 5: Edit or Delete Recipe (post-MVP, issue #3)
**Actor:** User
**Description:** Allows the user to modify or remove recipes from their collection.

Main Flow:
1. The user selects a saved recipe.
2. The user chooses to edit or delete it.
3. For editing, the application displays the existing information and allows changes.
4. For deletion, the application requests confirmation.
5. The application saves the changes or removes the recipe.

---

## Minimal Viable Product (MVP)

| Team Member | MVP Use Case | Issue | Status |
|-------------|--------------|-------|--------|
| Ali Ismail | Project base (entities, persistence, app shell) | #6 | Done, in review (PR #7) |
| Nick Vatev | Add Recipe | #1 | Done, in review (PR #11) |
| Ali Ismail | Search Recipes | #4 | Done, in review (PR #8) |
| Vedant Kansara | Categorize Recipes | #2 | Done. Assign or change a saved recipe's category, keep the change across restarts, and filter saved recipes by category. |
| Ali Ismail | Discover Recipes (TheMealDB) | #5 | Done, in review (PR #9) |
| TBD | Edit or Delete Recipe | #3 | Post-MVP |

---

## Entities

| Entity | Attributes | Responsibilities |
|--------|------------|------------------|
| `Recipe` | `recipeId`, `name`, `ingredients`, `instructions`, `preparationTimeMinutes`, `category`, `source` | Stores one recipe; `matches(query)` decides whether it matches a search (case-insensitive, on its name or any ingredient name). |
| `Ingredient` | `name`, `quantity`, `unit` | Stores one ingredient line; a recipe has many. |
| `RecipeCollection` | recipes (keyed by id, insertion order) | `add`, `remove(id)`, `findById`, `getAll`, `search(query)`. |
| `RecipeFactory` | | Creates recipes and generates their unique (UUID) ids (Factory pattern). |

Entities contain no Swing, file or network code.

---

## How to Run

**Requirements:** JDK 11 or newer and Maven 3.6+ (or IntelliJ IDEA, which bundles Maven).

From the project root:

```bash
mvn compile exec:java     # launch the app
mvn test                  # run all tests and write the coverage report
mvn checkstyle:check      # check code style against mystyle.xml
mvn verify                # tests + checkstyle together
```

The coverage report is written to `target/site/jacoco/index.html`.

**In IntelliJ IDEA:** File > Open > select this folder (it is imported as a Maven project).
Run `src/main/java/app/Main.java` with the working directory set to the project root (the
default) so that the app finds `recipes.json`. To see style warnings while you type, install
the *CheckStyle-IDEA* plugin and add `mystyle.xml` as the active configuration.

The app reads and writes `recipes.json` in the working directory. The repository ships with
six sample recipes.

---

## Project Structure

```
src/main/java
├── app/                 AppBuilder (wires everything together) and Main
├── entity/              Enterprise business rules: Recipe, Ingredient, RecipeCollection, RecipeFactory
├── use_case/            Application business rules, one sub-package per use case
├── interface_adapter/   Controllers, Presenters, ViewModels/States, ViewManagerModel
├── data_access/         Implementations of the use cases' data access interfaces (file, API)
└── view/                Swing panels, ViewManager (CardLayout) and NavigationBar
src/test/java            JUnit 5 tests, mirroring the main packages
recipes.json             The saved recipe collection
mystyle.xml              Checkstyle configuration (CSC207 rules)
```

| Layer (inner to outer) | Package | What lives there | May depend on |
|------------------------|---------|------------------|---------------|
| Entities | `entity` | Core business objects and rules | nothing |
| Use cases | `use_case.<name>` | Interactor, Input/Output Boundary, Input/Output Data, Data Access Interface | `entity` |
| Interface adapters | `interface_adapter` | Controller, Presenter, ViewModel, State | `use_case` |
| Frameworks and drivers | `view`, `data_access`, `app` | Swing, JSON file, HTTP, and the wiring code | inner layers |

Dependencies always point inwards. Interactors talk to the outside world only through
interfaces they own (Dependency Inversion), so they can be tested with fakes.

---

## How to Add Your Use Case

This is the checklist for adding a new use case (Nick: Add Recipe, Vedant: Categorize
Recipes). Work on your own branch, e.g. `feature/add-recipe`, and open a PR.

1. **Use case layer:** create `src/main/java/use_case/<your_use_case>/` with
   `XInputData`, `XInputBoundary` (`void execute(XInputData)`), `XOutputData`,
   `XOutputBoundary` (`prepareSuccessView`, `prepareFailView`), `XInteractor`, and
   `XDataAccessInterface` containing **only** the methods your interactor needs.
   - Add Recipe: `AddRecipeDataAccessInterface` with `void save(Recipe recipe)` (and an
     `existsByName` check if you need one).
   - Categorize Recipes: `CategorizeRecipeDataAccessInterface` with get/update methods,
     e.g. `Recipe getRecipe(String recipeId)` and `void updateRecipe(Recipe recipe)`.
2. **Data access:** add your interface to the `implements` list of
   `data_access.FileRecipeDataAccessObject` and implement its methods using
   `getCollection()`. Every method that changes recipes must call `persist()` so the file
   stays up to date.
3. **Interface adapters:** create `interface_adapter/<your_use_case>/` with `XController`,
   `XPresenter` (implements `XOutputBoundary`), `XState` and `XViewModel extends ViewModel<XState>`.
4. **View:** create `view/XView extends JPanel implements PropertyChangeListener`. It calls
   the controller on button clicks and redraws itself in `propertyChange`.
5. **Wiring:** in `app.AppBuilder` add `addXView()` (create the view model and view, then
   call `addView(view, viewModel.getViewName(), "Button label")`) and `addXUseCase()`
   (create presenter, interactor and controller, passing the shared
   `recipeDataAccessObject` and `recipeFactory`). Call both from `app.Main`.
6. **Tests:** add `src/test/java/use_case/<your_use_case>/XInteractorTest` using an
   in-memory fake DAO and an anonymous presenter (see `SearchRecipesInteractorTest`).
   Run `mvn test` and check `target/site/jacoco/index.html` shows 100% line coverage for
   your package. Run `mvn verify` to make sure Checkstyle passes.
7. Open a PR into `main` with "Closes #<your issue>" and request a review.

---

## API Usage

**API Name:** TheMealDB (free test API key `1`, no sign-up needed)
**Documentation:** https://www.themealdb.com/api.php
**Successfully called:** yes, on 2026-12-05 (`search.php?s=arrabiata` returned HTTP 200 with
"Spicy Arrabiata Penne", id 52771; a search with no matches returns `{"meals":null}`).

**How it is used in the program (Discover Recipes):**

| Endpoint | Used for |
|----------|----------|
| `https://www.themealdb.com/api/json/v1/1/search.php?s=<keyword>` | Find meals whose name contains the keyword |
| `https://www.themealdb.com/api/json/v1/1/lookup.php?i=<id>` | Fetch one meal again when the user saves it |

- `data_access.MealDbRecipeDataAccessObject` sends the requests with **OkHttp** and parses the
  JSON with **org.json**. It *adapts* each meal (`strMeal`, `strCategory`, `strInstructions`,
  `strIngredient1..20`, `strMeasure1..20`) into our `Recipe` and `Ingredient` entities. Measures
  such as `"1 1/2 cups"` or `"200g"` are split into a quantity and a unit.
- Discovered recipes get the id `mealdb-<idMeal>` and the source `TheMealDB`, so saving the same
  meal twice is detected.
- **Alternative flow:** if the network or API fails, the user sees *"TheMealDB is unavailable
  right now. Please check your internet connection and try again."*. If there are no results,
  they see *"No recipes found on TheMealDB for "<keyword>"."*.
- Requests run on a background thread so the window never freezes. Unit tests use a fake
  API (no network).

---

## Persistence

`data_access.FileRecipeDataAccessObject` stores the whole collection in `recipes.json`
(org.json). It loads every recipe when the app starts and rewrites the file after every
change, so saved recipes are still there the next time the app starts. It implements one small
interface per use case (Interface Segregation):

| Interface | Methods | Used by |
|-----------|---------|---------|
| `SearchRecipesDataAccessInterface` | `getAllRecipes()` | Search Recipes |
| `SaveDiscoveredRecipeDataAccessInterface` | `existsById(id)`, `save(recipe)` | Discover Recipes (save) |
| `AddRecipeDataAccessInterface` | `existsByName(name)`, `save(recipe)` | Add Recipe |
| `CategorizeRecipeDataAccessInterface` | `getRecipe(recipeId)`, `updateRecipe(recipe)`, `getAllRecipes()` | Categorize Recipes |

---

## Design Patterns

| Pattern | Where | Why |
|---------|-------|-----|
| **Observer** | `ViewModel` (with `PropertyChangeSupport`), `ViewManagerModel`, `ViewManager`, every view | Presenters only update a view model, and the views that listen redraw themselves, so presenters never touch Swing. |
| **Builder** | `app.AppBuilder` | The app is put together step by step (`addSearchRecipesView().addSearchRecipesUseCase()...build()`), so each teammate adds a use case by adding two methods instead of editing one huge constructor. |
| **Factory** | `entity.RecipeFactory` | All recipe creation (user input, the JSON file, the API) goes through one place, which also generates the unique ids. |
| **Adapter** | `data_access.MealDbRecipeDataAccessObject` | It converts TheMealDB's JSON format into our `Recipe` entities behind `DiscoverRecipesDataAccessInterface`, so the use case never depends on the external format. |

Dependency injection through `AppBuilder` lets every interactor depend only on interfaces,
which is how the tests swap in fakes.

---

## Testing and Coverage

- JUnit 5 tests live in `src/test/java`, mirroring the main packages.
- Interactor tests follow the course style: an in-memory fake data access object plus
  anonymous presenter classes that assert on the output. The Discover tests use a
  `FakeRecipeApi`, so **no test touches the network**.
- `mvn test` writes the JaCoCo report to `target/site/jacoco/index.html`.
- Current line coverage: **100%** for `entity`, `use_case`, `use_case.search_recipes`,
  `use_case.discover_recipes` and `use_case.add_recipe`.
- `mvn verify` also runs Checkstyle (`mystyle.xml`), currently with **0 violations**.

---

## Design Diagrams

PlantUML sources are in [`docs/`](docs/). To view them, open them in IntelliJ with the
*PlantUML Integration* plugin, or paste them into https://www.plantuml.com/plantuml.

| Diagram | File |
|---------|------|
| UML class diagram of the entities | [`docs/entities.puml`](docs/entities.puml) |
| Search Recipes Clean Architecture engine | [`docs/search-recipes-ca.puml`](docs/search-recipes-ca.puml) |
| Search Recipes sequence diagram | [`docs/search-recipes-sequence.puml`](docs/search-recipes-sequence.puml) |

---

## Screenshots

_To be added before the presentation (save them in `docs/screenshots/`):_
- [ ] Search My Recipes: results for "tomato" with a recipe's details open
- [ ] Search My Recipes: "No recipes found" message
- [ ] Discover Recipes: TheMealDB results for "pasta"
- [ ] Discover Recipes: "Saved ... to your recipes." confirmation
- [ ] Discover Recipes: error message with the network turned off
- [ ] Add Recipe form (Nick)
- [ ] Categorize / filter by category (Vedant)

---

## Future Improvements

- Edit or Delete Recipe (Use Case 5).
- Discover by ingredient as well as by name (TheMealDB `filter.php?i=`), and by category.
- Show recipe photos (`strMealThumb`) and the original source link in the details panel.
- Let users enter a preparation time for discovered recipes (TheMealDB does not provide one).
- Refresh the Search view automatically after a recipe is saved elsewhere in the app.
- Swap `recipes.json` for a database by writing a new DAO that implements the same
  interfaces; no use case would change.

---

## Notes
- Team agreements are in [TeamContract.md](TeamContract.md) (draft, to be completed by the team).
- Pull requests are reviewed by at least one teammate before merging into `main`.
