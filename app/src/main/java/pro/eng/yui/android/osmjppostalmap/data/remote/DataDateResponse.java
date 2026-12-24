package pro.eng.yui.android.osmjppostalmap.data.remote;

import java.util.List;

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
