package practice.exam.flights;

/** An immutable flight. This class is provided: do not change it. */
public class Flight {
    private final String code;
    private final String from;   // the city the flight leaves from
    private final String to;     // the city the flight flies to
    private final int minutes;   // how long the flight takes; > 0
    private final int price;     // in dollars; > 0

    public Flight(String code, String from, String to, int minutes, int price) {
        this.code = code;
        this.from = from;
        this.to = to;
        this.minutes = minutes;
        this.price = price;
    }

    public String getCode() { return code; }

    public String getFrom() { return from; }

    public String getTo() { return to; }

    public int getMinutes() { return minutes; }

    public int getPrice() { return price; }

    @Override
    public String toString() {
        return code + " " + from + "->" + to + " " + minutes + "min $" + price;
    }
}
