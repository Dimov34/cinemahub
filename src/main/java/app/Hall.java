package app;

public class Hall {

    private int id;
    private String name;
    private String type;
    private int rowsCount;
    private int seatsPerRow;

    public Hall(String name, String type, int rowsCount, int seatsPerRow) {
        this.name = name;
        this.type = type;
        this.rowsCount = rowsCount;
        this.seatsPerRow = seatsPerRow;
    }

    public Hall(int id, String name, String type, int rowsCount, int seatsPerRow) {
        this(name, type, rowsCount, seatsPerRow);
        this.id = id;
    }

    public int getTotalSeats() {
        return rowsCount * seatsPerRow;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public int getRowsCount() {
        return rowsCount;
    }

    public void setRowsCount(int rowsCount) {
        this.rowsCount = rowsCount;
    }

    public int getSeatsPerRow() {
        return seatsPerRow;
    }

    public void setSeatsPerRow(int seatsPerRow) {
        this.seatsPerRow = seatsPerRow;
    }

    @Override
    public String toString() {
        return name + " · " + type;
    }

    public Object[] getProperties() {
        return new Object[]{
            id, name, type, rowsCount, seatsPerRow, getTotalSeats()
        };
    }
}
