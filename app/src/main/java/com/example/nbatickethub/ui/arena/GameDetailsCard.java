package com.example.nbatickethub.ui.arena;

import android.app.Activity;
import android.view.Gravity;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import com.example.nbatickethub.R;
import com.example.nbatickethub.data.ArenaCatalog;
import com.example.nbatickethub.data.ThemePreferences;
import com.example.nbatickethub.model.ArenaTheme;
import com.example.nbatickethub.model.Game;
import com.example.nbatickethub.state.UiTheme;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

/** Presentation of the selected game. Does not change booking, inventory or map state. */
final class GameDetailsCard {
    private final Activity activity;
    private final ArenaPreviewLoader loader;
    private final UiTheme palette;

    private GameDetailsCard(Activity activity, ArenaPreviewLoader loader, UiTheme palette) {
        this.activity = activity;
        this.loader = loader;
        this.palette = palette;
    }

    static void bind(Activity activity, ArenaCatalog catalog, ArenaPreviewLoader loader, Game game) {
        UiTheme palette = UiTheme.resolve(catalog, new ThemePreferences(activity).read(), game.homeTeamId, true);
        GameDetailsCard binder = new GameDetailsCard(activity, loader, palette);
        binder.render(catalog, game);
    }

    private void render(ArenaCatalog catalog, Game game) {
        ArenaTheme away = MatchPoster.team(catalog, game.awayTeamId), home = MatchPoster.team(catalog, game.homeTeamId);
        String matchup = activity.getString(R.string.ui_matchup, TeamDirectory.nickname(away.teamId, away.name), TeamDirectory.nickname(home.teamId, home.name));
        ((TextView) activity.findViewById(R.id.detail_matchup)).setText(matchup);
        LinearLayout holder = activity.findViewById(R.id.detail_poster);
        holder.removeAllViews();
        LinearLayout card = column(); card.setPadding(dp(20), dp(20), dp(20), dp(20));
        UiShapes.card(card, activity.getColor(R.color.pdf_card), 24, activity.getColor(R.color.pdf_card_line));
        holder.addView(card, new LinearLayout.LayoutParams(-1, -2));
        LinearLayout top = new LinearLayout(activity); top.setGravity(Gravity.CENTER_VERTICAL);
        top.addView(text(date(game, "EEE M/d"), 12, UiTheme.MUTED, false), new LinearLayout.LayoutParams(0, -2, 1));
        long minutes = Math.max(0, (game.startsAtMillis - System.currentTimeMillis() + 59999) / 60000);
        String starts = game.startsAtMillis == 0 ? activity.getString(R.string.schedule_tbd) : minutes == 0 ? activity.getString(R.string.detail_started)
                : minutes >= 1440 ? activity.getString(R.string.detail_starts_days, minutes / 1440, minutes % 1440 / 60)
                : activity.getString(R.string.detail_starts_hours, minutes / 60, minutes % 60);
        TextView countdown = text(starts, 11, palette.accentText, true);
        countdown.setPadding(dp(8), dp(4), dp(8), dp(4));
        UiShapes.card(countdown, activity.getColor(R.color.pdf_inset), 99, activity.getColor(R.color.pdf_line3));
        top.addView(countdown); card.addView(top);
        LinearLayout teams = new LinearLayout(activity); teams.setGravity(Gravity.CENTER_VERTICAL); teams.setPadding(0, dp(20), 0, dp(18));
        team(teams, away);
        TextView vs = text(activity.getString(R.string.ticket_versus), 10, UiTheme.MUTED, false); vs.setPadding(dp(10), dp(3), dp(10), dp(3));
        UiShapes.card(vs, activity.getColor(R.color.pdf_card), 99, activity.getColor(R.color.pdf_line3)); teams.addView(vs);
        team(teams, home); card.addView(teams);
        View divider = new View(activity); divider.setBackgroundColor(UiTheme.DIVIDER); card.addView(divider, new LinearLayout.LayoutParams(-1, dp(1)));
        fact(card, R.drawable.ic_calendar, R.string.detail_date, date(game, "EEEE, MM/dd/yy"));
        fact(card, R.drawable.ic_detail_clock, R.string.detail_time, date(game, "h:mm a z"));
        fact(card, R.drawable.ic_detail_pin, R.string.detail_venue, MatchPoster.venue(catalog, game));
        LinearLayout guide = column(); guide.setPadding(dp(16), dp(28), dp(16), 0); holder.addView(guide);
        TextView title = text(activity.getString(R.string.detail_how), 16, UiTheme.TEXT, true); guide.addView(title);
        step(guide, "\u2713", R.string.detail_step_game, activity.getString(R.string.detail_here, matchup), 0);
        step(guide, "2", R.string.detail_step_seats, activity.getString(R.string.detail_pick_hint), 1);
        step(guide, "3", R.string.detail_step_confirm, activity.getString(R.string.detail_confirm_hint), 2);
        TextView demo = text(activity.getString(R.string.detail_demo), 11, UiTheme.MUTED, false); demo.setPadding(0, dp(24), 0, 0); guide.addView(demo);
    }

