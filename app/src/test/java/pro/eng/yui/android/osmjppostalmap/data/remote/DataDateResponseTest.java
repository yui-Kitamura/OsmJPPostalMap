package pro.eng.yui.android.osmjppostalmap.data.remote;

import com.google.gson.Gson;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class DataDateResponseTest {

    private final DataDateResponse response = new Gson().fromJson(
            "{\"prefectures\":["
                    + "{\"name\":\"北海道\",\"lastModified\":\"2026/08/04T20:36:24\"},"
                    + "{\"name\":\"石狩振興局\",\"lastModified\":\"2026/12/24T09:43:18\"},"
                    + "{\"name\":\"渡島総合振興局\",\"lastModified\":\"2026/09/01T15:18:52\"}]} ",
            DataDateResponse.class);

    @Test
    public void returnsTheSubAreaDateWhenAvailable() {
        assertEquals("2026/09/01T15:18:52", response.getLastModified("北海道", "渡島総合振興局"));
        assertEquals("2026/12/24T09:43:18", response.getLastModified("北海道", "石狩振興局"));
    }

    @Test
    public void fallsBackToThePrefectureDateWhenSubAreaDateIsMissing() {
        assertEquals("2026/08/04T20:36:24", response.getLastModified("北海道", null));
        assertEquals("2026/08/04T20:36:24", response.getLastModified("北海道", "未収録の振興局"));
    }
}