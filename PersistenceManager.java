import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.ArrayList;
import java.util.List;

/**
 * PersistenceManager.java - Persistence Layer.
 * Loads and saves the JSON file. Nothing else touches the file system.
 */
public class PersistenceManager {

    private final Path path;
    private String loadMessage = "";

    public PersistenceManager(String filePath) {
        this.path = Paths.get(filePath);
    }

    public String getLoadMessage() { return loadMessage; }

    /** Never throws: a missing or unreadable file gives an empty list. */
    public List<Project> loadProjects() {
        if (!Files.exists(path)) {
            loadMessage = "No previous data found. Starting with an empty catalogue.";
            return new ArrayList<>();
        }
        try {
            String content = Files.readString(path, StandardCharsets.UTF_8);
            if (content.trim().isEmpty()) {
                loadMessage = "Data file is empty. Starting with an empty catalogue.";
                return new ArrayList<>();
            }
            List<Project> projects = JsonUtil.fromJsonArray(content);
            loadMessage = "Data loaded successfully (" + projects.size() + " project(s)).";
            return projects;
        } catch (IOException e) {
            loadMessage = "Could not read " + path + " (" + e.getMessage()
                        + "). Starting with an empty catalogue.";
            return new ArrayList<>();
        } catch (RuntimeException e) {
            // Corrupted JSON: keep the bad file as a backup so the next save cannot destroy it.
            Path backup = Paths.get(path + ".corrupt");
            try {
                Files.move(path, backup, StandardCopyOption.REPLACE_EXISTING);
                loadMessage = "The data file is corrupted. It was kept as " + backup
                            + ". Starting with an empty catalogue.";
            } catch (IOException moveError) {
                loadMessage = "The data file is corrupted and could not be backed up. "
                            + "Starting with an empty catalogue.";
            }
            return new ArrayList<>();
        }
    }

    /** Writes to a temporary file first, then replaces the real file in one step. */
    public void saveProjects(List<Project> projects) {
        Path temp = Paths.get(path + ".tmp");
        try {
            Files.writeString(temp, JsonUtil.toJsonArray(projects), StandardCharsets.UTF_8);
            try {
                Files.move(temp, path, StandardCopyOption.REPLACE_EXISTING,
                           StandardCopyOption.ATOMIC_MOVE);
            } catch (AtomicMoveNotSupportedException e) {
                Files.move(temp, path, StandardCopyOption.REPLACE_EXISTING);
            }
        } catch (IOException e) {
            throw new UncheckedIOException("Could not save to " + path + ": " + e.getMessage(), e);
        }
    }
}
