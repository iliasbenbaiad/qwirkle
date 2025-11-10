package g58429.qwirkle.model;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Represents the grid for the Qwirkle game.
 */
public class Grid implements Serializable {
    public static final int BOARD_SIZE = 91;
    public static final int SCORE_SIX_TILES = 6;
    private final Tile[][] tiles;
    private boolean isEmpty;

    /**
     * Constructs a new Grid object.
     * Initializes the grid with empty tiles and sets the isEmpty flag to true.
     */
    public Grid() {
        tiles = new Tile[BOARD_SIZE][BOARD_SIZE];
        isEmpty = true;
    }

    /**
     * Checks if the grid is empty.
     *
     * @return true if the grid is empty, false otherwise.
     */
    public boolean isEmpty() {
        return this.isEmpty;
    }

    /**
     * Adds a tile to the specified position on the grid.
     *
     * @param row  the row index.
     * @param col  the column index.
     * @param tile the tile to be added.
     */
    public void ajout(int row, int col, Tile tile) {
        tiles[row][col] = tile;
    }

    /**
     * Retrieves the tile at the specified position on the grid.
     *
     * @param row the row index.
     * @param col the column index.
     * @return the tile at the specified position, or null if the position is out of bounds.
     */
    public Tile get(int row, int col) {
        if (col < 0 || col >= tiles.length || row < 0 || row >= tiles.length) {
            return null;
        }
        return tiles[col][row];
    }

    /**
     * Retrieves the tile at the specified position on the grid.
     * This method is the same as get(int row, int col).
     *
     * @param row the row index.
     * @param col the column index.
     * @return the tile at the specified position, or null if the position is out of bounds.
     */
    public Tile getTile(int row, int col) {
        if (col < 0 || col >= tiles.length || row < 0 || row >= tiles.length) {
            return null;
        }
        return tiles[col][row];
    }

    /**
     * Adds the given line of tiles to the grid in the specified direction.
     * This method can only be used once to initialize the grid.
     *
     * @param d    The direction in which to add the tiles.
     * @param line The line of tiles to add.
     * @return The score based on the number of tiles added.
     * @throws QwirkleException If the method is called more than once.
     *                          If the line contains tiles with the same shape and color.
     *                          If the line contains tiles with no connection.
     *                          If the direction is invalid.
     */
    public int firstAdd(Direction d, Tile...line) {
        if (!isEmpty) {
            throw new QwirkleException("La méthode firstAdd peut être utiliser qu'une seule fois!");
        }
        isEmpty = false;
        int centre = tiles.length / 2;
        int row = centre, col = centre;
        for (Tile t: line) {
            int j = 1;
            for (int i = 0; i < line.length - 1; i++) {
                if (line[i].shape() == line[j].shape() && line[i].color() == line[j].color()) {
                    throw new QwirkleException("Meme symbole et couleur");
                } else if (line[i].shape() != line[j].shape() && line[i].color() != line[j].color()) {
                    throw new QwirkleException("Aucun lien entre eux");
                } else {
                    j++;
                }
            }
            tiles[col][row] = t;
            switch (d) {
                case UP -> row--;
                case DOWN -> row++;
                case LEFT -> col--;
                case RIGHT -> col++;
                default ->
                        throw new QwirkleException("Direction invalide.");
            }
        }
        if (line.length == 6) {
            return line.length + SCORE_SIX_TILES;
        }
        return line.length;
    }

    /**
     * Adds a single tile to the specified row and column in the grid.
     *
     * @param row  The row index.
     * @param col  The column index.
     * @param tile The tile to add.
     * @return The final score based on the added tile.
     * @throws QwirkleException If the grid is empty, use the firstAdd method to initialize it.
     *                          If the row or column indices are out of bounds.
     *                          If there is an error during verification.
     */
    public int add(int row, int col, Tile tile) {
        if (isEmpty) {
            throw new QwirkleException("La grille est vide, utilisez la méthode firstAdd pour l'initialiser.");
        }
        if (col >= 0 && col < tiles.length && row >= 0 && row < tiles.length) {
            if (verify(col, row, tile)) {
                tiles[col][row] = tile;
            } else throw new QwirkleException("Erreur lors de la vérification.");
        }
        return scoreFinalForOneTile(new TileAtPosition(row, col, tile));
    }

