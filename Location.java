import java.util.Objects;

public record Location (int id, double lat, double lon, String countryID3, String continent){
//later: version number or date to reflect updated coverage
    public Location (int id, double lat, double lon, String countryID3, String continent) {
        this.id = id;
        this.lat = lat;
        this.lon = lon;
        this.countryID3 = countryID3;
        this.continent = continent;
    }

    public Location(double lat, double lon, String countryID3, String continent) {
        this(Objects.hash(lat,lon), lat, lon, countryID3, continent);
    }
}
// for now: believe country and continent are checked outside constructor
// later: consistency check country vs. continent in CountryData object
// later: Konstruktor (lat,lon,GeoLocator object)
// call GeoLocator to determine country and continent