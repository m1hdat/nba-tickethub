package com.example.nbatickethub.ui.arena;

import android.app.Activity;
import android.graphics.Typeface;
import android.view.*;
import android.widget.*;
import androidx.core.graphics.ColorUtils;
import com.example.nbatickethub.R;
import com.example.nbatickethub.data.ArenaCatalog;
import com.example.nbatickethub.model.*;
import com.example.nbatickethub.state.*;
import java.util.*;
import java.util.function.Consumer;
import static com.example.nbatickethub.state.BrowseNavigation.Page.*;

/** Owns browse Views only; the Phase 4 Canvas/selection pipeline remains independent. */
public final class BrowseController {
    private final Activity activity;
    private final ArenaSelectionViewModel model;
    private final ArenaCatalog catalog;
    private final ArenaPreviewLoader loader;
    private final List<Game> games;
    private final Consumer<Game> seats;
    private final Runnable beforeNavigate, refreshCalendar;
    private BrowseNavigation.Page lastPage;

    private Runnable uiChanged = () -> { };
    private Consumer<String> themeAction = id -> { };
    public void setUiActions(Runnable refresh, Consumer<String> action) { uiChanged = refresh; themeAction = action; }
    private Runnable ticketsAction = () -> { };
    public void setTicketsAction(Runnable action) { ticketsAction = action; }

    public BrowseController(Activity activity, ArenaSelectionViewModel model, ArenaCatalog catalog,
                            ArenaPreviewLoader loader, List<Game> games, Consumer<Game> seats,
                            Runnable beforeNavigate, Runnable refreshCalendar) {
        this.activity = activity; this.model = model; this.catalog = catalog; this.loader = loader;
        this.games = games; this.seats = seats; this.beforeNavigate = beforeNavigate;
        this.refreshCalendar = refreshCalendar;
        activity.findViewById(R.id.nav_home).setOnClickListener(v -> tab(HOME));
        activity.findViewById(R.id.nav_schedule).setOnClickListener(v -> tab(SCHEDULE));
        activity.findViewById(R.id.nav_teams).setOnClickListener(v -> tab(TEAMS));
        activity.findViewById(R.id.nav_tickets).setOnClickListener(v -> tab(TICKETS));
        activity.findViewById(R.id.browse_all_matches).setOnClickListener(v -> tab(SCHEDULE));
        activity.findViewById(R.id.detail_back).setOnClickListener(v -> back());
        activity.findViewById(R.id.detail_choose_seats).setOnClickListener(v -> {
            Game game = game(model.navigation.detailMatchId);
            if (game != null && game.startsAtMillis > System.currentTimeMillis()) { capture(); seats.accept(game); }
        });
        activity.findViewById(R.id.teams_east).setOnClickListener(v -> { model.teamsEastern = true; populateTeams(R.id.browse_team_grid); uiChanged.run(); });
        activity.findViewById(R.id.teams_west).setOnClickListener(v -> { model.teamsEastern = false; populateTeams(R.id.browse_team_grid); uiChanged.run(); });
        populateTeams(R.id.browse_team_grid);

        render();
    }
    public void capture() {
        BrowseNavigation n = model.navigation;
        if (n.page == HOME) n.homeScroll = ((ScrollView) activity.findViewById(R.id.browse_home)).getScrollY();
        if (n.page == TEAMS) n.teamsScroll = ((ScrollView) activity.findViewById(R.id.browse_teams)).getScrollY();
        if (n.page == DETAIL) n.detailScroll = ((ScrollView) activity.findViewById(R.id.detail_scroll)).getScrollY();
        if (n.page == SCHEDULE) model.matchListScroll = ((ScrollView) activity.findViewById(R.id.game_picker)).getScrollY();
        beforeNavigate.run();
    }
    public void tab(BrowseNavigation.Page page) { capture(); model.navigation.tab(page); render(); }
    public void detail(Game game) { capture(); model.navigation.detail(game.id); render(); }
    public boolean back() { capture(); if (!model.navigation.back()) return false; render(); return true; }

