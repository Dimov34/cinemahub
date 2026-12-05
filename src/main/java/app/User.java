package app;

public class User {

    private int id;
    private String fullName;
    private String email;
    private String username;
    private String status;
    private int points;

    public User(String fullName, String email, String username) {
        this.fullName = fullName;
        this.email = email;
        this.username = username;
        this.status = "user";
        this.points = 0;
    }

    public User(int id, String fullName, String email, String username, String status, int points) {
        this.id = id;
        this.fullName = fullName;
        this.email = email;
        this.username = username;
        this.status = status;
        this.points = points;
    }

    public boolean isAdmin() {
        return "admin".equals(status);
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public int getPoints() {
        return points;
    }

    public void setPoints(int points) {
        this.points = points;
    }

    @Override
    public String toString() {
        return fullName + " (" + username + ")";
    }
}
