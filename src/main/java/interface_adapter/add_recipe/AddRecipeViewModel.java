package interface_adapter.add_recipe;

import interface_adapter.ViewModel;

/**
 * The View Model for the Add Recipe view.
 */
public class AddRecipeViewModel extends ViewModel<AddRecipeState> {

    /** The name of the Add Recipe view. */
    public static final String VIEW_NAME = "add recipe";

    /**
     * Creates the view model with an empty form.
     */
    public AddRecipeViewModel() {
        super(VIEW_NAME);
        setState(new AddRecipeState());
    }
}
