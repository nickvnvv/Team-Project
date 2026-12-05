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
| Ali Ismail | Project base (entities, persistence, app shell) | #6 | In review |
| Nick Vatev | Add Recipe | #1 | To do |
| Ali Ismail | Search Recipes | #4 | In review |
| Vedant Kansara | Categorize Recipes | #2 | To do |
| Ali Ismail | Discover Recipes (TheMealDB) | #5 | To do |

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
**API Name:** TheMealDB (to be integrated in the Discover Recipes use case)
**Documentation:** https://www.themealdb.com/api.php

---

## Design Diagrams
To be added in `docs/`.

---

## Notes
- Team agreements are in [TeamContract.md](TeamContract.md) (draft, to be completed by the team).
- Pull requests are reviewed by at least one teammate before merging into `main`.
