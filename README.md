# DOSSIER (Java CLI)

A command-line catalogue for architecture and interior design project records.
Needs Java 11 or later. No libraries, no build tool.

Interface - Menu Structure
<img width="1025" height="686" alt="image" src="https://github.com/user-attachments/assets/a4181534-a19e-4f26-ad3e-02b5267972e1" />

| File | Role |
|---|---|
| `Main.java` | Interface: menu, prompts, tables |
| `ProjectManager.java` | Rules: add, search, update, delete, validation, IDs |
| `Project.java` | One project record |
| `PersistenceManager.java` | Saves and loads `projects.json` (UTF-8, safe save, corrupt-file backup) |
| `JsonUtil.java` | Hand-written JSON reader and writer |
| `Tests.java` | Runs tests T1-T16 from the documentation |

## Run

    javac *.java
    java Main          # the program (creates projects.json in this folder)
    java Tests         # the 16 automated tests (uses a temporary folder, not your data)
