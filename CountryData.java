import java.io.*;
import java.nio.file.*;
import java.util.*;

public class CountryData {

    //Set Kürzel ID3
    private Set<String> ID3Codes = new HashSet<>();
    //Set Ländername
    private Set<String> countryNames = new HashSet<>();
    //Map ID3 -> Ländername
    private Map<String, String> ID3ToCountryName = new HashMap<>();
    
    //Enum Kontinente
    //Map ID3 -> ArrayList(oder nur Array?)<Enum Kontinente> (um transkontinentale Länder zu beschreiben; ein konkreter Kontinent kann später nur an einer konkreten Location hängen)

    //Konstruktor CountryData nur leer
    public CountryData() {
        //leer
    }

    //print methods for testing
    public void printMapping(int limit) {
        IO.println("The complete structure contains:");
        IO.println("ID3 codes: " + ID3Codes.size());
        IO.println("Country names: " + countryNames.size());
        IO.println("mapping entries: " + ID3ToCountryName.size());
        IO.println("Printing "+ limit + " entries for a quick peek:");

        int count = 0;
        for (var mapping : ID3ToCountryName.entrySet()) {
            IO.println(mapping.getKey() + " -> " + mapping.getValue());
            count++;
            if (count >= limit) break;
        }
    }

    //Hilfsmethoden (privat)
    private void addCountry(String ID3, String countryName) {
        ID3Codes.add(ID3);
        countryNames.add(countryName);
        ID3ToCountryName.put(ID3, countryName);
    }

    private void addCountryLineWithChecks(String line) {
        //correct format - can line be parsed? If yes, usable parts are extracted
        String[] parts = line.split(";");
        assert parts.length >= 3 : "Line must have at least 3 parts separated by semicolons";
        if ( ! parts[0].trim().matches("[a-zA-Z]{2}") || ! parts[1].trim().matches("[a-zA-Z]{3}") || parts[2].trim().isEmpty() ) {
            IO.println("Invalid line format: " + line);
            return;
        }        //ignorieren vorerst ggf. weitere Teile der Zeile; dies werden später die Informationen zu Kontinenten sein
        String code = parts[1].trim().toUpperCase();
        String name = parts[2].trim();
        
        //consistency checks with existing data; inserting/updating data according to business logic
        if ( ID3Codes.contains(code) ) {
            IO.print("Warning: Code " + code + " already exists. ");
            if ( ID3ToCountryName.get(code).equals(name) ) 
                IO.println("(double entry can be safely ignored)");
            else { //code exists but is mapped to different name
                String oldName = ID3ToCountryName.get(code);
                countryNames.remove(oldName);
                countryNames.add(name);
                ID3ToCountryName.put(code, name);
                IO.println("Updated mapping for code " + code + ": " + oldName + " -> " + name);
            }
        }
        else { //code does not exist yet
          if (countryNames.contains(name)) {
            IO.println("Warning: Country name " + name + " has already been registered and can not be used for two different codes. The entry for code " + code + " will be ignored.");
          }
          else //completely new code/name pair
            addCountry(code, name);
        }
    }

    //befüllen später mit Daten aus Dateien
    public void loadDataFromFile(String filename) {
        if( ! Files.exists(Path.of(filename)) ) {
            IO.println("File not found: " + filename);
            return;
        }
        List<String> lines = null;
        try {
            lines = Files.readAllLines(Path.of(filename));
        } catch (IOException e) {
            IO.println("Error reading file: " + filename);
            return;
        }
        for (String line : lines) {
            String[] parts = line.split(";");
            if (parts.length >= 3)
                addCountryLineWithChecks(line);
            else
                IO.println("Invalid line format: " + line);
        }
    }
}
