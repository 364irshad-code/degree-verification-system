package interfaces;

/**
 * Interface for every class that can describe itself as text.
 * The GUI shows this text in a JTextArea. (The text is returned, not printed,
 * so the entity classes never talk to the screen - SRP.)
 */
public interface Displayable {
    String getDisplayText();
}