    /**
     * Adds a line of tiles to the grid starting from the specified row and column in the specified direction.
     *
     * @param row  The starting row index.
     * @param col  The starting column index.
     * @param d    The direction in which to add the tiles.
     * @param line The line of tiles to add.
     * @return The final score based on the added tiles.
     * @throws QwirkleException If the grid is empty, use the firstAdd method to initialize it.
     *                          If the row or column indices are out of bounds.
     *                          If there is an error during verification.
     *                          If the direction is invalid.
     */
    public int add(int row, int col, Direction d, Tile...line) {
        if (isEmpty) {
            throw new QwirkleException("La grille est vide, utilisez la méthode firstAdd pour l'initialiser.");
        }
        if (col >= 0 && col < tiles.length && row >= 0 && row < tiles.length) {
            for (Tile t: line) {
                if (verify(col, row, t)) {
                    tiles[col][row] = t;
                } else throw new QwirkleException("Erreur lors de la vérification.");
                switch (d) {
                    case UP -> row--;
                    case DOWN -> row++;
                    case LEFT -> col--;
                    case RIGHT -> col++;
                    default ->
                            throw new QwirkleException("Direction invalide.");
                }
            }
        }
        TileAtPosition[] tab = convertToTileAtPosition(row, col, d, line);
        return scoreFinalByDirection(d, tab);
    }

    /**
     * Adds a line of tiles to the grid based on the given TileAtPosition objects.
     *
     * @param line The line of TileAtPosition objects representing tiles and their positions.
     * @return The final score based on the added tiles.
     * @throws QwirkleException If the grid is empty, use the firstAdd method to initialize it.
     *                          If the tiles are not on the same line.
     *                          If there is an error during verification.
     */
    public int add(TileAtPosition...line) {
        if (isEmpty) {
            throw new QwirkleException("La grille est vide, utilisez la méthode firstAdd pour l'initialiser.");
        }
        List < TileAtPosition > t = new ArrayList < > ();
        List < TileAtPosition > rem = new ArrayList < > ();
        int b = 0;
        for (final TileAtPosition tileAtPosition: line) {
            if (tileAtPosition.col() != line[0].col() && tileAtPosition.row() != line[0].row()) {
                throw new QwirkleException("Les tuiles ne sont pas sur la même ligne.");
            } else {
                t.add(line[b]);
                b++;
            }
        }
        b = 0;
        int verif = 0;
        while (verif != t.size()) {
            verif = t.size();
            for (int i = 0; i < t.size(); i++) {
                if (verify(t.get(i).col(), t.get(i).row(), t.get(i).tile())) {
                    tiles[t.get(i).col()][t.get(i).row()] = t.get(i).tile();
                    rem.add(t.get(i));
                    t.remove(i);
                    b++;
                }
            }
        }
        if (t.size() != 0) {
            for (TileAtPosition tileAtPosition: rem) {
                tiles[tileAtPosition.col()][tileAtPosition.row()] = null;
            }
            throw new QwirkleException("Erreur de vérification");
        }
        return scoreFinalByTileAtPosition(line);
    }

    /**
     * Determines the possible alignment directions based on the given column and row indices.
     *
     * @param col The column index.
     * @param row The row index.
     * @return An array of Direction objects representing the possible alignment directions.
     */
    private Direction[] alignementVoisinage(int col, int row) {
        int nb = 0;
        if (tiles[col - 1][row] != null || tiles[col + 1][row] != null)
            nb++;
        if (tiles[col][row - 1] != null || tiles[col][row + 1] != null)
            nb++;

        Direction[] dir = new Direction[nb]; // 1 ou 2

        int index = 0;

        if (tiles[col][row - 1] != null)
            dir[index++] = Direction.UP;
        else if (tiles[col][row + 1] != null)
            dir[index++] = Direction.DOWN;

        if (tiles[col - 1][row] != null)
            dir[index] = Direction.LEFT;
        else if (tiles[col + 1][row] != null)
            dir[index] = Direction.RIGHT;
        return dir;
    }

    /**
     * Returns the direction modifier value for the given direction.
     *
     * @param d The direction.
     * @return The direction modifier value (-1, 0, or 1).
     */
    private int comptage(Direction d) {
        if (d == Direction.UP || d == Direction.LEFT)
            return -1;
        if (d == Direction.DOWN || d == Direction.RIGHT)
            return 1;
        return 0;
    }

