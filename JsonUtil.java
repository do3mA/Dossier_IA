import java.util.*;

/**
 * JsonUtil.java
 *
 * A small, self-contained JSON reader/writer for the flat record shape used
 * by DOSSIER (an array of objects whose values are all strings). It exists
 * so the project has no external dependency (no Maven/Gradle, no jar to
 * download) and can be compiled in any plain editor with:
 *
 *     javac *.java
 *     java Main
 *
 * It is intentionally narrow in scope: it only needs to round-trip the
 * shape shown in Criterion B's Data Storage Design (an array of flat,
 * string-only objects), not arbitrary JSON.
 */
public class JsonUtil {

    // ---------- WRITING ----------

    public static String toJsonArray(List<Project> projects) {
        StringBuilder sb = new StringBuilder();
        sb.append("[\n");
        for (int i = 0; i < projects.size(); i++) {
            sb.append(toJsonObject(projects.get(i), "  "));
            if (i < projects.size() - 1) sb.append(",");
            sb.append("\n");
        }
        sb.append("]\n");
        return sb.toString();
    }

    private static String toJsonObject(Project p, String indent) {
        String[] names = Project.FIELD_NAMES;
        String[] values = p.toFieldArray();
        StringBuilder sb = new StringBuilder();
        sb.append(indent).append("{\n");
        for (int i = 0; i < names.length; i++) {
            sb.append(indent).append("  \"").append(names[i]).append("\": \"")
              .append(escape(values[i])).append("\"");
            if (i < names.length - 1) sb.append(",");
            sb.append("\n");
        }
        sb.append(indent).append("}");
        return sb.toString();
    }

    private static String escape(String s) {
        if (s == null) return "";
        StringBuilder sb = new StringBuilder();
        for (char c : s.toCharArray()) {
            switch (c) {
                case '"': sb.append("\\\""); break;
                case '\\': sb.append("\\\\"); break;
                case '\n': sb.append("\\n"); break;
                case '\r': sb.append("\\r"); break;
                case '\t': sb.append("\\t"); break;
                default:
                    if (c < 0x20) sb.append(String.format("\\u%04x", (int) c));
                    else sb.append(c);
            }
        }
        return sb.toString();
    }

    // ---------- READING ----------

    /**
     * Parses a JSON array of flat string-valued objects, e.g.
     * [ { "projectID": "P001", ... }, { ... } ]
     * Unknown/extra whitespace is tolerated; nested arrays/objects are not,
     * since the file format never produces them.
     */
    public static List<Project> fromJsonArray(String json) {
        List<Project> result = new ArrayList<>();
        Parser p = new Parser(json);
        p.skipWhitespace();
        p.expect('[');
        p.skipWhitespace();
        if (p.peek() == ']') { p.next(); return result; }
        while (true) {
            p.skipWhitespace();
            Map<String, String> obj = p.parseObject();
            result.add(mapToProject(obj));
            p.skipWhitespace();
            char c = p.next();
            if (c == ']') break;
            if (c != ',') throw new IllegalStateException("Expected ',' or ']' in JSON array at position " + p.pos);
        }
        return result;
    }

    private static Project mapToProject(Map<String, String> m) {
        return new Project(
            m.getOrDefault("projectID", ""),
            m.getOrDefault("projectName", ""),
            m.getOrDefault("clientName", ""),
            m.getOrDefault("creationDate", ""),
            m.getOrDefault("status", ""),
            m.getOrDefault("category", ""),
            m.getOrDefault("storageLocation", ""),
            m.getOrDefault("notes", "")
        );
    }

    /** Tiny recursive-descent helper for the narrow grammar described above. */
    private static class Parser {
        private final String s;
        private int pos = 0;

        Parser(String s) { this.s = s; }

        char peek() { return s.charAt(pos); }
        char next() { return s.charAt(pos++); }

        void expect(char c) {
            skipWhitespace();
            if (pos >= s.length() || s.charAt(pos) != c) {
                throw new IllegalStateException("Expected '" + c + "' at position " + pos);
            }
            pos++;
        }

        void skipWhitespace() {
            while (pos < s.length() && Character.isWhitespace(s.charAt(pos))) pos++;
        }

        Map<String, String> parseObject() {
            Map<String, String> map = new LinkedHashMap<>();
            expect('{');
            skipWhitespace();
            if (peek() == '}') { next(); return map; }
            while (true) {
                skipWhitespace();
                String key = parseString();
                skipWhitespace();
                expect(':');
                skipWhitespace();
                String value = parseString();
                map.put(key, value);
                skipWhitespace();
                char c = next();
                if (c == '}') break;
                if (c != ',') throw new IllegalStateException("Expected ',' or '}' at position " + pos);
            }
            return map;
        }

        String parseString() {
            skipWhitespace();
            if (next() != '"') throw new IllegalStateException("Expected string at position " + (pos - 1));
            StringBuilder sb = new StringBuilder();
            while (true) {
                char c = next();
                if (c == '"') break;
                if (c == '\\') {
                    char esc = next();
                    switch (esc) {
                        case '"': sb.append('"'); break;
                        case '\\': sb.append('\\'); break;
                        case 'n': sb.append('\n'); break;
                        case 'r': sb.append('\r'); break;
                        case 't': sb.append('\t'); break;
                        case 'u':
                            sb.append((char) Integer.parseInt(s.substring(pos, pos + 4), 16));
                            pos += 4;
                            break;
                        default: sb.append(esc);
                    }
                } else {
                    sb.append(c);
                }
            }
            return sb.toString();
        }
    }
}
