package com.example.nbatickethub.model;

/** Immutable Game data. */
public final class Game {
    public final String id;
    public final String homeTeamId;
    public final String awayTeamId;
    public final String arenaId;
    public final String displayTime;
    public final long startsAtMillis;
    public final DataProvenance provenance;
    public final String venueName;
    public final boolean seatMapAvailable;
    public final String sourceDateET;

    public Game(String id, String homeTeamId, String awayTeamId, String arenaId, String displayTime, DataProvenance provenance) {
        this(id, homeTeamId, awayTeamId, arenaId, displayTime, provenance, 0);
    }

    public Game(String id, String homeTeamId, String awayTeamId, String arenaId, String displayTime,
                DataProvenance provenance, long startsAtMillis) {
        this(id, homeTeamId, awayTeamId, arenaId, displayTime, provenance, startsAtMillis, null, true, null);
    }

    public Game(String id, String homeTeamId, String awayTeamId, String arenaId, String displayTime,
                DataProvenance provenance, long startsAtMillis, String venueName, boolean seatMapAvailable, String sourceDateET) {
        this.venueName = venueName;
        this.seatMapAvailable = seatMapAvailable;
        this.sourceDateET = sourceDateET;
        this.startsAtMillis = startsAtMillis;
        this.id = ModelChecks.id(id);
        this.homeTeamId = ModelChecks.id(homeTeamId);
        this.awayTeamId = ModelChecks.id(awayTeamId);
        this.arenaId = ModelChecks.id(arenaId);
        this.displayTime = ModelChecks.text(displayTime, "displayTime");
        this.provenance = java.util.Objects.requireNonNull(provenance, "provenance");
        if (homeTeamId.equals(awayTeamId)) { throw new IllegalArgumentException("Teams must differ"); }
    }
}

