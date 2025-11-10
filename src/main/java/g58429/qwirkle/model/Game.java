package g58429.qwirkle.model;

import g58429.qwirkle.view.View;

import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.Serializable;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.List;

/**
 * The Game class represents a Qwirkle game.
 */
public class Game implements Serializable {

    public static final Path SAVE_DIRECTORY = Path.of("games");

    private final Grid grid;
    private final GridView gridView;
    private final Player[] players;
    private int joueurCourant;

    private int score;

    /**
     * Initializes a new instance of the Game class with the provided player names.
     *
     * @param name The player names.
     */
    public Game(String...name) {
        grid = new Grid();
        gridView = new GridView(grid);
        players = new Player[name.length];
        for (int i = 0; i < name.length; i++) {
            players[i] = new Player(name[i]);
            players[i].refill();
        }
        joueurCourant = 0;
    }

    /**
     * Retrieves a Game object from a file.
     *
     * @param pathName The path to the saved game file.
     * @return The Game object loaded from the file.
     * @throws QwirkleException If there is an error reading the file.
     */
    public static Game getFromFile(String pathName) throws QwirkleException {
        if (!pathName.endsWith(".save"))
            pathName = pathName + ".save";

        try {
            if (Files.notExists(SAVE_DIRECTORY))
                Files.createDirectory(SAVE_DIRECTORY);

            Path path = SAVE_DIRECTORY.resolve(pathName);

            if (Files.notExists(path))
                throw new QwirkleException("The save file " + pathName + " does not exist");

            try (final
                 var inputStream = Files.newInputStream(path); final ObjectInputStream classIn =
                    new ObjectInputStream(inputStream)) {
                final Game game = (Game) classIn.readObject();
                final Bag bag = (Bag) classIn.readObject();

                Bag.getInstance().getTiles().clear();
                Bag.getInstance().getTiles().addAll(bag.getTiles());
                return game;
            }
        } catch (Exception e) {
            throw new QwirkleException("Error while reading the file", e);
        }
    }

    /**
     * Checks if there are any saved games available.
     *
     * @return True if there are saved games, false otherwise.
     */
    public static boolean hasSaves() {
        if (!Files.exists(SAVE_DIRECTORY))
            return false;

        return listSaves().size() > 0;
    }

    /**
     * Lists the names of the saved games.
     *
     * @return A list of saved game names.
     * @throws QwirkleException If there is an error reading the directory.
     */
    public static List < String > listSaves() throws QwirkleException {
        if (!Files.exists(SAVE_DIRECTORY))
            return List.of();

        try (var stream = Files.list(SAVE_DIRECTORY)) {
            return stream.filter(path -> path.getFileName().toString().endsWith(".save")).map(path -> {
                String fileName = path.getFileName().toString();
                return fileName.substring(0, fileName.length() - 5);
            }).toList();
        } catch (Exception e) {
            throw new QwirkleException("Error while reading the directory", e);
        }
    }

    /**
     * Returns the current player.
     *
     * @return The current player.
     */
    public Player getCurrentPlayer() {
        return players[joueurCourant];
    }

    /**
     * Advances the game to the next player.
     */
    public void nextPlayer() {
        joueurCourant = (joueurCourant + 1) % players.length;
    }

    /**
     * Returns the grid view of the game.
     *
     * @return The grid view of the game.
     */
    public GridView getGridView() {
        return this.gridView;
    }

    /**
     * Returns the current player's hand.
     *
     * @return The current player's hand.
     */
    public List < Tile > getCurrentPlayerHand() {
        return players[joueurCourant].getHand();
    }

    /**
     * Passes the turn to the next player.
     */
    public void pass() {
        nextPlayer();
    }

    /**
     * Places tiles on the grid during the first move.
     *
     * @param d  The direction in which the tiles will be placed.
     * @param is The indices of the tiles to be placed.
     */
    public void first(Direction d, int...is) {
        score = 0;
        List < Tile > b = List.copyOf(getCurrentPlayerHand());
        Tile[] tiles = new Tile[is.length];
        for (int i = 0; i < is.length; i++) {
            tiles[i] = b.get(is[i]);
            players[joueurCourant].remove(tiles[i]);
        }
        score = grid.firstAdd(d, tiles);
        getCurrentPlayer().setScore(getCurrentPlayer().getScore() + score);
        refill();
        nextPlayer();
    }

