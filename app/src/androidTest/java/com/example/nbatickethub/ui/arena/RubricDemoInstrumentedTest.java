package com.example.nbatickethub.ui.arena;

import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.os.SystemClock;
import android.view.MotionEvent;
import android.widget.ListView;
import androidx.lifecycle.ViewModelProvider;
import androidx.test.core.app.ActivityScenario;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import com.example.nbatickethub.MainActivity;
import com.example.nbatickethub.R;
import com.example.nbatickethub.data.mock.RubricDemo;
import com.example.nbatickethub.model.*;
import com.example.nbatickethub.state.*;
import java.util.*;
import java.util.concurrent.atomic.AtomicBoolean;
import org.junit.Test;
import org.junit.runner.RunWith;
import static org.junit.Assert.*;

@RunWith(AndroidJUnit4.class)
public class RubricDemoInstrumentedTest {
    @org.junit.Rule public final com.example.nbatickethub.LegacyScheduleRule scheduleFixture = new com.example.nbatickethub.LegacyScheduleRule();
    private ArenaSelectionViewModel model(MainActivity activity) {
        return new ViewModelProvider(activity).get(ArenaSelectionViewModel.class);
    }

    private void ready(ActivityScenario<MainActivity> scenario) {
        AtomicBoolean ready = new AtomicBoolean();
        long end = SystemClock.uptimeMillis() + 40000;
        while (!ready.get() && SystemClock.uptimeMillis() < end) {
            scenario.onActivity(a -> ready.set(RubricDemo.isDemo(model(a).selection.game())
                    && ((ArenaView) a.findViewById(R.id.arena_view)).displayedArenaId() != null));
            if (!ready.get()) SystemClock.sleep(80);
        }
        assertTrue("Default demo must finish loading", ready.get());
        androidx.test.platform.app.InstrumentationRegistry.getInstrumentation().waitForIdleSync();
    }

    private void tap(ArenaView view, float x, float y) {
        Bitmap bitmap = Bitmap.createBitmap(view.getWidth(), view.getHeight(), Bitmap.Config.ARGB_8888);
        view.draw(new Canvas(bitmap)); bitmap.recycle();
        float[] point = {x, y}; view.viewport.worldToScreen(point);
        long now = SystemClock.uptimeMillis();
        MotionEvent down = MotionEvent.obtain(now, now, MotionEvent.ACTION_DOWN, point[0], point[1], 0);
        MotionEvent up = MotionEvent.obtain(now, now + 30, MotionEvent.ACTION_UP, point[0], point[1], 0);
        view.dispatchTouchEvent(down); view.dispatchTouchEvent(up); down.recycle(); up.recycle();
    }

    @Test public void defaultDemoAllPositionsHitAfterTransformAndSheetSync() {
        try (ActivityScenario<MainActivity> scenario = com.example.nbatickethub.DemoLaunch.launch()) {
            ready(scenario);
            scenario.onActivity(a -> {
                ArenaView view = a.findViewById(R.id.arena_view);
                ArenaRenderData data = view.dataForTest(); ArenaSelection state = model(a).selection;
                assertEquals(BrowseNavigation.Page.ARENA, model(a).navigation.page);
                assertEquals(200, data.seatCount());
                Set<Section.Category> categories = new HashSet<>();
                for (Section section : data.dataset().sections.values()) categories.add(section.category);
                assertEquals(3, categories.size());
                Set<String> ids = new HashSet<>();
                for (Seat seat : data.dataset().seatOrder) {
                    assertTrue(ids.add(seat.id));
                    SeatGeometry geometry = data.scene.seats.get(seat.geometryIndex);
                    assertEquals(seat.geometryIndex, data.hitTester.find(geometry.bounds.centerX(), geometry.bounds.centerY()));
                }
                Seat seat = data.dataset().seatOrder.stream().filter(s -> state.available(s.id)).findFirst().get();
                SeatGeometry geometry = data.scene.seats.get(seat.geometryIndex);
                float x = geometry.bounds.centerX(), y = geometry.bounds.centerY();
                // Dispatch through the hierarchy so the home-team decoration must let
                // real Canvas touches through, rather than testing ArenaView in isolation.
                float[] point = {x, y}; view.viewport.worldToScreen(point);
                int[] origin = new int[2]; view.getLocationOnScreen(origin);
                android.view.View root = a.findViewById(R.id.main);
                int[] rootOrigin = new int[2]; root.getLocationOnScreen(rootOrigin);
                long now = SystemClock.uptimeMillis();
                MotionEvent down = MotionEvent.obtain(now, now, MotionEvent.ACTION_DOWN,
                        origin[0] + point[0] - rootOrigin[0], origin[1] + point[1] - rootOrigin[1], 0);
                MotionEvent up = MotionEvent.obtain(now, now + 30, MotionEvent.ACTION_UP, down.getX(), down.getY(), 0);
                root.dispatchTouchEvent(down); root.dispatchTouchEvent(up); down.recycle(); up.recycle();
                assertTrue("Team scene must not intercept a Canvas tap", state.selectedIds().contains(seat.id));
                tap(view, x, y); assertTrue(state.selectedIds().isEmpty());
                float[] focal = {x, y}; view.viewport.worldToScreen(focal);
                view.viewport.zoom(2, focal[0], focal[1], view.getWidth()/2f, view.getHeight()/2f);
                view.viewport.pan(8, -6);
                tap(view, x, y); assertTrue(state.selectedIds().contains(seat.id));
                float edgeX = (geometry.x(0) + geometry.x(1)) / 2;
                float edgeY = (geometry.y(0) + geometry.y(1)) / 2;
                tap(view, edgeX + (x - edgeX) * .02f, edgeY + (y - edgeY) * .02f);
                assertFalse("Near-edge inside tap must deselect after pan/zoom", state.selectedIds().contains(seat.id));
                tap(view, edgeX + (edgeX - x) * .02f, edgeY + (edgeY - y) * .02f);
                assertTrue("Just outside the quad must not select", state.selectedIds().isEmpty());
                tap(view, x, y);
                ListView list = a.findViewById(R.id.selected_list);
                assertEquals(1, list.getCount());
                state.filterTickets("STANDING", Long.MAX_VALUE); model(a).changed();
                assertEquals(1, state.outsideFilterCount()); assertEquals(1, list.getCount());
                list.performItemClick(null, 0, 0);
                assertEquals(seat.id, view.highlightedSeatId());
                android.view.View row = list.getAdapter().getView(0, null, list);
                row.findViewById(R.id.selection_item_remove).performClick();
                assertTrue(state.selectedIds().isEmpty()); assertEquals(0, list.getCount());
            });
        }
    }

