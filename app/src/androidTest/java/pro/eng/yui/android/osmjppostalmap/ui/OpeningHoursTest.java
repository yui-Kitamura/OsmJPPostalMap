package pro.eng.yui.android.osmjppostalmap.ui;

import android.content.ContentValues;
import android.content.Intent;
import android.content.res.Configuration;
import android.graphics.Bitmap;
import android.net.Uri;
import android.os.Environment;
import android.provider.MediaStore;

import androidx.test.core.app.ActivityScenario;
import androidx.test.core.app.ApplicationProvider;
import androidx.test.platform.app.InstrumentationRegistry;

import org.junit.Test;

import java.io.OutputStream;

import pro.eng.yui.android.osmjppostalmap.R;

import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.action.ViewActions.click;
import static androidx.test.espresso.action.ViewActions.scrollTo;
import static androidx.test.espresso.assertion.ViewAssertions.matches;
import static androidx.test.espresso.matcher.ViewMatchers.isChecked;
import static androidx.test.espresso.matcher.ViewMatchers.isDisplayed;
import static androidx.test.espresso.matcher.ViewMatchers.isNotChecked;
import static androidx.test.espresso.matcher.ViewMatchers.withId;
import static androidx.test.espresso.matcher.ViewMatchers.withText;

public class OpeningHoursTest {
    private ActivityScenario<EditPoiActivity> launch(String hours) {
        Intent intent = new Intent(ApplicationProvider.getApplicationContext(), EditPoiActivity.class)
                .putExtra("POI_ID", 823820994L).putExtra("POI_TYPE", "way")
                .putExtra("POI_LAT", 35.4188074).putExtra("POI_LON", 135.0075905)
                .putExtra("TAG_AMENITY", "post_office").putExtra("TAG_NAME", "久畑郵便局")
                .putExtra("TAG_OPENING_HOURS", hours);
        ActivityScenario<EditPoiActivity> scenario = ActivityScenario.launch(intent);
        onView(withId(android.R.id.button3)).perform(click());
        return scenario;
    }


    private void toggle() {
        onView(withId(R.id.btn_toggle_oh_expansion)).perform(scrollTo(), click());
    }

