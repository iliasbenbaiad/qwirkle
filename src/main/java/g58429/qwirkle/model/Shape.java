package g58429.qwirkle.model;

/**
 * This enumeration represents the common shapes.
 * The available shapes are CROSS, SQUARE, ROUND, STAR, PLUS, and DIAMOND.
 */
public enum Shape {
    /**
     * The CROSS shape.
     */
    CROSS("X"),
    /**
     * The SQUARE shape.
     */
    SQUARE("■"),
    /**
     * The ROUND shape.
     */
    ROUND("O"),
    /**
     * The STAR shape.
     */
    STAR("*"),
    /**
     * The PLUS shape.
     */
    PLUS("+"),
    /**
     * The DIAMOND shape.
     */
    DIAMOND("◆");

    private final String character;

    /**
     * Constructs a shape with the specified character representation.
     *
     * @param character The character representation of the shape.
     */
    Shape(String character) {
        this.character = character;
    }

    /**
     * Returns the character representation of the shape.
     *
     * @return The character representation.
     */
    public String getCharacter() {
        return this.character;
    }

    @Override
    public String toString() {
        return this.character;
    }
}