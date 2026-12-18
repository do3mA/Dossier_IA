import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

// holds all the projects and does the add / search / update / delete rules
public class ProjectManager {

    public static final String[] STATUSES = {"Active", "Archived"};
    public static final String[] CATEGORIES =
        {"Residential", "Commercial", "Renovation", "Interior Design", "Other"};

    private List<Project> projects;
    private PersistenceManager pm;
    private int nextId;

    public ProjectManager(String filePath) {
        pm = new PersistenceManager(filePath);
        projects = pm.loadProjects();
        nextId = highestId() + 1;
    }

    public String getLoadMessage() {
        return pm.getLoadMessage();
    }

    public List<Project> getAll() {
        return new ArrayList<>(projects);
    }

    public Project addProject(String name, String client, String status,
                              String category, String location, String notes) {
        String[] v = validate(name, client, status, category, location);
        String id = String.format("P%03d", nextId);
        nextId = nextId + 1;
        Project p = new Project(id, v[0], v[1], LocalDate.now().toString(),
                                v[2], v[3], v[4], notes == null ? "" : notes.trim());
        projects.add(p);
        pm.saveProjects(projects);
        return p;
    }

    // search: every word that was typed has to show up somewhere in the record
    public List<Project> search(String query) {
        List<Project> matches = new ArrayList<>();
        String q = query;
        if (q == null) q = "";
        q = q.trim().toLowerCase();
        if (q.isEmpty()) return matches;
        String[] words = q.split("\\s+");
        for (int i = 0; i < projects.size(); i++) {
            Project p = projects.get(i);
            String hay = p.getProjectName() + " " + p.getClientName() + " "
                    + p.getCategory() + " " + p.getStatus() + " "
                    + p.getStorageLocation();
            hay = hay.toLowerCase();
            boolean ok = true;
            for (int j = 0; j < words.length; j++) {
                if (!hay.contains(words[j])) {
                    ok = false;
                    break;
                }
            }
            if (ok) matches.add(p);
        }
        return matches;
    }

    public Project findById(String id) {
        if (id == null) return null;
        for (int i = 0; i < projects.size(); i++) {
            Project p = projects.get(i);
            if (p.getProjectID().equalsIgnoreCase(id.trim())) return p;
        }
        return null;
    }

    public void updateProject(Project p, String name, String client, String status,
                              String category, String location, String notes) {
        String[] v = validate(name, client, status, category, location);
        p.setProjectName(v[0]);
        p.setClientName(v[1]);
        p.setStatus(v[2]);
        p.setCategory(v[3]);
        p.setStorageLocation(v[4]);
        p.setNotes(notes == null ? "" : notes.trim());
        pm.saveProjects(projects);
    }

    public void deleteProject(Project p) {
        projects.remove(p);
        pm.saveProjects(projects);
    }

    // returns an error message, or null when the value is fine
    public static String checkRequired(String label, String value) {
        if (value == null || value.trim().isEmpty()) return label + " cannot be empty.";
        return null;
    }

    // finds the right capitalisation of an option, or null if it is not there
    public static String matchOption(String input, String[] options) {
        if (input == null) return null;
        for (int i = 0; i < options.length; i++) {
            if (options[i].equalsIgnoreCase(input.trim())) return options[i];
        }
        return null;
    }

    private static String[] validate(String name, String client, String status,
                                     String category, String location) {
        String err = checkRequired("Project Name", name);
        if (err == null) err = checkRequired("Client Name", client);
        String s = matchOption(status, STATUSES);
        if (err == null && s == null)
            err = "Status must be one of: " + String.join(", ", STATUSES) + ".";
        String c = matchOption(category, CATEGORIES);
        if (err == null && c == null)
            err = "Category must be one of: " + String.join(", ", CATEGORIES) + ".";
        if (err == null) err = checkRequired("Storage Location", location);
        if (err != null) throw new IllegalArgumentException(err);
        return new String[] {name.trim(), client.trim(), s, c, location.trim()};
    }

    // the biggest P number already used, so the next id is that plus one
    private int highestId() {
        int max = 0;
        for (int i = 0; i < projects.size(); i++) {
            String id = projects.get(i).getProjectID();
            if (id != null && id.matches("P\\d+")) {
                int n = Integer.parseInt(id.substring(1));
                if (n > max) max = n;
            }
        }
        return max;
    }
}