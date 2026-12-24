package pro.eng.yui.android.osmjppostalmap.data.remote;

import java.text.ParsePosition;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class DataDateResponse {
    private String lastUpdated;
    private List<PrefectureDate> prefectures;

    public String getLastUpdated() {
        return lastUpdated;
    }

    public List<PrefectureDate> getPrefectures() {
        return prefectures;
    }

    public String getLastModified(String prefectureName, String subAreaName) {
        if (prefectures == null) {
            return null;
        }

        if (subAreaName != null && !subAreaName.isEmpty()) {
            for (PrefectureDate date : prefectures) {
                if (date != null && subAreaName.equals(date.getName()) && hasLastModified(date)) {
                    return date.getLastModified();
                }
            }
        }

        for (PrefectureDate date : prefectures) {
            if (date != null && prefectureName != null && prefectureName.equals(date.getName()) && hasLastModified(date)) {
                return date.getLastModified();
            }
        }
        return null;
    }

    public Date getLastModifiedDate(String prefectureName, String subAreaName) {
        String lastModified = getLastModified(prefectureName, subAreaName);
        if (lastModified == null || lastModified.isEmpty()) {
            return null;
        }

        SimpleDateFormat format = new SimpleDateFormat("yyyy/MM/dd'T'HH:mm:ss", Locale.JAPAN);
        format.setLenient(false);
        ParsePosition position = new ParsePosition(0);
        Date date = format.parse(lastModified, position);
        return date != null && position.getIndex() == lastModified.length() ? date : null;
    }

    private boolean hasLastModified(PrefectureDate date) {
        return date.getLastModified() != null && !date.getLastModified().isEmpty();
    }

    public static class PrefectureDate {
        private String lastModified;
        private String name;

        public String getLastModified() {
            return lastModified;
        }

        public String getName() {
            return name;
        }
    }
}