    /**
     * Verifies if a tile can be added to the specified row and column based on the neighboring tiles.
     *
     * @param col  The column index.
     * @param row  The row index.
     * @param tile The tile to add.
     * @return True if the tile can be added, false otherwise.
     */
    private boolean verify(int col, int row, Tile tile) {
        final
        var alignementVoisinage = alignementVoisinage(col, row);

        // aucune pièce voisine
        if (alignementVoisinage.length == 0) {
            return false;
        }

        if (tiles[col][row] != null)
            return false;

        // copie la grille en ajoutant la pièce à vérifier
        Tile[][] tilesToCheck = new Tile[BOARD_SIZE][BOARD_SIZE];
        for (int i = 0; i < BOARD_SIZE; i++) {
            for (int j = 0; j < BOARD_SIZE; j++) {
                Tile originalTile = tiles[i][j];
                if (originalTile == null)
                    continue;
                Tile copiedTile = new Tile(originalTile.color(), originalTile.shape());
                tilesToCheck[i][j] = copiedTile;
            }
        }
        tilesToCheck[col][row] = tile;

        // vérifie les lignes dans chaque direction
        for (final Direction direction: alignementVoisinage) {
            final
            var comptage = comptage(direction);
            int startIndex = 0;
            if (direction == Direction.UP || direction == Direction.DOWN) {
                while (tilesToCheck[col][row + startIndex * comptage] != null)
                    startIndex++;

                startIndex--;

                Tile current;
                while ((current = tilesToCheck[col][row + startIndex * comptage]) != null) {
                    int startIndexCopy = startIndex - 1;

                    Tile toCompare;
                    while ((toCompare = tilesToCheck[col][row + startIndexCopy * comptage]) != null) {
                        if (current.color() == toCompare.color() && current.shape() == toCompare.shape())
                            return false;

                        if (current.color() != toCompare.color() && current.shape() != toCompare.shape())
                            return false;
                        startIndexCopy--;
                    }

                    startIndex--;
                }
            } else // LEFT ou RIGHT
            {
                while (tilesToCheck[col + startIndex * comptage][row] != null)
                    startIndex++;

                startIndex--;

                Tile current;
                while ((current = tilesToCheck[col + startIndex * comptage][row]) != null) {
                    int startIndexCopy = startIndex - 1;

                    Tile toCompare;
                    while ((toCompare = tilesToCheck[col + startIndexCopy * comptage][row]) != null) {
                        if (current.color() == toCompare.color() && current.shape() == toCompare.shape())
                            return false;

                        if (current.color() != toCompare.color() && current.shape() != toCompare.shape())
                            return false;
                        startIndexCopy--;
                    }
                    startIndex--;
                }
            }
        }
        return true;
    }

    /**
     * Converts a line of tiles into an array of TileAtPosition objects.
     *
     * @param row  The starting row index.
     * @param col  The starting column index.
     * @param d    The direction in which the line is formed.
     * @param line The line of tiles to convert.
     * @return An array of TileAtPosition objects representing the line of tiles.
     */
    private TileAtPosition[] convertToTileAtPosition(int row, int col, Direction d, Tile...line) {
        int deltaRow = d.getDeltaRow();
        int deltaColumn = d.getDeltaCol();
        int lg = row;
        int cln = col;
        TileAtPosition[] myTiles = new TileAtPosition[line.length];
        for (int i = 0; i < line.length; i++) {
            myTiles[i] = new TileAtPosition(lg, cln, line[i]);

            lg += deltaRow;
            cln += deltaColumn;

        }
        return myTiles;
    }

    /**
     * Calculates the final score based on the direction and line of TileAtPosition objects.
     *
     * @param d    The direction in which the line is formed.
     * @param line The line of TileAtPosition objects.
     * @return The final score based on the direction and line.
     */
    private int scoreFinalByDirection(Direction d, TileAtPosition...line) {
        int score = 0;

        if (d == Direction.RIGHT || d == Direction.LEFT) {
            score = calculScoreOptimal(line[0].row(), line[0].col(), Direction.RIGHT).size() + 1;

            if (score == 6) {
                score += 6;
            }

            for (int i = 0; i < line.length; i++) {
                if (!calculScoreOptimal(line[i].row(), line[i].col(), Direction.UP).isEmpty()) {
                    //si il y a 6 tuiles en verticale bah c'est un +6
                    if (calculScoreOptimal(line[i].row(), line[i].col(), Direction.UP).size() + 1 == 6) {
                        score += 6;
                    }
                    score = score + calculScoreOptimal(line[i].row(), line[i].col(), Direction.UP).size() + 1;

                }
            }
        } else {
            score = calculScoreOptimal(line[0].row(), line[0].col(), Direction.UP).size() + 1;
            if (score == 6) {
                score += 6;
            }

            for (int i = 0; i < line.length; i++) {
                if (!calculScoreOptimal(line[i].row(), line[i].col(), Direction.RIGHT).isEmpty()) {

                    //si il y a 6 tuiles en horizontale bah c'est un +6
                    if (calculScoreOptimal(line[i].row(), line[i].col(), Direction.UP).size() + 1 == 6) {
                        score += 6;
                    }
                    score = score + calculScoreOptimal(line[i].row(), line[i].col(), Direction.RIGHT).size() + 1;
                }

            }
        }
        return score;
    }

