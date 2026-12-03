import java.util.List;

// Quick console test for all CRUD methods in WorkHourDAO
public class TestWorkHourDAO {

    public static void main(String[] args) {
        WorkHourDAO dao = new WorkHourDAO();

        // 1. Create
        System.out.println(dao.addWorkHour(new WorkHourEntry(0, "TestUser", "Tester", 4.5)));

        // 2. Read all
        List<WorkHourEntry> all = dao.getAllWorkHours();
        printAll(all);
        if (all.isEmpty()) {
            System.out.println("No rows found. Stopping test.");
            return;
        }
        int lastId = all.get(all.size() - 1).getId();

        // 3. Read one
        WorkHourEntry one = dao.getWorkHourById(lastId);
        System.out.println("Found by ID " + lastId + ": " + (one == null ? "null" : one.getName()));

        // 4. Update
        System.out.println(dao.updateWorkEntry(lastId, new WorkHourEntry(lastId, "TestUser", "Lead Tester", 6)));
        WorkHourEntry updated = dao.getWorkHourById(lastId);
        System.out.println("After update: " + updated.getRole() + ", " + updated.getHours() + "h");

        // 5. Delete
        System.out.println(dao.removeWorkEntry(lastId));
        System.out.println("After delete: " + dao.getWorkHourById(lastId));
        System.out.println(dao.removeWorkEntry(99999)); // should say ID not found
    }

    private static void printAll(List<WorkHourEntry> list) {
        System.out.println("--- All work hours ---");
        for (WorkHourEntry e : list) {
            System.out.println(e.getId() + " | " + e.getName() + " | " + e.getRole() + " | " + e.getHours());
        }
    }
}
