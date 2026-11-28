package com.example.nbatickethub.state;

import com.example.nbatickethub.model.Game;
import java.util.ArrayList;
import java.util.List;

/** Stable priority within an already time-sorted upcoming list, including away games. */
public final class FavoriteGames {
    private FavoriteGames() { }
    public static List<Game> prioritize(List<Game> upcoming, String teamId) {
        List<Game> result = new ArrayList<>(upcoming);
        if (teamId != null) result.sort((first, second) -> Boolean.compare(involves(second, teamId), involves(first, teamId)));
        return result;
    }
    private static boolean involves(Game game, String teamId) {
        return teamId.equals(game.homeTeamId) || teamId.equals(game.awayTeamId);
    }
}
