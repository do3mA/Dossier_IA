import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.ArrayList;
import java.util.List;

// this class does all the reading and writing of the json file
public class PersistenceManager {

    private Path path;
    private String msg = "";

    public PersistenceManager(String filePath) {
        path = Paths.get(filePath);
    }

    public String getLoadMessage() {
        return msg;
    }

    // loads the projects, never throws even if the file is missing or broken
    public List<Project> loadProjects() {
        if (!Files.exists(path)) {
            msg = "No previous data found. Starting with an empty catalogue.";
            return new ArrayList<>();
        }
        try {
            String content = Files.readString(path, StandardCharsets.UTF_8);
            if (content.trim().isEmpty()) {
                msg = "Data file is empty. Starting with an empty catalogue.";
                return new ArrayList<>();
            }
            List<Project> list = JsonUtil.fromJsonArray(content);
            msg = "Data loaded successfully (" + list.size() + " project(s)).";
            return list;
        } catch (IOException e) {
            msg = "Could not read " + path + " (" + e.getMessage() + "). Starting with an empty catalogue.";
            return new ArrayList<>();
        } catch (RuntimeException e) {
            // the json was broken so keep a copy of it, that way saving later wont lose it
            Path backup = Paths.get(path + ".corrupt");
            try {
                Files.move(path, backup, StandardCopyOption.REPLACE_EXISTING);
                msg = "The data file is corrupted. It was kept as " + backup + ". Starting with an empty catalogue.";
            } catch (IOException e2) {
                msg = "The data file is corrupted and could not be backed up. Starting with an empty catalogue.";
            }
            return new ArrayList<>();
        }
    }

    // writes to a temp file first then moves it over the real file in one go
    public void saveProjects(List<Project> projects) {
        Path temp = Paths.get(path + ".tmp");
        try {
            Files.writeString(temp, JsonUtil.toJsonArray(projects), StandardCharsets.UTF_8);
            try {
                Files.move(temp, path, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
            } catch (AtomicMoveNotSupportedException e) {
                Files.move(temp, path, StandardCopyOption.REPLACE_EXISTING);
            }
        } catch (IOException e) {
            throw new UncheckedIOException("Could not save to " + path + ": " + e.getMessage(), e);
        }
    }
}