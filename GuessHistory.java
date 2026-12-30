import java.time.*;
import java.time.format.*;
import java.util.List;
import java.util.ArrayList;

public class GuessHistory {
    private String playerName;
    private ArrayList<SingleGuess> guesses = new ArrayList<>();

    //Konstruktoren
    public GuessHistory() {
        playerName = "Test Player 1";
    }

    public GuessHistory(String playerName, List<SingleGuess> guesses) {
        this.playerName = playerName;
        this.guesses = new ArrayList<SingleGuess>(guesses);
    }

    public GuessHistory(String playerName) {
        this.playerName = playerName;
    }

    public GuessHistory(String playerName, SingleGuess guess) {
        this.playerName = playerName;
        guesses.add(guess);
    }

    GuessHistory(String playerName, String simpleString) {
        this.playerName = playerName;
        for (int i = 0; i < simpleString.length(); i++) {
            boolean success = ( simpleString.charAt(i) == '*');
            LocalDate guessDate = LocalDate.now().minusDays(simpleString.length() - 1 - i);
            guesses.add(new SingleCountryGuess(success, guessDate));
        }
    }

    //getter
    public String getPlayerName() {
        return playerName;
    }

    public ArrayList<SingleGuess> getGuesses() {
        return guesses;
    }

    //setter
    public void setPlayerName(String playerName) {
        this.playerName = playerName;
    }
    
    //guesses hinzufügen
    public void addGuess(SingleGuess guess) {
        guesses.add(guess);
    }

    public void addGuess(boolean success, LocalDate guessDate) {
        guesses.add(new SingleCountryGuess(success, guessDate));
    }

    public void addGuessByUserPrompt() {
        IO.println(" --- add a guess ---\n successful? (1,*,y if yes)");      
        String guessInput = IO.readln();
        SingleCountryGuess g = new SingleCountryGuess(
            guessInput.contentEquals("*") || guessInput.contentEquals("1") || guessInput.contentEquals("y"),
            LocalDate.now()
            );
        guesses.add(g);
        DateTimeFormatter dtf = DateTimeFormatter.ofPattern("dd.MM.yyyy");
        IO.println("Your guess was registered as '"
                        + g.getSuccess() + "' on "
                        + g.getGuessDate().format(dtf)
                        + " with Guess ID# " + g.getGuessID()
                        + " in game mode " + g.getGameMode());
    }

    public void addGuess(boolean success, LocalDate guessDate, GameMode gameMode) {
        guesses.add(new SingleCountryGuess(success, guessDate, gameMode));
    }

    //Hilfsmethoden (intern?)
    private void sortGuessesByDate() {
        guesses.sort((g1, g2) -> g1.getGuessDate().compareTo(g2.getGuessDate()));
    }

    private void sortGuessesByDateThenID() {
        guesses.sort((g1, g2) -> {
            int dateComparison = g1.getGuessDate().compareTo(g2.getGuessDate());
            if (dateComparison != 0) {
                return dateComparison;
            } else {
                return Integer.compare(g1.getGuessID(), g2.getGuessID());
            }
        });
    }

    private LocalDate getEarliestGuessDate() {
        if (guesses.isEmpty()) return null;
        LocalDate earliestDate = guesses.get(0).getGuessDate();
        for (SingleGuess guess : guesses) {
            if (guess.getGuessDate().isBefore(earliestDate)) {
                earliestDate = guess.getGuessDate();
            }
        }
        return earliestDate;
    }

    private LocalDate getLatestGuessDate() {
        if (guesses.isEmpty()) return null;
        LocalDate latestDate = guesses.get(0).getGuessDate();
        for (SingleGuess guess : guesses) {
            if (guess.getGuessDate().isAfter(latestDate)) {
                latestDate = guess.getGuessDate();
            }
        }
        return latestDate;
    }

    public String getCurrentGuessesAsSimpleString() {
        StringBuilder simpleStringBuilder = new StringBuilder();
        for (SingleGuess guess : guesses) {
            simpleStringBuilder.append(guess.getSuccess() ? '*' : '?');
        }
        return simpleStringBuilder.toString();
    }

