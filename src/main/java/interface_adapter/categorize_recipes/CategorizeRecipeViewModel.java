package interface_adapter.categorize_recipes;

import interface_adapter.ViewModel;

/** The View Model for Categorize Recipes. */
public class CategorizeRecipeViewModel extends ViewModel<CategorizeRecipeState> {

    /** The name of the Categorize Recipes view. */
    public static final String VIEW_NAME = "categorize recipes";

    /** Creates the view model with an empty state. */
    public CategorizeRecipeViewModel() {
        super(VIEW_NAME);
        setState(new CategorizeRecipeState());
    }
}
