package g58429.qwirkle.model;

/**
 * - This enumeration represents common colors.
 * - The available colors are BLUE, RED, GREEN, ORANGE, YELLOW, and PURPLE.
 */
public enum Color {
    BLUE("\033[0;34m"),
    RED("\u001B[31m"),
    GREEN("\033[0;32m"),
    ORANGE("\033[38;5;208m"),
    YELLOW("\u001B[33m"),
    PURPLE("\u001B[35m");

    private final String colorChar;

    /**
     * Constructs a Color with the specified color character.
     *
     * @param colorChar the color character associated with the color
     */
    Color(String colorChar) {
        this.colorChar = colorChar;
    }

    /**
     * Returns the color character associated with this color.
     *
     * @return the color character
     */
    public String getColorChar() {
        return this.colorChar;
    }

    /**
     * Returns the color character associated with this color.
     *
     * @return the color character
     */
    @Override
    public String toString() {
        return this.colorChar;
    }
}