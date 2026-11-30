package pro.eng.yui.android.osmjppostalmap.core;

import android.content.Context;
import android.text.SpannableString;
import android.text.style.RelativeSizeSpan;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ScrollView;
import android.widget.TextView;

import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.platform.app.InstrumentationRegistry;

import org.junit.Test;
import org.junit.runner.RunWith;

import pro.eng.yui.android.osmjppostalmap.R;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

@RunWith(AndroidJUnit4.class)
public class PoiDetailsDialogTest {

    private final Context context = InstrumentationRegistry.getInstrumentation().getTargetContext();

    @Test
    public void titleShowsBranchAndReferenceInSmallerText() {
        SpannableString title = PoiDetailsDialog.buildPostBoxTitle(context, "新宿郵便局", "00123");

        assertEquals("郵便ポスト（新宿郵便局：00123）", title.toString());
        assertManagementInfoIsSmaller(title);
    }

    @Test
    public void titleShowsOnlyAvailableValue() {
        assertEquals("郵便ポスト（新宿郵便局）", PoiDetailsDialog.buildPostBoxTitle(context, "新宿郵便局", "").toString());
        assertEquals("郵便ポスト（00123）", PoiDetailsDialog.buildPostBoxTitle(context, null, "00123").toString());
    }

    @Test
    public void titleOmitsMissingOrBlankInformation() {
        SpannableString title = PoiDetailsDialog.buildPostBoxTitle(context, "  ", null);

        assertEquals("郵便ポスト", title.toString());
        assertEquals(0, title.getSpans(0, title.length(), RelativeSizeSpan.class).length);
    }

    @Test
    public void titlePreservesLongValuesAndLeadingZeroes() {
        String branch = "とても長い管理郵便局名";
        String ref = "00000000000000000001";

        assertEquals("郵便ポスト（" + branch + "：" + ref + "）", PoiDetailsDialog.buildPostBoxTitle(context, branch, ref).toString());
    }

    @Test
    public void titleAndAddressScrollTogetherWhenDetailsDoNotFit() {
        View detailsView = LayoutInflater.from(context).inflate(R.layout.dialog_poi_details, null, false);
        TextView title = detailsView.findViewById(R.id.dialog_title_text);
        TextView address = detailsView.findViewById(R.id.dialog_address);
        ScrollView scrollView = detailsView instanceof ScrollView ? (ScrollView) detailsView : null;

        assertNotNull(title);
        assertNotNull(scrollView);

        int width = dpToPx(400);
        detailsView.measure(View.MeasureSpec.makeMeasureSpec(width, View.MeasureSpec.EXACTLY),
                View.MeasureSpec.makeMeasureSpec(dpToPx(900), View.MeasureSpec.EXACTLY));
        detailsView.layout(0, 0, width, dpToPx(900));
        assertFalse(scrollView.canScrollVertically(1));

        title.setText("郵便局の詳細");
        StringBuilder longAddress = new StringBuilder();
        for (int i = 0; i < 40; i++) {
            longAddress.append("東京都新宿区西新宿一丁目\n");
        }
        address.setText(longAddress);

        detailsView.measure(View.MeasureSpec.makeMeasureSpec(width, View.MeasureSpec.EXACTLY),
                View.MeasureSpec.makeMeasureSpec(dpToPx(200), View.MeasureSpec.EXACTLY));
        detailsView.layout(0, 0, width, dpToPx(200));
        assertTrue(scrollView.canScrollVertically(1));

        scrollView.scrollTo(0, Integer.MAX_VALUE);

        assertFalse(scrollView.canScrollVertically(1));
        assertTrue(descendantBottom(title, scrollView) - scrollView.getScrollY() <= 0);
        int addressBottom = descendantBottom(address, scrollView) - scrollView.getScrollY();
        assertTrue(addressBottom > 0);
        assertTrue(addressBottom <= scrollView.getHeight());
    }

    private int dpToPx(int dp) {
        return (int) (dp * context.getResources().getDisplayMetrics().density + 0.5f);
    }

    private int descendantBottom(View descendant, ViewGroup ancestor) {
        int bottom = descendant.getBottom();
        View current = descendant;
        while (current != ancestor) {
            View parent = (View) current.getParent();
            bottom += parent.getTop();
            current = parent;
        }
        return bottom;
    }

    private void assertManagementInfoIsSmaller(SpannableString title) {
        RelativeSizeSpan[] spans = title.getSpans(0, title.length(), RelativeSizeSpan.class);
        assertEquals(1, spans.length);
        assertEquals("郵便ポスト".length(), title.getSpanStart(spans[0]));
        assertEquals(title.length(), title.getSpanEnd(spans[0]));
        assertEquals(0.8f, spans[0].getSizeChange(), 0.0f);
    }
}
