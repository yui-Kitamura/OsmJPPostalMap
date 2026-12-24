package pro.eng.yui.android.osmjppostalmap.data.remote;

import com.google.gson.Gson;

import org.junit.jupiter.api.Test;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;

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

    @Test
    public void parsesTheDataSourceDateFormatForTheSubArea() {
        Date date = response.getLastModifiedDate("北海道", "渡島総合振興局");

        assertNotNull(date);
        assertEquals("2026/09/01T15:18:52", new SimpleDateFormat("yyyy/MM/dd'T'HH:mm:ss", Locale.JAPAN).format(date));
    }

    @Test
    public void rejectsInvalidDataSourceDates() {
        DataDateResponse invalidResponse = new Gson().fromJson(
                "{\"prefectures\":[{\"name\":\"北海道\",\"lastModified\":\"2026/13/45T25:61:99\"}]}",
                DataDateResponse.class);

        assertNull(invalidResponse.getLastModifiedDate("北海道", null));
    }
}