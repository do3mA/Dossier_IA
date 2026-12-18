import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.time.LocalDate;
import java.util.*;

/**
 * Tests.java - runs the test plan from Criterion C (T1 to T16) against the real
 * program. Menu tests feed scripted keystrokes to Main.run(); each run() starts
 * a fresh ProjectManager that reloads the JSON file, so it behaves like a
 * restart. Run with:   javac *.java   then   java Tests
 */
public class Tests {

    private static int passed = 0, failed = 0;
    private static Path dir;
    private static String file;

    public static void main(String[] args) throws Exception {
        dir = Files.createTempDirectory("dossier-test");
        file = dir.resolve("projects.json").toString();

        String today = LocalDate.now().toString();

        // ---- SC1 Create ----
        String out = run(add("Villa Renovation", "John Smith", "Active", "Residential",
                             "Cabinet B, Shelf 2", "Awaiting approval") + "6\n");
        List<Project> saved = new ProjectManager(file).getAll();
        report("T1", "Add a valid project: ID P001, today's date, saved to file",
               out.contains("Project P001 added successfully.") && saved.size() == 1
               && saved.get(0).getCreationDate().equals(today)
               && saved.get(0).getStorageLocation().equals("Cabinet B, Shelf 2"));

        run(add("Office Fitout", "Acme AG", "Archived", "Commercial", "Cabinet A", "") + "6\n");
        run(add("Villa Garden", "Maria Rossi", "Archived", "Residential", "Cabinet C", "") + "6\n");
        saved = new ProjectManager(file).getAll();
        report("T2", "Blank notes accepted; IDs are sequential (P002, P003)",
               saved.size() == 3 && saved.get(1).getProjectID().equals("P002")
               && saved.get(2).getProjectID().equals("P003") && saved.get(1).getNotes().isEmpty());

        // ---- SC2 Search ----
        out = run("2\nvilla\n6\n");
        report("T3", "Search 'villa' (lower case, partial) finds both Villa projects",
               out.contains("Villa Renovation") && out.contains("Villa Garden")
               && !out.contains("Office Fitout"));

        out = run("2\nvilla active\n6\n");
        report("T4", "Search 'villa active' returns only records matching both words",
               out.contains("Villa Renovation") && !out.contains("Villa Garden"));

        out = run("2\nxyz123\n2\n   \n6\n");
        report("T5", "No match gives 'No matching projects found.'; blank query asks for text",
               out.contains("No matching projects found.") && out.contains("Please enter search text."));

        // ---- SC3 Update ----
        run("3\nP001\n\n\nArchived\n\nCabinet D, Shelf 1\n\n6\n");
        Project p1 = new ProjectManager(file).findById("P001");
        report("T6", "Update status and location; Enter keeps every other field",
               p1.getStatus().equals("Archived") && p1.getStorageLocation().equals("Cabinet D, Shelf 1")
               && p1.getProjectName().equals("Villa Renovation") && p1.getClientName().equals("John Smith")
               && p1.getCategory().equals("Residential") && p1.getNotes().equals("Awaiting approval"));

        String before = Files.readString(Paths.get(file));
        out = run("3\nP999\n6\n");
        report("T7", "Unknown ID 'P999' gives 'Project ID does not exist.' and changes nothing",
               out.contains("Project ID does not exist.") && Files.readString(Paths.get(file)).equals(before));

        // ---- SC4 Delete ----
        out = run("4\nP003\nN\n6\n");
        boolean cancelled = out.contains("Deletion cancelled.") && new ProjectManager(file).getAll().size() == 3;
        out = run("4\np003\nY\n6\n");
        report("T8", "Delete: N cancels (record kept); Y removes it (lower-case ID accepted)",
               cancelled && out.contains("Project deleted successfully.")
               && new ProjectManager(file).findById("P003") == null);

        // ---- SC5 Persistence ----
        ProjectManager m = new ProjectManager(file);
        m.addProject("M\u00fcller \"Atelier\" Gen\u00e8ve", "Zo\u00eb Dubois", "Active", "Other",
                     "Cabinet A\\B", "note, with: {braces} [brackets]");
        List<Project> a = m.getAll(), b = new ProjectManager(file).getAll();
        boolean same = a.size() == b.size();
        for (int i = 0; same && i < a.size(); i++)
            same = Arrays.equals(a.get(i).toFieldArray(), b.get(i).toFieldArray());
        report("T9", "Restart reloads every record identically (accents, quotes, backslash)", same);

        ProjectManager fresh = new ProjectManager(dir.resolve("none.json").toString());
        report("T10", "First run (no file): empty catalogue, no crash",
               fresh.getAll().isEmpty() && fresh.getLoadMessage().contains("No previous data found"));

        String bad = "[ {\"projectID\": \"P001\", \"projectName\": \"Vi";
        Files.writeString(Paths.get(file), bad);
        ProjectManager corrupt = new ProjectManager(file);
        boolean backedUp = Files.exists(Paths.get(file + ".corrupt"))
                && Files.readString(Paths.get(file + ".corrupt")).equals(bad);
        corrupt.addProject("After Corruption", "Test", "Active", "Other", "Cabinet Z", "");
        report("T11", "Corrupted file: starts empty, bad file kept as .corrupt, app still saves",
               corrupt.getLoadMessage().contains("corrupted") && backedUp
               && new ProjectManager(file).getAll().size() == 1);

        // ---- SC6 Validation ----
        Files.deleteIfExists(Paths.get(file));
        out = run("1\n\nHouse Extension\nClient X\nActive\nOther\nCabinet Q\n\n6\n");
        report("T12", "Blank Project Name: error shown, only that field is re-asked",
               out.contains("Error: Project Name cannot be empty.") && count(out, "Client Name: ") == 1
               && new ProjectManager(file).getAll().get(0).getProjectName().equals("House Extension"));

        out = run("1\nLoft\nClient Y\nPending\narchived\nOther\nCabinet R\n\n6\n");
        report("T13", "Status 'Pending' rejected with allowed values; 'archived' stored as 'Archived'",
               out.contains("Error: Status must be one of: Active, Archived.")
               && new ProjectManager(file).findById("P002").getStatus().equals("Archived"));

        out = run("9\nabc\n\n6\n");
        report("T14", "Invalid menu input ('9', 'abc', blank): error each time, menu stays",
               count(out, "Error: please enter a number between 1 and 6.") == 3 && out.contains("Goodbye."));

        // ---- SC7 Display ----
        String longName = "A".repeat(60);
        run(add(longName, "Client Z", "Active", "Other", "Cabinet S", "n".repeat(40)) + "6\n");
        out = run("5\n6\n");
        int headerLen = -1; boolean aligned = true, truncated = !out.contains(longName) && out.contains("...");
        for (String line : out.split("\\R")) {
            // the menu prompt has no newline, so the header shares a line with "Select an option: "
            if (line.contains("Storage Location")) headerLen = line.length() - line.indexOf("ID ");
            else if (line.matches("^P\\d+ .*") && headerLen > 0 && line.length() != headerLen) aligned = false;
        }
        report("T15", "Table has headers; long text truncated; every row same width as header",
               headerLen > 0 && aligned && truncated);

        // ---- SC8 Efficiency ----
        long[] t = volume(1000);
        report("T16", "1,000 records: search, save and load each under 1000 ms (search " + t[0]
               + " ms, save " + t[1] + " ms, load " + t[2] + " ms)",
               t[0] < 1000 && t[1] < 1000 && t[2] < 1000);
        long[] big = volume(10000);
        System.out.println("INFO  10,000 records: search " + big[0] + " ms, save " + big[1]
                           + " ms, load " + big[2] + " ms");

        System.out.println("\n" + passed + "/" + (passed + failed) + " tests passed.");
        if (failed > 0) System.exit(1);
    }

