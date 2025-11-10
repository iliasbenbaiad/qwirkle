package g58429.qwirkle.model;

/**
 * Enumeration representing possible directions: UP, DOWN, LEFT, and RIGHT.
 */
public enum Direction {

    /**
     * The direction upwards (row -1, column 0).
     */
    UP(-1, 0),

    /**
     * The direction downwards (row 1, column 0).
     */
    DOWN(1, 0),

    /**
     * The direction to the left (row 0, column -1).
     */
    LEFT(0, -1),

    /**
     * The direction to the right (row 0, column 1).
     */
    RIGHT(0, 1),

    /**
     * Null direction (row 0, column 0).
     */
    NULL(0, 0);

    /**
     * The change in row associated with this direction.
     */
    private final int deltaRow;

    /**
     * The change in column associated with this direction.
     */
    private final int deltaCol;

    /**
     * Constructor for the Direction class.
     *
     * @param col the change in column associated with this direction.
     * @param row the change in row associated with this direction.
     */
    Direction(int col, int row) {
        this.deltaRow = row;
        this.deltaCol = col;
    }

    /**
     * Returns the change in row associated with this direction.
     *
     * @return the change in row associated with this direction.
     */
    public int getDeltaRow() {
        return deltaRow;
    }

    /**
     * Returns the change in column associated with this direction.
     *
     * @return the change in column associated with this direction.
     */
    public int getDeltaCol() {
        return deltaCol;
    }

    /**
     * Returns the opposite direction of this direction.
     *
     * @return the opposite direction of this direction.
     * @throws AssertionError if this direction is unknown.
     */
    public Direction opposite() {
        return switch (this) {
            case UP -> DOWN;
            case DOWN -> UP;
            case LEFT -> RIGHT;
            case RIGHT -> LEFT;
            default ->
                    throw new AssertionError("Unknown direction: " + this);
        };
    }
}