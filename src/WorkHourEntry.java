public class WorkHourEntry {

    private int id;
    private String name;
    private String role;
    private double hours;

    // Constructor
    public WorkHourEntry(int id, String name, String role, double hours) {
        this.id = id;
        this.name = name;
        this.role = role;
        this.hours = hours;
    }

    // Getters
    public int getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getRole() {
        return role;
    }

    public double getHours() {
        return hours;
    }

    // Setters
    public void setId(int id) {
        this.id = id;
    }

    public void setName(String name) {
        this.name = name;
    }

    public void setRole(String role) {
        this.role = role;
    }

    public void setHours(double hours) {
        this.hours = hours;
    }
}
