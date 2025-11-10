package g58429.qwirkle.model;

import java.io.Serializable;

/**
 * Represents a tile in the Qwirkle game.
 * A tile consists of a color and a shape.
 */
public record Tile(Color color, Shape shape) implements Serializable {}