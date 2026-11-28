package com.example.nbatickethub.data;

import com.example.nbatickethub.model.Game;
import com.example.nbatickethub.state.*;
import org.junit.Test;
import java.nio.file.*;
import java.util.*;
import static org.junit.Assert.*;

public class NbaScheduleTest {
    private AssetSource assets() { Path root=Files.isDirectory(Path.of("src/main/assets"))?Path.of("src/main/assets"):Path.of("app/src/main/assets");return name->Files.newInputStream(root.resolve(name)); }
    private List<Game> games() throws Exception {AssetSource assets=assets();return NbaScheduleRepository.read(assets,new ArenaCatalogReader().load(assets));}
    @Test public void uniqueStableIdsAndThirtyTeamsEightyPublishedGamesEach() throws Exception {
        List<Game> games=games(),again=games();assertEquals(1200,games.size());Set<String> ids=new HashSet<>();Map<String,Integer> counts=new HashMap<>();
        for(int i=0;i<games.size();i++){Game g=games.get(i);assertTrue(ids.add(g.id));assertEquals(g.id,again.get(i).id);counts.merge(g.homeTeamId,1,Integer::sum);counts.merge(g.awayTeamId,1,Integer::sum);}
        assertEquals(30,counts.size());for(int count:counts.values())assertEquals(80,count);
    }
    @Test public void etEveningBecomesNextVietnamDayAndDstChangesCorrectly() throws Exception {
        List<Game> games=games();Game opener=games.stream().filter(g->g.id.equals("nba-2026-27-0002")).findFirst().get();
        assertEquals("nyk",opener.homeTeamId);assertEquals("phi",opener.awayTeamId);
        assertEquals("2026-10-20 23:00",MatchListState.display(opener.startsAtMillis,"yyyy-MM-dd HH:mm",TimeZone.getTimeZone("UTC")));
        assertEquals("2026-10-21 06:00",MatchListState.display(opener.startsAtMillis,"yyyy-MM-dd HH:mm",NbaScheduleRepository.VIETNAM));
        Game atl=games.stream().filter(g->g.id.equals("nba-2026-27-0068")).findFirst().get();
        assertEquals("2026-11-28 08:00",MatchListState.display(atl.startsAtMillis,"yyyy-MM-dd HH:mm",NbaScheduleRepository.VIETNAM));
    }
    @Test public void specialSitesAreVisibleButNeverBookWrongArena() throws Exception {
        List<Game> games=games();assertEquals(6,games.stream().filter(g->!g.seatMapAvailable).count());
        Game mexico=games.stream().filter(g->g.id.equals("nba-2026-27-0189")).findFirst().get();
        assertEquals("ind",mexico.homeTeamId);assertEquals("den",mexico.awayTeamId);assertTrue(mexico.venueName.contains("Mexico"));assertFalse(mexico.seatMapAvailable);
    }
    @Test public void monthGridAndTeamAwayHomeAndEmptyDayAreConsistent() throws Exception {
        assertEquals(35,MonthCalendar.days("2026-11").size());assertEquals("2026-11-01",MonthCalendar.days("2026-11").get(0));
        List<Game> games=games();List<Game> atl=MonthCalendar.games(games,"2026-11-28","atl",false);
        assertEquals(1,atl.size());assertEquals("bos",atl.get(0).homeTeamId);assertTrue(MonthCalendar.games(games,"2026-11-28","atl",true).isEmpty());
        assertTrue(MonthCalendar.games(games,"2026-08-01",null,false).isEmpty());
    }
    @Test public void inventoryUsesStableRealMatchIdsWithoutMutatingStoredSnapshotIds() throws Exception {
        AssetSource assets=assets();ArenaCatalog catalog=new ArenaCatalogReader().load(assets);List<Game> games=NbaScheduleRepository.read(assets,catalog);
        Game one=games.stream().filter(g->g.homeTeamId.equals("nyk")&&g.seatMapAvailable).findFirst().get();
        Game two=games.stream().filter(g->g.homeTeamId.equals("nyk")&&g.seatMapAvailable&&!g.id.equals(one.id)).findFirst().get();
        assertNotEquals(one.id,two.id);assertEquals("rubric-demo-200",com.example.nbatickethub.data.mock.RubricDemo.game().id);
        assertTrue(com.example.nbatickethub.data.mock.MockMatchSchedule.startingPrices(catalog,assets,games).containsKey(one.id));
    }
    @Test public void selectedHistoricalSnapshotAndTbdNeverInventVietnamTime() throws Exception {
        AssetSource source=assets();ArenaCatalog catalog=new ArenaCatalogReader().load(source);
        byte[] bytes;try(java.io.InputStream input=source.open(NbaScheduleRepository.ASSET)){bytes=input.readAllBytes();}
        String text=new String(bytes,java.nio.charset.StandardCharsets.UTF_8).replaceFirst("\"startsAtUtc\"\\s*:\\s*\"[^\"]+\"","\"startsAtUtc\": null");
        AssetSource tbd=name->name.equals(NbaScheduleRepository.ASSET)?new java.io.ByteArrayInputStream(text.getBytes(java.nio.charset.StandardCharsets.UTF_8)):source.open(name);
        List<Game> games=NbaScheduleRepository.read(tbd,catalog);Game first=games.get(0);assertEquals(0,first.startsAtMillis);assertEquals("TBD (ET)",first.displayTime);
        MatchListState filter=new MatchListState();filter.selectDay(first.sourceDateET);assertTrue(filter.filter(games,System.currentTimeMillis(),NbaScheduleRepository.VIETNAM).contains(first));
        Game historical=games.get(1);filter.selectDay(MatchListState.dayKey(historical.startsAtMillis,NbaScheduleRepository.VIETNAM));
        assertTrue(filter.filter(games,historical.startsAtMillis+365L*86400000,NbaScheduleRepository.VIETNAM).contains(historical));
    }
}
