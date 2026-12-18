// this class is just one project record
// every field is a String so it maps straight onto the json file
public class Project {

    // the order of these has to match toFieldArray() below
    public static final String[] FIELD_NAMES = {
        "projectID", "projectName", "clientName", "creationDate",
        "status", "category", "storageLocation", "notes"
    };

    private String id;
    private String date;
    private String name;
    private String client;
    private String status;
    private String category;
    private String location;
    private String notes;

    public Project(String id, String name, String client, String date,
                   String status, String category, String location, String notes) {
        this.id = id;
        this.name = name;
        this.client = client;
        this.date = date;
        this.status = status;
        this.category = category;
        this.location = location;
        this.notes = notes;
    }

    public String getProjectID() {
        return id;
    }

    public String getProjectName() {
        return name;
    }

    public String getClientName() {
        return client;
    }

    public String getCreationDate() {
        return date;
    }

    public String getStatus() {
        return status;
    }

    public String getCategory() {
        return category;
    }

    public String getStorageLocation() {
        return location;
    }

    public String getNotes() {
        return notes;
    }

    public void setProjectName(String v) {
        name = v;
    }

    public void setClientName(String v) {
        client = v;
    }

    public void setStatus(String v) {
        status = v;
    }

    public void setCategory(String v) {
        category = v;
    }

    public void setStorageLocation(String v) {
        location = v;
    }

    public void setNotes(String v) {
        notes = v;
    }

    // puts the values out in the same order as FIELD_NAMES so JsonUtil can write them
    public String[] toFieldArray() {
        return new String[] { id, name, client, date, status, category, location, notes };
    }
}