    public void render() {
        BrowseNavigation n = model.navigation;
        model.choosingGame = n.page != ARENA;
        visible(R.id.browse_shell, n.page != ARENA);
        visible(R.id.arena_screen, n.page == ARENA);
        visible(R.id.browse_home, n.page == HOME);
        visible(R.id.browse_header, n.page == HOME);
        visible(R.id.game_picker, n.page == SCHEDULE);
        visible(R.id.browse_teams, n.page == TEAMS);
        visible(R.id.my_tickets, n.page == TICKETS);
        if (n.page == TICKETS) ticketsAction.run();
        visible(R.id.browse_detail, n.page == DETAIL);
        visible(R.id.browse_nav, n.page != DETAIL);
        int[] ids = {R.id.nav_home, R.id.nav_schedule, R.id.nav_teams, R.id.nav_tickets};
        BrowseNavigation.Page[] pages = {HOME, SCHEDULE, TEAMS, TICKETS};
        for (int i = 0; i < ids.length; i++) {
            Button button = activity.findViewById(ids[i]); button.setSelected(n.page == pages[i]);
            button.setTextColor(activity.getColor(n.page == pages[i] ? R.color.browse_accent : R.color.browse_muted));
        }
        if (n.page == HOME) { renderHome(); restore(R.id.browse_home, n.homeScroll); }
        if (n.page == TEAMS) restore(R.id.browse_teams, n.teamsScroll);
        if (n.page == SCHEDULE) { refreshCalendar.run(); restore(R.id.game_picker, model.matchListScroll); }
        if (n.page == DETAIL) { renderDetail(game(n.detailMatchId)); restore(R.id.detail_scroll, n.detailScroll); }
        if (lastPage != null && lastPage != n.page && n.page != ARENA) {
            int active = n.page == HOME ? R.id.browse_home : n.page == TEAMS ? R.id.browse_teams
                    : n.page == DETAIL ? R.id.browse_detail : n.page == TICKETS ? R.id.my_tickets : R.id.game_picker;
            View page = activity.findViewById(active);
            page.animate().cancel(); page.setAlpha(0f); page.animate().alpha(1f).setDuration(140).start();
        }
        lastPage = n.page;
        uiChanged.run();
    }
    private void renderHome() {
        List<Game> upcoming;
        // Account favorite has priority; calendar filters remain independent.
        MatchListState all = new MatchListState(); all.range = MatchListState.Range.ALL_UPCOMING;
        upcoming = all.filter(games, System.currentTimeMillis(), com.example.nbatickethub.data.NbaScheduleRepository.VIETNAM);
        upcoming = FavoriteGames.prioritize(upcoming,
                new com.example.nbatickethub.data.ThemePreferences(activity).favoriteTeamId());
        LinearLayout feature = activity.findViewById(R.id.featured_match), list = activity.findViewById(R.id.upcoming_matches);
        feature.removeAllViews(); list.removeAllViews();
        for (int i = 0; i < Math.min(4, upcoming.size()); i++) {
            Game game = upcoming.get(i);
            View card = i == 0 ? poster(game, i == 0 ? activity.getString(R.string.browse_choose_seats) : activity.getString(R.string.browse_view_detail),
                    i == 0 ? () -> { capture(); seats.accept(game); } : () -> detail(game)) : compactPoster(game);
            if (i == 0) {
                card.findViewById(R.id.match_feature_header).setVisibility(View.VISIBLE);
                card.setMinimumHeight(dp(330)); card.setPadding(dp(20),dp(24),dp(20),dp(22));
                ((LinearLayout.LayoutParams)card.getLayoutParams()).bottomMargin=0;
            }
            card.setOnClickListener(v -> detail(game));
            (i == 0 ? feature : list).addView(card);
        }
        if (upcoming.isEmpty()) {
            TextView empty = new TextView(activity); empty.setText(R.string.no_matching_games); empty.setTextColor(activity.getColor(R.color.browse_text)); feature.addView(empty);
        }
    }
    private View compactPoster(Game game) {
        LinearLayout row = new LinearLayout(activity); row.setGravity(Gravity.CENTER_VERTICAL); row.setPadding(dp(16), dp(14), dp(16), dp(14));
        UiShapes.card(row, UiTheme.SURFACE, 20, UiTheme.DIVIDER);
        row.setMinimumHeight(dp(76));
        ArenaTheme home = MatchPoster.team(catalog, game.homeTeamId), away = MatchPoster.team(catalog, game.awayTeamId);
        FrameLayout logos = new FrameLayout(activity);
        for (int i = 0; i < 2; i++) {
            ArenaTheme team = i == 0 ? away : home;
            ImageView logo = new ImageView(activity); logo.setImageDrawable(MatchPoster.badge(activity, loader, team, 40)); logo.setContentDescription(team.name);
            FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(dp(40), dp(40)); lp.leftMargin = dp(i * 26); logos.addView(logo, lp);
        }
        row.addView(logos, new LinearLayout.LayoutParams(dp(66), dp(40)));
        LinearLayout copy = new LinearLayout(activity); copy.setOrientation(LinearLayout.VERTICAL); copy.setPadding(dp(12), 0, dp(8), 0);
        TextView title = new TextView(activity); title.setText(activity.getString(R.string.ui_matchup, TeamDirectory.nickname(away.teamId, away.name), TeamDirectory.nickname(home.teamId, home.name))); title.setTextSize(14); title.setTextColor(UiTheme.TEXT); title.setTypeface(null, Typeface.BOLD); copy.addView(title);
        TextView meta = new TextView(activity); meta.setText(MatchListState.display(game.startsAtMillis, "EEE, M/d, h:mm a", com.example.nbatickethub.data.NbaScheduleRepository.VIETNAM) + " / " + MatchPoster.venue(catalog, game)); meta.setTextSize(12); meta.setTextColor(UiTheme.MUTED); meta.setMaxLines(2); meta.setPadding(0,dp(5),0,0); meta.setLineSpacing(0,1.3f); copy.addView(meta);
        row.addView(copy, new LinearLayout.LayoutParams(0, -2, 1));
        LinearLayout priceBlock = new LinearLayout(activity); priceBlock.setOrientation(LinearLayout.VERTICAL); priceBlock.setGravity(Gravity.END);
        TextView from = new TextView(activity); from.setText(R.string.pdf_from); from.setTextSize(11); from.setTextColor(UiTheme.MUTED); priceBlock.addView(from);
        TextView price = new TextView(activity); price.setText(MatchPoster.price(activity, loader, game).replace(activity.getString(R.string.pdf_from) + " ", "")); price.setTextSize(16); price.setTypeface(null, Typeface.BOLD); price.setTextColor(UiTheme.EMBER); price.setTag("accent-text"); priceBlock.addView(price); row.addView(priceBlock);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, -2); lp.bottomMargin = dp(10); row.setLayoutParams(lp); row.setTag(game.id); row.setFocusable(true);
        return row;
    }
    private View poster(Game game, String action, Runnable open) {
        View card = activity.getLayoutInflater().inflate(R.layout.match_card, null);
        MatchPoster.bind(activity, card, game, catalog, loader, action, open);
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(-1, -2); params.bottomMargin = dp(12); card.setLayoutParams(params);
        return card;
    }
    private void renderDetail(Game game) {
        if (game == null) return;
        GameDetailsCard.bind(activity, catalog, loader, game);
        ((TextView) activity.findViewById(R.id.detail_price)).setText(MatchPoster.price(activity, loader, game).replace(activity.getString(R.string.pdf_from) + " ", ""));
        activity.findViewById(R.id.detail_choose_seats).setEnabled(game.seatMapAvailable && game.startsAtMillis > System.currentTimeMillis());
        ((Button) activity.findViewById(R.id.detail_choose_seats)).setText(game.seatMapAvailable ? R.string.browse_choose_seats : R.string.schedule_no_map);
    }
    private void populateTeams(int id) {
        LinearLayout holder = activity.findViewById(id); holder.removeAllViews();
        activity.findViewById(R.id.teams_east).setSelected(model.teamsEastern); activity.findViewById(R.id.teams_west).setSelected(!model.teamsEastern);
        String[][] divisions = model.teamsEastern ? TeamDirectory.EAST : TeamDirectory.WEST;
        String[] names = model.teamsEastern ? TeamDirectory.EAST_NAMES : TeamDirectory.WEST_NAMES;
        for (int division = 0; division < divisions.length; division++) {
            TextView heading = new TextView(activity); heading.setText(names[division].toUpperCase(Locale.ROOT));
            heading.setTextSize(20); heading.setTypeface(null, Typeface.BOLD); heading.setLetterSpacing(.1f); heading.setTag("accent-text"); heading.setTextColor(UiTheme.EMBER); heading.setPadding(dp(4), dp(16), 0, dp(12)); holder.addView(heading);
            LinearLayout row = null;
            for (int i = 0; i < divisions[division].length; i++) {
                if (i % 3 == 0) { row = new LinearLayout(activity); holder.addView(row); }
                String teamId = divisions[division][i]; ArenaTheme team = null;
                for (ArenaTheme candidate : catalog.themes) if (candidate.teamId.equals(teamId)) team = candidate;
                if (team == null) continue;
                final ArenaTheme selected = team;
                LinearLayout tile = new LinearLayout(activity); tile.setOrientation(LinearLayout.VERTICAL); tile.setGravity(Gravity.CENTER);
                tile.setPadding(dp(5), dp(16), dp(5), dp(14)); tile.setMinimumHeight(dp(122));
                ImageView logo = new ImageView(activity); logo.setImageDrawable(MatchPoster.badge(activity, loader, team, 42)); logo.setContentDescription(team.name);
                tile.addView(logo, new LinearLayout.LayoutParams(dp(42), dp(42)));
                TextView city = new TextView(activity); city.setText(TeamDirectory.city(teamId, team.name)); city.setTextSize(11); city.setTextColor(UiTheme.MUTED); city.setGravity(Gravity.CENTER); city.setPadding(0, dp(8), 0, 0); tile.addView(city);
                TextView name = new TextView(activity); name.setText(TeamDirectory.nickname(teamId, team.name)); name.setTextSize(14); name.setTextColor(UiTheme.TEXT); name.setTypeface(null, Typeface.BOLD); name.setGravity(Gravity.CENTER); name.setPadding(0,dp(8),0,0); tile.addView(name);
                tile.setTag(teamId); tile.setFocusable(true); tile.setContentDescription(activity.getString(R.string.browse_team_schedule, team.name));
                UiShapes.card(tile, UiTheme.SURFACE, 18, UiTheme.DIVIDER);
                LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(0, -2, 1); params.setMargins(dp(i % 3 == 0 ? 0 : 5), 0, dp(i % 3 == 2 ? 0 : 5), dp(10)); row.addView(tile, params);
                tile.setOnClickListener(v -> { capture(); model.matchList.selectTeam(selected.teamId); model.matchListScroll = 0; model.navigation.tab(SCHEDULE); render(); });
                tile.setOnLongClickListener(v -> { themeAction.accept(selected.teamId); return true; });
            }
            // Preserve three equal columns for the last two-team row.
            if (row != null && row.getChildCount() == 2) {
                LinearLayout.LayoutParams spacer=new LinearLayout.LayoutParams(0,1,1);spacer.leftMargin=dp(5);row.addView(new View(activity),spacer);
            }
        }
        uiChanged.run();
    }
    private Game game(String id) { for (Game game : games) if (game.id.equals(id)) return game; return null; }
    private void visible(int id, boolean show) { activity.findViewById(id).setVisibility(show ? View.VISIBLE : View.GONE); }
    private void restore(int id, int y) {
        ScrollView scroll = activity.findViewById(id);
        BrowseNavigation.Page expected = model.navigation.page;
        // Wait until newly attached poster/card children have a measured scroll range.
        scroll.getViewTreeObserver().addOnPreDrawListener(new android.view.ViewTreeObserver.OnPreDrawListener() {
            @Override public boolean onPreDraw() {
                if (scroll.getViewTreeObserver().isAlive()) scroll.getViewTreeObserver().removeOnPreDrawListener(this);
                if (model.navigation.page == expected) scroll.scrollTo(0, y);
                return true;
            }
        });
    }
    private int dp(int value) { return Math.round(value * activity.getResources().getDisplayMetrics().density); }
}
