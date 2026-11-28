package com.example.nbatickethub.ui.arena;

import android.os.SystemClock;
import android.content.Context;
import androidx.lifecycle.ViewModelProvider;
import androidx.test.core.app.ActivityScenario;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.platform.app.InstrumentationRegistry;
import com.example.nbatickethub.MainActivity;
import com.example.nbatickethub.R;
import com.example.nbatickethub.data.ThemePreferences;
import com.example.nbatickethub.state.*;
import java.util.concurrent.atomic.*;
import org.junit.Test;
import org.junit.runner.RunWith;
import static org.junit.Assert.*;
import static androidx.test.espresso.Espresso.*;
import static androidx.test.espresso.action.ViewActions.*;
import static androidx.test.espresso.matcher.ViewMatchers.*;
import static org.hamcrest.Matchers.*;

@RunWith(AndroidJUnit4.class)
public class ThemeStudioInstrumentedTest {
    @org.junit.Rule public final com.example.nbatickethub.LegacyScheduleRule scheduleFixture = new com.example.nbatickethub.LegacyScheduleRule();
    private void capture(String name) throws Exception {
        InstrumentationRegistry.getInstrumentation().waitForIdleSync();
        for (String command : new String[]{"mkdir -p /sdcard/Download/takeover-qa", "screencap -p /sdcard/Download/takeover-qa/" + name + ".png"}) {
            try (android.os.ParcelFileDescriptor fd = InstrumentationRegistry.getInstrumentation().getUiAutomation().executeShellCommand(command);
                 java.io.InputStream input = new android.os.ParcelFileDescriptor.AutoCloseInputStream(fd)) {
                byte[] buffer = new byte[1024]; while (input.read(buffer) >= 0) { }
            }
        }
    }
    @Test public void applyCancelAndReopenKeepRendererCameraAndSelection() throws Exception {
        Context context = InstrumentationRegistry.getInstrumentation().getTargetContext();
        ThemePreferences preferences = new ThemePreferences(context);
        UiTheme.Settings original = preferences.read();
        preferences.save(new UiTheme.Settings(null, false));
        try (ActivityScenario<MainActivity> scenario = com.example.nbatickethub.DemoLaunch.launch()) {
            AtomicBoolean ready = new AtomicBoolean();
            long end = SystemClock.uptimeMillis() + 40000;
            while (!ready.get() && SystemClock.uptimeMillis() < end) {
                scenario.onActivity(a -> ready.set(((ArenaView) a.findViewById(R.id.arena_view)).dataForTest() != null));
                if (!ready.get()) SystemClock.sleep(100);
            }
            assertTrue(ready.get());
            capture("demo-default");
            AtomicReference<ArenaRenderData> data = new AtomicReference<>();
            AtomicReference<float[]> camera = new AtomicReference<>();
            AtomicReference<String> seatId = new AtomicReference<>(), courtTheme = new AtomicReference<>();
            scenario.onActivity(a -> {
                ArenaView arena = a.findViewById(R.id.arena_view); data.set(arena.dataForTest()); camera.set(arena.cameraSnapshot()); courtTheme.set(arena.displayedThemeId());
                ArenaSelectionViewModel model = new ViewModelProvider(a).get(ArenaSelectionViewModel.class);
                String id = model.selection.dataset().seatOrder.stream().map(s -> s.id).filter(model.selection::available).findFirst().get();
                seatId.set(id); model.selection.preview(id); model.selection.tap(id); model.changed();
                a.findViewById(R.id.theme_studio).performClick();
            });
            onView(withHint(R.string.theme_search)).inRoot(androidx.test.espresso.matcher.RootMatchers.isDialog()).check(androidx.test.espresso.assertion.ViewAssertions.matches(isDisplayed()));
            capture("theme-picker");
            onView(withHint(R.string.theme_search)).inRoot(androidx.test.espresso.matcher.RootMatchers.isDialog()).perform(replaceText("lal"), androidx.test.espresso.action.ViewActions.closeSoftKeyboard());
            onView(withTagValue(is((Object) "lal"))).inRoot(androidx.test.espresso.matcher.RootMatchers.isDialog()).perform(click());
            assertNull(preferences.read().teamId);
            onView(withText(R.string.theme_follow_home)).inRoot(androidx.test.espresso.matcher.RootMatchers.isDialog()).perform(click());
            assertFalse("Draft switch must not be persisted before Apply", preferences.read().followHome);
            onView(withId(R.id.theme_apply)).inRoot(androidx.test.espresso.matcher.RootMatchers.isDialog()).perform(click());
            assertEquals("lal", preferences.read().teamId);
            assertTrue(preferences.read().followHome);
            scenario.onActivity(a -> {
                ArenaView arena = a.findViewById(R.id.arena_view);
                assertSame(data.get(), arena.dataForTest());
                assertArrayEquals(camera.get(), arena.cameraSnapshot(), .001f);
                assertEquals(courtTheme.get(), arena.displayedThemeId());
                assertTrue(new ViewModelProvider(a).get(ArenaSelectionViewModel.class).selection.selectedIds().contains(seatId.get()));
                a.findViewById(R.id.theme_studio).performClick();
            });
            onView(withHint(R.string.theme_search)).inRoot(androidx.test.espresso.matcher.RootMatchers.isDialog()).perform(replaceText("bkn"), androidx.test.espresso.action.ViewActions.closeSoftKeyboard());
            onView(withText(R.string.theme_follow_home)).inRoot(androidx.test.espresso.matcher.RootMatchers.isDialog()).check(androidx.test.espresso.assertion.ViewAssertions.matches(isChecked()));
            onView(withTagValue(is((Object) "bkn"))).inRoot(androidx.test.espresso.matcher.RootMatchers.isDialog()).perform(click());
            androidx.test.espresso.Espresso.pressBack();
            assertEquals("lal", preferences.read().teamId);
            scenario.onActivity(a -> a.findViewById(R.id.theme_studio).performClick());
            onView(withHint(R.string.theme_search)).inRoot(androidx.test.espresso.matcher.RootMatchers.isDialog()).perform(replaceText("bkn"), androidx.test.espresso.action.ViewActions.closeSoftKeyboard());
            onView(withTagValue(is((Object) "bkn"))).inRoot(androidx.test.espresso.matcher.RootMatchers.isDialog()).perform(click());
            onView(withId(R.id.theme_apply)).inRoot(androidx.test.espresso.matcher.RootMatchers.isDialog()).perform(click());
            assertEquals("bkn", preferences.read().teamId);
            scenario.onActivity(a -> a.findViewById(R.id.theme_studio).performClick());
            onView(withTagValue(is((Object) "midnight"))).inRoot(androidx.test.espresso.matcher.RootMatchers.isDialog()).perform(click());
            onView(withId(R.id.theme_apply)).inRoot(androidx.test.espresso.matcher.RootMatchers.isDialog()).perform(click());
            assertNull(preferences.read().teamId);
            capture("demo-midnight-selection");
            scenario.recreate();
            assertNull(new ThemePreferences(context).read().teamId);
        } finally { preferences.save(original); }
    }

    @Test public void malformedPreferenceFallsBackAndReadsSavedSwitch() {
        Context context = InstrumentationRegistry.getInstrumentation().getTargetContext();
        ThemePreferences preferences = new ThemePreferences(context); UiTheme.Settings original = preferences.read();
        try {
            preferences.save(new UiTheme.Settings("bkn", false));
            assertEquals("bkn", new ThemePreferences(context).read().teamId);
            assertFalse(new ThemePreferences(context).read().followHome);
            context.getSharedPreferences("ui-theme", Context.MODE_PRIVATE).edit().putString("followHome", "invalid").commit();
            assertNull(preferences.read().teamId); assertTrue(preferences.read().followHome);
        } finally { preferences.save(original); }
    }
}
