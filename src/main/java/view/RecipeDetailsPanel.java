package view;

import java.awt.BorderLayout;
import java.awt.Color;

import javax.swing.BorderFactory;
import javax.swing.JScrollPane;
import javax.swing.JTextPane;
import javax.swing.text.AttributeSet;
import javax.swing.text.BadLocationException;
import javax.swing.text.DefaultStyledDocument;
import javax.swing.text.SimpleAttributeSet;
import javax.swing.text.StyleConstants;
import javax.swing.text.StyledDocument;

/**
 * A warm, rounded card showing one recipe: its name in bold, a summary line, an
 * "Ingredients" section of bullet points and an "Instructions" section.
 */
class RecipeDetailsPanel extends RoundedPanel {

    private static final String BULLET = "\u2022";
    private static final String NEW_LINE = "\n";
    private static final int CARD_PADDING = 20;
    private static final int SECTION_SPACE = 14;
    private static final int SUMMARY_SPACE = 4;

    private final JTextPane textPane = new JTextPane();
    private final String emptyHint;

    /**
     * Creates an empty details card.
     *
     * @param emptyHint the grey hint shown while no recipe is selected
     */
    RecipeDetailsPanel(String emptyHint) {
        super(new BorderLayout(), Theme.CARD, Theme.CARD_BORDER);
        this.emptyHint = emptyHint;
        setBorder(BorderFactory.createEmptyBorder(CARD_PADDING, CARD_PADDING, CARD_PADDING, CARD_PADDING));
        textPane.setEditable(false);
        textPane.setBackground(Theme.CARD);
        textPane.setBorder(BorderFactory.createEmptyBorder());
        textPane.putClientProperty("html.disable", Boolean.TRUE);

        final JScrollPane scroller = new JScrollPane(textPane);
        scroller.setBorder(BorderFactory.createEmptyBorder());
        scroller.getViewport().setBackground(Theme.CARD);
        scroller.getVerticalScrollBar().setUnitIncrement(Theme.PADDING);
        add(scroller, BorderLayout.CENTER);
        clear();
    }

    /**
     * Shows a recipe's details.
     *
     * @param detailsText the recipe's details text
     */
    void showDetails(String detailsText) {
        final RecipeDetails details = RecipeDetails.parse(detailsText);
        final StyledDocument document = new DefaultStyledDocument();
        if (details.isStructured()) {
            append(document, details.getTitle(), text(Theme.SERIF_FAMILY, Theme.DETAILS_TITLE_SIZE, true, Theme.TEXT),
                    0);
            if (!details.getSummary().isBlank()) {
                append(document, details.getSummary(), text(Theme.SMALL_FONT.getFamily(),
                        Theme.SMALL_FONT.getSize(), false, Theme.TEXT_SECONDARY), SUMMARY_SPACE);
            }
            append(document, "Ingredients", heading(), SECTION_SPACE);
            for (String ingredient : details.getIngredients()) {
                append(document, BULLET + "  " + ingredient, body(), 0);
            }
            append(document, "Instructions", heading(), SECTION_SPACE);
            append(document, details.getInstructions(), body(), 0);
        }
        else {
            append(document, details.getText(), body(), 0);
        }
        display(document);
    }

    /**
     * Empties the card and shows its hint.
     */
    void clear() {
        final StyledDocument document = new DefaultStyledDocument();
        append(document, emptyHint, text(Theme.BODY_FONT.getFamily(), Theme.BODY_FONT.getSize(), false,
                Theme.TEXT_SECONDARY), 0);
        display(document);
    }

    private void display(StyledDocument document) {
        final SimpleAttributeSet spacing = new SimpleAttributeSet();
        StyleConstants.setLineSpacing(spacing, Theme.DETAILS_LINE_SPACING);
        document.setParagraphAttributes(0, document.getLength(), spacing, false);
        textPane.setDocument(document);
        textPane.setCaretPosition(0);
    }

    /**
     * Adds one paragraph to the end of a document.
     *
     * @param document the document
     * @param paragraph the paragraph's text
     * @param style the paragraph's character style
     * @param spaceAbove the space above the paragraph, in pixels
     * @throws IllegalStateException never, as text is always added at the end of the document
     */
    private static void append(StyledDocument document, String paragraph, AttributeSet style, int spaceAbove) {
        final int start = document.getLength();
        String prefix = "";
        if (start > 0) {
            prefix = NEW_LINE;
        }
        try {
            document.insertString(start, prefix + paragraph, style);
        }
        catch (BadLocationException exception) {
            throw new IllegalStateException("The end of a document is always a valid location", exception);
        }
        final SimpleAttributeSet space = new SimpleAttributeSet();
        StyleConstants.setSpaceAbove(space, spaceAbove);
        document.setParagraphAttributes(start + prefix.length(), paragraph.length(), space, false);
    }

    private static AttributeSet heading() {
        return text(Theme.BODY_FONT.getFamily(), Theme.DETAILS_HEADING_SIZE, true, Theme.ACCENT);
    }

    private static AttributeSet body() {
        return text(Theme.BODY_FONT.getFamily(), Theme.BODY_FONT.getSize(), false, Theme.TEXT);
    }

    private static AttributeSet text(String family, int size, boolean bold, Color color) {
        final SimpleAttributeSet style = new SimpleAttributeSet();
        StyleConstants.setFontFamily(style, family);
        StyleConstants.setFontSize(style, size);
        StyleConstants.setBold(style, bold);
        StyleConstants.setForeground(style, color);
        return style;
    }
}
