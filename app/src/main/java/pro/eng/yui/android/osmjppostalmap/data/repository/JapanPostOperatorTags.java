package pro.eng.yui.android.osmjppostalmap.data.repository;

import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;

public final class JapanPostOperatorTags {

    private static final String OPERATOR = "日本郵便";
    private static final String OPERATOR_WIKIDATA = "Q11509260";
    private static final Map<String, String> TAGS = createTags();

    private JapanPostOperatorTags() {
    }

    static Map<String, String> forNewPostBox(Map<String, String> additionalTags) {
        Map<String, String> tags = additionalTags == null
                ? new HashMap<>()
                : new HashMap<>(additionalTags);
        tags.putAll(TAGS);
        return tags;
    }

    static Map<String, String> forExistingPoi(Map<String, String> existingTags) {
        Map<String, String> tags = existingTags == null
                ? new HashMap<>()
                : new HashMap<>(existingTags);
        String amenity = tags.get("amenity");
        if (!("post_box".equals(amenity) || "post_office".equals(amenity))) {
            return tags;
        }

        String operator = tags.get("operator");
        String wikidata = tags.get("operator:wikidata");
        if (!isMissing(operator) && !OPERATOR.equals(operator)) {
            return tags;
        }
        if (!isMissing(wikidata) && !OPERATOR_WIKIDATA.equals(wikidata)) {
            return tags;
        }

        putIfMissing(tags, "operator", OPERATOR);
        putIfMissing(tags, "operator:wikidata", OPERATOR_WIKIDATA);
        for (Map.Entry<String, String> entry : TAGS.entrySet()) {
            putIfMissing(tags, entry.getKey(), entry.getValue());
        }
        return tags;
    }

    private static Map<String, String> createTags() {
        Map<String, String> tags = new LinkedHashMap<>();
        tags.put("operator", OPERATOR);
        tags.put("operator:wikidata", OPERATOR_WIKIDATA);
        tags.put("operator:en", "Japan Post");
        tags.put("operator:ja", "日本郵便");
        tags.put("operator:short", "郵便局");
        tags.put("operator:short:en", "JP");
        tags.put("operator:short:ja", "郵便局");
        return Collections.unmodifiableMap(tags);
    }

    private static void putIfMissing(Map<String, String> tags, String key, String value) {
        if (isMissing(tags.get(key))) {
            tags.put(key, value);
        }
    }

    private static boolean isMissing(String value) {
        return value == null || value.isEmpty();
    }
}