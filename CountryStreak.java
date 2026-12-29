import java.time.*;
import java.time.format.*;
import java.util.*;
import java.util.stream.DoubleStream;
import java.nio.file.*;

class FilterStats implements Runnable {
      GuessHistory gh;
      LocalDate dateFrom, dateTo;

      FilterStats(GuessHistory gh, LocalDate dateFrom, LocalDate dateTo){
        this.gh = gh;
        this.dateFrom = dateFrom;
        this.dateTo = dateTo;
      }

      @Override public void run() {
        GuessHistory ghFiltered = new GuessHistory(
        "partial stats from " + dateFrom + " to " + dateTo,
        gh.getGuesses()
              .stream()
              .filter( (x) -> x.getGuessDate().isAfter(dateFrom)
                         && x.getGuessDate().isBefore(dateTo) )
            .toList() );
        ghFiltered.printBasicStats();
        ghFiltered.printStreakStats();

        //try{Thread.sleep(1000);}catch(InterruptedException ex){}
      }
    }

public class CountryStreak {
  static String guessesAsDumbString;
  static ArrayList<Double> timeLineSuccessRate = new ArrayList<Double>();
  static ArrayList<Integer> seriesOfStreaks = new ArrayList<Integer>();

  public static void main(String[] args) {
    int state = 0;

    //Main Menu
    do
    {
      IO.println("1 - simple file operations, 2 - misc. OOP tests, 3 - test game class, 4 - extended format and parallel processing, 5 - start a simple GUI, else - end");
      state = Integer.parseInt(IO.readln().trim());//5 - end; orElse: repeat menu
      switch (state)
      {
        case 1:
          simpleFileOperations();
          break;
        case 2:
          testMiscellaneous();
          break;
        case 3:
          testGameClass();
          break;
        case 4:
          extendedFormatAndStats();
          break;
        case 5:
          devSimpleGui();
          break;
        default: state = 0;
      }
    }
    while (state > 0 && state < 5);
    System.out.println(" --- bye ---");
       
  }

  public static void devSimpleGui()
  {
    IO.println(" --- Simple GUI ---\n(in development)");

    var simpleGui = new SimpleGui();
    simpleGui.showStaticFrame("first Frame without any functionality");

  }

  public static void extendedFormatAndStats()
  {
    //read file
    List<String> lines = null;
    try{
      lines = Files.readAllLines(Path.of("DataInput/date_success.txt"));
    }
    catch (Exception e) {
      IO.println(e.getClass());
    }
    if (lines == null) {
      IO.println("nothing to process");
      return;
    }

    //build GuessHistory
    GuessHistory testGH = new GuessHistory("Test Player 2");
    for (String line:lines) {
      String[] parts = line.split(":");
      assert parts.length == 2 : "Line must have 2 parts separated by colon";
      
      LocalDate guessDate = LocalDate.parse((parts[0]).trim(), DateTimeFormatter.ofPattern("dd.MM.yyyy"));
      if (guessDate != null && GuessingUtils.isCompressedGuessString((parts[1]).trim()) ) {
        String jitGuesses = GuessingUtils.transformCompressedToSimpleString((parts[1]).trim());
        for (int i = 0; i < jitGuesses.length(); i++)
            testGH.addGuess(jitGuesses.charAt(i) == '*', guessDate);
      }
    }

    //parallel evaluation of weekly stats
    Thread f1 = new Thread(new FilterStats(testGH, LocalDate.of(2026,11,22), LocalDate.of(2026,11,30)));
    Thread f2 = new Thread(new FilterStats(testGH, LocalDate.of(2026,11,29), LocalDate.of(2026,12,07)));

    f1.start();
    f2.start();
  }

  public static void testGameClass()
  {
    // testing newly developed Game Class
    Game<SingleGuess> testGame = new Game<>("Test Player 1", GameMode.NO_MOVE, 5);
    IO.println(testGame.getShortGameInfo());
    testGame.registerGuess(new SingleCountryGuess(true, LocalDate.now(), GameMode.NO_MOVE, "ARG"));
    IO.println(testGame.getShortGameInfo());
    //testGame.registerGuess(new SingleCountryGuess(true, LocalDate.now(), GameMode.NO_MOVE, "ALB"));
    testGame.registerGuess(new SingleTimedGuess(true, LocalDate.now(), GameMode.NO_MOVE, 45.,60.));
    testGame.registerGuess(new SingleTimedGuess(true, LocalDate.now(), GameMode.NO_MOVE, 60.,60.));
    IO.println(testGame.getShortGameInfo());
    //testGame.registerGuess(new SingleGuess(false, LocalDate.now(), GameMode.MOVING));
    //will throw exception because of wrong game mode
    //testGame.registerGuess(new SingleCountryGuess(false, LocalDate.now(), GameMode.NO_MOVE, "AUS"));
    testGame.registerGuess(new SingleScoredGuess(false, LocalDate.now(), GameMode.NO_MOVE, 4800, 45.6));
    IO.println(testGame.getShortGameInfo());
    if (! testGame.isFinished())
        //testGame.registerGuess(new SingleCountryGuess(false, LocalDate.now(), GameMode.NO_MOVE, "AUT"));
        testGame.registerGuess(new SingleScoredGuess(false, LocalDate.now(), GameMode.NO_MOVE, 2800, 354.8));
    IO.println(testGame.getShortGameInfo());
    IO.println(testGame.getAllGuessesDetailedInfo());
    //typed retrieval of guess is possible
    SingleGuess l1 = testGame.getLastGuess();
    IO.println("\nlast guess as SingleGuess: " + l1);
    IO.println(l1.getDetailedInfo());

    //trying out streams and lambda stuff
    var tv1 = testGame
              .getGuesses()
              .stream()
              .count();
    IO.println("count of guesses in testGame: " + tv1);

    var tv2 = testGame
              .getGuesses()
              .stream()
              .filter(g -> g.isAccurate())
              .count();
    IO.println("count of accurate guesses in testGame: " + tv2);

    var tv3 = testGame
              .getGuesses()
              .stream()
              .filter(g -> g.isAccurate())
              .toList();
    IO.println("accurate guesses: " + tv3);

    var tv4 = testGame
              .getGuesses()
              .stream()
              .filter(g -> g.isAccurate())
              .map(g -> g.getSuccess())
              .toList();
    IO.println("accurate guesses, also successful?: " + tv4);
  }

