package app;

public class Movie {

    private int id;
    private String title;
    private String genre;
    private int durationMin;
    private int ageRating;
    private String premiere;
    private String description;
    private String poster;

    public Movie(String title, String genre, int durationMin, int ageRating,
            String premiere, String description, String poster) {
        this.title = title;
        this.genre = genre;
        this.durationMin = durationMin;
        this.ageRating = ageRating;
        this.premiere = premiere;
        this.description = description;
        this.poster = poster;
    }

    public Movie(int id, String title, String genre, int durationMin, int ageRating,
            String premiere, String description, String poster) {
        this(title, genre, durationMin, ageRating, premiere, description, poster);
        this.id = id;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getGenre() {
        return genre;
    }

    public void setGenre(String genre) {
        this.genre = genre;
    }

    public int getDurationMin() {
        return durationMin;
    }

    public void setDurationMin(int durationMin) {
        this.durationMin = durationMin;
    }

    public int getAgeRating() {
        return ageRating;
    }

    public void setAgeRating(int ageRating) {
        this.ageRating = ageRating;
    }

    public String getPremiere() {
        return premiere;
    }

    public void setPremiere(String premiere) {
        this.premiere = premiere;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getPoster() {
        return poster;
    }

    public void setPoster(String poster) {
        this.poster = poster;
    }

    @Override
    public String toString() {
        return title;
    }

    public Object[] getProperties() {
        return new Object[]{
            id, title, genre, durationMin, ageRating + "+", premiere
        };
    }
}
