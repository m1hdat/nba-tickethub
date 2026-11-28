package com.example.nbatickethub.ui.arena;

import android.os.SystemClock;
import android.widget.LinearLayout;
import androidx.test.core.app.ActivityScenario;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import com.example.nbatickethub.MainActivity;
import com.example.nbatickethub.R;
import org.json.JSONArray;
import org.junit.Test;
import org.junit.runner.RunWith;
import static org.junit.Assert.*;

/** Identical request sequence before/after optimization; no fixed-time performance assertions. */
@RunWith(AndroidJUnit4.class)
public class ArenaOpenPerformanceInstrumentedTest {
    private ArenaOpenTrace waitFrame(ArenaOpenTrace previous) {
        long end = SystemClock.uptimeMillis() + 90000;
        while (SystemClock.uptimeMillis() < end) {
            ArenaOpenTrace trace = ArenaOpenTrace.latest;
            if (trace != null && trace != previous && trace.firstFrame != 0 && trace.sceneReady) return trace;
            SystemClock.sleep(10);
        }
        throw new AssertionError("No interactive first Canvas frame");
    }
    @Test public void firstAndRepeatedDemoAndFullArena() throws Exception {
        JSONArray results = new JSONArray();
        ArenaOpenTrace before = ArenaOpenTrace.latest;
        try (ActivityScenario<MainActivity> scenario = com.example.nbatickethub.DemoLaunch.launch()) {
            ArenaOpenTrace trace = waitFrame(before);
            assertEquals(200,trace.seats); results.put(trace.json().put("case","demo-first"));
            for (int i = 0; i < 4; i++) {
                if (i > 0) {
                    before = trace;
                    scenario.onActivity(a -> {
                        a.findViewById(R.id.nav_home).performClick();
                        a.findViewById(R.id.browse_account).performClick();
                    });
                    androidx.test.espresso.Espresso.onView(androidx.test.espresso.matcher.ViewMatchers.withId(R.id.open_demo))
                            .perform(androidx.test.espresso.action.ViewActions.click());
                    trace = waitFrame(before);
                    assertEquals(200,trace.seats);results.put(trace.json().put("case","demo-repeat-"+i));
                }
                before = trace;
                scenario.onActivity(a -> {
                    a.findViewById(R.id.nav_home).performClick();
                    LinearLayout games=a.findViewById(R.id.upcoming_matches);
                    assertTrue(games.getChildCount()>0);games.getChildAt(0).performClick();
                    a.findViewById(R.id.detail_choose_seats).performClick();
                });
                trace=waitFrame(before);
                assertTrue(trace.seats>200);results.put(trace.json().put("case",i==0?"full-first":"full-repeat-"+i));
                final ArenaOpenTrace current=trace;
                scenario.onActivity(a -> {
                    ArenaView arena=a.findViewById(R.id.arena_view);
                    assertEquals(current.matchId,arena.dataForTest().previewGame().id);
                    assertEquals(current.seats,arena.dataForTest().seatCount());
                });
            }
            String json=results.toString();assertFalse(json.contains("'"));
            android.util.Log.i("ArenaOpenSamples",json);
            for(String command:new String[]{"mkdir -p /sdcard/Download/tickethub-performance"}) {
                android.os.ParcelFileDescriptor fd=androidx.test.platform.app.InstrumentationRegistry.getInstrumentation().getUiAutomation().executeShellCommand(command);
                try(java.io.InputStream input=new android.os.ParcelFileDescriptor.AutoCloseInputStream(fd)) {
                    byte[] buffer=new byte[1024];while(input.read(buffer)>=0) { }
                }
            }
        }
    }
}
