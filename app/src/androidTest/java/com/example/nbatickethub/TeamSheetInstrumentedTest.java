package com.example.nbatickethub;

import android.os.SystemClock;
import android.view.*;
import android.widget.*;
import androidx.lifecycle.ViewModelProvider;
import androidx.test.core.app.ActivityScenario;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.platform.app.InstrumentationRegistry;
import com.example.nbatickethub.state.ArenaSelectionViewModel;
import java.util.concurrent.atomic.AtomicBoolean;
import org.junit.Test;
import org.junit.runner.RunWith;
import static org.junit.Assert.*;
import static androidx.test.espresso.Espresso.*;
import static androidx.test.espresso.action.ViewActions.*;
import static androidx.test.espresso.matcher.ViewMatchers.*;
import static androidx.test.espresso.matcher.RootMatchers.isDialog;
import static org.hamcrest.Matchers.is;

@RunWith(AndroidJUnit4.class)
public class TeamSheetInstrumentedTest {
    private ArenaSelectionViewModel state(MainActivity activity) {
        return new ViewModelProvider(activity).get(ArenaSelectionViewModel.class);
    }
    private void ready(ActivityScenario<MainActivity> scenario) {
        AtomicBoolean loaded = new AtomicBoolean(); long end = SystemClock.uptimeMillis()+90000;
        while (!loaded.get() && SystemClock.uptimeMillis()<end) {
            scenario.onActivity(a -> loaded.set(state(a).sampleGames != null && a.findViewById(R.id.nav_schedule).hasOnClickListeners()));
            if (!loaded.get()) SystemClock.sleep(100);
        }
        assertTrue(loaded.get());
        scenario.onActivity(a -> {state(a).matchList.selectTeam("det");a.findViewById(R.id.nav_schedule).performClick();});
    }
    private void count(int expected) {
        onView(withId(R.id.team_sheet_grid)).inRoot(isDialog()).check((view,error) -> {
            if (error != null) throw error;
            ViewGroup grid = (ViewGroup)view; int actual=0;
            for (int i=0;i<grid.getChildCount();i++) if (grid.getChildAt(i).getTag() instanceof String) actual++;
            assertEquals(expected,actual);
        });
    }
    @Test public void browseSearchCancelBackAndApplyKeepFilterSemantics() {
        try (ActivityScenario<MainActivity> scenario = DemoLaunch.launch()) {
            ready(scenario);
            scenario.onActivity(a -> a.findViewById(R.id.match_team).performClick()); count(30);
            onView(withTagValue(is("det"))).inRoot(isDialog()).check((v,e) -> {assertTrue(v.isSelected());assertEquals(View.VISIBLE,v.findViewById(R.id.team_tile_tick).getVisibility());});
            onView(withId(R.id.team_sheet_east)).perform(click());count(15);
            onView(withId(R.id.team_sheet_west)).perform(click());count(15);
            scenario.onActivity(a -> assertEquals("det",state(a).matchList.teamId));
            onView(withId(R.id.team_sheet_search)).perform(replaceText("LAL"));count(1);
            onView(withId(R.id.team_sheet_search)).perform(replaceText("not-a-team"));count(0);
            onView(withId(R.id.team_sheet_empty)).check(androidx.test.espresso.assertion.ViewAssertions.matches(isDisplayed()));
            androidx.test.espresso.Espresso.closeSoftKeyboard();onView(withId(R.id.team_sheet_cancel)).perform(click());
            scenario.onActivity(a -> {assertEquals("det",state(a).matchList.teamId);a.findViewById(R.id.match_team).performClick();});
            androidx.test.espresso.Espresso.pressBack();scenario.onActivity(a -> {assertEquals("det",state(a).matchList.teamId);a.findViewById(R.id.match_team).performClick();});
            onView(withId(R.id.team_sheet_search)).perform(replaceText("New York"));count(1);
            androidx.test.espresso.Espresso.closeSoftKeyboard();onView(withTagValue(is("nyk"))).perform(scrollTo(),click());
            scenario.onActivity(a -> {assertEquals("nyk",state(a).matchList.teamId);a.findViewById(R.id.match_clear).performClick();assertNull(state(a).matchList.teamId);assertFalse(a.findViewById(R.id.match_home_only).isEnabled());});
        }
    }
    @Test public void narrowSheetsSelectedTickFooterAndRealKeyboardFit() throws Exception {
        android.content.Context context=InstrumentationRegistry.getInstrumentation().getTargetContext();
        String keyboard=android.provider.Settings.Secure.getString(context.getContentResolver(),"show_ime_with_hard_keyboard");
        command("settings put secure show_ime_with_hard_keyboard 1");
        try (ActivityScenario<MainActivity> scenario=DemoLaunch.launch()) {
            ready(scenario);
            for (int width : new int[]{360,390,412}) {
                scenario.onActivity(a -> a.findViewById(R.id.match_team).performClick());
                onView(withId(R.id.team_sheet_root)).check((view,error) -> {
                    ViewGroup.LayoutParams params=view.getLayoutParams();params.width=Math.round(width*view.getResources().getDisplayMetrics().density);view.setLayoutParams(params);
                });
                InstrumentationRegistry.getInstrumentation().waitForIdleSync();SystemClock.sleep(350);
                onView(withId(R.id.team_sheet_grid)).check((view,error) -> {
                    ViewGroup grid=(ViewGroup)view;
                    for(int i=0;i<grid.getChildCount();i++) {
                        View tile=grid.getChildAt(i);assertTrue(tile.getRight()<=grid.getWidth());
                        if(tile.getTag()==null)continue;
                        TextView name=tile.findViewById(R.id.team_tile_name);
                        assertTrue(name.getLayout().getLineCount()<=2);
                        for(int line=0;line<name.getLayout().getLineCount();line++)assertTrue(name.getLayout().getLineWidth(line)<=name.getWidth()+1);
                    }
                });
                photo("det-selected-"+width);
                onView(withId(R.id.team_sheet_search)).perform(click(),replaceText("det"));
                onView(withId(R.id.team_sheet_search)).check((view,error) -> {
                    view.requestFocus();
                    android.view.inputmethod.InputMethodManager ime=(android.view.inputmethod.InputMethodManager)
                            view.getContext().getSystemService(android.content.Context.INPUT_METHOD_SERVICE);
                    ime.showSoftInput(view,android.view.inputmethod.InputMethodManager.SHOW_IMPLICIT);
                });
                AtomicBoolean imeVisible = new AtomicBoolean();
                long imeDeadline = SystemClock.uptimeMillis()+7000;
                while (!imeVisible.get() && SystemClock.uptimeMillis()<imeDeadline) {
                    onView(withId(R.id.team_sheet_root)).check((view,error) -> {
                        androidx.core.view.WindowInsetsCompat insets=androidx.core.view.ViewCompat.getRootWindowInsets(view);
                        imeVisible.set(insets != null && insets.isVisible(androidx.core.view.WindowInsetsCompat.Type.ime()));
                    });
                    if (!imeVisible.get()) SystemClock.sleep(100);
                }
                onView(withId(R.id.team_sheet_root)).check((view,error) -> {
                    androidx.core.view.WindowInsetsCompat insets=androidx.core.view.ViewCompat.getRootWindowInsets(view);
                    assertNotNull(insets);assertTrue("Real keyboard is visible",insets.isVisible(androidx.core.view.WindowInsetsCompat.Type.ime()));
                    View scroll=view.findViewById(R.id.team_sheet_scroll),footer=view.findViewById(R.id.team_sheet_footer);
                    assertTrue("List ends above pinned footer",scroll.getBottom()<=footer.getTop());
                    assertTrue("Footer stays in sheet",footer.getBottom()<=view.getHeight());
                });
                onView(withId(R.id.team_sheet_search)).check(androidx.test.espresso.assertion.ViewAssertions.matches(isDisplayed()));count(1);
                photo("det-keyboard-"+width);
                androidx.test.espresso.Espresso.closeSoftKeyboard();onView(withId(R.id.team_sheet_cancel)).perform(click());
            }
        } finally {
            command(keyboard==null ? "settings delete secure show_ime_with_hard_keyboard" : "settings put secure show_ime_with_hard_keyboard "+Integer.parseInt(keyboard));
        }
    }
    private void photo(String name) throws Exception {
        if (!InstrumentationRegistry.getArguments().getBoolean("captureScreenshots",false)) return;
        command("mkdir -p /sdcard/Download/tickethub-english");
        command("screencap -p /sdcard/Download/tickethub-english/"+name+".png");
    }
    private void command(String command) throws Exception {
        android.os.ParcelFileDescriptor fd=InstrumentationRegistry.getInstrumentation().getUiAutomation().executeShellCommand(command);
        try(java.io.InputStream stream=new android.os.ParcelFileDescriptor.AutoCloseInputStream(fd)) {byte[] bytes=new byte[1024];while(stream.read(bytes)>=0) { }}
    }
}
