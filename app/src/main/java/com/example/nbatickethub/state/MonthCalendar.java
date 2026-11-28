package com.example.nbatickethub.state;

import com.example.nbatickethub.model.Game;
import com.example.nbatickethub.data.NbaScheduleRepository;
import java.util.*;

/** Seven-column Sunday-first civil calendar, with Vietnam dates regardless of device zone. */
public final class MonthCalendar {
    private MonthCalendar() { }
    public static List<String> days(String month) {
        Calendar day = Calendar.getInstance(NbaScheduleRepository.VIETNAM);
        day.clear(); day.set(Integer.parseInt(month.substring(0,4)), Integer.parseInt(month.substring(5,7))-1,1,12,0);
        int count = day.getActualMaximum(Calendar.DAY_OF_MONTH), blanks = day.get(Calendar.DAY_OF_WEEK)-1;
        List<String> cells = new ArrayList<>();
        for(int i=0;i<blanks;i++) cells.add(null);
        for(int i=1;i<=count;i++){day.set(Calendar.DAY_OF_MONTH,i);cells.add(MatchListState.dayKey(day.getTimeInMillis(),NbaScheduleRepository.VIETNAM));}
        while(cells.size()%7!=0)cells.add(null);
        return cells;
    }
    public static List<Game> games(List<Game> games, String day, String team, boolean homeOnly) {
        return index(games,team,homeOnly).getOrDefault(day, Collections.emptyList());
    }
    public static Map<String,List<Game>> index(List<Game> games, String team, boolean homeOnly) {
        Map<String,List<Game>> result = new HashMap<>();
        for(Game game:games) {
            if(team!=null&&!team.equals(game.homeTeamId)&&(homeOnly||!team.equals(game.awayTeamId)))continue;
            String key=game.startsAtMillis==0?game.sourceDateET:MatchListState.dayKey(game.startsAtMillis,NbaScheduleRepository.VIETNAM);
            result.computeIfAbsent(key,ignored->new ArrayList<>()).add(game);
        }
        for(List<Game> group:result.values())group.sort(Comparator.comparingLong(g->g.startsAtMillis));return result;
    }
}
