package com.example.nbatickethub;

import android.os.SystemClock;
import android.view.*;
import android.widget.*;
import androidx.lifecycle.ViewModelProvider;
import androidx.test.core.app.ActivityScenario;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import com.example.nbatickethub.state.*;
import com.example.nbatickethub.model.Game;
import com.example.nbatickethub.ui.arena.ArenaView;
import org.junit.Test;
import org.junit.runner.RunWith;
import java.util.concurrent.atomic.AtomicBoolean;
import static org.junit.Assert.*;

@RunWith(AndroidJUnit4.class)
public class RealScheduleInstrumentedTest {
    private ArenaSelectionViewModel state(MainActivity a){return new ViewModelProvider(a).get(ArenaSelectionViewModel.class);}
    private void ready(ActivityScenario<MainActivity> scenario,java.util.function.Predicate<MainActivity> condition){
        AtomicBoolean ready=new AtomicBoolean();long end=SystemClock.uptimeMillis()+90000;
        while(!ready.get()&&SystemClock.uptimeMillis()<end){scenario.onActivity(a->ready.set(condition.test(a)));if(!ready.get())SystemClock.sleep(60);}
        assertTrue("Real schedule UI did not become ready",ready.get());
    }
    private View tagged(ViewGroup group,String tag){for(int i=0;i<group.getChildCount();i++){View v=group.getChildAt(i);if(tag.equals(v.getTag()))return v;if(v instanceof ViewGroup){View found=tagged((ViewGroup)v,tag);if(found!=null)return found;}}return null;}
    @Test public void publishedCalendarFiltersMonthEmptyDayAndSpecialVenue() {
        com.example.nbatickethub.data.NbaScheduleRepository.fixtureForTests=null;
        try(ActivityScenario<MainActivity> scenario=com.example.nbatickethub.DemoLaunch.launch()){
            ready(scenario,a->state(a).sampleGames!=null&&((ArenaView)a.findViewById(R.id.arena_view)).displayedArenaId()!=null);
            scenario.onActivity(a->{assertEquals(1200,state(a).sampleGames.size());assertEquals("rubric-demo-200",state(a).selection.game().id);
                assertNotNull(((ImageButton)a.findViewById(R.id.month_previous)).getDrawable());assertNotNull(((ImageButton)a.findViewById(R.id.month_next)).getDrawable());
                state(a).matchList.selectTeam("atl");state(a).matchList.selectDay("2026-11-28");a.findViewById(R.id.nav_schedule).performClick();
                View card=tagged(a.findViewById(R.id.game_cards),"nba-2026-27-0068");assertNotNull(card);
                assertTrue(((TextView)card.findViewById(R.id.match_start_time)).getText().toString().contains("8:00 AM"));
                assertEquals("Boston Celtics",((TextView)card.findViewById(R.id.match_home_name)).getText().toString());
                assertNotNull(tagged(a.findViewById(R.id.month_grid),"2026-11-28"));
                a.findViewById(R.id.match_home_only).performClick();assertEquals(0,((LinearLayout)a.findViewById(R.id.game_cards)).getChildCount());
                a.findViewById(R.id.month_next).performClick();assertEquals("2026-12",state(a).matchList.calendarMonth);assertEquals("atl",state(a).matchList.teamId);assertTrue(state(a).matchList.homeOnly);
                state(a).matchList.selectTeam(null);state(a).matchList.selectDay("2026-11-08");a.findViewById(R.id.nav_schedule).performClick();
                View special=tagged(a.findViewById(R.id.game_cards),"nba-2026-27-0189");assertNotNull(special);assertFalse(special.findViewById(R.id.open_match).isEnabled());
                assertTrue(((TextView)special.findViewById(R.id.match_venue)).getText().toString().contains("Mexico"));
                state(a).matchList.selectDay("2026-08-01");a.findViewById(R.id.nav_schedule).performClick();assertEquals(View.VISIBLE,a.findViewById(R.id.match_empty).getVisibility());
            });
            scenario.recreate();ready(scenario,a->state(a).sampleGames!=null&&a.findViewById(R.id.nav_schedule).hasOnClickListeners());
            scenario.onActivity(a->assertEquals("2026-08-01",state(a).matchList.selectedDay));
        }
    }
    @Test public void realMatchOpensHomeArenaAndSceneWithoutClearingOldTickets() {
        com.example.nbatickethub.data.NbaScheduleRepository.fixtureForTests=null;
        try(ActivityScenario<MainActivity> scenario=com.example.nbatickethub.DemoLaunch.launch()){
            ready(scenario,a->state(a).sampleGames!=null&&((ArenaView)a.findViewById(R.id.arena_view)).displayedArenaId()!=null);
            final String[] selected=new String[2];
            scenario.onActivity(a->{Game game=state(a).sampleGames.stream().filter(g->g.homeTeamId.equals("bos")&&g.seatMapAvailable&&g.startsAtMillis>System.currentTimeMillis()).findFirst().get();selected[0]=game.id;selected[1]=game.arenaId;
                state(a).matchList.selectTeam("bos");state(a).matchList.selectDay(MatchListState.dayKey(game.startsAtMillis,com.example.nbatickethub.data.NbaScheduleRepository.VIETNAM));a.findViewById(R.id.nav_schedule).performClick();
                tagged(a.findViewById(R.id.game_cards),game.id).performClick();a.findViewById(R.id.detail_choose_seats).performClick();
            });
            ready(scenario,a->state(a).selection.game()!=null&&selected[0].equals(state(a).selection.game().id)&&selected[1].equals(((ArenaView)a.findViewById(R.id.arena_view)).displayedArenaId()));
            scenario.onActivity(a->{assertEquals("bos",state(a).selection.game().homeTeamId);assertNotNull(((ImageView)a.findViewById(R.id.arena_scene)).getDrawable());assertEquals(0,state(a).selection.selectedIds().size());});
        }
    }
}
