package com.example.nbatickethub.ui.arena;

import android.os.SystemClock;
import android.widget.TextView;
import androidx.lifecycle.ViewModelProvider;
import androidx.test.core.app.ActivityScenario;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import com.example.nbatickethub.MainActivity;
import com.example.nbatickethub.R;
import com.example.nbatickethub.state.*;
import org.junit.Test;
import org.junit.runner.RunWith;
import java.util.*;
import java.util.concurrent.atomic.AtomicBoolean;
import static org.junit.Assert.*;
import static androidx.test.espresso.Espresso.*;
import static androidx.test.espresso.action.ViewActions.*;
import static androidx.test.espresso.matcher.ViewMatchers.*;
import static androidx.test.espresso.assertion.ViewAssertions.matches;
import static androidx.test.espresso.matcher.RootMatchers.withDecorView;
import static org.hamcrest.Matchers.is;

@RunWith(AndroidJUnit4.class)
public class SeatFiltersInstrumentedTest {
    private ArenaSelectionViewModel model(MainActivity a) {
        return new ViewModelProvider(a).get(ArenaSelectionViewModel.class);
    }
    private void ready(ActivityScenario<MainActivity> scenario) {
        AtomicBoolean ready=new AtomicBoolean(); long end=SystemClock.uptimeMillis()+60000;
        while(!ready.get()&&SystemClock.uptimeMillis()<end) {
            scenario.onActivity(a -> ready.set(model(a).selection.game()!=null&&((ArenaView)a.findViewById(R.id.arena_view)).dataForTest()!=null));
            if(!ready.get())SystemClock.sleep(100);
        }
        assertTrue("Default 200-position demo must load",ready.get());
    }
    private void waitAction(String label) {
        AtomicBoolean ready=new AtomicBoolean();long end=SystemClock.uptimeMillis()+15000;
        while(!ready.get()&&SystemClock.uptimeMillis()<end) {
            onView(withId(R.id.finder_search_button)).check((v,e) -> { if(e!=null)throw e;ready.set(v.isEnabled()&&((TextView)v).getText().toString().equals(label)); });
            if(!ready.get())SystemClock.sleep(100);
        }
        assertTrue("Expected live CTA: "+label,ready.get());
    }
    @Test public void cancelDraftApplyEmptyAndClearKeepSelectionAndCamera() {
        try(ActivityScenario<MainActivity> scenario=com.example.nbatickethub.DemoLaunch.launch()) {
            ready(scenario);Set<String> selected=new HashSet<>();final float[][] camera={null};
            final android.view.View[] mainDecor={null};
            scenario.onActivity(a -> mainDecor[0]=a.getWindow().getDecorView());
            scenario.onActivity(a -> {
                ArenaSelection s=model(a).selection;
                String id=s.dataset().seatOrder.stream().map(seat -> seat.id).filter(s::available).findFirst().get();
                s.tap(id);selected.add(id);model(a).changed();camera[0]=((ArenaView)a.findViewById(R.id.arena_view)).cameraSnapshot();
            });
            onView(withId(R.id.seat_filters_open)).perform(click());
            onView(withText("$500")).perform(click());
            scenario.onActivity(a -> assertEquals(Long.MAX_VALUE,model(a).selection.budget()));
            // With a soft keyboard visible, the first system Back hides the IME.
            // Dismiss it explicitly so this step tests cancelling the filter sheet.
            androidx.test.espresso.Espresso.closeSoftKeyboard();
            androidx.test.espresso.Espresso.pressBack();
            scenario.onActivity(a -> assertEquals(Long.MAX_VALUE,model(a).selection.budget()));
            onView(withId(R.id.seat_filters_open)).inRoot(withDecorView(is(mainDecor[0]))).perform(click());
            onView(withId(R.id.finder_budget_input)).perform(scrollTo(),replaceText("25"));androidx.test.espresso.Espresso.closeSoftKeyboard();
            waitAction("Show 0 seats");onView(withId(R.id.finder_search_button)).perform(click());
            scenario.onActivity(a -> {
                assertEquals(2500,model(a).selection.budget());assertEquals(0,model(a).selection.matchingCount(true));
                assertEquals(selected,model(a).selection.selectedIds());
                assertArrayEquals(camera[0],((ArenaView)a.findViewById(R.id.arena_view)).cameraSnapshot(),.001f);
            });
            onView(withId(R.id.clear_filter)).perform(click());
            scenario.onActivity(a -> { assertEquals(Long.MAX_VALUE,model(a).selection.budget());assertEquals(selected,model(a).selection.selectedIds()); });
            onView(withId(R.id.seat_applied_chips)).check(matches(withEffectiveVisibility(Visibility.GONE)));
        }
    }
    @Test public void findTwoUsesAdjacentSeatsWithoutMovingTheMap() {
        try(ActivityScenario<MainActivity> scenario=com.example.nbatickethub.DemoLaunch.launch()) {
            ready(scenario);onView(withId(R.id.suggest_seats)).perform(click());waitAction("Find 2 together");
            onView(withId(R.id.finder_search_button)).perform(click());
            AtomicBoolean found=new AtomicBoolean();long end=SystemClock.uptimeMillis()+15000;
            while(!found.get()&&SystemClock.uptimeMillis()<end) {
                onView(withId(R.id.finder_results)).check((v,e) -> { if(e!=null)throw e;found.set(((android.widget.LinearLayout)v).getChildCount()>0); });
                if(!found.get())SystemClock.sleep(100);
            }
            assertTrue("An adjacent group must be offered",found.get());
            onView(withId(R.id.finder_select_first)).perform(scrollTo(),click());
            AtomicBoolean selected=new AtomicBoolean();end=SystemClock.uptimeMillis()+15000;
            while(!selected.get()&&SystemClock.uptimeMillis()<end) {
                scenario.onActivity(a -> selected.set(model(a).selection.selectedIds().size()==2));
                if(!selected.get())SystemClock.sleep(100);
            }
            assertTrue(selected.get());
            scenario.onActivity(a -> {
                ArenaSelection state=model(a).selection;List<String> ids=new ArrayList<>(state.selectedIds());
                com.example.nbatickethub.model.Seat first=state.dataset().seats.get(ids.get(0)),second=state.dataset().seats.get(ids.get(1));
                assertTrue(SeatFinder.adjacent(state.dataset(),state.dataset().rows.get(first.rowId),first,second));
            });
        }
    }
}