    /**
     * Calculates the optimal score for a tile in a specific direction.
     *
     * @param row The row index of the tile.
     * @param col The column index of the tile.
     * @param d   The direction in which to calculate the score.
     * @return A list of TileAtPosition objects representing the optimal line in the given direction.
     */
    private List < TileAtPosition > calculScoreOptimal(int row, int col, Direction d) {
        List < TileAtPosition > myListe = new ArrayList < > ();

        int deltaRow = d.getDeltaRow();
        int deltaColumn = d.getDeltaCol();
        int lg = row;
        int cln = col;

        int deltaRowOpposite = d.opposite().getDeltaRow();
        int deltaColumnOpposite = d.opposite().getDeltaCol();
        int lgoposite = row;
        int clnoppiste = col;

        lg += deltaRow;
        cln += deltaColumn;

        while (get(lg, cln) != null) {
            myListe.add(new TileAtPosition(lg, cln, get(lg, cln)));
            lg += deltaRow;
            cln += deltaColumn;
        }

        lgoposite += deltaRowOpposite;
        clnoppiste += deltaColumnOpposite;

        while (get(lgoposite, clnoppiste) != null) {
            myListe.add(new TileAtPosition(lg, cln, get(lg, cln)));
            lgoposite += deltaRowOpposite;
            clnoppiste += deltaColumnOpposite;
        }
        return myListe;

    }

    /**
     * Calculates the final score for a single tile.
     *
     * @param tile The TileAtPosition object representing the tile.
     * @return The final score for the tile.
     */
    private int scoreFinalForOneTile(TileAtPosition tile) {
        int score = 0;
        if (!calculScoreOptimal(tile.row(), tile.col(), Direction.UP).isEmpty()) {
            score = calculScoreOptimal(tile.row(), tile.col(), Direction.UP).size() + 1;
        }
        if (!calculScoreOptimal(tile.row(), tile.col(), Direction.RIGHT).isEmpty()) {
            score = score + calculScoreOptimal(tile.row(), tile.col(), Direction.RIGHT).size() + 1;
        }
        return score;
    }

    /**
     * Calculates the final score based on the line of TileAtPosition objects.
     *
     * @param line The line of TileAtPosition objects.
     * @return The final score based on the line.
     */
    private int scoreFinalByTileAtPosition(TileAtPosition...line) {
        List < TileAtPosition > myListe = new ArrayList < > ();
        for (int i = 0; i < line.length; i++) {
            myListe.addAll(calculScoreOptimal(line[i].row(), line[i].col(), Direction.UP));
            myListe.addAll(calculScoreOptimal(line[i].row(), line[i].col(), Direction.RIGHT));
        }

        return removeDuplicates(myListe) + line.length;
    }

    /**
     * Removes duplicate TileAtPosition objects from the given list and returns the size of the resulting list.
     *
     * @param tileList The list of TileAtPosition objects.
     * @return The size of the list after removing duplicates.
     */
    public int removeDuplicates(List < TileAtPosition > tileList) {

        return tileList.stream().collect(Collectors.toSet()).size(); //enleve les éléments doubles

    }

    /**
     * Checks if a tile can fit somewhere on the game board.
     *
     * @param tile The tile to be placed.
     * @return {@code true} if the tile can be placed somewhere on the board, {@code false} otherwise.
     */
    public boolean canFitSomewhere(Tile tile) {
        // Iterate over all rows of the board
        for (int i = 1; i < BOARD_SIZE - 1; i++) {
            // Iterate over all columns of the board
            for (int j = 1; j < BOARD_SIZE - 1; j++) {
                // Check if the tile can be placed in the cell (i, j) of the board
                if (verify(i, j, tile)) {
                    // If the tile can be placed in this cell, return true
                    return true;
                }
            }
        }
        // The tile cannot be placed anywhere on the board, return false
        return false;
    }

}