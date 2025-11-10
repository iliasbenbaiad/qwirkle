package g58429.qwirkle;

import g58429.qwirkle.model.*;
import g58429.qwirkle.view.View;

import java.util.Arrays;
import java.util.Scanner;
import java.util.function.Predicate;
import java.util.regex.Pattern;

/**
 * The main application class for the Qwirkle game.
 */
public class App {
    private static final Pattern NB_PLAYERS_PATTERN = Pattern.compile("^[2-4]$");

    /**
     * The entry point of the application.
     *
     * @param args The command-line arguments.
     */
    public static void main(String[] args) {

        View.displayHelp();
        View.displayScreen();

        System.out.println(View.CYAN + "Checking for saved games..." + View.RESET);

        final Scanner in = new Scanner(System.in);

        Game game = searchForSavedGame(in);
        playGame(game, in);
    }

    /**
     * Plays the game with the specified game object and scanner.
     *
     * @param game The game object.
     * @param in   The scanner object for user input.
     */
    private static void playGame(Game game, Scanner in ) {
        if (game == null) {
            System.out.println("How many players? (2-4): ");

            int numbersOfPlayers = requestInt(in, "Invalid number of players, please retype: ", s ->
                    NB_PLAYERS_PATTERN.matcher(s).matches());
            String[] players = new String[numbersOfPlayers];
            for (int i = 0; i < numbersOfPlayers; i++) {
                System.out.printf("Enter the name of player %d:%n", i + 1);
                players[i] = requestString(in, "Invalid name, please retype: ", s -> !s.isBlank());
            }
            game = new Game(players);
        }

        Bag bag = Bag.getInstance();

        while (!game.isOver()) {
            System.out.println(Color.PURPLE.getColorChar() + "Number of tiles in the bag: " + bag.size() + View.RESET);
            System.out.println(Color.BLUE + "======================" + View.RESET);
            final
            var currentPlayer = game.getCurrentPlayer();
            View.display(game.getGridView());
            System.out.println("It's " + currentPlayer.getName() + "'s turn.");
            View.display(currentPlayer);
            System.out.println("What command do you want to execute? (h to display commands)");

            String command = in.nextLine().trim();
            if (command.equalsIgnoreCase("h")) {
                View.displayHelp();
                continue;
            }

            if (command.equalsIgnoreCase("p")) {
                game.pass();
                continue;
            }

            if (command.equalsIgnoreCase("q")) {
                System.out.println(Color.PURPLE + "Goodbye!" + View.RESET);
                break;
            }

            if (command.equalsIgnoreCase("o")) {
                System.out.println("Which tile do you want to play? (1 - " + currentPlayer.getHand().size() + ")");
                final int tileIndex = requestInt(in, "Invalid tile index, please retype: ", s -> {
                    try {
                        int i = Integer.parseInt(s);
                        return i >= 1 && i <= currentPlayer.getHand().size();
                    } catch (NumberFormatException e) {
                        return false;
                    }
                }) - 1;

                if (game.getGridView().isEmpty())
                    game.first(Direction.RIGHT, tileIndex);
                else {
                    System.out.println("On which row do you want to place your tile? (0 - " + Grid.BOARD_SIZE + ")");
                    final int row = requestRow(in);

                    System.out.println("On which column do you want to place your tile? (0 - " + Grid.BOARD_SIZE + ")");
                    final int column = requestColumn(in);

                    try {
                        game.play(row, column, tileIndex);
                    } catch (QwirkleException e) {
                        View.displayError(e.getMessage());
                        continue;
                    }
                }
            }

            if (command.equalsIgnoreCase("l")) {
                System.out.println("Which direction do you want to play?");
                final
                var direction = requestDirection(in);
                System.out.println("Which tiles do you want to play? (1 - " + currentPlayer.getHand().size() + ")");
                final
                var tileIndexesInt = requestTilesIndexes(in);

                if (game.getGridView().isEmpty())
                    game.first(direction, tileIndexesInt);
                else {
                    System.out.println("On which row do you want to place your line? (0 - " + Grid.BOARD_SIZE + ")");
                    final int row = requestRow(in);

                    System.out.println("On which column do you want to place your line? (0 - " + Grid.BOARD_SIZE + ")");
                    final int column = requestColumn(in);

                    try {
                        game.play(row, column, direction, tileIndexesInt);
                    } catch (QwirkleException e) {
                        View.displayError(e.getMessage());
                        continue;
                    }
                }
            }

            if (command.equalsIgnoreCase("r")) {
                System.out.println("Which tile(s) do you want to replace?");

                try {
                    final
                    var tilesToChange = Arrays
                            .stream(requestTilesIndexes(in))
                            .mapToObj(currentPlayer::getOneTile)
                            .toArray(Tile[]::new);
                    currentPlayer.remove(tilesToChange);
                    for (final Tile tile: tilesToChange)
                        bag.getTiles().add(tile);
                    currentPlayer.refill();
                    game.nextPlayer();
                } catch (QwirkleException e) {
                    View.displayError(e.getMessage());
                    continue;
                }
            }

            if (command.equalsIgnoreCase("w")) {
                System.out.println("What name do you want to give to your game?");
                String saveName = in.nextLine().trim();
                if (Game.listSaves().contains(saveName)) {
                    System.out.println(Color.YELLOW + "A game with this name already exists, it will be overwritten." +
                            " (y/n)" + View.RESET);
                    String answer = in.nextLine().trim();
                    if (!answer.equalsIgnoreCase("y")) {
                        System.out.println("The game was not saved.");
                        continue;
                    }

                    game.write(saveName);
                    System.out.println("The game has been overwritten.");
                }
                game.write(saveName);
                System.out.println("The game has been saved.");
            }
        }

        in.close();
    }

