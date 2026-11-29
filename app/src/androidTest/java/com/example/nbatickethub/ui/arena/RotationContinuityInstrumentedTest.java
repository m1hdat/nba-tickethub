package com.example.nbatickethub.ui.arena;

import android.content.pm.ActivityInfo;
import android.content.res.Configuration;
import android.os.SystemClock;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;
import androidx.lifecycle.ViewModelProvider;
import androidx.test.core.app.ActivityScenario;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.platform.app.InstrumentationRegistry;
import com.example.nbatickethub.DemoLaunch;
import com.example.nbatickethub.LegacyScheduleRule;
import com.example.nbatickethub.MainActivity;
import com.example.nbatickethub.R;
import com.example.nbatickethub.model.Seat;
import com.example.nbatickethub.state.ArenaSelection;
import com.example.nbatickethub.state.ArenaSelectionViewModel;
import com.example.nbatickethub.state.BrowseNavigation;
import java.util.Collections;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.Predicate;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;
import static org.junit.Assert.*;

/** Rotate a full venue without helpers navigating back or loading another match. */
@RunWith(AndroidJUnit4.class)
public class RotationContinuityInstrumentedTest {
    @Rule public final LegacyScheduleRule scheduleFixture = new LegacyScheduleRule();

    private ArenaSelectionViewModel model(MainActivity activity) {
        return new ViewModelProvider(activity).get(ArenaSelectionViewModel.class);
    }

    private void await(ActivityScenario<MainActivity> scenario, Predicate<MainActivity> condition) {
        AtomicBoolean ready = new AtomicBoolean();
        long deadline = SystemClock.uptimeMillis() + 45000;
        while (!ready.get() && SystemClock.uptimeMillis() < deadline) {
            scenario.onActivity(activity -> ready.set(condition.test(activity)));
            if (!ready.get()) SystemClock.sleep(80);
        }
        assertTrue("Timed out waiting for visible state", ready.get());
        InstrumentationRegistry.getInstrumentation().waitForIdleSync();
    }

    private void openFullVenue(ActivityScenario<MainActivity> scenario) {
        await(scenario, activity -> activity.findViewById(R.id.main).isShown()
                && activity.findViewById(R.id.nav_schedule).hasOnClickListeners());
        scenario.onActivity(activity -> activity.findViewById(R.id.nav_schedule).performClick());
        scenario.onActivity(activity -> {
            LinearLayout cards = activity.findViewById(R.id.game_cards);
            View chosen = null;
            for (int i = 0; i < cards.getChildCount(); i++) {
                if ("sample-nyk-bos".equals(cards.getChildAt(i).getTag())) chosen = cards.getChildAt(i);
            }
            assertNotNull("The deterministic full-venue fixture must be present", chosen);
            chosen.performClick();
            activity.findViewById(R.id.detail_choose_seats).performClick();
        });
        await(scenario, activity -> "sample-nyk-bos".equals(model(activity).matchId)
                && "msg".equals(((ArenaView) activity.findViewById(R.id.arena_view)).displayedArenaId())
                && activity.findViewById(R.id.arena_view).isShown());
    }

    private void rotate(ActivityScenario<MainActivity> scenario, boolean landscape) {
        scenario.onActivity(activity -> activity.setRequestedOrientation(landscape
                ? ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE : ActivityInfo.SCREEN_ORIENTATION_PORTRAIT));
        int expected = landscape ? Configuration.ORIENTATION_LANDSCAPE : Configuration.ORIENTATION_PORTRAIT;
        await(scenario, activity -> activity.getResources().getConfiguration().orientation == expected
                && (activity.findViewById(R.id.main).getWidth() > activity.findViewById(R.id.main).getHeight()) == landscape);
        SystemClock.sleep(350);
        InstrumentationRegistry.getInstrumentation().waitForIdleSync();
    }

