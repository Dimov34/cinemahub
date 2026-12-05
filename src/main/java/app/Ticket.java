package app;

public class Ticket {

    private int id;
    private int userId;
    private int screeningId;
    private String seatRow;
    private int seatNo;
    private double price;
    private String boughtAt;

    private String movieTitle;
    private String date;
    private String time;
    private String hallName;

    public Ticket(int userId, int screeningId, String seatRow, int seatNo, double price, String boughtAt) {
        this.userId = userId;
        this.screeningId = screeningId;
        this.seatRow = seatRow;
        this.seatNo = seatNo;
        this.price = price;
        this.boughtAt = boughtAt;
    }

    public Ticket(int id, int userId, int screeningId, String seatRow, int seatNo, double price,
            String boughtAt, String movieTitle, String date, String time, String hallName) {
        this(userId, screeningId, seatRow, seatNo, price, boughtAt);
        this.id = id;
        this.movieTitle = movieTitle;
        this.date = date;
        this.time = time;
        this.hallName = hallName;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getUserId() {
        return userId;
    }

    public int getScreeningId() {
        return screeningId;
    }

    public String getSeatRow() {
        return seatRow;
    }

    public int getSeatNo() {
        return seatNo;
    }

    public double getPrice() {
        return price;
    }

    public String getBoughtAt() {
        return boughtAt;
    }

    public String getMovieTitle() {
        return movieTitle;
    }

    public String getDate() {
        return date;
    }

    public String getTime() {
        return time;
    }

    public String getHallName() {
        return hallName;
    }

    @Override
    public String toString() {
        return movieTitle + ", " + date + " " + time + ", ред " + seatRow + ", място " + seatNo;
    }

    public Object[] getProperties() {
        return new Object[]{
            id, movieTitle, date, time, hallName, seatRow, seatNo, String.format("%.2f €", price)
        };
    }
}
