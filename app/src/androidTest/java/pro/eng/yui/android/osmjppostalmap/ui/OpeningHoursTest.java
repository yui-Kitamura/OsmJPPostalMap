package pro.eng.yui.android.osmjppostalmap.ui;

import android.content.Intent;

import androidx.test.core.app.ActivityScenario;
import androidx.test.core.app.ApplicationProvider;

import org.junit.Test;

import pro.eng.yui.android.osmjppostalmap.R;

import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.action.ViewActions.click;
import static androidx.test.espresso.action.ViewActions.scrollTo;
import static androidx.test.espresso.assertion.ViewAssertions.matches;
import static androidx.test.espresso.matcher.ViewMatchers.isChecked;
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

    @Test
    public void restoreDifferentWeekdaysAndPreventLoss() {
        try (ActivityScenario<EditPoiActivity> scenario = launch("Mo-We,Fr 09:00-17:00; Th,Sa-Su,PH off")) {
            onView(withId(R.id.check_oh_th_off)).perform(scrollTo()).check(matches(isChecked()));
            onView(withId(R.id.check_oh_ph_off)).perform(scrollTo()).check(matches(isChecked()));
            onView(withId(R.id.edit_oh_fr_close)).check(matches(withText("17:00")));
            toggle();
            onView(withText("まとめられません")).check(matches(androidx.test.espresso.matcher.ViewMatchers.isDisplayed()));
            onView(withId(android.R.id.button1)).perform(click());
            onView(withId(R.id.check_oh_th_off)).check(matches(isChecked()));
            onView(withId(R.id.btn_oh_we_to_th)).perform(scrollTo(), click());
            toggle();
            onView(withId(R.id.edit_oh_wd_open)).perform(scrollTo()).check(matches(withText("09:00")));
            onView(withId(R.id.check_oh_sa_off)).check(matches(isChecked()));
        }
    }

    @Test
    public void expandBreakTimesAndRetainEdits() {
        try (ActivityScenario<EditPoiActivity> scenario = launch("Mo-Fr 09:00-12:00,13:00-17:00; Sa-Su,PH off")) {
            toggle();
            onView(withId(R.id.edit_oh_fr_break_end)).perform(scrollTo()).check(matches(withText("13:00")));
            onView(withId(R.id.check_oh_th_off)).perform(scrollTo(), click());
            scenario.recreate();
            onView(withId(android.R.id.button3)).perform(click());
            onView(withId(R.id.check_oh_th_off)).perform(scrollTo()).check(matches(isChecked()));
            onView(withId(R.id.check_oh_ph_off)).check(matches(isChecked()));
        }
    }
}