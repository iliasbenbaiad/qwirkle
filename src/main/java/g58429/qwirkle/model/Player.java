package g58429.qwirkle.model;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Player implements Serializable {
    private static final int MAX_TILES = 6;
    private final List < Tile > tiles;
    private String name;

    private int score;

    /**
     * Constructor that instantiates a player with a given name and an empty hand.
     *
     * @param name The name of the player.
     */
    public Player(String name) {
        this.name = name;
        this.tiles = new ArrayList < > ();
    }

    public int getScore() {
        return this.score;
    }

    public void setScore(int score) {
        this.score = score;
    }

    /**
     * Adds the given points to the player's score.
     *
     * @param points The points to add.
     */
    public void addPoints(int points) {
        setScore(getScore() + points);
    }

    /**
     * Returns the name of the player.
     *
     * @return The name of the player.
     */
    public String getName() {
        return name;
    }

    /**
     * Modifies the name of the player.
     *
     * @param name The new name of the player.
     */
    public void setName(String name) {
        this.name = name;
    }

    /**
     * Returns the player's hand.
     *
     * @return The player's hand.
     */
    public List < Tile > getHand() {
        return Collections.unmodifiableList(tiles);
    }

    /**
     * Returns the tile at the specified index in the player's hand.
     *
     * @param index The index of the tile.
     * @return The tile at the specified index.
     */
    public Tile getOneTile(int index) {
        return tiles.get(index);
    }

    /**
     * Refills the player's hand with tiles drawn from the bag.
     */
    public void refill() {
        List < Tile > newTiles = Bag.getInstance().getRandomTiles(MAX_TILES - tiles.size());
        if (newTiles != null) {
            tiles.addAll(newTiles);
        }
    }

    /**
     * Removes the given tiles from the player's hand.
     *
     * @param tiles The tiles to remove.
     */
    public void remove(Tile...tiles) {
        for (Tile tile: tiles) {
            this.tiles.remove(tile);
        }
    }
}