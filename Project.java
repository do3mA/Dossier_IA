/**
 * Project.java - Data Model Layer.
 * One project record. All fields are Strings so the class maps directly onto
 * one JSON object. The ID and creation date never change after creation, so
 * they have no setters.
 */
public class Project {

    public static final String[] FIELD_NAMES = {
        "projectID", "projectName", "clientName", "creationDate",
        "status", "category", "storageLocation", "notes"
    };

    private final String projectID;
    private final String creationDate;
    private String projectName;
    private String clientName;
    private String status;
    private String category;
    private String storageLocation;
    private String notes;

    public Project(String projectID, String projectName, String clientName,
                   String creationDate, String status, String category,
                   String storageLocation, String notes) {
        this.projectID = projectID;
        this.projectName = projectName;
        this.clientName = clientName;
        this.creationDate = creationDate;
        this.status = status;
        this.category = category;
        this.storageLocation = storageLocation;
        this.notes = notes;
    }

    public String getProjectID()       { return projectID; }
    public String getProjectName()     { return projectName; }
    public String getClientName()      { return clientName; }
    public String getCreationDate()    { return creationDate; }
    public String getStatus()          { return status; }
    public String getCategory()        { return category; }
    public String getStorageLocation() { return storageLocation; }
    public String getNotes()           { return notes; }

    public void setProjectName(String v)     { projectName = v; }
    public void setClientName(String v)      { clientName = v; }
    public void setStatus(String v)          { status = v; }
    public void setCategory(String v)        { category = v; }
    public void setStorageLocation(String v) { storageLocation = v; }
    public void setNotes(String v)           { notes = v; }

    /** Field values in the same order as FIELD_NAMES (used by JsonUtil). */
    public String[] toFieldArray() {
        return new String[] {
            projectID, projectName, clientName, creationDate,
            status, category, storageLocation, notes
        };
    }
}
