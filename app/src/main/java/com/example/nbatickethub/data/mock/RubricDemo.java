package com.example.nbatickethub.data.mock;

import com.example.nbatickethub.data.ArenaCatalog;
import com.example.nbatickethub.model.*;

/** Dedicated authored 200-position fixture; never shares inventory with an NBA sample match. */
public final class RubricDemo {
    public static final String MATCH_ID = "rubric-demo-200";
    public static final String ARENA_ID = "demo-arena";

    private RubricDemo() { }

    public static boolean isDemo(Game game) {
        return game != null && MATCH_ID.equals(game.id);
    }

    public static Game game() {
        return new Game(MATCH_ID, "nyk", "bos", ARENA_ID, "200 positions · simulated",
                new DataProvenance(DataProvenance.OriginType.MOCK, "rubric-demo-v1", 20261127,
                        "Authored assessment demo, not an NBA event or real tickets", null, null));
    }

    public static ArenaProfile profile(ArenaCatalog catalog) {
        ArenaProfile reference = catalog.homeArena("nyk");
        return new ArenaProfile(ARENA_ID, "Demo · 200", reference.homeTeam, "mock/arena-small.json",
                reference.identitySource, reference.referenceSource, reference.retrievedOn,
                "Simulated small arena. Source links identify the reused team only; this layout is authored.",
                new ArenaGeometry(new WorldRect(0, 0, 2400, 2400), 1, 1, 2, 400, 212.77f, 0),
                reference.stands, reference.defaultThemeId);
    }
}
