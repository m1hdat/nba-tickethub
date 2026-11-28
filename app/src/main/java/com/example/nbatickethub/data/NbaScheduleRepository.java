package com.example.nbatickethub.data;

import com.example.nbatickethub.data.json.StrictJson;
import com.example.nbatickethub.model.*;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.*;

/** Published offline PDF snapshot. Prices/seat availability remain separate mock data. */
public final class NbaScheduleRepository {
    public static final String ASSET = "schedules/nba-2026-27.json";
    public static final TimeZone VIETNAM = TimeZone.getTimeZone("Asia/Ho_Chi_Minh");
    /** Instrumentation-only dependency seam; production never sets this. */
    public static volatile java.util.function.Function<ArenaCatalog, List<Game>> fixtureForTests;
    private NbaScheduleRepository() { }

    @SuppressWarnings("unchecked")
    public static List<Game> read(AssetSource assets, ArenaCatalog catalog) throws IOException {
        if (fixtureForTests != null) return fixtureForTests.apply(catalog);
        try (Reader reader = new InputStreamReader(assets.open(ASSET), StandardCharsets.UTF_8)) {
            Map<String,Object> root = (Map<String,Object>) StrictJson.read(reader);
            DataProvenance provenance = new DataProvenance(DataProvenance.OriginType.DOCUMENT_SNAPSHOT,
                    "nba-pdf-2026-08-13", 0, "Published NBA schedule snapshot; tickets and seat maps are simulated",
                    "asset:" + ASSET, (String) root.get("importedAt"));
            List<Game> result = new ArrayList<>(); Set<String> unique = new HashSet<>();
            for (Object item : (List<?>) root.get("games")) {
                Map<String,Object> row = (Map<String,Object>) item;
                String id = (String) row.get("id"), home = (String) row.get("homeTeamId"), away = (String) row.get("awayTeamId");
                if (!unique.add(id) || !catalog.byHomeTeamId.containsKey(home) || !catalog.byHomeTeamId.containsKey(away)) throw new IOException("Invalid schedule identity " + id);
                String utc = (String) row.get("startsAtUtc"); long start = 0;
                if (utc != null) {
                    java.text.SimpleDateFormat format = new java.text.SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss'Z'", Locale.ROOT);
                    format.setTimeZone(TimeZone.getTimeZone("UTC")); format.setLenient(false);
                    try { start = format.parse(utc).getTime(); } catch (java.text.ParseException error) { throw new IOException(error); }
                }
                result.add(new Game(id, home, away, (String) row.get("arenaId"), start == 0 ? "TBD (ET)" :
                        com.example.nbatickethub.state.MatchListState.display(start, "dd/MM/yyyy · HH:mm (z)", VIETNAM),
                        provenance, start, (String) row.get("venue"), Boolean.TRUE.equals(row.get("seatMapAvailable")), (String) row.get("dateET")));
            }
            return Collections.unmodifiableList(result);
        }
    }
}