    //Auswertungen erfragen
    public void printBasicStats() {
      IO.println("-------- Guess History of --------");
      IO.println("Player Name: " + playerName);
      IO.println("guesses made: " + guesses.size());
      if (getEarliestGuessDate() != null && getLatestGuessDate() != null)
        IO.println("guesses from: " + getEarliestGuessDate() + " to " + getLatestGuessDate());
      //ggf. Anzahl spezialisierter Guesses (Country, timed...)
    }

    public String getBasicStatsAsString() {
        String statsString = "-------- Guess History of --------"
            + "\nPlayer Name: " + playerName
            + "\nguesses made: " + guesses.size();
        if (getEarliestGuessDate() != null && getLatestGuessDate() != null)
        {
            statsString +="\nat %.2f%% success rate".formatted(100*GuessingUtils.successRateOfSimpleString(getCurrentGuessesAsSimpleString()))
                        + "\nguesses from: " + getEarliestGuessDate()
                        + " to " + getLatestGuessDate();
        }
        return statsString;
      //ggf. Anzahl spezialisierter Guesses (Country, timed...)
    }

    public void printStreakStats() {
      if (guesses.isEmpty()) {
          IO.println("Guess History is empty");
          return;
      }
      String currentGuessesAsSimpleString = getCurrentGuessesAsSimpleString();
      ArrayList<Integer> seriesOfStreaks = GuessingUtils.getStreaksFromSimpleString(currentGuessesAsSimpleString);
      IO.println("you had the following streaks:\n"+seriesOfStreaks);
      IO.println("your longest streak was: %d%n".formatted((int)GuessingUtils.getGuessingStatsFromSimpleString(StatType.LONGEST, currentGuessesAsSimpleString)));
      IO.println("your streak average was: %.2f%n".formatted(GuessingUtils.getGuessingStatsFromSimpleString(StatType.MEAN, currentGuessesAsSimpleString)));
      IO.println("your median streak was: " + GuessingUtils.getGuessingStatsFromSimpleString(StatType.MEDIAN, currentGuessesAsSimpleString));
      IO.println("your current streak is at: " + (int)GuessingUtils.getGuessingStatsFromSimpleString(StatType.CURRENT, currentGuessesAsSimpleString));
    }

    public void printSuccessRateOverTime() {
      if (guesses.isEmpty()) {
          IO.println("Can not print success rate over time, Guess History is empty");
          return;
      }
      String currentGuesses = getCurrentGuessesAsSimpleString();
      IO.print("Your overall success rate is: %.2f%% over %d guesses.%n%n"
          .formatted(100*GuessingUtils.successRateOfSimpleString(currentGuesses)
                    ,currentGuesses.length()));
      int choice = 0;
      do {
          IO.println("show partial success rate for series of how many guesses? (0 to exit)");
          choice = Integer.parseInt(IO.readln().trim());//orElse(0)
          if (choice > 0) {
              ArrayList<Double> timeLineSuccessRate = new ArrayList<Double>();
              timeLineSuccessRate = GuessingUtils.getPartialSuccessRatesFromSimpleString(choice, currentGuesses);
              IO.println("in chunks of " + choice + " guesses, your success rate developed as follows:");
              IO.println(timeLineSuccessRate.stream().map("%.2f"::formatted).toList());
          }
        }
        while (choice != 0);
    }

    public void printOneGuessBasic(int index) {
      if (index < 0 || index >= guesses.size()) {
          IO.println("Invalid index for guess.");
          return;
      }
      IO.println(guesses.get(index).getBasicInfo());
    }

    public void printOneGuessDetailed(int index) {
      if (index < 0 || index >= guesses.size()) {
          IO.println("Invalid index for guess.");
          return;
      }
      IO.println(guesses.get(index).getDetailedInfo());
    }

    public void peekPreview(int startIndex, int endIndex) {
      if (startIndex < 0 || endIndex > guesses.size() || startIndex > endIndex) {
          IO.println("Invalid range for preview.");
          return;
      }
      for (int i = startIndex; i <= endIndex; i++) {
          printOneGuessDetailed(i);
      }
    }

}