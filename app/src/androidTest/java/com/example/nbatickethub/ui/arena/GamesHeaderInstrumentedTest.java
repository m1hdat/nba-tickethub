package com.example.nbatickethub.ui.arena;

import android.os.SystemClock;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.LinearLayout;
import androidx.test.core.app.ActivityScenario;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import com.example.nbatickethub.MainActivity;
import com.example.nbatickethub.R;
import org.junit.Test;
import org.junit.runner.RunWith;
import static org.junit.Assert.*;

/** Checks actual screen layout at the two requested widths without changing device configuration. */
@RunWith(AndroidJUnit4.class)
public class GamesHeaderInstrumentedTest {
    @Test public void dayIndicatorsAndFilterGroupsFitSmallScreens() throws Exception {
        try (ActivityScenario<MainActivity> scenario = com.example.nbatickethub.DemoLaunch.launch()) {
            java.util.concurrent.atomic.AtomicBoolean loaded = new java.util.concurrent.atomic.AtomicBoolean();
            long deadline = SystemClock.uptimeMillis() + 60000;
            while (!loaded.get() && SystemClock.uptimeMillis() < deadline) {
                scenario.onActivity(a -> loaded.set(((ArenaView)a.findViewById(R.id.arena_view)).dataForTest() != null));
                if (!loaded.get()) SystemClock.sleep(100);
            }
            assertTrue("Wait for offline arena initialization before navigating", loaded.get());
            scenario.onActivity(a -> a.findViewById(R.id.nav_schedule).performClick());
            for (int width : new int[]{360, 390}) {
                scenario.onActivity(a -> {
                    View shell = a.findViewById(R.id.browse_shell);
                    ViewGroup.LayoutParams params = shell.getLayoutParams();
                    params.width = Math.round(width * a.getResources().getDisplayMetrics().density);
                    shell.setLayoutParams(params);
                });
                SystemClock.sleep(800);
                scenario.onActivity(a -> {
                    float density = a.getResources().getDisplayMetrics().density;
                    View team = a.findViewById(R.id.match_team);
                    androidx.appcompat.widget.SwitchCompat home = a.findViewById(R.id.match_home_only);
                    int gap = home.getLeft() - team.getRight();
                    assertTrue("Filter groups need at least 8dp separation", gap >= 8 * density);
                    assertTrue("Filter groups must fit the panel", home.getRight() <= ((View)home.getParent()).getWidth());
                    assertEquals("Home only must remain one line", 1, home.getLineCount());
                    LinearLayout days = a.findViewById(R.id.match_day_strip);
                    assertTrue(days.getChildCount() > 1);
                    for (int i = 0; i < days.getChildCount(); i++) {
                        Button day = (Button)days.getChildAt(i);
                        android.text.Spanned label = (android.text.Spanned)day.getText();
                        android.text.style.ImageSpan[] indicators = label.getSpans(0,label.length(),android.text.style.ImageSpan.class);
                        assertEquals("Each date needs one circle indicator",1,indicators.length);
                        android.graphics.drawable.Drawable dot = indicators[0].getDrawable();
                        assertEquals("Indicator belongs to the centered third line",3,day.getLineCount());
                        assertEquals(5.5f, dot.getBounds().width() / density, .5f);
                        assertEquals(dot.getBounds().width(), dot.getBounds().height());
                    }
                });
                String folder = "/sdcard/Download/tickethub-games-header";
                for (String command : new String[]{"mkdir -p " + folder, "screencap -p " + folder + "/games-" + width + ".png"}) {
                    android.os.ParcelFileDescriptor descriptor = androidx.test.platform.app.InstrumentationRegistry.getInstrumentation().getUiAutomation().executeShellCommand(command);
                    try (java.io.InputStream input = new android.os.ParcelFileDescriptor.AutoCloseInputStream(descriptor)) {
                        byte[] buffer = new byte[1024]; while (input.read(buffer) >= 0) { }
                    }
                }
            }
        }
    }
}
