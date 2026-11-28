package com.example.nbatickethub;

import android.os.SystemClock;
import android.view.View;
import android.view.ViewGroup;
import android.widget.*;
import androidx.lifecycle.ViewModelProvider;
import androidx.test.core.app.ActivityScenario;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.platform.app.InstrumentationRegistry;
import com.example.nbatickethub.data.NbaScheduleRepository;
import com.example.nbatickethub.model.Game;
import com.example.nbatickethub.state.*;
import java.util.*;
import java.util.concurrent.atomic.AtomicBoolean;
import org.junit.Test;
import org.junit.runner.RunWith;
import static org.junit.Assert.*;

/** Real offline schedule: relative home/away labels, selected day list, and narrow cells. */
@RunWith(AndroidJUnit4.class)
public class MonthCalendarAppearanceInstrumentedTest {
    private ArenaSelectionViewModel state(MainActivity activity) {
        return new ViewModelProvider(activity).get(ArenaSelectionViewModel.class);
    }

    @Test public void teamHomeAwayAndAllTeamsFitNarrowCalendars() throws Exception {
        NbaScheduleRepository.fixtureForTests = null;
        try (ActivityScenario<MainActivity> scenario = DemoLaunch.launch()) {
            AtomicBoolean ready = new AtomicBoolean();
            long deadline = SystemClock.uptimeMillis() + 90000;
            while (!ready.get() && SystemClock.uptimeMillis() < deadline) {
                scenario.onActivity(a -> ready.set(state(a).sampleGames != null
                        && a.findViewById(R.id.nav_schedule).hasOnClickListeners()));
                if (!ready.get()) SystemClock.sleep(100);
            }
            assertTrue("Schedule loaded", ready.get());
            for (int width : new int[]{360, 390, 412}) {
                scenario.onActivity(a -> {
                    View root = a.findViewById(R.id.main);
                    ViewGroup.LayoutParams params = root.getLayoutParams();
                    params.width = Math.round(width * a.getResources().getDisplayMetrics().density);
                    root.setLayoutParams(params);
                });
                for (boolean away : new boolean[]{false, true}) {
                    scenario.onActivity(a -> {
                        ArenaSelectionViewModel vm = state(a);
                        Map<String, List<Game>> index = MonthCalendar.index(vm.sampleGames, "bos", false);
                        String day = new TreeSet<>(index.keySet()).stream().filter(d -> d.startsWith("2026-11")
                                && index.get(d).size() == 1
                                && away == "bos".equals(index.get(d).get(0).awayTeamId)).findFirst().get();
                        Game game = index.get(day).get(0);
                        vm.matchList.selectTeam("bos");
                        vm.matchList.selectDay(day);
                        a.findViewById(R.id.nav_schedule).performClick();
                        Button cell = a.findViewById(R.id.month_grid).findViewWithTag(day);
                        String opponent = (away ? game.homeTeamId : game.awayTeamId).toUpperCase(Locale.ROOT);
                        assertTrue(cell.getText().toString().contains("\n" + (away ? "@" : "") + opponent + "\n"));
                        assertTrue(cell.getText().toString().contains(MatchListState.display(game.startsAtMillis,
                                "HH:mm", NbaScheduleRepository.VIETNAM)));
                        assertTrue(cell.isSelected());
                        assertGameCards(a, Collections.singletonList(game));
                        assertTrue(a.findViewById(R.id.match_home_only).isEnabled());
                        ((ScrollView) a.findViewById(R.id.game_picker)).scrollTo(0,
                                a.findViewById(R.id.month_calendar_card).getTop());
                    });
                    settleAndCheck(scenario);
                    photo(scenario, (away ? "bos-away-" : "bos-home-") + width);
                }
                scenario.onActivity(a -> {
                    ArenaSelectionViewModel vm = state(a);
                    vm.matchList.selectTeam(null);
                    vm.matchList.selectDay("2026-11-29");
                    a.findViewById(R.id.nav_schedule).performClick();
                    List<Game> games = MonthCalendar.games(vm.sampleGames, "2026-11-29", null, false);
                    assertTrue(games.size() > 1);
                    Button cell = a.findViewById(R.id.month_grid).findViewWithTag("2026-11-29");
                    assertTrue(cell.getText().toString().contains(Integer.toString(games.size())));
                    assertEquals(2, cell.getText().toString().chars().filter(c -> c == '\ufffc').count());
                    assertGameCards(a, games);
                    assertFalse(a.findViewById(R.id.match_home_only).isEnabled());
                    assertFalse(vm.matchList.homeOnly);
                });
                settleAndCheck(scenario);
                photo(scenario, "all-teams-" + width);
            }
        }
    }