    private void team(LinearLayout pair, ArenaTheme team) {
        LinearLayout side = column(); side.setGravity(Gravity.CENTER);
        ImageView logo = new ImageView(activity); logo.setImageDrawable(MatchPoster.badge(activity, loader, team, 72)); logo.setContentDescription(team.name);
        side.addView(logo, new LinearLayout.LayoutParams(dp(72), dp(72)));
        TextView name = text(team.name, 14, UiTheme.TEXT, true); name.setGravity(Gravity.CENTER); name.setPadding(dp(4), dp(10), dp(4), 0); side.addView(name);
        pair.addView(side, new LinearLayout.LayoutParams(0, -2, 1));
    }

    private void fact(LinearLayout parent, int icon, int label, String value) {
        LinearLayout row = new LinearLayout(activity); row.setGravity(Gravity.CENTER_VERTICAL); row.setPadding(0, dp(12), 0, 0);
        ImageView mark = new ImageView(activity); mark.setImageResource(icon); mark.setColorFilter(UiTheme.MUTED); row.addView(mark, new LinearLayout.LayoutParams(dp(16), dp(16)));
        TextView name = text(activity.getString(label), 12, UiTheme.MUTED, false); name.setPadding(dp(10), 0, 0, 0); row.addView(name, new LinearLayout.LayoutParams(dp(66), -2));
        row.addView(text(value, 12, UiTheme.TEXT, true), new LinearLayout.LayoutParams(0, -2, 1)); parent.addView(row);
    }

    private void step(LinearLayout parent, String number, int title, String hint, int state) {
        LinearLayout row = new LinearLayout(activity); row.setGravity(Gravity.TOP); row.setPadding(0, dp(18), 0, 0);
        int fill = state == 0 ? activity.getColor(R.color.pdf_teal_bg) : state == 1 ? palette.accent : activity.getColor(R.color.pdf_inset);
        int ink = state == 1 ? palette.onAccent : state == 0 ? 0xff9fd8e0 : UiTheme.MUTED;
        TextView badge = text(number, 12, ink, true); badge.setGravity(Gravity.CENTER);
        UiShapes.card(badge, fill, 99, state == 0 ? activity.getColor(R.color.pdf_teal_line) : state == 1 ? palette.accent : activity.getColor(R.color.pdf_line3));
        row.addView(badge, new LinearLayout.LayoutParams(dp(28), dp(28)));
        LinearLayout copy = column(); copy.setPadding(dp(14), 0, 0, 0);
        copy.addView(text(activity.getString(title), 14, UiTheme.TEXT, true));
        TextView body = text(hint, 12, UiTheme.MUTED, false); body.setPadding(0, dp(3), 0, 0); copy.addView(body);
        row.addView(copy, new LinearLayout.LayoutParams(0, -2, 1)); parent.addView(row);
    }

    private TextView text(String value, int size, int color, boolean bold) {
        TextView view = new TextView(activity); view.setText(value); view.setTextSize(size); view.setTextColor(color);
        view.setTypeface(null, bold ? android.graphics.Typeface.BOLD : android.graphics.Typeface.NORMAL); return view;
    }
    private LinearLayout column() { LinearLayout view = new LinearLayout(activity); view.setOrientation(LinearLayout.VERTICAL); return view; }
    private String date(Game game, String pattern) { if (game.startsAtMillis == 0) return activity.getString(R.string.schedule_tbd); SimpleDateFormat format = new SimpleDateFormat(pattern, Locale.US); format.setTimeZone(com.example.nbatickethub.data.NbaScheduleRepository.VIETNAM); return format.format(new Date(game.startsAtMillis)); }
    private int dp(int value) { return Math.round(value * activity.getResources().getDisplayMetrics().density); }
}
