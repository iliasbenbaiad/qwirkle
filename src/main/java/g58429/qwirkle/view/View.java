package g58429.qwirkle.view;

import g58429.qwirkle.model.*;

/**
 * The View class is responsible for displaying the Qwirkle game state to the user.
 */
public class View {

    /**
     * ANSI color code for resetting the console color.
     */
    public static final String RESET = "\u001B[0m";

    /*

    Bold Orange text color.*/
    public static final String ORANGE_BOLD = "\033[1;38;5;208m";

    /*

    Bright Cyan background color.*/
    public static final String CYAN_BACKGROUND_BRIGHT = "\033[0;106m";

    /*

    Bright White text color.*/
    public static final String WHITE_BOLD_BRIGHT = "\033[1;97m";

    /*

    Bright Red text color.*/
    public static final String RED_BOLD_BRIGHT = "\033[1;91m";

    /*

    Bright Green text color.*/
    public static final String GREEN_BOLD_BRIGHT = "\033[1;92m";

    /*

    Bright Black text color.*/
    public static final String BLACK_BOLD_BRIGHT = "\033[1;90m";

    /**

     Cyan text color.*/
    public static final String CYAN = "\u001B[36m";

    public static void displayScreen() {
        System.out.println("\n\n\n");
        System.out.println(View.WHITE_BOLD_BRIGHT + "              **********************************************" +
                "******" +
                "***************" + View.RESET);
        System.out.println(View.WHITE_BOLD_BRIGHT + "              *              " + Color.BLUE + "Q" +
                View.RESET + " " +
                " " +
                "   " + Color.RED + "W" + View.RESET + "     " + Color.GREEN + "I" + View.RESET + "     " +
                Color.YELLOW +
                "R" + View.RESET + "     " + Color.PURPLE + "K" + View.RESET + "     " + View.CYAN + "L" + View.RESET +
                "     " + View.ORANGE_BOLD + "E " + View.RESET + View.WHITE_BOLD_BRIGHT + "             *" +
                View.RESET);
        System.out.println(View.WHITE_BOLD_BRIGHT + "              * " + Color.BLUE + "*****" + View.RESET + " " +
                Color.RED + "*****" + View.RESET + " *   * " + Color.GREEN + "*****" + View.RESET + " " + Color.YELLOW +
                "*****" + View.RESET + " * " + Color.PURPLE + "*****" + View.RESET + " " + View.CYAN + "*****" +
                View.RESET + " *" + View.WHITE_BOLD_BRIGHT + " *****" + View.RESET + " " + Color.BLUE + "*****" +
                View.RESET + " " + Color.RED + "*****" + View.RESET + View.WHITE_BOLD_BRIGHT + " *" + View.RESET);
        System.out.println(View.WHITE_BOLD_BRIGHT + "              * " + Color.BLUE + "*   *" + View.RESET + " " +
                Color.RED + "*   *" + View.RESET + " *   * " + Color.GREEN + "*   *" + View.RESET + " " + Color.YELLOW +
                "*   *" + View.RESET + " * " + Color.PURPLE + "*   *" + View.RESET + " " + View.CYAN + "*   *" +
                View.RESET + " * " + View.WHITE_BOLD_BRIGHT + "*   *" + View.RESET + " " + Color.BLUE + "*   *" +
                View.RESET + " " + Color.RED + "*   *" + View.RESET + View.WHITE_BOLD_BRIGHT + " *" + View.RESET);
        System.out.println(View.WHITE_BOLD_BRIGHT +
                "              *******************************************************************" + View.RESET);
        System.out.println("              " + View.RESET + View.CYAN_BACKGROUND_BRIGHT + View.BLACK_BOLD_BRIGHT +
                "                      Bonne partie à toi l'ami !                   " + View.RESET);
        System.out.println(View.WHITE_BOLD_BRIGHT +
                "              *******************************************************************" + View.RESET);
        System.out.println("\n");

    }

