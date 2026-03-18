public class Theatre {
    private final String theatreId;
    private final String name;
    private final String city;

    public Theatre(String theatreId, String name, String city) {
        this.theatreId = theatreId;
        this.name = name;
        this.city = city;
    }

    public String getTheatreId() { return theatreId; }
    public String getName() { return name; }
    public String getCity() { return city; }
}
