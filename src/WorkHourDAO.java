import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class WorkHourDAO {

    // Add a new work hour entry to the database
    public String addWorkHour(WorkHourEntry entry) {

        String sql = "INSERT INTO WorkHours (Name, Role, Hours) VALUES (?, ?, ?)";

        try {
            Connection conn = DatabaseConnection.getConnection();

            if (conn == null) {
                return "Database connection failed.";
            }

            PreparedStatement statement = conn.prepareStatement(sql);

            statement.setString(1, entry.getName());
            statement.setString(2, entry.getRole());
            statement.setDouble(3, entry.getHours());

            statement.executeUpdate();

            statement.close();
            conn.close();

            return "Work hour entry added successfully.";

        } catch (SQLException e) {
            return "Error adding work hour entry: " + e.getMessage();
        }
    }

    // Retrieve all work hour entries from the database
    public List<WorkHourEntry> getAllWorkHours() {

        List<WorkHourEntry> entries = new ArrayList<>();

        String sql = "SELECT * FROM WorkHours ORDER BY ID";

        try {
            Connection conn = DatabaseConnection.getConnection();

            if (conn == null) {
                return entries;
            }

            PreparedStatement statement = conn.prepareStatement(sql);
            ResultSet result = statement.executeQuery();

            while (result.next()) {

                int id = result.getInt("ID");
                String name = result.getString("Name");
                String role = result.getString("Role");
                double hours = result.getDouble("Hours");

                WorkHourEntry entry = new WorkHourEntry(id, name, role, hours);

                entries.add(entry);
            }

            result.close();
            statement.close();
            conn.close();

        } catch (SQLException e) {
            System.out.println("Error retrieving work hours: " + e.getMessage());
        }

        return entries;
    }

    // Retrieve one work hour entry using its ID
    public WorkHourEntry getWorkHourById(int id) {

        String sql = "SELECT * FROM WorkHours WHERE ID = ?";

        try {
            Connection conn = DatabaseConnection.getConnection();

            if (conn == null) {
                return null;
            }

            PreparedStatement statement = conn.prepareStatement(sql);
            statement.setInt(1, id);

            ResultSet result = statement.executeQuery();

            if (result.next()) {

                String name = result.getString("Name");
                String role = result.getString("Role");
                double hours = result.getDouble("Hours");

                WorkHourEntry entry = new WorkHourEntry(id, name, role, hours);

                result.close();
                statement.close();
                conn.close();

                return entry;
            }

            result.close();
            statement.close();
            conn.close();

        } catch (SQLException e) {
            System.out.println("Error retrieving work hour: " + e.getMessage());
        }

        return null;
    }
    // Update an existing work hour entry using its ID
    public String updateWorkEntry(int id, WorkHourEntry entry) {

        String sql = "UPDATE WorkHours SET Name = ?, Role = ?, Hours = ? WHERE ID = ?";

        try {
            Connection conn = DatabaseConnection.getConnection();

            if (conn == null) {
                return "Database connection failed.";
            }

            PreparedStatement statement = conn.prepareStatement(sql);

            statement.setString(1, entry.getName());
            statement.setString(2, entry.getRole());
            statement.setDouble(3, entry.getHours());
            statement.setInt(4, id);

            int rows = statement.executeUpdate();

            statement.close();
            conn.close();

            if (rows > 0) {
                return "Work entry was updated successfully.";
            }
            return "No entry was updated. ID not found: " + id;

        } catch (SQLException e) {
            return "Error updating work hour: " + e.getMessage();
        }
    }

    // Remove a work hour entry using its ID
    public String removeWorkEntry(int id) {

        String sql = "DELETE FROM WorkHours WHERE ID = ?";

        try {
            Connection conn = DatabaseConnection.getConnection();

            if (conn == null) {
                return "Database connection failed.";
            }

            PreparedStatement statement = conn.prepareStatement(sql);
            statement.setInt(1, id);

            int rows = statement.executeUpdate();

            statement.close();
            conn.close();

            if (rows > 0) {
                return "Work entry was removed successfully.";
            }
            return "No entry was removed. ID not found: " + id;

        } catch (SQLException e) {
            return "Error deleting work hour: " + e.getMessage();
        }
    }
}