  public static void simpleFileOperations()
  {
    int state = 0;

    //read input from file
    List<String> lines = null;
    try{
      lines = Files.readAllLines(Path.of("DataInput/testdata.txt"));
    }
    catch (Exception e) {
      IO.println(e.getClass());
    }
   /* if (lines != null)
      for (String line:lines){IO.println("line successfully read from file:" + line);}
    else
      IO.println("nothing to process");
    */

    //use first line to build GuessHistory object
    if (lines != null && lines.size() > 0 && GuessingUtils.isCompressedGuessString(lines.get(0)))
      guessesAsDumbString = GuessingUtils.transformCompressedToSimpleString(lines.get(0));
    IO.println("transformed first line from file: " + guessesAsDumbString);

    GuessHistory testGH = new GuessHistory("Test Player 1", guessesAsDumbString);
    testGH.printBasicStats();
    //testGH.peekPreview(4,6);

    //Main Menu
    do
    {
      IO.println("1 - show current guesses, 2 - add guess, 3 - success rates, 4 - streak stats, else - end");
      state = Integer.parseInt(IO.readln().trim());//5 - end; orElse: repeat menu
      switch (state)
      {
        case 1:
          IO.println("Your currently registered guesses: " + testGH.getCurrentGuessesAsSimpleString());
          break;
        case 2:
          testGH.addGuessByUserPrompt();
          break;
        case 3:
          testGH.printSuccessRateOverTime();
          break;
        case 4:
          testGH.printStreakStats();
          break;
        default: state = 0;
      }
    }
    while (state > 0);
    System.out.println(" --- bye ---");
  }

  public static void testMiscellaneous()
  {
    //Test Data for development of GuessHistory class
    GuessHistory testGH = new GuessHistory();
    testGH.addGuess(new SingleCountryGuess(true, LocalDate.now(), GameMode.NMPZ));
    testGH.addGuess(new SingleScoredGuess(false, LocalDate.now().minusDays(2), 3421, 567.0));
    testGH.addGuess(new SingleCountryGuess());
    testGH.addGuess(new SingleTimedGuess(true, LocalDate.now().minusDays(1), GameMode.MOVING, 45.3, 60.0));
    testGH.addGuess(new SingleCountryGuess(false, LocalDate.now().minusDays(3), GameMode.TURBO));
    testGH.addGuess(new SingleTimedGuess(true, LocalDate.now().minusDays(7), GameMode.MOVING, 60.0, 60.0));
    testGH.addGuess(new SingleCountryGuess(true, LocalDate.now().minusDays(4), "RWA"));
    testGH.printBasicStats();
    IO.println("---------------");
    testGH.peekPreview(0, 2);
    //end of GuessHistory testing
 
   //sanitize Input Data
    guessesAsDumbString = "10?*10***1?";
    if (GuessingUtils.isDumbString(guessesAsDumbString))
      guessesAsDumbString = GuessingUtils.standardizeDumbString(guessesAsDumbString);

    //testing Location record
    Location testLoc = new Location(45.123, -93.456, "USA", "NA");
    IO.println("test location: " + testLoc);
    //end of Location testing

    //testing during development of CountryData class
    CountryData testCD = new CountryData();
    testCD.loadDataFromFile("DataInput/ggcountries.txt");
    IO.println("loaded country data from file, first 10 entries:");
    testCD.printMapping(5);
    //end of CountryData testing

    //testing during development of Achievement record
    Achievement testAchievement = null;
    if(GuessingUtils.getGuessingStatsFromSimpleString(StatType.LONGEST, guessesAsDumbString) >= 4)
    {
      try{
        testAchievement = new Achievement("the GW classic", "Test Player 1", 4, LocalDate.now(), "guessing the correct country 4 times in a row");
      }
      catch (IllegalArgumentException e) {
        IO.println("Achievement could not be registered: " + e.getMessage());
      }
    }
    //later, we can now check if the achievement has been unlocked
    if (testAchievement != null)
        IO.println("Achievement unlocked: " + testAchievement.name() + " by " + testAchievement.description() + " for player " + testAchievement.playerName() + " on " + testAchievement.date());
        //in this case, we can deal further with the achievement, e.g. store it somewhere etc...
    else
        IO.println("No achievement unlocked yet.");
    //end of Achievement testing
  }

}