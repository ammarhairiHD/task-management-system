import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public final class TaskJsonLoader {
    private static final Pattern OBJECT_PATTERN = Pattern.compile("\\{(.*?)\\}", Pattern.DOTALL);
    private static final Pattern FIELD_PATTERN = Pattern.compile("\"(\\w+)\"\\s*:\\s*(\"[^\"]*\"|-?\\d+)");

    private TaskJsonLoader() {
    }

    public static List<TaskItem> loadTasks(String path) throws IOException {
        String content = Files.readString(Path.of(path), StandardCharsets.UTF_8);
        List<TaskItem> tasks = new ArrayList<>();
        Matcher objectMatcher = OBJECT_PATTERN.matcher(content);
        int id = 1;

        while (objectMatcher.find()) {
            String objectBody = objectMatcher.group(1);
            Matcher fieldMatcher = FIELD_PATTERN.matcher(objectBody);
            Map<String, String> fields = new HashMap<>();

            while (fieldMatcher.find()) {
                String key = fieldMatcher.group(1);
                String rawValue = fieldMatcher.group(2);
                fields.put(key, stripQuotes(rawValue));
            }

            String title = fields.getOrDefault("title", "JSON Task " + id);
            int priority = parseIntOrDefault(fields.get("priority"), 3);
            int estimatedMs = parseIntOrDefault(fields.get("estimatedMs"), 1000);
            tasks.add(new TaskItem(id++, title, priority, estimatedMs));
        }

        return tasks;
    }

    private static int parseIntOrDefault(String value, int fallback) {
        if (value == null) {
            return fallback;
        }
        try {
            return Integer.parseInt(value);
        } catch (NumberFormatException ex) {
            return fallback;
        }
    }

    private static String stripQuotes(String value) {
        if (value == null) {
            return "";
        }
        if (value.length() >= 2 && value.startsWith("\"") && value.endsWith("\"")) {
            return value.substring(1, value.length() - 1);
        }
        return value;
    }
}
