import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * ProjectManager.java - Project Management Layer.
 * Holds the in-memory ArrayList<Project> and contains all the rules
 * (validation, search, ID generation). It never prints or reads input, so it
 * can be tested without the menu. Every change is saved straight away.
 */
public class ProjectManager {

    public static final String[] STATUSES = {"Active", "Archived"};
    public static final String[] CATEGORIES =
        {"Residential", "Commercial", "Renovation", "Interior Design", "Other"};

    private final List<Project> projects;
    private final PersistenceManager persistence;
    private int nextIdNumber;

    public ProjectManager(String filePath) {
        persistence = new PersistenceManager(filePath);
        projects = persistence.loadProjects();
        nextIdNumber = highestIdNumber() + 1;
    }

    public String getLoadMessage() { return persistence.getLoadMessage(); }

    public List<Project> getAll() { return new ArrayList<>(projects); }

    // ---------- SC1: create ----------
    public Project addProject(String name, String client, String status,
                              String category, String location, String notes) {
        String[] v = validate(name, client, status, category, location);
        String id = String.format("P%03d", nextIdNumber++);
        Project p = new Project(id, v[0], v[1], LocalDate.now().toString(),
                                v[2], v[3], v[4], notes == null ? "" : notes.trim());
        projects.add(p);
        persistence.saveProjects(projects);
        return p;
    }

    // ---------- SC2: search (every word must match somewhere) ----------
    public List<Project> search(String query) {
        List<Project> matches = new ArrayList<>();
        String trimmed = query == null ? "" : query.trim().toLowerCase();
        if (trimmed.isEmpty()) return matches;
        String[] words = trimmed.split("\\s+");

        for (Project p : projects) {
            String searchable = (p.getProjectName() + " " + p.getClientName() + " "
                    + p.getCategory() + " " + p.getStatus() + " "
                    + p.getStorageLocation()).toLowerCase();
            boolean allFound = true;
            for (String word : words) {
                if (!searchable.contains(word)) { allFound = false; break; }
            }
            if (allFound) matches.add(p);
        }
        return matches;
    }

    public Project findById(String id) {
        if (id == null) return null;
        for (Project p : projects) {
            if (p.getProjectID().equalsIgnoreCase(id.trim())) return p;
        }
        return null;
    }

    // ---------- SC3: update ----------
    public void updateProject(Project p, String name, String client, String status,
                              String category, String location, String notes) {
        String[] v = validate(name, client, status, category, location);
        p.setProjectName(v[0]);
        p.setClientName(v[1]);
        p.setStatus(v[2]);
        p.setCategory(v[3]);
        p.setStorageLocation(v[4]);
        p.setNotes(notes == null ? "" : notes.trim());
        persistence.saveProjects(projects);
    }

    // ---------- SC4: delete ----------
    public void deleteProject(Project p) {
        projects.remove(p);
        persistence.saveProjects(projects);
    }

    // ---------- SC6: validation (return an error text, or null if valid) ----------
    public static String checkRequired(String label, String value) {
        if (value == null || value.trim().isEmpty()) return label + " cannot be empty.";
        return null;
    }

    /** Returns the correctly capitalised option matching the input, or null. */
    public static String matchOption(String input, String[] options) {
        if (input == null) return null;
        for (String option : options) {
            if (option.equalsIgnoreCase(input.trim())) return option;
        }
        return null;
    }

    private static String[] validate(String name, String client, String status,
                                     String category, String location) {
        String error = checkRequired("Project Name", name);
        if (error == null) error = checkRequired("Client Name", client);
        String s = matchOption(status, STATUSES);
        if (error == null && s == null)
            error = "Status must be one of: " + String.join(", ", STATUSES) + ".";
        String c = matchOption(category, CATEGORIES);
        if (error == null && c == null)
            error = "Category must be one of: " + String.join(", ", CATEGORIES) + ".";
        if (error == null) error = checkRequired("Storage Location", location);
        if (error != null) throw new IllegalArgumentException(error);
        return new String[] {name.trim(), client.trim(), s, c, location.trim()};
    }

    // ---------- ID generation: highest existing number + 1 ----------
    private int highestIdNumber() {
        int max = 0;
        for (Project p : projects) {
            String id = p.getProjectID();
            if (id != null && id.matches("P\\d+")) {
                max = Math.max(max, Integer.parseInt(id.substring(1)));
            }
        }
        return max;
    }
}
