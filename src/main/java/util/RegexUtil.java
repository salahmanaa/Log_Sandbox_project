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
                // TODO: Implement named group extraction or specific index groups
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return groups;
    }
}