    // ---------- helpers ----------

    private static String add(String name, String client, String status, String cat, String loc, String notes) {
        return "1\n" + name + "\n" + client + "\n" + status + "\n" + cat + "\n" + loc + "\n" + notes + "\n";
    }

    /** Runs the whole program on scripted input and returns everything it printed. */
    private static String run(String script) throws Exception {
        PrintStream original = System.out;
        ByteArrayOutputStream buffer = new ByteArrayOutputStream();
        System.setOut(new PrintStream(buffer, true, StandardCharsets.UTF_8));
        try {
            Main.run(new Scanner(script), file);
        } finally {
            System.setOut(original);
        }
        return buffer.toString(StandardCharsets.UTF_8);
    }

    /** Returns {search ms, save ms, load ms} for n records. Search is timed once, cold (worst case). */
    private static long[] volume(int n) throws Exception {
        String f = dir.resolve("volume-" + n + ".json").toString();
        List<Project> list = new ArrayList<>();
        for (int i = 1; i <= n; i++) {
            list.add(new Project(String.format("P%03d", i), "Villa Project " + i, "Client " + i,
                    "2026-01-01", i % 2 == 0 ? "Active" : "Archived", "Residential",
                    "Cabinet " + (i % 20) + ", Shelf " + (i % 5), "Some notes for record " + i));
        }
        PersistenceManager pm = new PersistenceManager(f);
        long s = System.nanoTime(); pm.saveProjects(list);                    long save = (System.nanoTime() - s) / 1_000_000;
        s = System.nanoTime(); ProjectManager m = new ProjectManager(f);      long load = (System.nanoTime() - s) / 1_000_000;
        s = System.nanoTime(); m.search("villa active cabinet 3");            long search = (System.nanoTime() - s) / 1_000_000;
        return new long[] {search, save, load};
    }

    private static int count(String text, String part) {
        int c = 0, i = 0;
        while ((i = text.indexOf(part, i)) >= 0) { c++; i += part.length(); }
        return c;
    }

    private static void report(String id, String description, boolean ok) {
        if (ok) passed++; else failed++;
        System.out.println((ok ? "PASS  " : "FAIL  ") + id + "  " + description);
    }
}