    @Test public void resetAndRecreatePreserveSelectionFilterAndSheet() {
        try (ActivityScenario<MainActivity> scenario = com.example.nbatickethub.DemoLaunch.launch()) {
            ready(scenario);
            Set<String> expected = new HashSet<>();
            java.util.concurrent.atomic.AtomicReference<float[]> defaultCamera = new java.util.concurrent.atomic.AtomicReference<>();
            scenario.onActivity(a -> {
                ArenaView view = a.findViewById(R.id.arena_view);
                defaultCamera.set(view.cameraSnapshot());
                view.viewport.zoom(3, view.getWidth() / 2f, view.getHeight() / 2f,
                        view.getWidth() / 2f, view.getHeight() / 2f);
                view.viewport.pan(40, -25);
                ArenaSelection state = model(a).selection;
                state.dataset().seatOrder.stream().filter(s -> state.available(s.id)).limit(3).forEach(s -> {
                    state.preview(s.id); state.tap(s.id); expected.add(s.id);
                });
                state.filterTickets("STANDING", 1); model(a).changed();
                a.findViewById(R.id.toggle_sheet).performClick();
                a.findViewById(R.id.reset_view).performClick();
            });
            SystemClock.sleep(600);
            scenario.onActivity(a -> assertArrayEquals("Reset returns to the default camera",
                    defaultCamera.get(), ((ArenaView) a.findViewById(R.id.arena_view)).cameraSnapshot(), .01f));
            scenario.recreate(); ready(scenario);
            scenario.onActivity(a -> {
                assertEquals(expected, model(a).selection.selectedIds());
                assertEquals(1, model(a).selection.budget());
                assertEquals(0, model(a).selection.matchingCount(false));
                assertEquals(3, ((ListView) a.findViewById(R.id.selected_list)).getCount());
                a.setRequestedOrientation(android.content.pm.ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE);
            });
            SystemClock.sleep(1000); ready(scenario);
            scenario.onActivity(a -> {
                assertEquals(expected, model(a).selection.selectedIds());
                a.setRequestedOrientation(android.content.pm.ActivityInfo.SCREEN_ORIENTATION_PORTRAIT);
            });
            SystemClock.sleep(1000); ready(scenario);
            scenario.onActivity(a -> assertEquals(expected, model(a).selection.selectedIds()));
        }
    }

    private void capture(String name) throws Exception {
        for (String command : new String[]{"mkdir -p /sdcard/Download/submission-qa",
                "screencap -p /sdcard/Download/submission-qa/" + name + ".png"}) {
            android.os.ParcelFileDescriptor descriptor = androidx.test.platform.app.InstrumentationRegistry
                    .getInstrumentation().getUiAutomation().executeShellCommand(command);
            try (java.io.InputStream input = new android.os.ParcelFileDescriptor.AutoCloseInputStream(descriptor)) {
                byte[] buffer = new byte[1024]; while (input.read(buffer) >= 0) { }
            }
        }
    }

