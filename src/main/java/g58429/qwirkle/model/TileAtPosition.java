package g58429.qwirkle.model;

/**
 * Represents a tile placed at a specific position on the grid.
 * Each tile at a position is associated with a row, a column, and the tile itself.
 */
public record TileAtPosition(int row, int col, Tile tile) {}