    /**
     * Searches for saved games and returns a game object if found.
     *
     * @param in The scanner object for user input.
     * @return The game object if a saved game is found, null otherwise.
     */
    private static Game searchForSavedGame(Scanner in ) {
        if (Game.hasSaves()) {
            final
            var saves = Game.listSaves();
            System.out.println(Color.GREEN + "Found saved games:" + View.RESET);
            saves.forEach(System.out::println);
            String choice = readChoice();
            if (choice.equalsIgnoreCase("y")) {
                System.out.println("Which game do you want to load?");
                String saveName = in.nextLine().trim();
                if (saves.contains(saveName))
                    return Game.getFromFile(saveName);
                else System.out.println(Color.RED + "No saved game found." + View.RESET);
            } else System.out.println(Color.RED + "No saved game was loaded." + View.RESET);
        } else System.out.println(Color.RED + "No saved games found." + View.RESET);
        return null;
    }

    /**
     * Reads and returns the user's choice of loading a saved game.
     *
     * @return The user's choice ("y" or "n").
     */
    public static String readChoice() {
        Scanner scanner = new Scanner(System.in);
        String choice;

        while (true) {
            System.out.print(View.CYAN + "Do you want to load a saved game? (" + Color.GREEN + "y" +
                    View.ORANGE_BOLD + "/" + Color.RED + "n" + View.CYAN + "): " + View.RESET);
            choice = scanner.nextLine();

            if (choice.equalsIgnoreCase("y") || choice.equalsIgnoreCase("n")) {
                break;
            } else {
                System.out.println(View.RED_BOLD_BRIGHT + "Invalid choice. Please try again." + View.RESET);
            }
        }

        return choice;
    }

    /**
     * Requests the user to enter tile indexes for playing a line.
     *
     * @param in The scanner object for user input.
     * @return An array of tile indexes.
     */
    private static int[] requestTilesIndexes(Scanner in ) {
        final
        var tiles = requestString(in, "Invalid tiles, please re-type: ", s -> {
            final
            var data = s.split(" ");
            for (final String datum: data) {
                if (!datum.matches("^[1-6]$"))
                    return false;
            }
            return true;
        });

        final
        var tileIndexes = tiles.split(" ");
        final
        var tileIndexesInt = new int[tileIndexes.length];
        for (int i = 0; i < tileIndexes.length; i++)
            tileIndexesInt[i] = Integer.parseInt(tileIndexes[i]) - 1;
        return tileIndexesInt;
    }

    /**
     * Requests the user to enter a direction for playing a line.
     *
     * @param in The scanner object for user input.
     * @return The direction chosen by the user.
     */
    private static Direction requestDirection(Scanner in ) {
        final
        var request = requestString(in, "Invalid direction, please re-type: ", s -> {
            try {
                final
                var direction =
                        switch (s) {
                            case "u" -> Direction.UP;
                            case "d" -> Direction.DOWN;
                            case "l" -> Direction.LEFT;
                            case "r" -> Direction.RIGHT;
                            default -> Direction.NULL;
                        };
                return direction != Direction.NULL;
            } catch (IllegalArgumentException e) {
                return false;
            }
        });

        return switch (request) {
            case "u" -> Direction.UP;
            case "d" -> Direction.DOWN;
            case "l" -> Direction.LEFT;
            case "r" -> Direction.RIGHT;
            default -> Direction.NULL;
        };
    }

    /**
     * Requests the user to enter a column index.
     *
     * @param in The scanner object for user input.
     * @return The column index entered by the user.
     */
    private static int requestColumn(Scanner in ) {
        return requestInt(in, "Invalid column index, please retype: ", s -> {
            try {
                int i = Integer.parseInt(s);
                return i >= 0 && i < Grid.BOARD_SIZE;
            } catch (NumberFormatException e) {
                return false;
            }
        });
    }

    /**
     * Requests the user to enter a row index.
     *
     * @param in The scanner object for user input.
     * @return The row index entered by the user.
     */
    private static int requestRow(Scanner in ) {
        return requestInt(in, "Invalid row index, please retype: ", s -> {
            try {
                int i = Integer.parseInt(s);
                return i >= 0 && i < Grid.BOARD_SIZE;
            } catch (NumberFormatException e) {
                return false;
            }
        });
    }

    /**
     * Requests the user to enter an integer value.
     *
     * @param in           The scanner object for user input.
     * @param errorMessage The error message to display for invalid input.
     * @param matcher      The predicate to match the input against.
     * @return The integer value entered by the user.
     */
    private static int requestInt(Scanner in , String errorMessage, Predicate < String > matcher) {
        while (true) {
            String input = in.nextLine().trim();
            if (matcher.test(input)) {
                try {
                    return Integer.parseInt(input);
                } catch (NumberFormatException e) {
                    System.out.println(errorMessage);
                }
            } else {
                System.out.println(errorMessage);
            }
        }
    }

    /**
     * Requests the user to enter a non-empty string.
     *
     * @param in           The scanner object for user input.
     * @param errorMessage The error message to display for invalid input.
     * @param matcher      The predicate to match the input against.
     * @return The non-empty string entered by the user.
     */
    private static String requestString(Scanner in , String errorMessage, Predicate < String > matcher) {
        while (true) {
            String input = in.nextLine().trim();
            if (matcher.test(input)) {
                return input;
            } else {
                System.out.println(errorMessage);
            }
        }
    }
}