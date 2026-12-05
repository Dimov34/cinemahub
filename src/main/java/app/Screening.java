package app;

public class Screening {

    private int id;
    private int movieId;
    private int hallId;
    private String date;
    private String time;
    private double price;

    private String movieTitle;
    private String hallName;
    private int soldTickets;

    public Screening(int movieId, int hallId, String date, String time, double price) {
        this.movieId = movieId;
        this.hallId = hallId;
        this.date = date;
        this.time = time;
        this.price = price;
    }

    public Screening(int id, int movieId, int hallId, String date, String time, double price,
            String movieTitle, String hallName, int soldTickets) {
        this(movieId, hallId, date, time, price);
        this.id = id;
        this.movieTitle = movieTitle;
        this.hallName = hallName;
        this.soldTickets = soldTickets;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getMovieId() {
        return movieId;
    }

    public void setMovieId(int movieId) {
        this.movieId = movieId;
    }

    public int getHallId() {
        return hallId;
    }

    public void setHallId(int hallId) {
        this.hallId = hallId;
    }

    public String getDate() {
        return date;
    }

    public void setDate(String date) {
        this.date = date;
    }

    public String getTime() {
        return time;
    }

    public void setTime(String time) {
        this.time = time;
    }

    public double getPrice() {
        return price;
    }

    public void setPrice(double price) {
        this.price = price;
    }

    public String getMovieTitle() {
        return movieTitle;
    }

    public String getHallName() {
        return hallName;
    }

    public int getSoldTickets() {
        return soldTickets;
    }

    @Override
    public String toString() {
        return date + " " + time + " · " + hallName + " · " + String.format("%.2f €", price);
    }

    public Object[] getProperties() {
        return new Object[]{
            id, movieTitle, hallName, date, time, String.format("%.2f €", price), soldTickets
        };
    }
}