    @Test public void fullVenueKeepsRenderSelectionFilterSheetAndCameraWithoutReload() {
        try (ActivityScenario<MainActivity> scenario = DemoLaunch.launch()) {
            openFullVenue(scenario);
            AtomicReference<MainActivity> original = new AtomicReference<>();
            AtomicReference<ArenaRenderData> render = new AtomicReference<>();
            AtomicReference<String> selected = new AtomicReference<>();
            AtomicReference<float[]> camera = new AtomicReference<>();
            AtomicReference<String> total = new AtomicReference<>();
            scenario.onActivity(activity -> {
                original.set(activity);
                ArenaView view = activity.findViewById(R.id.arena_view);
                render.set(view.dataForTest());
                assertTrue("Exercise a full arena rather than the 200-seat demo", render.get().seatCount() > 250);
                ArenaSelection state = model(activity).selection;
                Seat seat = state.dataset().seatOrder.stream().filter(value -> state.available(value.id)).findFirst().get();
                selected.set(seat.id);
                state.preview(seat.id); state.confirm(); state.filterTickets(null, 50000);
                model(activity).changed();
                if (!model(activity).sheetExpanded) activity.findViewById(R.id.toggle_sheet).performClick();
                view.viewport.zoom(12, view.getWidth() / 2f, view.getHeight() / 2f,
                        view.getWidth() / 2f, view.getHeight() / 2f);
                view.viewport.pan(8, -6);
                camera.set(view.cameraSnapshot());
                total.set(((TextView) activity.findViewById(R.id.dock_total)).getText().toString());
            });
            for (boolean landscape : new boolean[]{true, false, true, false}) {
                rotate(scenario, landscape);
                scenario.onActivity(activity -> {
                    assertSame("Rotation must resize the screen without rebuilding the Activity", original.get(), activity);
                    ArenaView view = activity.findViewById(R.id.arena_view);
                    assertSame("No loading/recompilation of the map on rotation", render.get(), view.dataForTest());
                    ArenaSelection state = model(activity).selection;
                    assertEquals(BrowseNavigation.Page.ARENA, model(activity).navigation.page);
                    assertEquals("sample-nyk-bos", model(activity).matchId);
                    assertEquals(Collections.singleton(selected.get()), state.selectedIds());
                    assertEquals(selected.get(), state.candidateId());
                    assertEquals(50000, state.budget());
                    assertTrue(model(activity).sheetExpanded);
                    assertEquals(total.get(), ((TextView) activity.findViewById(R.id.dock_total)).getText().toString());
                    assertArrayEquals("Keep the world center and relative zoom", camera.get(), view.cameraSnapshot(), .05f);
                    assertEquals(landscape ? 0 : 64,
                            Math.round(view.getPaddingBottom() / activity.getResources().getDisplayMetrics().density));
                    assertEquals(landscape ? 64 : 112, Math.round(((View) activity.findViewById(R.id.dock_count).getParent().getParent()).getHeight()
                            / activity.getResources().getDisplayMetrics().density));
                    assertTrue(activity.findViewById(R.id.selected_list).isShown());
                });
            }
        }
    }

    @Test public void rotationKeepsOpenFilterDraftAndCurrentMap() {
        try (ActivityScenario<MainActivity> scenario = DemoLaunch.launch()) {
            openFullVenue(scenario);
            AtomicReference<ArenaRenderData> render = new AtomicReference<>();
            scenario.onActivity(activity -> {
                render.set(((ArenaView) activity.findViewById(R.id.arena_view)).dataForTest());
                activity.findViewById(R.id.seat_filters_open).performClick();
            });
            androidx.test.espresso.Espresso.onView(androidx.test.espresso.matcher.ViewMatchers.withId(R.id.finder_budget_input))
                    .perform(androidx.test.espresso.action.ViewActions.scrollTo(),
                            androidx.test.espresso.action.ViewActions.replaceText("123"));
            androidx.test.espresso.Espresso.closeSoftKeyboard();
            for (boolean landscape : new boolean[]{true, false}) {
                rotate(scenario, landscape);
                androidx.test.espresso.Espresso.onView(androidx.test.espresso.matcher.ViewMatchers.withId(R.id.finder_budget_input))
                        .perform(androidx.test.espresso.action.ViewActions.scrollTo())
                        .check(androidx.test.espresso.assertion.ViewAssertions.matches(
                                org.hamcrest.Matchers.allOf(androidx.test.espresso.matcher.ViewMatchers.withText("123"),
                                        androidx.test.espresso.matcher.ViewMatchers.isDisplayed())));
                scenario.onActivity(activity -> {
                    assertSame(render.get(), ((ArenaView) activity.findViewById(R.id.arena_view)).dataForTest());
                    assertTrue(model(activity).finderOpen);
                });
            }
            androidx.test.espresso.Espresso.pressBack();
        }
    }
}
