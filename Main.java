import java.util.List;
import java.util.Scanner;

public class Main {

    public static void main(String[] args) {
        run(new Scanner(System.in), "projects.json");
    }

    // the whole program is in here, Tests.java calls run with fake keyboard input
    static void run(Scanner in, String file) {
        ProjectManager pm = new ProjectManager(file);

        System.out.println("=========================================");
        System.out.println(" DOSSIER - Architecture & Interior Design");
        System.out.println(" Project Catalogue");
        System.out.println("=========================================");
        System.out.println(pm.getLoadMessage());

        boolean running = true;
        while (running && in.hasNextLine()) {
            printMenu();
            String choice = in.nextLine().trim();
            try {
                if (choice.equals("1")) {
                    addProject(in, pm);
                } else if (choice.equals("2")) {
                    searchProjects(in, pm);
                } else if (choice.equals("3")) {
                    updateProject(in, pm);
                } else if (choice.equals("4")) {
                    deleteProject(in, pm);
                } else if (choice.equals("5")) {
                    viewAll(pm);
                } else if (choice.equals("6")) {
                    running = false;
                    System.out.println("Goodbye.");
                } else {
                    System.out.println("Error: please enter a number between 1 and 6.");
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

    private static void addProject(Scanner in, ProjectManager pm) {
        System.out.println("\n--- Add New Project ---");
        // ask for each field one at a time
        String name = promptRequired(in, "Project Name", null);
        String client = promptRequired(in, "Client Name", null);
        String status = promptOption(in, "Status", ProjectManager.STATUSES, null);
        String category = promptOption(in, "Category", ProjectManager.CATEGORIES, null);
        String location = promptRequired(in, "Storage Location (e.g. Cabinet B, Shelf 2)", null);
        System.out.print("Notes (optional, press Enter to skip): ");
        String notes = in.nextLine();
        Project p = pm.addProject(name, client, status, category, location, notes);
        System.out.println("Project " + p.getProjectID() + " added successfully.");
    }

    private static void searchProjects(Scanner in, ProjectManager pm) {
        System.out.print("Enter search text (several words are allowed): ");
        String query = in.nextLine();
        if (query.trim().isEmpty()) {
            System.out.println("Please enter search text.");
            return;
        }
        List<Project> matches = pm.search(query);
        if (matches.isEmpty()) System.out.println("No matching projects found.");
        else printTable(matches);
    }

    private static void updateProject(Scanner in, ProjectManager pm) {
        System.out.print("Enter Project ID to update: ");
        Project t = pm.findById(in.nextLine());
        if (t == null) {
            System.out.println("Project ID does not exist.");
            return;
        }
        printDetails(t);
        System.out.println("Press Enter to keep the current value of a field.");
        String name = promptRequired(in, "Project Name", t.getProjectName());
        String client = promptRequired(in, "Client Name", t.getClientName());
        String status = promptOption(in, "Status", ProjectManager.STATUSES, t.getStatus());
        String category = promptOption(in, "Category", ProjectManager.CATEGORIES, t.getCategory());
        String location = promptRequired(in, "Storage Location", t.getStorageLocation());
        System.out.print("Notes (Enter = keep, - = clear): ");
        String notes = in.nextLine().trim();
        if (notes.isEmpty()) notes = t.getNotes();
        else if (notes.equals("-")) notes = "";
        pm.updateProject(t, name, client, status, category, location, notes);
        System.out.println("Project successfully updated.");
    }

    private static void deleteProject(Scanner in, ProjectManager pm) {
        System.out.print("Enter Project ID to delete: ");
        Project t = pm.findById(in.nextLine());
        if (t == null) {
            System.out.println("Project ID does not exist.");
            return;
        }
        printDetails(t);
        System.out.print("Confirm deletion? (Y/N): ");
        if (in.nextLine().trim().equalsIgnoreCase("Y")) {
            pm.deleteProject(t);
            System.out.println("Project deleted successfully.");
        } else {
            System.out.println("Deletion cancelled.");
        }
    }

    private static void viewAll(ProjectManager pm) {
        List<Project> all = pm.getAll();
        if (all.isEmpty()) System.out.println("No projects in the catalogue yet.");
        else printTable(all);
    }

    // keeps asking until the field is filled in, only re-asks the one that failed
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
            System.out.print(label + " (" + list + ")" + (current != null ? " [" + current + "]" : "") + ": ");
            String input = in.nextLine().trim();
            if (input.isEmpty() && current != null) return current;
            String match = ProjectManager.matchOption(input, options);
            if (match != null) return match;
            System.out.println("Error: " + label + " must be one of: " + list + ".");
        }
    }

    private static void printTable(List<Project> list) {
        String fmt = "%-6s %-20s %-16s %-10s %-9s %-15s %-20s %-15s%n";
        String header = String.format(fmt, "ID", "Name", "Client", "Created",
                "Status", "Category", "Storage Location", "Notes");
        System.out.print(header);
        System.out.println("-".repeat(header.length() - System.lineSeparator().length()));
        for (int i = 0; i < list.size(); i++) {
            Project p = list.get(i);
            System.out.printf(fmt, p.getProjectID(),
                    shorten(p.getProjectName(), 20), shorten(p.getClientName(), 16),
                    p.getCreationDate(), p.getStatus(), shorten(p.getCategory(), 15),
                    shorten(p.getStorageLocation(), 20), shorten(p.getNotes(), 15));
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

    // cuts a long string down so the table columns line up
    private static String shorten(String s, int max) {
        if (s == null) return "";
        if (s.length() <= max) return s;
        return s.substring(0, max - 3) + "...";
    }
}