    private void captureScreenshot(String filename) throws Exception {
        Bitmap screenshot = InstrumentationRegistry.getInstrumentation().getUiAutomation().takeScreenshot();
        ContentValues values = new ContentValues();
        values.put(MediaStore.Images.Media.DISPLAY_NAME, filename);
        values.put(MediaStore.Images.Media.MIME_TYPE, "image/png");
        values.put(MediaStore.Images.Media.RELATIVE_PATH, Environment.DIRECTORY_PICTURES + "/OsmJPPostalMap");
        Uri screenshotUri = ApplicationProvider.getApplicationContext().getContentResolver()
                .insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values);
        if (screenshotUri == null) throw new IllegalStateException("Failed to create screenshot file");
        try (OutputStream output = ApplicationProvider.getApplicationContext().getContentResolver()
                .openOutputStream(screenshotUri)) {
            if (output == null) throw new IllegalStateException("Failed to open screenshot file");
            screenshot.compress(Bitmap.CompressFormat.PNG, 100, output);
        }
        screenshot.recycle();
    }

    @Test
    public void chooseHowToResolveDifferentWeekdays() throws Exception {
        try (ActivityScenario<EditPoiActivity> scenario = launch("Mo-We,Fr 09:00-17:00; Th,Sa-Su,PH off")) {
            onView(withId(R.id.check_oh_th_off)).perform(scrollTo()).check(matches(isChecked()));
            onView(withId(R.id.check_oh_ph_off)).perform(scrollTo()).check(matches(isChecked()));
            onView(withId(R.id.edit_oh_fr_close)).check(matches(withText("17:00")));
            toggle();
            onView(withText("まとめられません")).check(matches(androidx.test.espresso.matcher.ViewMatchers.isDisplayed()));
            onView(withText("戻って修正する")).check(matches(isDisplayed()));
            onView(withText("月曜の値で平日を揃える")).check(matches(isDisplayed()));
            captureScreenshot("weekday-hours-choice.png");
            onView(withText("戻って修正する")).perform(click());
            onView(withId(R.id.check_oh_th_off)).check(matches(isChecked()));
            toggle();
            onView(withText("月曜の値で平日を揃える")).perform(click());
            onView(withId(R.id.edit_oh_wd_open)).perform(scrollTo()).check(matches(withText("09:00")));
            onView(withId(R.id.check_oh_sa_off)).check(matches(isChecked()));
            toggle();
            onView(withId(R.id.check_oh_th_off)).perform(scrollTo()).check(matches(isNotChecked()));
            onView(withId(R.id.edit_oh_th_close)).check(matches(withText("17:00")));
        }
    }

    @Test
    public void expandBreakTimesAndRetainEdits() {
        try (ActivityScenario<EditPoiActivity> scenario = launch("Mo-Fr 09:00-12:00,13:00-17:00; Sa-Su,PH off")) {
            toggle();
            onView(withId(R.id.edit_oh_th_open)).check(matches(withText("09:00")));
            onView(withId(R.id.edit_oh_th_close)).check(matches(withText("17:00")));
            onView(withId(R.id.edit_oh_th_break_start)).check(matches(withText("12:00")));
            onView(withId(R.id.edit_oh_th_break_end)).check(matches(withText("13:00")));
            onView(withId(R.id.edit_oh_fr_break_end)).perform(scrollTo()).check(matches(withText("13:00")));
            onView(withId(R.id.check_oh_th_off)).perform(scrollTo(), click());
            onView(withId(R.id.edit_oh_th_open)).check(matches(withText("")));
            onView(withId(R.id.edit_oh_th_close)).check(matches(withText("")));
            onView(withId(R.id.edit_oh_th_break_start)).check(matches(withText("")));
            onView(withId(R.id.edit_oh_th_break_end)).check(matches(withText("")));
            onView(withId(R.id.edit_oh_fr_open)).check(matches(withText("09:00")));
            onView(withId(R.id.edit_oh_fr_close)).check(matches(withText("17:00")));
            onView(withId(R.id.edit_oh_fr_break_start)).check(matches(withText("12:00")));
            onView(withId(R.id.edit_oh_fr_break_end)).check(matches(withText("13:00")));
            scenario.recreate();
            onView(withId(android.R.id.button3)).perform(click());
            onView(withId(R.id.check_oh_th_off)).perform(scrollTo()).check(matches(isChecked()));
            onView(withId(R.id.edit_oh_th_open)).check(matches(withText("")));
            onView(withId(R.id.edit_oh_th_close)).check(matches(withText("")));
            onView(withId(R.id.edit_oh_th_break_start)).check(matches(withText("")));
            onView(withId(R.id.edit_oh_th_break_end)).check(matches(withText("")));
            onView(withId(R.id.check_oh_ph_off)).check(matches(isChecked()));
            onView(withId(R.id.check_oh_th_off)).perform(click());
            onView(withId(R.id.edit_oh_th_open)).check(matches(withText("")));
            onView(withId(R.id.edit_oh_th_close)).check(matches(withText("")));
            onView(withId(R.id.edit_oh_th_break_start)).check(matches(withText("")));
            onView(withId(R.id.edit_oh_th_break_end)).check(matches(withText("")));
        }
    }

    @Test
    public void captureOpeningHoursScreen() throws Exception {
        try (ActivityScenario<EditPoiActivity> scenario = launch("Mo-We,Fr 09:00-17:00; Th,Sa-Su,PH off")) {
            onView(withId(R.id.edit_oh_th_open)).check(matches(isDisplayed()));
            int nightMode = ApplicationProvider.getApplicationContext().getResources().getConfiguration().uiMode
                    & Configuration.UI_MODE_NIGHT_MASK;
            captureScreenshot(nightMode == Configuration.UI_MODE_NIGHT_YES
                    ? "opening-hours-dark.png" : "opening-hours-light.png");
        }
    }
}