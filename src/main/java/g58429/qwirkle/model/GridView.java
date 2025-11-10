package g58429.qwirkle.model;

import java.io.Serializable;

/**
 * Represents the view of the game grid.
 */
public class GridView implements Serializable {
    private final Grid grid;

    public GridView(Grid grid) {
        this.grid = grid;
    }

    /**
     * Returns the tile at the given position.
     *
     * @param row The row of the tile.
     * @param col The column of the tile.
     * @return The tile at the given position, or null if there is no tile at that position.
     */
    public Tile get(int row, int col) {
        return grid.getTile(row, col);
    }

    /**
     * Indicates whether the grid is empty.
     *
     * @return true if the grid is empty, false otherwise.
     */
    public boolean isEmpty() {
        return grid.isEmpty();
    }
}