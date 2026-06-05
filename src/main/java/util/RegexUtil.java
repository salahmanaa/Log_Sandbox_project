package util;

import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.HashMap;
import java.util.Map;

public class RegexUtil {

    /**
     * Matches a raw log line against a regex pattern and extracts groups by name or index.
     */
    public static Map<String, String> parseLine(String rawLine, String regexPattern) {
        Map<String, String> groups = new HashMap<>();
        try {
            Pattern pattern = Pattern.compile(regexPattern);
            Matcher matcher = pattern.matcher(rawLine);
            if (matcher.matches()) {
                String[] keyNames = {"timestamp", "level", "message", "host"};
                for (String key : keyNames) {
                    try {
                        String val = matcher.group(key);
                        if (val != null) {
                            groups.put(key, val);
                        }
                    } catch (IllegalArgumentException e) {
                        // Named group doesn't exist in this regex, ignore
                    }
                }
                // Fallback to indexed groups if no named groups matched
                if (groups.isEmpty()) {
                    for (int i = 1; i <= matcher.groupCount(); i++) {
                        groups.put("group_" + i, matcher.group(i));
                    }
                }
            }
        } catch (Exception e) {
            // Regex syntax error or matching error
        }
        return groups;
    }
}
