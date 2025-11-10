package g58429.qwirkle.model;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * Represents the bag of tiles in the Qwirkle game.
 */
public class Bag implements Serializable {
    private static Bag instance = null;
    private final List < Tile > tiles;
    private final Random random;

    /**
     * Private constructor that instantiates the 108 tiles.
     */
    private Bag() {
        int TILES_BAG = 108;
        tiles = new ArrayList < > (TILES_BAG);
        for (Color color: Color.values()) {
            for (Shape shape: Shape.values()) {
                for (int i = 0; i < 3; i++) {
                    tiles.add(new Tile(color, shape));
                }
            }
        }
        random = new Random();
    }

    /**
     * Returns the unique instance of the bag of tiles.
     *
     * @return The unique instance of the bag of tiles.
     */
    public static Bag getInstance() {
        if (instance == null) {
            instance = new Bag();
        }
        return instance;
    }

    /**
     * Returns a list of randomly selected tiles of the given size.
     *
     * @param count The number of tiles to return.
     * @return The list of randomly selected tiles, or null if the bag is empty or there are not enough tiles.
     */
    public List < Tile > getRandomTiles(int count) {
        if (count > tiles.size()) {
            return null;
        }
        List < Tile > randomTiles = new ArrayList < > (count);
        for (int i = 0; i < count; i++) {
            randomTiles.add(tiles.remove(random.nextInt(tiles.size())));
        }
        return randomTiles;
    }

    /**
     * Returns the list of remaining tiles in the bag.
     * Requires access to add tiles when a player exchanges tiles.
     *
     * @return The list of remaining tiles in the bag.
     */
    public List < Tile > getTiles() {
        return this.tiles;
    }

    /**
     * Returns the number of remaining tiles in the bag.
     *
     * @return The number of remaining tiles in the bag.
     */
    public int size() {
        return tiles.size();
    }
}