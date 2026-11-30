package pro.eng.yui.android.osmjppostalmap.ui;

import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.widget.Button;
import android.widget.TextView;

import androidx.test.core.app.ActivityScenario;
import androidx.test.ext.junit.runners.AndroidJUnit4;

import org.junit.Test;
import org.junit.runner.RunWith;

import pro.eng.yui.android.osmjppostalmap.R;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

@RunWith(AndroidJUnit4.class)
public class SettingsActivityTest {

    @Test
    public void copyButtonCopiesDisplayedAppInfoToClipboard() {
        try (ActivityScenario<SettingsActivity> scenario = ActivityScenario.launch(SettingsActivity.class)) {
            scenario.onActivity(activity -> {
                int copyButtonId = activity.getResources().getIdentifier(
                        "btn_copy_app_info", "id", activity.getPackageName());
                assertTrue(copyButtonId != 0);

                Button copyButton = activity.findViewById(copyButtonId);
                TextView appVersionInfo = activity.findViewById(R.id.app_version_info);
                assertNotNull(copyButton);
                assertNotNull(appVersionInfo);

                copyButton.performClick();

                ClipboardManager clipboard = (ClipboardManager) activity.getSystemService(Context.CLIPBOARD_SERVICE);
                ClipData clip = clipboard.getPrimaryClip();
                assertNotNull(clip);
                assertEquals(appVersionInfo.getText().toString(), clip.getItemAt(0).coerceToText(activity).toString());
            });
        }
    }
}