    private void assertGameCards(MainActivity activity, List<Game> expected) {
        // The container also holds a date heading; compare actual match IDs instead.
        ViewGroup cards = activity.findViewById(R.id.game_cards);
        Set<String> actual = new HashSet<>();
        for (int i = 0; i < cards.getChildCount(); i++) {
            Object tag = cards.getChildAt(i).getTag();
            if (tag instanceof String) actual.add((String) tag);
        }
        Set<String> ids = new HashSet<>();
        for (Game game : expected) ids.add(game.id);
        assertEquals("Calendar and list show identical matches", ids, actual);
    }

    private void settleAndCheck(ActivityScenario<MainActivity> scenario) {
        InstrumentationRegistry.getInstrumentation().waitForIdleSync();
        SystemClock.sleep(300);
        scenario.onActivity(a -> {
            GridLayout grid = a.findViewById(R.id.month_grid);
            for (int i = 0; i < grid.getChildCount(); i++) {
                View child = grid.getChildAt(i);
                assertTrue("Cell stays inside grid", child.getRight() <= grid.getWidth());
                if (child instanceof Button && ((Button) child).getText().length() > 2) {
                    Button cell = (Button) child;
                    assertEquals("No code/count/time wrapping", 3, cell.getLayout().getLineCount());
                    for (int line = 0; line < cell.getLayout().getLineCount(); line++) {
                        assertEquals("No ellipsized text", 0, cell.getLayout().getEllipsisCount(line));
                        assertTrue("Text fits cell", cell.getLayout().getLineWidth(line)
                                <= cell.getWidth() - cell.getPaddingLeft() - cell.getPaddingRight() + 1);
                    }
                }
            }
        });
    }

    private void photo(ActivityScenario<MainActivity> scenario, String name) throws Exception {
        // Native View rendering remains inspectable when this host's emulator compositor
        // returns black screencaps. These artifacts are layout renders, not device photos.
        final String[] source = new String[1];
        scenario.onActivity(a -> {
            View root = a.findViewById(R.id.month_calendar_card);
            android.graphics.Bitmap bitmap = android.graphics.Bitmap.createBitmap(root.getWidth(),
                    root.getHeight(), android.graphics.Bitmap.Config.ARGB_8888);
            root.draw(new android.graphics.Canvas(bitmap));
            java.io.File file = new java.io.File(a.getExternalFilesDir(null), "month-" + name + ".png");
            try (java.io.FileOutputStream output = new java.io.FileOutputStream(file)) {
                assertTrue(bitmap.compress(android.graphics.Bitmap.CompressFormat.PNG, 100, output));
            } catch (java.io.IOException error) { throw new AssertionError(error); }
            finally { bitmap.recycle(); }
            source[0] = file.getAbsolutePath();
        });
        for (String cmd : new String[]{"mkdir -p /sdcard/Download/tickethub-month",
                "cp " + source[0] + " /sdcard/Download/tickethub-month/" + name + ".png"}) {
            android.os.ParcelFileDescriptor fd = InstrumentationRegistry.getInstrumentation()
                    .getUiAutomation().executeShellCommand(cmd);
            try (java.io.InputStream input = new android.os.ParcelFileDescriptor.AutoCloseInputStream(fd)) {
                byte[] buffer = new byte[1024];
                while (input.read(buffer) >= 0) { }
            }
        }
    }
}
