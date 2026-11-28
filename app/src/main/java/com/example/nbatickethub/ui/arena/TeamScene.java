package com.example.nbatickethub.ui.arena;

import android.content.res.Resources;
import android.widget.ImageView;
import com.example.nbatickethub.R;

/** Fixed map decoration, resolved only from the match's homeTeamId. */
public final class TeamScene implements AutoCloseable {
    private final android.content.res.Resources resources;
    private final java.util.concurrent.ExecutorService worker = java.util.concurrent.Executors.newSingleThreadExecutor();
    private final android.os.Handler main = new android.os.Handler(android.os.Looper.getMainLooper());
    private final android.util.LruCache<Integer,android.graphics.Bitmap> cache = new android.util.LruCache<Integer,android.graphics.Bitmap>(12*1024*1024) {
        @Override protected int sizeOf(Integer key, android.graphics.Bitmap image) { return image.getAllocationByteCount(); }
    };
    private java.util.concurrent.Future<?> pending;
    private int generation;
    private boolean closed;
    public TeamScene(android.content.Context context) { resources = context.getApplicationContext().getResources(); }

    public void bind(ImageView image, String homeTeamId, ArenaOpenTrace trace) {
        int token = ++generation;
        if (pending != null) pending.cancel(true);
        image.setImageDrawable(null);
        image.setBackgroundColor(com.example.nbatickethub.state.UiTheme.BACKGROUND);
        int asset = resource(homeTeamId);
        image.setTag(asset);
        trace.sceneReady = false;
        android.graphics.Bitmap cached = cache.get(asset);
        if (asset == 0 || cached != null) {
            if (cached != null) image.setImageBitmap(cached);
            trace.sceneCached = cached != null;
            trace.sceneFinished(0);
            return;
        }
        pending = worker.submit(() -> {
            long started = ArenaOpenTrace.now();
            android.graphics.Bitmap decoded = null;
            try { decoded = android.graphics.BitmapFactory.decodeResource(resources, asset); }
            catch (Resources.NotFoundException ignored) { /* Neutral background remains usable. */ }
            final android.graphics.Bitmap result = decoded;
            double elapsed = ArenaOpenTrace.ms(started);
            main.post(() -> {
                if (closed || token != generation) return;
                if (result != null) { cache.put(asset,result); image.setImageBitmap(result); }
                trace.sceneFinished(elapsed);
            });
        });
    }

    @Override public void close() {
        closed = true; generation++;
        if (pending != null) pending.cancel(true);
        worker.shutdownNow(); main.removeCallbacksAndMessages(null); cache.evictAll();
    }

    private static int resource(String id) {
        if (id == null) return 0;
        switch (id) {
            case "atl": return R.drawable.team_scene_atl;
            case "bkn": return R.drawable.team_scene_bkn;
            case "bos": return R.drawable.team_scene_bos;
            case "cha": return R.drawable.team_scene_cha;
            case "chi": return R.drawable.team_scene_chi;
            case "cle": return R.drawable.team_scene_cle;
            case "dal": return R.drawable.team_scene_dal;
            case "den": return R.drawable.team_scene_den;
            case "det": return R.drawable.team_scene_det;
            case "gsw": return R.drawable.team_scene_gsw;
            case "hou": return R.drawable.team_scene_hou;
            case "ind": return R.drawable.team_scene_ind;
            case "lac": return R.drawable.team_scene_lac;
            case "lal": return R.drawable.team_scene_lal;
            case "mem": return R.drawable.team_scene_mem;
            case "mia": return R.drawable.team_scene_mia;
            case "mil": return R.drawable.team_scene_mil;
            case "min": return R.drawable.team_scene_min;
            case "nop": return R.drawable.team_scene_nop;
            case "nyk": return R.drawable.team_scene_nyk;
            case "okc": return R.drawable.team_scene_okc;
            case "orl": return R.drawable.team_scene_orl;
            case "phi": return R.drawable.team_scene_phi;
            case "phx": return R.drawable.team_scene_phx;
            case "por": return R.drawable.team_scene_por;
            case "sac": return R.drawable.team_scene_sac;
            case "sas": return R.drawable.team_scene_sas;
            case "tor": return R.drawable.team_scene_tor;
            case "uta": return R.drawable.team_scene_uta;
            case "was": return R.drawable.team_scene_was;
            default: return 0;
        }
    }
}
