import java.util.*;

public class Game<T extends SingleGuess> {

    private ArrayList<T> guesses = new ArrayList<>();
    private ArrayList<Location> locations = new ArrayList<>();
    private List<String> playerNames = new ArrayList<>();
    private final GameMode gameMode;
    private final int maxGuesses;
    private boolean finished = false;

    //Constructors
    public Game(String playerName, GameMode gameMode, int maxGuesses) {
        this.gameMode = gameMode;
        this.maxGuesses = maxGuesses;
        this.playerNames.add(playerName); //first player = host
    }

    //register more players

    //register guesses for a single player game
    public void registerGuess(T guess) {
        if (guess.getGameMode() != this.gameMode) {
            throw new IllegalArgumentException("Wrong game mode provided, cannot accept guess.");
        }
        if (guesses.size() < maxGuesses) {
            guesses.add(guess);
            if (guesses.size() == maxGuesses) {
                finished = true;
            }
        }
        else
            throw new IllegalArgumentException("Cannot insert new guess, maximum number of guesses reached.");
    }

    //direct getters
    public ArrayList<T> getGuesses() {
        return guesses;
    }

    //get info
    public String getShortGameInfo() {
        return "Game in " + gameMode + " mode, with " + playerNames.size() + " player(s). In " + (finished ? "" : "UN") + "finished state, " + guesses.size() + " guesses made " + (maxGuesses < Integer.MAX_VALUE ? "out of " + maxGuesses : "");
    }

    public String getAllGuessesDetailedInfo() {
        StringBuilder sb = new StringBuilder();
        for (T guess : guesses) {
            sb.append(guess.getDetailedInfo()).append("\n");
        }
        return sb.toString();
    }

    public boolean isFinished() {
        return finished;
    }

    //typed return variable
    public T getLastGuess() {
        if (guesses.size() > 0)
            return guesses.get(guesses.size() - 1);
        else
            return null;
    }
}