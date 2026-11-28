package com.example.nbatickethub.state;

import com.example.nbatickethub.data.ArenaCatalog;
import com.example.nbatickethub.model.ArenaTheme;

/** UI tokens only. Never used to resolve court art, stands or seat colours. */
public final class UiTheme {
    public static final int BACKGROUND = 0xff0c1218, SURFACE = 0xff162029;
    public static final int RAISED = 0xff1b2530, DIVIDER = 0xff243040;
    public static final int TEXT = 0xfff3f5f7, MUTED = 0xff9aabbd, EMBER = 0xff7fc0cb;
    public final int accent, onAccent, accentText, hero;
    public final String teamId;

    public static final class Settings {
        public final String teamId;
        public final boolean followHome;
        public Settings(String teamId, boolean followHome) {
            this.teamId = teamId; this.followHome = followHome;
        }
    }

    private UiTheme(ArenaTheme team) {
        teamId = team == null ? null : team.teamId;
        int primary = team == null ? EMBER : team.primaryColor;
        int secondary = team == null ? EMBER : team.secondaryColor;
        int candidate = primary;
        if (ArenaTheme.contrast(candidate, SURFACE) < 3 || ArenaTheme.contrast(candidate, RAISED) < 3) candidate = secondary;
        for (int i = 1; i <= 100 && (ArenaTheme.contrast(candidate, SURFACE) < 3
                || ArenaTheme.contrast(candidate, RAISED) < 3); i++) candidate = blend(primary, 0xffffffff, i / 100f);
        accent = candidate;
        onAccent = ArenaTheme.contrast(accent, 0xff000000) >= ArenaTheme.contrast(accent, 0xffffffff)
                ? 0xff000000 : 0xffffffff;
        int ink = accent;
        for (int i = 1; i <= 100 && ArenaTheme.contrast(ink, RAISED) < 4.5; i++) ink = blend(accent, 0xffffffff, i / 100f);
        accentText = ink;
        hero = blend(BACKGROUND, primary, .25f);
    }

    public static UiTheme defaultTheme() { return new UiTheme(null); }
    public static UiTheme resolve(ArenaCatalog catalog, Settings settings, String homeTeamId, boolean booking) {
        String id = booking && settings.followHome ? homeTeamId : settings.teamId;
        if (id != null) for (ArenaTheme team : catalog.themes) if (team.teamId.equals(id)) return new UiTheme(team);
        return new UiTheme(null);
    }

    public static int blend(int first, int second, float amount) {
        int result = 0xff000000;
        for (int shift = 0; shift <= 16; shift += 8) {
            result |= Math.round(((first >> shift) & 255) * (1 - amount) + ((second >> shift) & 255) * amount) << shift;
        }
        return result;
    }
}
