import java.util.List;
import java.util.Scanner;

/**
 * Main.java - User Interface Layer.
 * Shows the menu, reads and re-prompts for input, and prints tables.
 * It only talks to ProjectManager; it never touches the JSON file.
 */
public class Main {

    public static void main(String[] args) {
        run(new Scanner(System.in), "projects.json");
    }

    /** The whole program. Taking the Scanner and file name as parameters lets Tests.java drive it. */
    static void run(Scanner in, String file) {
        ProjectManager manager = new ProjectManager(file);

        System.out.println("=========================================");
        System.out.println(" DOSSIER - Architecture & Interior Design");
        System.out.println(" Project Catalogue");
        System.out.println("=========================================");
        System.out.println(manager.getLoadMessage());

        boolean running = true;
        while (running && in.hasNextLine()) {
            printMenu();
            String choice = in.nextLine().trim();
            try {
                switch (choice) {
                    case "1": addProject(in, manager); break;
                    case "2": searchProjects(in, manager); break;
                    case "3": updateProject(in, manager); break;
                    case "4": deleteProject(in, manager); break;
                    case "5": viewAll(manager); break;
                    case "6": running = false; System.out.println("Goodbye."); break;
                    default:  System.out.println("Error: please enter a number between 1 and 6.");
                }
            } catch (RuntimeException e) {
                System.out.println("Error: " + e.getMessage());
            }
        }
    }

    private static void printMenu() {
        System.out.println("\nMain Menu");
        System.out.println("1. Add Project");
        System.out.println("2. Search Project");
        System.out.println("3. Update Project");
        System.out.println("4. Delete Project");
        System.out.println("5. View All Projects");
        System.out.println("6. Exit");
        System.out.print("Select an option: ");
    }

    // ---------- menu actions ----------

    private static void addProject(Scanner in, ProjectManager manager) {
        System.out.println("\n--- Add New Project ---");
        String name     = promptRequired(in, "Project Name", null);
        String client   = promptRequired(in, "Client Name", null);
        String status   = promptOption(in, "Status", ProjectManager.STATUSES, null);
        String category = promptOption(in, "Category", ProjectManager.CATEGORIES, null);
        String location = promptRequired(in, "Storage Location (e.g. Cabinet B, Shelf 2)", null);
        System.out.print("Notes (optional, press Enter to skip): ");
        String notes = in.nextLine();

        Project p = manager.addProject(name, client, status, category, location, notes);
        System.out.println("Project " + p.getProjectID() + " added successfully.");
    }

    private static void searchProjects(Scanner in, ProjectManager manager) {
        System.out.print("Enter search text (several words are allowed): ");
        String query = in.nextLine();
        if (query.trim().isEmpty()) {
            System.out.println("Please enter search text.");
            return;
        }
        List<Project> matches = manager.search(query);
        if (matches.isEmpty()) System.out.println("No matching projects found.");
        else printTable(matches);
    }

    private static void updateProject(Scanner in, ProjectManager manager) {
        System.out.print("Enter Project ID to update: ");
        Project target = manager.findById(in.nextLine());
        if (target == null) {
            System.out.println("Project ID does not exist.");
            return;
        }
        printDetails(target);
        System.out.println("Press Enter to keep the current value of a field.");

        String name     = promptRequired(in, "Project Name", target.getProjectName());
        String client   = promptRequired(in, "Client Name", target.getClientName());
        String status   = promptOption(in, "Status", ProjectManager.STATUSES, target.getStatus());
        String category = promptOption(in, "Category", ProjectManager.CATEGORIES, target.getCategory());
        String location = promptRequired(in, "Storage Location", target.getStorageLocation());
        System.out.print("Notes (Enter = keep, - = clear): ");
        String notes = in.nextLine().trim();
        if (notes.isEmpty()) notes = target.getNotes();
        else if (notes.equals("-")) notes = "";

        manager.updateProject(target, name, client, status, category, location, notes);
        System.out.println("Project successfully updated.");
    }

    private static void deleteProject(Scanner in, ProjectManager manager) {
        System.out.print("Enter Project ID to delete: ");
        Project target = manager.findById(in.nextLine());
        if (target == null) {
            System.out.println("Project ID does not exist.");
            return;
        }
        printDetails(target);
        System.out.print("Confirm deletion? (Y/N): ");
        if (in.nextLine().trim().equalsIgnoreCase("Y")) {
            manager.deleteProject(target);
            System.out.println("Project deleted successfully.");
        } else {
            System.out.println("Deletion cancelled.");
        }
    }

    private static void viewAll(ProjectManager manager) {
        List<Project> all = manager.getAll();
        if (all.isEmpty()) System.out.println("No projects in the catalogue yet.");
        else printTable(all);
    }

    // ---------- input helpers: re-prompt only the field that failed (SC6) ----------

    /** current == null means "adding"; otherwise pressing Enter keeps the current value. */
    private static String promptRequired(Scanner in, String label, String current) {
        while (true) {
            System.out.print(label + (current != null ? " [" + current + "]" : "") + ": ");
            String input = in.nextLine().trim();
            if (input.isEmpty() && current != null) return current;
            String error = ProjectManager.checkRequired(label, input);
            if (error == null) return input;
            System.out.println("Error: " + error);
        }
    }

    private static String promptOption(Scanner in, String label, String[] options, String current) {
        String list = String.join(", ", options);
        while (true) {
            System.out.print(label + " (" + list + ")"
                    + (current != null ? " [" + current + "]" : "") + ": ");
            String input = in.nextLine().trim();
            if (input.isEmpty() && current != null) return current;
            String match = ProjectManager.matchOption(input, options);
            if (match != null) return match;
            System.out.println("Error: " + label + " must be one of: " + list + ".");
        }
    }

    // ---------- output (SC7) ----------

    private static void printTable(List<Project> list) {
        String format = "%-6s %-20s %-16s %-10s %-9s %-15s %-20s %-15s%n";
        String header = String.format(format, "ID", "Name", "Client", "Created",
                "Status", "Category", "Storage Location", "Notes");
        System.out.print(header);
        System.out.println("-".repeat(header.length() - System.lineSeparator().length()));
        for (Project p : list) {
            System.out.printf(format, p.getProjectID(),
                    truncate(p.getProjectName(), 20), truncate(p.getClientName(), 16),
                    p.getCreationDate(), p.getStatus(), truncate(p.getCategory(), 15),
                    truncate(p.getStorageLocation(), 20), truncate(p.getNotes(), 15));
        }
    }

    private static void printDetails(Project p) {
        System.out.println("\nCurrent details:");
        System.out.println("  ID:               " + p.getProjectID());
        System.out.println("  Name:             " + p.getProjectName());
        System.out.println("  Client:           " + p.getClientName());
        System.out.println("  Created:          " + p.getCreationDate());
        System.out.println("  Status:           " + p.getStatus());
        System.out.println("  Category:         " + p.getCategory());
        System.out.println("  Storage Location: " + p.getStorageLocation());
        System.out.println("  Notes:            " + p.getNotes());
    }

    private static String truncate(String s, int max) {
        if (s == null) return "";
        return s.length() <= max ? s : s.substring(0, max - 3) + "...";
    }
}
