package pro.eng.yui.android.osmjppostalmap.data.repository;

import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class JapanPostOperatorTagsTest {

    @Test
    public void newPostBoxGetsAllJapanPostOperatorTags() {
        Map<String, String> additionalTags = new HashMap<>();
        additionalTags.put("name", "郵便ポスト");
        additionalTags.put("operator", "別の値");

        Map<String, String> tags = JapanPostOperatorTags.forNewPostBox(additionalTags);

        assertEquals("郵便ポスト", tags.get("name"));
        assertEquals("日本郵便", tags.get("operator"));
        assertEquals("Q11509260", tags.get("operator:wikidata"));
        assertEquals("Japan Post", tags.get("operator:en"));
        assertEquals("日本郵便", tags.get("operator:ja"));
        assertEquals("郵便局", tags.get("operator:short"));
        assertEquals("JP", tags.get("operator:short:en"));
        assertEquals("郵便局", tags.get("operator:short:ja"));
    }

    @Test
    public void existingJapanPostPoiGetsMissingTagsWithoutReplacingExistingValues() {
        Map<String, String> existingTags = new HashMap<>();
        existingTags.put("amenity", "post_office");
        existingTags.put("operator", "日本郵便");
        existingTags.put("operator:short", "既存の略称");
        existingTags.put("name", "中央郵便局");

        Map<String, String> tags = JapanPostOperatorTags.forExistingPoi(existingTags);

        assertEquals("日本郵便", tags.get("operator"));
        assertEquals("既存の略称", tags.get("operator:short"));
        assertEquals("中央郵便局", tags.get("name"));
        assertEquals("Q11509260", tags.get("operator:wikidata"));
        assertEquals("Japan Post", tags.get("operator:en"));
        assertEquals("日本郵便", tags.get("operator:ja"));
        assertEquals("JP", tags.get("operator:short:en"));
        assertEquals("郵便局", tags.get("operator:short:ja"));
    }

    @Test
    public void existingPostBoxWithUnsetOperatorGetsJapanPostTags() {
        Map<String, String> existingTags = new HashMap<>();
        existingTags.put("amenity", "post_box");
        existingTags.put("operator:wikidata", "Q11509260");

        Map<String, String> tags = JapanPostOperatorTags.forExistingPoi(existingTags);

        assertEquals("日本郵便", tags.get("operator"));
        assertEquals("Q11509260", tags.get("operator:wikidata"));
        assertEquals("Japan Post", tags.get("operator:en"));
        assertEquals("日本郵便", tags.get("operator:ja"));
        assertEquals("郵便局", tags.get("operator:short"));
        assertEquals("JP", tags.get("operator:short:en"));
        assertEquals("郵便局", tags.get("operator:short:ja"));
    }

    @Test
    public void existingPoiForAnotherOperatorOrAmenityIsUnchanged() {
        Map<String, String> otherOperatorTags = new HashMap<>();
        otherOperatorTags.put("amenity", "post_box");
        otherOperatorTags.put("operator", "別の事業者");
        otherOperatorTags.put("operator:short", "別事業者");
        otherOperatorTags.put("operator:wikidata", "Q1");

        Map<String, String> conflictingWikidataTags = new HashMap<>();
        conflictingWikidataTags.put("amenity", "post_box");
        conflictingWikidataTags.put("operator:wikidata", "Q1");

        Map<String, String> otherAmenityTags = new HashMap<>();
        otherAmenityTags.put("amenity", "vending_machine");

        assertEquals(otherOperatorTags, JapanPostOperatorTags.forExistingPoi(otherOperatorTags));
        assertEquals(conflictingWikidataTags, JapanPostOperatorTags.forExistingPoi(conflictingWikidataTags));
        assertEquals(otherAmenityTags, JapanPostOperatorTags.forExistingPoi(otherAmenityTags));
    }
}