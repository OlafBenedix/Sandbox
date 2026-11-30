import java.time.*;
import java.time.format.*;
import java.util.*;
import java.util.stream.DoubleStream;
import java.util.OptionalDouble;
import java.nio.file.*;

public class CountryStreak {
  static String guessesAsDumbString;
  static ArrayList<Double> timeLineSuccessRate = new ArrayList<Double>();
  static ArrayList<Integer> seriesOfStreaks = new ArrayList<Integer>();

  static void browseGuesses()
  {
    //placeholder for later
    //once Class GuessHistory is implemented, more interesting choices can be offered
    //for now just print the guessStrings
    IO.println("Your country streak is: " + guessesAsDumbString);
    //IO.println("In compact form: " + guessesAsCompressedString);
  }

  static void addGuess()
  {
    IO.println(" --- add a guess ---\n successful? (1,*,y if yes)");      
    String guessInput = IO.readln();
    SingleGuess g = new SingleGuess(
      guessInput.contentEquals("*") || guessInput.contentEquals("1") || guessInput.contentEquals("y"),
      LocalDate.now()
        );
    guessesAsDumbString += g.getSuccess() ? '*' : '?';

    DateTimeFormatter formatAtGuessCreation = DateTimeFormatter.ofPattern("dd.MM.yyyy");
    IO.println("Your guess was registered as '"
                        + g.getSuccess() + "' on "
                        + g.getGuessDate().format(formatAtGuessCreation)
                        + " with Guess ID# " + g.getGuessID()
                        + " in game mode " + g.getGameMode());
  }

  static void showStatsSuccessRates()
  {
    IO.print("Your overall success rate is: %.2f%% over %d guesses.%n%n"
            .formatted(
                       100*GuessingUtils.successRateOfSimpleString(guessesAsDumbString)
                      ,guessesAsDumbString.length()));
    int choice = 0;

    do {
      IO.println("show partial success rate for series of how many guesses? (0 to exit)");
      choice = Integer.parseInt(IO.readln().trim());//orElse(0)
      if (choice > 0) {
        //inferPartialSuccessRates(choice);
        timeLineSuccessRate = GuessingUtils.getPartialSuccessRatesFromSimpleString(choice, guessesAsDumbString);
        IO.println("in chunks of " + choice + " guesses, your success rate developed as follows:");
        IO.println(timeLineSuccessRate.stream().map("%.2f"::formatted).toList());
      }
    }
    while (choice != 0);
  }

  static void showStatsStreaks()
  {
    //inferSeriesOfStreaks();
    seriesOfStreaks = GuessingUtils.getStreaksFromSimpleString(guessesAsDumbString);
    IO.println("you had the following streaks:\n"+seriesOfStreaks);
    IO.println("your longest streak was: %d%n".formatted((int)GuessingUtils.getGuessingStatsFromSimpleString(StatType.LONGEST, guessesAsDumbString)));
    IO.println("your streak average was: %.2f%n".formatted(GuessingUtils.getGuessingStatsFromSimpleString(StatType.MEAN, guessesAsDumbString)));
    IO.println("your median streak was: " + GuessingUtils.getGuessingStatsFromSimpleString(StatType.MEDIAN, guessesAsDumbString));
    IO.println("your current streak is at: " + (int)GuessingUtils.getGuessingStatsFromSimpleString(StatType.CURRENT, guessesAsDumbString));
  }

  public static void main(String[] args) {
    int state = 0;

    //try reading input from file
    List<String> lines = null;
    try{
      lines = Files.readAllLines(Path.of("DataInput/testdata.txt"));
    }
    catch (Exception e) {
      IO.println(e.getClass());
    }
    if (lines != null)
      for (String line:lines){IO.println("line successfully read from file:" + line);}
    else
      IO.println("nothing to process");
    //use first line to build GuessHistory object
    if (lines != null && lines.size() > 0 && GuessingUtils.isCompressedGuessString(lines.get(0)))
      guessesAsDumbString = GuessingUtils.transformCompressedToSimpleString(lines.get(0));
    IO.println("transformed first line from file: " + guessesAsDumbString);

    //placeholder block for Input Data - later to be read from file
    //IO.println("testing: "+ new CountryGuess(true, LocalDate.now(), "USA"));
   // guessesAsDumbString = "10?**10***1?";
    String guessesAsCompressedString = "*?10*?*??2*";
    //input may be tested for format compliance by
    if (GuessingUtils.isCompressedGuessString(guessesAsCompressedString))
      IO.println("compressed guess string is valid");
    else
      IO.println("compressed guess string is invalid");
    
    //sanitize Input Data
    if (GuessingUtils.isDumbString(guessesAsDumbString))
      guessesAsDumbString = GuessingUtils.standardizeDumbString(guessesAsDumbString);

    //testing for achievement
    Achievement testAchievement = null;
    if(GuessingUtils.getGuessingStatsFromSimpleString(StatType.LONGEST, guessesAsDumbString) >= 4)
        testAchievement = new Achievement("4-in-a-row", "Test Player 1", 1, LocalDate.now(), "guessed the correct country 4 times in a row");
    //later, we can now check if the achievement has been unlocked
    if (testAchievement != null)
        IO.println("Achievement unlocked: " + testAchievement.name() + " for player " + testAchievement.playerName() + " on " + testAchievement.date());
        //in this case, we can deal further with the achievement, e.g. store it somewhere etc...
    else
        IO.println("No achievement unlocked yet.");
    //end of achievement testing
    
    //Main Menu
    do
    {
      IO.println("1 - show current guesses, 2 - add guess, 3 - success rates, 4 - streak stats, else - end");
      state = Integer.parseInt(IO.readln().trim());//5 - end; orElse: repeat menu
      switch (state)
      {
        case 1:
          browseGuesses();
          break;
        case 2:
          addGuess();
          break;
        case 3:
          showStatsSuccessRates();
          break;
        case 4:
          showStatsStreaks();
          break;
        default: state = 0;
      }
    }
    while (state > 0);
    System.out.println(" --- bye ---");   
  }
/*
    //Test Data for currently developed features
    GuessHistory testGH = new GuessHistory();
    testGH.addGuess(new SingleGuess(true, LocalDate.now(), GameMode.NMPZ));
    testGH.addGuess(new SingleScoredGuess(false, LocalDate.now().minusDays(2), 3421, 567.0));
    testGH.addGuess(new SingleGuess());
    testGH.addGuess(new SingleTimedGuess(true, LocalDate.now().minusDays(1), GameMode.MOVING, 45.3, 60.0));
    testGH.addGuess(new SingleGuess(false, LocalDate.now().minusDays(3), GameMode.TURBO));
    testGH.addGuess(new SingleTimedGuess(true, LocalDate.now().minusDays(7), GameMode.MOVING, 60.0, 60.0));
    testGH.addGuess(new SingleCountryGuess(true, LocalDate.now().minusDays(4), "RWA"));
    testGH.printBasicStats();
    IO.println("---------------");
    testGH.peekPreview(0, 6);
*/
}