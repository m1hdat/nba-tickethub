package com.example.nbatickethub.state;

import com.example.nbatickethub.model.*;
import java.util.*;
import org.junit.Test;
import static org.junit.Assert.*;

public class FavoriteGamesTest {
    private Game game(String id, String home, String away, long time) {
        return new Game(id, home, away, "arena", "Fixture",
                new DataProvenance(DataProvenance.OriginType.MOCK, "test", 1, "Test fixture", null, null), time);
    }
    @Test public void favoriteHomeAndAwayGamesLeadWithoutChangingChronologyOrInput() {
        List<Game> source = Arrays.asList(game("first", "nyk", "bos", 10),
                game("away", "gsw", "lal", 20), game("home", "lal", "bos", 30), game("last", "bos", "gsw", 40));
        List<Game> result = FavoriteGames.prioritize(source, "lal");
        assertEquals(Arrays.asList("away", "home", "first", "last"), ids(result));
        assertEquals(Arrays.asList("first", "away", "home", "last"), ids(source));
        assertEquals(ids(source), ids(FavoriteGames.prioritize(source, null)));
        assertEquals(ids(source), ids(FavoriteGames.prioritize(source, "mia")));
    }
    @Test public void favoriteDoesNotBringStartedGamesBackIntoHome() {
        MatchListState state = new MatchListState(); state.range = MatchListState.Range.ALL_UPCOMING;
        List<Game> filtered = state.filter(Arrays.asList(game("past", "lal", "bos", 99),
                game("next", "nyk", "bos", 101), game("favorite", "lal", "bos", 102)), 100, TimeZone.getTimeZone("UTC"));
        assertEquals(Arrays.asList("favorite", "next"), ids(FavoriteGames.prioritize(filtered, "lal")));
    }
    private List<String> ids(List<Game> games) {
        List<String> ids = new ArrayList<>(); for (Game game : games) ids.add(game.id); return ids;
    }
}