    @Test public void budgetEmptyAndClearUseActualControlsWithoutLosingSelection() {
        try (ActivityScenario<MainActivity> scenario = com.example.nbatickethub.DemoLaunch.launch()) {
            ready(scenario);
            Set<String> expected = new HashSet<>();
            scenario.onActivity(a -> {
                ArenaSelection state = model(a).selection;
                Seat seat = state.dataset().seatOrder.stream().filter(s -> state.available(s.id)).findFirst().get();
                state.preview(seat.id); state.tap(seat.id); expected.add(seat.id); model(a).changed();
            });
            androidx.test.espresso.Espresso.onView(androidx.test.espresso.matcher.ViewMatchers.withId(R.id.seat_filters_open))
                    .perform(androidx.test.espresso.action.ViewActions.click());
            androidx.test.espresso.Espresso.onView(androidx.test.espresso.matcher.ViewMatchers.withId(R.id.finder_budget_input))
                    .perform(androidx.test.espresso.action.ViewActions.scrollTo(),androidx.test.espresso.action.ViewActions.replaceText("25"));
            androidx.test.espresso.Espresso.closeSoftKeyboard();
            android.os.SystemClock.sleep(600);
            androidx.test.espresso.Espresso.onView(androidx.test.espresso.matcher.ViewMatchers.withId(R.id.finder_search_button))
                    .perform(androidx.test.espresso.action.ViewActions.click());
            scenario.onActivity(a -> {
                ArenaSelection state = model(a).selection;
                assertEquals(2500, state.budget()); assertEquals(0, state.matchingCount(false));
                assertEquals(expected, state.selectedIds()); assertEquals(1, state.outsideFilterCount());
                assertEquals(a.getString(R.string.demo_empty, 0, 1),
                        ((android.widget.TextView) a.findViewById(R.id.preview_status)).getText().toString());
            });
            androidx.test.espresso.Espresso.onView(androidx.test.espresso.matcher.ViewMatchers.withId(R.id.clear_filter))
                    .perform(androidx.test.espresso.action.ViewActions.click());
            scenario.onActivity(a -> {
                ArenaSelection state = model(a).selection;
                assertEquals(Long.MAX_VALUE, state.budget()); assertEquals(200, state.matchingCount(false));
                assertEquals(expected, state.selectedIds()); assertEquals(0, state.outsideFilterCount());
            });
        }
    }

    @Test public void regularSheetLeavesMapVisibleAndScrollsInBothOrientations() throws Exception {
        try (ActivityScenario<MainActivity> scenario = com.example.nbatickethub.DemoLaunch.launch()) {
            ready(scenario);
            scenario.onActivity(a -> {
                ArenaSelection state = model(a).selection;
                state.dataset().seatOrder.stream().filter(s -> state.available(s.id)).limit(20).forEach(s -> {
                    state.preview(s.id); state.tap(s.id);
                });
                model(a).changed();
                a.findViewById(R.id.toggle_sheet).performClick();
            });
            for (int orientation : new int[]{android.content.pm.ActivityInfo.SCREEN_ORIENTATION_PORTRAIT,
                    android.content.pm.ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE}) {
                scenario.onActivity(a -> a.setRequestedOrientation(orientation));
                SystemClock.sleep(1000); ready(scenario);
                scenario.onActivity(a -> {
                    ListView list = a.findViewById(R.id.selected_list);
                    android.view.View sheet = a.findViewById(R.id.seat_sheet);
                    ArenaView arena = a.findViewById(R.id.arena_view);
                    assertTrue("Canvas camera must remain usable after rotation", arena.viewport.isReady());
                    assertTrue("Expanded sheet state survives rotation", model(a).sheetExpanded);
                    assertEquals(a.getString(R.string.collapse_details),
                            ((android.widget.Button) a.findViewById(R.id.toggle_sheet)).getText().toString());
                    android.graphics.Rect visible = new android.graphics.Rect();
                    assertTrue("Regular sheet list must be visible", list.getGlobalVisibleRect(visible));
                    assertTrue("A complete ticket must fit", visible.height() >= 48 * a.getResources().getDisplayMetrics().density);
                    int[] sheetPosition = new int[2], mapPosition = new int[2];
                    sheet.getLocationOnScreen(sheetPosition); arena.getLocationOnScreen(mapPosition);
                    float minimum = 48 * a.getResources().getDisplayMetrics().density;
                    assertTrue("Exposed map must contain drawable/touchable pixels, not only padding",
                            arena.getHeight() - arena.getPaddingTop() - arena.getPaddingBottom() >= minimum);
                    assertTrue("Regular expanded sheet leaves an interactive map strip above or beside it: map="
                                    + Arrays.toString(mapPosition) + " " + arena.getWidth() + "x" + arena.getHeight()
                                    + ", sheet=" + Arrays.toString(sheetPosition) + ", minimum=" + minimum,
                            (sheetPosition[1] - mapPosition[1] >= minimum && arena.getWidth() >= minimum)
                                    || (sheetPosition[0] - mapPosition[0] >= minimum && arena.getHeight() >= minimum));
                    assertEquals(20, list.getCount());
                    list.setSelection(19);
                });
                androidx.test.platform.app.InstrumentationRegistry.getInstrumentation().waitForIdleSync();
                scenario.onActivity(a -> {
                    ListView list = a.findViewById(R.id.selected_list);
                    assertEquals("Can scroll to last selected seat", 19, list.getLastVisiblePosition());
                    assertEquals(20, model(a).selection.selectedIds().size());
                });
                capture(orientation == android.content.pm.ActivityInfo.SCREEN_ORIENTATION_PORTRAIT ? "demo-sheet-portrait" : "demo-sheet-landscape");
            }
        }
    }
}