    /**
     * Places a tile on the grid.
     *
     * @param row   The row of the cell where the tile will be placed.
     * @param col   The column of the cell where the tile will be placed.
     * @param index The index of the tile to be placed.
     */
    public void play(int row, int col, int index) {
        score = 0;
        List < Tile > b = getCurrentPlayerHand();
        Tile tile = b.get(index);
        getCurrentPlayer().remove(tile);
        score = grid.add(row, col, tile);
        getCurrentPlayer().setScore(getCurrentPlayer().getScore() + score);
        refill();
        nextPlayer();
    }

    /**
     * Places multiple tiles on the grid in a given direction.
     *
     * @param row     The row of the cell where the tiles will be placed.
     * @param col     The column of the cell where the tiles will be placed.
     * @param d       The direction in which the tiles will be placed.
     * @param indexes The indices of the tiles to be placed.
     */
    public void play(int row, int col, Direction d, int...indexes) {
        score = 0;
        List < Tile > b = getCurrentPlayerHand();
        for (final int index: indexes) {
            Tile tile = b.get(index);
            getCurrentPlayer().remove(tile);
            score = grid.add(row, col, d, tile);
            getCurrentPlayer().setScore(getCurrentPlayer().getScore() + score);
        }
        refill();
        nextPlayer();
    }

    /**
     * Places multiple tiles on the grid.
     *
     * @param is The indices and positions of the tiles to be placed.
     */
    public void play(int...is) {
        score = 0;
        List < Tile > b = getCurrentPlayerHand();

        for (int i = 0; i < is.length; i += 3) {
            int col = is[i];
            int row = is[i + 1];
            Tile tile = b.get(is[i + 2]);
            TileAtPosition tileAtPosition = new TileAtPosition(col, row, tile);
            getCurrentPlayer().remove(tile);
            score = grid.add(tileAtPosition);
            getCurrentPlayer().setScore(getCurrentPlayer().getScore() + score);
        }
        refill();
        nextPlayer();
    }

    /**
     * Refills the current player's hand.
     */
    public void refill() {
        players[joueurCourant].refill();
    }

    /**
     * Writes the game data to a file.
     *
     * @param pathName The path of the file to write.
     * @throws QwirkleException If there is an error writing the file.
     */
    public void write(String pathName) throws QwirkleException {
        if (!pathName.endsWith(".save"))
            pathName = pathName + ".save";

        try {
            if (Files.notExists(SAVE_DIRECTORY))
                Files.createDirectory(SAVE_DIRECTORY);

            Path path = SAVE_DIRECTORY.resolve(pathName);

            if (Files.exists(path))
                Files.delete(path);

            Files.createFile(path);

            try (final
                 var outputStream = Files.newOutputStream(path, StandardOpenOption.WRITE); final ObjectOutputStream
                    classOut = new ObjectOutputStream(outputStream)) {
                classOut.writeObject(this);
                classOut.writeObject(Bag.getInstance());
                classOut.flush();
            }
        } catch (Exception e) {
            throw new QwirkleException("Error while writing the file", e);
        }
    }

    /**
     * Checks if the game is over.
     *
     * @return {@code true} if the game is over, {@code false} otherwise.
     */
    public boolean isOver() {
        // Iterate over all players in the game
        for (Player player: players) {
            // Check if the player can make a move on the board or if the tile bag contains tiles that can be played
            if (!canPlay(player) && Bag.getInstance().size() == 0) {
                // If no player can make a move and the tile bag is empty, the game is over
                System.out.println(Color.GREEN + "La partie est terminée !" + View.RESET);
                return true;
            }
        }

        // The game is not over
        return false;
    }

    /**
     * Checks if a player can make a move.
     *
     * @param player The player to check.
     * @return {@code true} if the player can make a move, {@code false} otherwise.
     */
    public boolean canPlay(Player player) {
        // Check if the board is empty (first move)
        if (grid.isEmpty()) {
            // If the board is empty, the player can make a move
            return true;
        }

        // Iterate over all tiles in the player's hand
        for (Tile tile: player.getHand()) {
            // Check if the tile can be placed somewhere on the board
            if (grid.canFitSomewhere(tile)) {
                // If the tile can be placed on the board, the player can make a move
                return true;
            }
        }

        // If none of the tiles in the player's hand can be placed on the board, the player cannot make a move
        return false;
    }

}