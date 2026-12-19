import java.util.regex.*;
import java.time.*;

public class SingleCountryGuess extends SingleGuess implements Accuracy {
    private String country;

    public void setCountry(String country){
        if (   (country.length() == 3) 
            && Pattern.compile("[a-zA-Z]{3}").matcher(country).find()
           )
            this.country = country.toUpperCase();
        else
            this.country = "000";
    }
    
    public String getCountry(){
        return country;
    }

    public SingleCountryGuess() {
        super();
        setCountry("");
    }

    public SingleCountryGuess(boolean success, LocalDate guessDate) {
        super(success, guessDate);
        setCountry("000");
    }

    public SingleCountryGuess(boolean success, LocalDate guessDate, String country) {
        super(success, guessDate);
        setCountry(country);
    }

    public SingleCountryGuess(boolean success, LocalDate guessDate, GameMode gameMode) {
        super(success, guessDate, gameMode);
        setCountry("000");
    }

    public SingleCountryGuess(boolean success, LocalDate guessDate, GameMode gameMode, String country) {
        super(success, guessDate, gameMode);
        setCountry(country);
    }

    //interface
    @Override
    public boolean isAccurate() {
        return getSuccess();
    }

    public String getDetailedInfo() {
        return getGuessID() + "\n" + getGuessDate() + "\n" + getCountry() + "\n" + getGameMode() + "\n" + getSuccess();
    }

    public String toString(){
        return super.toString()
               + " on a location in " + country;
    }
}