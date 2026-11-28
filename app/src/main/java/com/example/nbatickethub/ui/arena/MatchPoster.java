package com.example.nbatickethub.ui.arena;

import android.app.Activity;
import android.graphics.*;
import android.graphics.drawable.Drawable;
import android.view.View;
import android.widget.*;
import androidx.core.graphics.ColorUtils;
import com.example.nbatickethub.R;
import com.example.nbatickethub.data.ArenaCatalog;
import com.example.nbatickethub.model.*;
import com.example.nbatickethub.state.MatchListState;
import java.text.NumberFormat;
import java.util.*;

/** One poster binder for home, schedule and detail; price is the loader's inventory minimum. */
public final class MatchPoster {
    private MatchPoster() { }
    public static ArenaTheme team(ArenaCatalog catalog, String id) {
        for (ArenaTheme theme : catalog.themes) if (theme.teamId.equals(id)) return theme;
        throw new IllegalArgumentException("Unknown team " + id);
    }
    public static String price(Activity activity, ArenaPreviewLoader loader, Game game) {
        if (!game.seatMapAvailable || !loader.startingPrices.containsKey(game.id)) return activity.getString(R.string.schedule_no_map);
        NumberFormat format = NumberFormat.getCurrencyInstance(Locale.US);
        format.setCurrency(Currency.getInstance("USD"));
        format.setMinimumFractionDigits(2);
        format.setMaximumFractionDigits(2);
        return activity.getString(R.string.browse_price, format.format(loader.startingPrices.get(game.id) / 100d));
    }
    public static String venue(ArenaCatalog catalog, Game game) {
        return game.venueName != null ? game.venueName : catalog.byId.get(game.arenaId).venueName;
    }
    public static TeamBadgeDrawable badge(Activity activity, ArenaPreviewLoader loader, ArenaTheme team, int dp) {
        return new TeamBadgeDrawable(loader.teamLogo(team), team.teamId.toUpperCase(Locale.ROOT),
                team.primaryColor, Math.round(dp * activity.getResources().getDisplayMetrics().density));
    }
    public static void bind(Activity a, View card, Game game, ArenaCatalog catalog,
                            ArenaPreviewLoader loader, String action, Runnable open) {
        ArenaTheme home = team(catalog, game.homeTeamId), away = team(catalog, game.awayTeamId);
        card.setTag(game.id);
        android.graphics.drawable.GradientDrawable surface = new android.graphics.drawable.GradientDrawable();
        surface.setColor(a.getColor(R.color.pdf_card));
        surface.setStroke(Math.max(1, Math.round(a.getResources().getDisplayMetrics().density)), a.getColor(R.color.pdf_card_line));
        surface.setCornerRadius(24 * a.getResources().getDisplayMetrics().density);
        card.setBackground(surface);
        ((ImageView) card.findViewById(R.id.match_away_logo)).setImageDrawable(badge(a, loader, away, 44));
        ((ImageView) card.findViewById(R.id.match_home_logo)).setImageDrawable(badge(a, loader, home, 44));
        card.findViewById(R.id.match_away_logo).setContentDescription(away.name);
        card.findViewById(R.id.match_home_logo).setContentDescription(home.name);
        ((TextView) card.findViewById(R.id.match_away_name)).setText(away.name);
        ((TextView) card.findViewById(R.id.match_home_name)).setText(home.name);
        for (int id : new int[]{R.id.match_home_name, R.id.match_away_name}) {
            ((TextView) card.findViewById(id)).setTypeface(Typeface.create("sans-serif", Typeface.BOLD));
        }
        ((TextView) card.findViewById(R.id.match_start_time)).setText(game.startsAtMillis == 0 ? a.getString(R.string.schedule_tbd) : MatchListState.display(game.startsAtMillis,
                "EEE, M/d, h:mm a", com.example.nbatickethub.data.NbaScheduleRepository.VIETNAM));
        ((TextView) card.findViewById(R.id.match_venue)).setText(venue(catalog, game));
        ((TextView) card.findViewById(R.id.match_from_price)).setText(price(a, loader, game).replace(a.getString(R.string.pdf_from) + " ", ""));
        Button button = card.findViewById(R.id.open_match);
        button.setVisibility(action == null ? View.GONE : View.VISIBLE);
        button.setText(action);
        button.setEnabled(game.seatMapAvailable && game.startsAtMillis > System.currentTimeMillis());
        if (!game.seatMapAvailable) button.setText(R.string.schedule_no_map);
        button.setAllCaps(false);
        com.example.nbatickethub.state.UiTheme palette = com.example.nbatickethub.state.UiTheme.resolve(catalog, new com.example.nbatickethub.data.ThemePreferences(a).read(), game.homeTeamId, true);
        button.setTextColor(palette.onAccent);
        button.setBackgroundTintList(android.content.res.ColorStateList.valueOf(palette.accent));
        button.setBackground(UiShapes.rounded(a, palette.accent, 16, 0));
        button.setOnClickListener(v -> open.run());
    }
    private static final class PosterBackground extends Drawable {
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final int away, home;
        PosterBackground(int away, int home) {
            this.away = ColorUtils.blendARGB(away, Color.BLACK, .36f);
            this.home = ColorUtils.blendARGB(home, Color.BLACK, .36f);
        }
        @Override public void draw(Canvas canvas) {
            Rect b = getBounds(); float w = b.width(), h = b.height();
            paint.setStyle(Paint.Style.FILL); paint.setColor(away); canvas.drawRect(b.left, b.top, b.left + w / 2, b.bottom, paint);
            paint.setColor(home); canvas.drawRect(b.left + w / 2, b.top, b.right, b.bottom, paint);
            paint.setColor(0x16ffffff); paint.setStyle(Paint.Style.STROKE); paint.setStrokeWidth(2);
            canvas.drawRect(w * .07f, h * .10f, w * .93f, h * .90f, paint);
            canvas.drawLine(w / 2, h * .10f, w / 2, h * .90f, paint);
            canvas.drawCircle(w / 2, h / 2, w * .19f, paint);
        }
        @Override public void setAlpha(int alpha) { }
        @Override public void setColorFilter(ColorFilter filter) { paint.setColorFilter(filter); }
        @Override public int getOpacity() { return PixelFormat.OPAQUE; }
    }
}
