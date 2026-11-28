package com.example.nbatickethub.ui.arena;

import android.os.SystemClock;
import org.json.JSONObject;

/** Monotonic request timing; first draw also establishes the View's hit-test snapshot. */
public final class ArenaOpenTrace {
    public static volatile ArenaOpenTrace latest;
    public final String matchId;
    public final long started = SystemClock.elapsedRealtimeNanos();
    public volatile double readMs, inventoryMs, geometryMs, pathsMs, sceneMs, publishMs, drawMs;
    public volatile boolean geometryCached, sceneCached;
    public volatile long firstFrame;
    public volatile boolean sceneReady = true;
    public volatile double sceneReadyMs;
    private boolean reported;
    public volatile int seats;
    public ArenaOpenTrace(String matchId) { this.matchId = matchId; latest = this; }
    public static long now() { return SystemClock.elapsedRealtimeNanos(); }
    public static double ms(long from) { return (now() - from) / 1_000_000d; }
    public void frame(long drawNanos, int count) {
        if (firstFrame != 0) return;
        drawMs = drawNanos / 1_000_000d;
        seats = count;
        firstFrame = now();
        report();
    }
    public void sceneFinished(double decodeMs) {
        sceneMs = decodeMs; sceneReadyMs = ms(started); sceneReady = true; report();
    }
    private void report() {
        if (!reported && firstFrame != 0 && sceneReady) {
            reported = true; android.util.Log.i("ArenaOpen", json().toString());
        }
    }
    public JSONObject json() {
        JSONObject value = new JSONObject();
        try {
            value.put("matchId", matchId).put("seats", seats)
                    .put("readMs", readMs).put("inventoryMs", inventoryMs).put("geometryMs", geometryMs)
                    .put("pathsMs", pathsMs).put("sceneMs", sceneMs).put("publishMs", publishMs)
                    .put("drawMs", drawMs).put("totalMs", (firstFrame - started) / 1_000_000d)
                    .put("geometryCached", geometryCached).put("sceneCached", sceneCached);
            value.put("sceneReadyMs", sceneReadyMs);
        } catch (org.json.JSONException error) { throw new IllegalStateException(error); }
        return value;
    }
}
