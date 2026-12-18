import java.util.*;

// small hand written json helper, only meant for our flat list of projects
public class JsonUtil {

    public static String toJsonArray(List<Project> projects) {
        StringBuilder text = new StringBuilder();
        text.append("[\n");
        for (int i = 0; i < projects.size(); i++) {
            text.append(toJsonObject(projects.get(i), "  "));
            if (i < projects.size() - 1) text.append(",");
            text.append("\n");
        }
        text.append("]\n");
        return text.toString();
    }

    private static String toJsonObject(Project p, String indent) {
        String[] names = Project.FIELD_NAMES;
        String[] vals = p.toFieldArray();
        String text = indent + "{\n";
        for (int i = 0; i < names.length; i++) {
            text = text + indent + "  \"" + names[i] + "\": \"" + esc(vals[i]) + "\"";
            if (i < names.length - 1) text = text + ",";
            text = text + "\n";
        }
        text = text + indent + "}";
        return text;
    }

    // makes a string safe to put inside json quotes
    private static String esc(String s) {
        if (s == null) return "";
        String out = "";
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            if (c == '"') out = out + "\\\"";
            else if (c == '\\') out = out + "\\\\";
            else if (c == '\n') out = out + "\\n";
            else if (c == '\r') out = out + "\\r";
            else if (c == '\t') out = out + "\\t";
            else if (c < 0x20) out = out + String.format("\\u%04x", (int) c);
            else out = out + c;
        }
        return out;
    }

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
            result.add(toProject(obj));
            p.skipWhitespace();
            char c = p.next();
            if (c == ']') break;
            if (c != ',') throw new IllegalStateException("Expected ',' or ']' in JSON array at position " + p.pos);
        }
        return result;
    }

    private static Project toProject(Map<String, String> m) {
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

    // walks through the json text one character at a time
    private static class Parser {
        private String s;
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
                String val = parseString();
                map.put(key, val);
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
            String out = "";
            while (true) {
                char c = next();
                if (c == '"') break;
                if (c == '\\') {
                    char e = next();
                    if (e == '"') out = out + "\"";
                    else if (e == '\\') out = out + "\\";
                    else if (e == 'n') out = out + "\n";
                    else if (e == 'r') out = out + "\r";
                    else if (e == 't') out = out + "\t";
                    else if (e == 'u') {
                        out = out + (char) Integer.parseInt(s.substring(pos, pos + 4), 16);
                        pos += 4;
                    } else out = out + e;
                } else {
                    out = out + c;
                }
            }
            return out;
        }
    }
}