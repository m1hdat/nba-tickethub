package com.example.nbatickethub.ui.arena;

import com.example.nbatickethub.model.ArenaTheme;
import java.util.List;
import java.util.Locale;

/** Resolve saved ticket identity without requiring its game to remain in the current schedule. */
public final class TicketTeams {
    private TicketTeams() { }
    public static ArenaTheme find(List<ArenaTheme> teams, String capturedId, String matchup, boolean away) {
        for (ArenaTheme team : teams) if (team.teamId.equals(capturedId)) return team;
        String[] sides = matchup == null ? new String[0] : matchup.split("(?i)\\s*(?:@|\\bvs\\.?\\b)\\s*", 2);
        if (sides.length != 2) return null;
        String token = normalize(sides[away ? 0 : 1]);
        if (token.isEmpty()) return null;
        ArenaTheme found = null;
        for (ArenaTheme team : teams) {
            if (token.equals(normalize(team.teamId)) || token.equals(normalize(team.name))
                    || token.equals(normalize(TeamDirectory.nickname(team.teamId, team.name)))) {
                if (found != null) return null;
                found = team;
            }
        }
        return found;
    }
    private static String normalize(String value) { return value.toLowerCase(Locale.ROOT).replaceAll("[^a-z0-9]", ""); }
}
