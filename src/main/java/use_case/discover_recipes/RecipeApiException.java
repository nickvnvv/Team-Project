package use_case.discover_recipes;

/**
 * Thrown when the external recipe database cannot be reached or gives an invalid answer.
 */
public class RecipeApiException extends Exception {

    private static final long serialVersionUID = 1L;

    /**
     * Creates the exception.
     *
     * @param message what went wrong
     * @param cause the underlying error, or null
     */
    public RecipeApiException(String message, Throwable cause) {
        super(message, cause);
    }
}
