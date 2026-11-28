package com.example.nbatickethub.ui.arena;

import android.os.SystemClock;
import android.view.View;
import android.widget.*;
import androidx.lifecycle.ViewModelProvider;
import androidx.test.core.app.ActivityScenario;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import com.example.nbatickethub.MainActivity;
import com.example.nbatickethub.R;
import com.example.nbatickethub.data.ThemePreferences;
import com.example.nbatickethub.state.*;
import org.junit.Test;
import org.junit.runner.RunWith;
import java.util.concurrent.atomic.AtomicBoolean;
import static org.junit.Assert.*;
import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.action.ViewActions.*;
import static androidx.test.espresso.matcher.ViewMatchers.*;

/** Real NBA browse/booking UI; the separate assessment demo is not the visual reference. */
@RunWith(AndroidJUnit4.class)
public class AppUiParityInstrumentedTest {
    private ArenaSelectionViewModel model(MainActivity a) { return new ViewModelProvider(a).get(ArenaSelectionViewModel.class); }
    private void waitFor(ActivityScenario<MainActivity> scenario,java.util.function.Predicate<MainActivity> condition) {
        AtomicBoolean ready=new AtomicBoolean();long deadline=SystemClock.uptimeMillis()+60000;
        while(!ready.get()&&SystemClock.uptimeMillis()<deadline) { scenario.onActivity(a -> ready.set(condition.test(a))); if(!ready.get())SystemClock.sleep(100); }
        assertTrue("App UI did not become ready",ready.get());
    }
    private void capture(String name) throws Exception {
        androidx.test.platform.app.InstrumentationRegistry.getInstrumentation().waitForIdleSync();SystemClock.sleep(700);
        for(String cmd:new String[]{"mkdir -p /sdcard/Download/tickethub-app-parity","screencap -p /sdcard/Download/tickethub-app-parity/"+name+".png"}) {
            android.os.ParcelFileDescriptor fd=androidx.test.platform.app.InstrumentationRegistry.getInstrumentation().getUiAutomation().executeShellCommand(cmd);
            try(java.io.InputStream in=new android.os.ParcelFileDescriptor.AutoCloseInputStream(fd)) { byte[] bytes=new byte[1024];while(in.read(bytes)>=0) { } }
        }
    }
    @Test public void realAppScreensHaveUsableNavigationAndBookingControls() throws Exception {
        ThemePreferences preferences=new ThemePreferences(androidx.test.platform.app.InstrumentationRegistry.getInstrumentation().getTargetContext());
        UiTheme.Settings previous=preferences.read(); preferences.save(new UiTheme.Settings("cha",true));
        try(ActivityScenario<MainActivity> scenario=com.example.nbatickethub.DemoLaunch.launch()) {
            waitFor(scenario,a -> model(a).selection.game()!=null && ((ArenaView)a.findViewById(R.id.arena_view)).dataForTest()!=null);
            scenario.onActivity(a -> a.findViewById(R.id.nav_home).performClick());
            waitFor(scenario,a -> {
                LinearLayout feature=a.findViewById(R.id.featured_match);
                return feature.getChildCount()>0 && feature.getChildAt(0).findViewById(R.id.open_match).getHeight()>0;
            });
            scenario.onActivity(a -> {
                View hero=((LinearLayout)a.findViewById(R.id.featured_match)).getChildAt(0);
                android.graphics.Rect area=new android.graphics.Rect();assertTrue(hero.findViewById(R.id.open_match).getGlobalVisibleRect(area));
                assertTrue("Hero CTA must fit in the first viewport",area.height()>=48*a.getResources().getDisplayMetrics().density);
                for(int id:new int[]{R.id.nav_home,R.id.nav_schedule,R.id.nav_teams,R.id.nav_tickets}) {
                    Button nav=a.findViewById(id);assertNotNull("Navigation needs an icon",nav.getCompoundDrawables()[1]);assertTrue(nav.getText().length()>0);
                }
            });capture("home");
            scenario.onActivity(a -> a.findViewById(R.id.nav_schedule).performClick());capture("games-month");
            scenario.onActivity(a -> a.findViewById(R.id.nav_teams).performClick());capture("teams");
            scenario.onActivity(a -> assertTeamTiles(a.findViewById(R.id.browse_team_grid),a.getResources().getDisplayMetrics().density));
            scenario.onActivity(a -> a.findViewById(R.id.teams_west).performClick());capture("teams-west");
            scenario.onActivity(a -> assertTeamTiles(a.findViewById(R.id.browse_team_grid),a.getResources().getDisplayMetrics().density));
            scenario.onActivity(a -> a.findViewById(R.id.nav_tickets).performClick());capture("tickets");
            scenario.onActivity(a -> a.findViewById(R.id.nav_home).performClick());
            onView(withId(R.id.browse_theme_studio)).perform(click());capture("your-colors");
            onView(withText(R.string.theme_cancel)).perform(click());SystemClock.sleep(400);
            scenario.onActivity(a -> {
                LinearLayout upcoming=a.findViewById(R.id.upcoming_matches);assertTrue(upcoming.getChildCount()>0);upcoming.getChildAt(0).performClick();
            });capture("game-details");
            scenario.onActivity(a -> a.findViewById(R.id.detail_choose_seats).performClick());
            waitFor(scenario,a -> model(a).selection.game()!=null && model(a).matchId.equals(model(a).selection.game().id)
                    && !com.example.nbatickethub.data.mock.RubricDemo.MATCH_ID.equals(model(a).matchId)
                    && ((ArenaView)a.findViewById(R.id.arena_view)).dataForTest()!=null);
            capture("seat-map");
            onView(withId(R.id.seat_filters_open)).perform(click());SystemClock.sleep(600);capture("filters");
            onView(withId(R.id.finder_budget_input)).perform(scrollTo(),replaceText("500"));androidx.test.espresso.Espresso.closeSoftKeyboard();SystemClock.sleep(500);
            onView(withId(R.id.finder_search_button)).perform(click());
            scenario.onActivity(a -> assertEquals(50000,model(a).selection.budget()));capture("filtered");
            onView(withId(R.id.clear_filter)).perform(click());
            scenario.onActivity(a -> assertEquals(Long.MAX_VALUE,model(a).selection.budget()));
            onView(withId(R.id.suggest_seats)).perform(click());SystemClock.sleep(500);onView(withId(R.id.finder_search_button)).perform(click());SystemClock.sleep(1200);
            onView(withId(R.id.finder_select_first)).perform(scrollTo(),click());
            waitFor(scenario,a -> model(a).selection.selectedIds().size()==2);capture("selected-seats");
        } finally { preferences.save(previous); }
    }
    private void assertTeamTiles(android.view.ViewGroup grid,float density) {
        int count=0;
        for(int i=0;i<grid.getChildCount();i++)if(grid.getChildAt(i) instanceof android.view.ViewGroup) {
            android.view.ViewGroup row=(android.view.ViewGroup)grid.getChildAt(i);
            for(int j=0;j<row.getChildCount();j++)if(row.getChildAt(j).getTag() instanceof String) {
                count++;assertTrue("Every team tile must have a usable visible layout",row.getChildAt(j).getHeight()>=100*density);
            }
        }
        assertEquals("Each conference must render all 15 teams",15,count);
    }
}
