# DOSSIER (Java CLI)

A command-line catalogue for architecture and interior design project records.
Needs Java 11 or later. No libraries, no build tool.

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

Delete `projects.json` before recording the video so it starts with an empty catalogue.