    /**
     * Displays the grid on the console.
     *
     * @param grid The grid to be displayed.
     */
    public static void display(GridView grid) {
        if (grid.isEmpty())
            System.out.println("Empty grid.");

        // Find the first non-empty line and column
        int firstLineNonEmpty = 0;
        int firstColNonEmpty = 0;

        global:
        for (int row = 0; row < Grid.BOARD_SIZE; row++) {
            for (int col = 0; col < Grid.BOARD_SIZE; col++) {
                if (grid.get(row, col) != null) {
                    firstLineNonEmpty = row;
                    break global;
                }
            }
        }

        global:
        for (int col = 0; col < Grid.BOARD_SIZE; col++) {
            for (int row = 0; row < Grid.BOARD_SIZE; row++) {
                if (grid.get(row, col) != null) {
                    firstColNonEmpty = col;
                    break global;
                }
            }
        }

        // Find the last non-empty line and column
        int lastLineNonEmpty = 0;
        int lastColNonEmpty = 0;

        global:
        for (int row = Grid.BOARD_SIZE - 1; row >= 0; row--) {
            for (int col = Grid.BOARD_SIZE - 1; col >= 0; col--) {
                if (grid.get(row, col) != null) {
                    lastLineNonEmpty = row + 1;
                    break global;
                }
            }
        }

        global:
        for (int col = Grid.BOARD_SIZE - 1; col >= 0; col--) {
            for (int row = Grid.BOARD_SIZE - 1; row >= 0; row--) {
                if (grid.get(row, col) != null) {
                    lastColNonEmpty = col + 1;
                    break global;
                }
            }
        }

        // Display the grid
        for (int row = firstLineNonEmpty; row < lastLineNonEmpty; row++) {
            if (row < 10)
                System.out.print("0");
            System.out.print(row + "|");

            for (int col = firstColNonEmpty; col < lastColNonEmpty; col++) {
                System.out.print(" ");

                if (grid.get(row, col) == null)
                    System.out.print(" .");
                else {
                    System.out.print(" ");
                    final
                    var tile = grid.get(row, col);
                    System.out.print(textTuile(tile));
                }
            }
            System.out.println();
        }

        // Display the column indexes
        System.out.print("    ");
        for (int col = firstColNonEmpty; col < lastColNonEmpty; col++) {
            if (col < 10)
                System.out.print("0");

            System.out.print(col + " ");
        }
        System.out.println();
    }

    /**
     * Returns the string representation of the tile's shape.
     *
     * @param shape The shape of the tile.
     * @return The string representation of the shape.
     */
    public static String retourShape(Shape shape) {
        return shape.getCharacter();
    }

    /**
     * Returns the string representation of the tile's color.
     *
     * @param color The color of the tile.
     * @return The string representation of the color.
     */
    public static String retourColor(Color color) {
        return color.getColorChar();
    }

    /**
     * Returns the formatted string representation of the tile.
     *
     * @param tile The tile.
     * @return The formatted string representation of the tile.
     */
    public static String textTuile(Tile tile) {
        return tile.color().toString() + tile.shape() + RESET;
    }

    /**
     * Displays the player's score and hand on the console.
     *
     * @param player The player.
     */
    public static void display(Player player) {
        System.out.println(WHITE_BOLD_BRIGHT + "Score de (" + player.getName() + ") : " + RED_BOLD_BRIGHT +
                player.getScore());
        final StringBuilder builder = new StringBuilder();
        builder.append(player.getName()).append(" : ");
        for (Tile tile: player.getHand()) {
            builder.append(textTuile(tile)).append(" ");
        }
        final StringBuilder indexes = new StringBuilder(" ".repeat(3 + player.getName().length()));
        for (int i = 0; i < player.getHand().size(); i++) {
            indexes.append(i + 1).append(" ");
        }

        System.out.println(builder);
        System.out.println(indexes);
    }

    /**
     * Displays the help information on the console.
     */
    public static void displayHelp() {
        clearConsole();
        System.out.println("Q W I R K L E");
        System.out.println("Qwirkle command: (all play command can be used at the first turn)");
        System.out.println("  - play 1 tile : o");
        System.out.println("  - play line : l");
        System.out.println("  - roll : r");
        System.out.println("  - pass : p");
        System.out.println("  - quit : q");
        System.out.println("  - help : h");
        System.out.println("  - write: w");
        System.out.println("      i : index of the tile in the player's hand");
        System.out.println("      d : direction in l (left), r (right), u (up), d (down)");
    }

    /**
     * Displays the error message on the console.
     *
     * @param message The error message.
     */
    public static void displayError(String message) {
        System.out.println(Color.RED + message + RESET);
    }

    /**
     * Clears the console screen.
     */
    private static void clearConsole() {
        System.out.print("\033[H\033[2J");
        System.out.flush();
    }
}