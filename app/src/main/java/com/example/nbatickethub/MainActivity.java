package com.example.nbatickethub;

import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Spinner;
import android.widget.TextView;
import com.example.nbatickethub.data.AndroidAssetSource;
import com.example.nbatickethub.data.ArenaCatalog;
import com.example.nbatickethub.model.ArenaProfile;
import com.example.nbatickethub.model.ArenaTheme;
import com.example.nbatickethub.ui.arena.ArenaRenderData;
import com.example.nbatickethub.ui.arena.ArenaPreviewLoader;
import com.example.nbatickethub.ui.arena.ArenaView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class MainActivity extends AppCompatActivity {
    public static final String EXTRA_OPEN_DEMO = "open_demo";
    private com.example.nbatickethub.state.ArenaSelectionViewModel model;
    private com.example.nbatickethub.ui.arena.SeatSheetController sheet;
    private com.example.nbatickethub.ui.arena.ArenaFilterController filters;
    private static final String STATE_ARENA = "previewArenaId";
    private static final String STATE_THEME = "previewThemeOverride";
    private ArenaPreviewLoader loader;
    private com.example.nbatickethub.ui.arena.TeamScene teamScene;
    private int openGeneration;
    private com.example.nbatickethub.ui.arena.MatchPickerController matchPicker;
    private com.example.nbatickethub.ui.arena.BrowseController browse;
    private com.example.nbatickethub.ui.arena.BookingController booking;
    private com.example.nbatickethub.ui.arena.SeatFinderController finder;
    private ArenaView arenaView;
    private TextView title, subtitle, status;
    private String selectedId;
    private String themeOverride;
    private ArenaCatalog arenaCatalog;
    private ArenaRenderData currentRender;
    private com.example.nbatickethub.ui.arena.ThemeStudioController studio;
    private com.example.nbatickethub.ui.arena.DemoAccountController account;
    private com.example.nbatickethub.data.ThemePreferences themePreferences;
    private com.example.nbatickethub.data.AccountScope.Lease sessionLease;
    private com.example.nbatickethub.data.AuthSession authSession;
    private com.google.firebase.auth.FirebaseAuth.AuthStateListener authListener;
    private boolean leavingSession;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        authSession = new com.example.nbatickethub.data.AuthSession(this);
        if (!authSession.signedIn()) {
            startActivity(new android.content.Intent(this,AuthActivity.class)); finish(); return;
        }
        sessionLease = com.example.nbatickethub.data.AccountScope.capture(this);
        model = new androidx.lifecycle.ViewModelProvider(this).get(com.example.nbatickethub.state.ArenaSelectionViewModel.class);
        themePreferences = new com.example.nbatickethub.data.ThemePreferences(this);
        themePreferences.read();
        EdgeToEdge.enable(this,
                androidx.activity.SystemBarStyle.dark(com.example.nbatickethub.state.UiTheme.BACKGROUND),
                androidx.activity.SystemBarStyle.dark(0xff0f161e));
        setContentView(R.layout.activity_main);
        findViewById(R.id.main).setVisibility(View.INVISIBLE);
        findViewById(R.id.main).setBackgroundColor(com.example.nbatickethub.state.UiTheme.BACKGROUND);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
        arenaView = findViewById(R.id.arena_view);
        sheet = new com.example.nbatickethub.ui.arena.SeatSheetController(this, model, arenaView);
        finder = new com.example.nbatickethub.ui.arena.SeatFinderController(this, model, arenaView, sheet);
        filters = new com.example.nbatickethub.ui.arena.ArenaFilterController(this, model, finder);
        arenaView.setSectionListener(id -> {
            if (currentRender == null) { return; }
            model.selection.browseSection(id); model.changed(); sheet.expand();
        });
        arenaView.setSeatInspectionListener((seat, row, section) -> {
            if (currentRender == null || seat == null) { return; }
            model.selection.preview(seat.id);
            if (com.example.nbatickethub.data.mock.RubricDemo.isDemo(currentGame)) model.selection.tap(seat.id);
            model.changed(); sheet.expand();
        });
        findViewById(R.id.pdf_arena_back).setOnClickListener(v -> getOnBackPressedDispatcher().onBackPressed());
        findViewById(R.id.show_games).setOnClickListener(view -> showGames());
        getOnBackPressedDispatcher().addCallback(this, new androidx.activity.OnBackPressedCallback(true) {
            @Override public void handleOnBackPressed() {
                if (sheet != null && sheet.isFullscreen()) { sheet.setFullscreen(false); return; }
                if (browse != null && browse.back()) { return; }
                setEnabled(false); getOnBackPressedDispatcher().onBackPressed();
            }
        });
        model.changes().observe(this, revision -> renderSelection());
        findViewById(R.id.reset_view).setOnClickListener(view -> {
            // Filters/chips may request a map resize in this same frame. Reset only
            // after that layout, otherwise onSizeChanged cancels the reset animation.
            arenaView.getViewTreeObserver().addOnPreDrawListener(new android.view.ViewTreeObserver.OnPreDrawListener() {
                @Override public boolean onPreDraw() {
                    if (arenaView.getViewTreeObserver().isAlive()) arenaView.getViewTreeObserver().removeOnPreDrawListener(this);
                    arenaView.fitArena(); return true;
                }
            });
            arenaView.invalidate();
        });
        title = findViewById(R.id.venue_title);
        subtitle = findViewById(R.id.venue_subtitle);
        status = findViewById(R.id.preview_status);
        loader = new ArenaPreviewLoader(new AndroidAssetSource(getApplicationContext().getAssets()), getApplicationContext());
        teamScene = new com.example.nbatickethub.ui.arena.TeamScene(getApplicationContext());
        loader.catalog((catalog, error) -> {
            if (error != null) { showFailure(error); return; }
            arenaCatalog = catalog;
            studio = new com.example.nbatickethub.ui.arena.ThemeStudioController(this, catalog, loader, () -> {
                if (browse != null) browse.render(); else applyUiTheme();
            });
            findViewById(R.id.theme_studio).setOnClickListener(v -> studio.show(null));
            findViewById(R.id.browse_theme_studio).setOnClickListener(v -> studio.show(null));
            if (model.sampleGames == null) model.sampleGames = loader.scheduledGames;
            games = model.sampleGames;
            matchPicker = new com.example.nbatickethub.ui.arena.MatchPickerController(this, model, catalog, loader, games, game -> browse.detail(game));
            com.example.nbatickethub.state.BrowseNavigation.Page restoredPage = model.navigation.page;
            browse = new com.example.nbatickethub.ui.arena.BrowseController(this, model, catalog, loader, games,
                    this::selectMatch, this::captureCamera, () -> matchPicker.refresh());
            browse.setUiActions(this::applyUiTheme, team -> studio.show(team));
            if (getLifecycle().getCurrentState().isAtLeast(androidx.lifecycle.Lifecycle.State.RESUMED)) matchPicker.resume();
            if (model.matchId == null || com.example.nbatickethub.data.mock.RubricDemo.MATCH_ID.equals(model.matchId)) {
                boolean firstLaunch = model.matchId == null;
                selectMatch(com.example.nbatickethub.data.mock.RubricDemo.game());
                if (firstLaunch) restoredPage = getIntent().getBooleanExtra(EXTRA_OPEN_DEMO,false)
                        ? com.example.nbatickethub.state.BrowseNavigation.Page.ARENA
                        : com.example.nbatickethub.state.BrowseNavigation.Page.HOME;
            } else {
                for (com.example.nbatickethub.model.Game game : games) {
                    if (game.id.equals(model.matchId)) { selectMatch(game); break; }
                }
            }
            model.navigation.page = restoredPage;
            booking = new com.example.nbatickethub.ui.arena.BookingController(this, model, catalog, loader,
                    () -> { if (currentGame != null) { com.example.nbatickethub.model.Game game = currentGame; currentGame = null; selectMatch(game); } },
                    () -> browse.tab(com.example.nbatickethub.state.BrowseNavigation.Page.TICKETS));
            browse.setTicketsAction(() -> booking.tickets());
            account = new com.example.nbatickethub.ui.arena.DemoAccountController(this, themePreferences, arenaCatalog, () -> {
                if (booking != null && model.navigation.page == com.example.nbatickethub.state.BrowseNavigation.Page.TICKETS) booking.tickets();
            });
            account.setBrowseAction(() -> browse.tab(com.example.nbatickethub.state.BrowseNavigation.Page.SCHEDULE));
            account.setDemoAction(() -> selectMatch(com.example.nbatickethub.data.mock.RubricDemo.game()));
            booking.setAccountAction(() -> account.show(true));
            booking.setBackHomeAction(() -> browse.tab(com.example.nbatickethub.state.BrowseNavigation.Page.HOME));
            matchPicker.setSeatAction(this::selectMatch);
            browse.render();
            findViewById(R.id.main).setVisibility(View.VISIBLE);
        });
    }

    private java.util.List<com.example.nbatickethub.model.Game> games;
    private com.example.nbatickethub.model.Game currentGame;
    private void showGames() {
        if (browse != null) browse.tab(com.example.nbatickethub.state.BrowseNavigation.Page.SCHEDULE);
    }

    private void captureCamera() {
        if (currentRender != null && arenaView.cameraSnapshot() != null) {
            model.camera = arenaView.cameraSnapshot(); model.cameraArenaId = selectedId;
        }
    }

    private void selectMatch(com.example.nbatickethub.model.Game game) {
        if (!game.seatMapAvailable || (!com.example.nbatickethub.data.mock.RubricDemo.isDemo(game) && game.startsAtMillis == 0)) {
            android.widget.Toast.makeText(this, R.string.schedule_no_map, android.widget.Toast.LENGTH_LONG).show(); return;
        }
        com.example.nbatickethub.ui.arena.ArenaOpenTrace trace = new com.example.nbatickethub.ui.arena.ArenaOpenTrace(game.id);
        int request = ++openGeneration;
        boolean sameArena = game.arenaId.equals(selectedId);
        if (sameArena && arenaView.cameraSnapshot() != null) {
            model.camera = arenaView.cameraSnapshot(); model.cameraArenaId = selectedId;
        } else if (selectedId != null) { model.camera = null; model.cameraArenaId = null; }
        model.navigation.arena();
        model.choosingGame = false;
        teamScene.bind(findViewById(R.id.arena_scene), game.homeTeamId, trace);
        arenaView.setOpenTrace(trace);
        boolean alreadyReady = currentGame != null && currentGame.id.equals(game.id) && currentRender != null;
        // Hide the previous render before exposing the arena screen for another match.
        if (!alreadyReady) arenaView.setVisibility(View.INVISIBLE);
        findViewById(R.id.browse_shell).setVisibility(View.GONE);
        findViewById(R.id.game_picker).setVisibility(View.GONE);
        findViewById(R.id.arena_screen).setVisibility(View.VISIBLE);
        if (alreadyReady) { arenaView.invalidate(); return; }
        currentGame = game; model.matchId = game.id;
        selectedId = game.arenaId; model.arenaId = selectedId;
        ArenaProfile profile = com.example.nbatickethub.data.mock.RubricDemo.isDemo(game)
                ? com.example.nbatickethub.data.mock.RubricDemo.profile(arenaCatalog) : arenaCatalog.byId.get(selectedId);
        status.setText(R.string.preview_loading);
        status.setVisibility(View.VISIBLE);
        arenaView.setEnabled(false);
        findViewById(R.id.booking_continue).setEnabled(false);
        currentRender = null; filters.setData(null); sheet.setData(null, null); arenaView.setRenderData(null);
        findViewById(R.id.arena_screen).setBackgroundColor(getColor(R.color.pdf_bg));
        findViewById(R.id.arena_header).setBackgroundColor(getColor(R.color.pdf_bg));
        title.setTextColor(getColor(R.color.browse_text)); subtitle.setTextColor(getColor(R.color.browse_muted));
        title.setText(com.example.nbatickethub.data.mock.RubricDemo.isDemo(game) ? getString(R.string.demo_title)
                : getString(R.string.match_title, game.awayTeamId.toUpperCase(java.util.Locale.ROOT), game.homeTeamId.toUpperCase(java.util.Locale.ROOT)));
        subtitle.setText(com.example.nbatickethub.data.mock.RubricDemo.isDemo(game) ? getString(R.string.demo_title) : profile.venueName);
        ((android.widget.TextView) findViewById(R.id.dock_count)).setText(R.string.pdf_zero_seats);
        ((android.widget.TextView) findViewById(R.id.dock_total)).setText(R.string.pdf_zero_total);
        findViewById(R.id.reset_view).setEnabled(false);
        loader.arena(profile, game, arenaCatalog, trace, (data, error) -> {
            if (request != openGeneration || !game.id.equals(model.matchId)) return;
            long publishStarted = com.example.nbatickethub.ui.arena.ArenaOpenTrace.now();
            if (error != null) { showFailure(error); return; }
            currentRender = data; model.selection.bind(data.dataset(), game);
            arenaView.setRenderData(data); applyTheme();
            if (profile.id.equals(model.cameraArenaId) && model.camera != null) { arenaView.restoreCamera(model.camera); }
            filters.setData(data); sheet.setData(data, loader.court(arenaView.displayedThemeId()));
            renderSelection(); findViewById(R.id.reset_view).setEnabled(true);
            arenaView.setVisibility(View.VISIBLE);
            arenaView.setEnabled(true);
            if (model.finderOpen) finder.show();
            arenaView.setContentDescription(getString(R.string.arena_description, profile.venueName, data.sectionCount(), data.seatCount()));
            trace.publishMs = com.example.nbatickethub.ui.arena.ArenaOpenTrace.ms(publishStarted);
        });
    }

    private void applyTheme() {
        if (arenaCatalog == null || selectedId == null) { return; }
        ArenaTheme theme = currentRender == null
                ? arenaCatalog.resolveTheme(arenaCatalog.byId.get(selectedId), null)
                : com.example.nbatickethub.state.GameThemeResolver.resolve(arenaCatalog, currentRender.previewGame());
        model.themeId = themeOverride;
        int ink = androidx.core.graphics.ColorUtils.calculateLuminance(theme.primaryColor) > .179
                ? android.graphics.Color.BLACK : android.graphics.Color.WHITE;
        findViewById(R.id.arena_header).setBackgroundColor(theme.primaryColor);
        title.setTextColor(ink); subtitle.setTextColor(ink);
        ((android.widget.Button) findViewById(R.id.show_games)).setTextColor(ink);
        findViewById(R.id.show_games).setBackgroundTintList(android.content.res.ColorStateList.valueOf(theme.primaryColor));
        findViewById(R.id.reset_view).setBackgroundTintList(android.content.res.ColorStateList.valueOf(theme.primaryColor));
        ((android.widget.Button) findViewById(R.id.reset_view)).setTextColor(ink);
        sheet.setAccent(theme.primaryColor, ink);
        finder.setAccent(theme.primaryColor);
        findViewById(R.id.suggest_seats).setBackgroundTintList(android.content.res.ColorStateList.valueOf(theme.primaryColor));
        ((android.widget.Button) findViewById(R.id.suggest_seats)).setTextColor(ink);
        findViewById(R.id.booking_continue).setBackgroundTintList(android.content.res.ColorStateList.valueOf(theme.primaryColor));
        ((android.widget.Button) findViewById(R.id.booking_continue)).setTextColor(ink);
        arenaView.setArenaTheme(theme, loader.court(theme.id));
        arenaView.setBackgroundColor(android.graphics.Color.TRANSPARENT);
        findViewById(R.id.arena_screen).setBackground(com.example.nbatickethub.ui.arena.TeamAppearance.background(theme, true));
        findViewById(R.id.arena_header).setBackground(com.example.nbatickethub.ui.arena.TeamAppearance.background(theme, false));
        title.setTypeface(com.example.nbatickethub.ui.arena.TeamAppearance.heading(currentGame.homeTeamId));
        title.setText(getString(R.string.match_title, currentGame.awayTeamId.toUpperCase(java.util.Locale.ROOT), currentGame.homeTeamId.toUpperCase(java.util.Locale.ROOT)));
        if (com.example.nbatickethub.data.mock.RubricDemo.isDemo(currentGame)) title.setText(R.string.demo_title);
        subtitle.setText(currentRender == null ? arenaCatalog.byId.get(selectedId).venueName
                : getString(R.string.game_context, (com.example.nbatickethub.data.mock.RubricDemo.isDemo(currentGame) ? getString(R.string.demo_notice) : arenaCatalog.byId.get(selectedId).venueName), com.example.nbatickethub.state.MatchListState.display(currentGame.startsAtMillis, "MMM d, yyyy · HH:mm (z)", com.example.nbatickethub.data.NbaScheduleRepository.VIETNAM)));
        if (com.example.nbatickethub.data.mock.RubricDemo.isDemo(currentGame)) subtitle.setText(R.string.demo_notice);
        android.text.SpannableStringBuilder legend = new android.text.SpannableStringBuilder();
        if (currentRender != null) {
            for (int i = 0; i < currentRender.levelCount(); i++) {
                if (i > 0) { legend.append("   "); }
                int start = legend.length();
                legend.append(getString(R.string.tier_legend_item, currentRender.levelName(i)));
                legend.setSpan(new android.text.style.ForegroundColorSpan(theme.seatTier(currentRender.levelOrder(i)).accent),
                        start, start + 1, android.text.Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
            }
        }
        ((TextView) findViewById(R.id.tier_legend)).setText(legend);
        android.text.SpannableStringBuilder statusLegend = new android.text.SpannableStringBuilder();
        com.example.nbatickethub.model.SeatStatus[] statuses = com.example.nbatickethub.model.SeatStatus.values();
        int[] labels = {R.string.status_available, R.string.status_booked, R.string.status_locked};
        for (int i = 0; i < statuses.length; i++) {
            if (i > 0) { statusLegend.append("   "); }
            int start = statusLegend.length();
            statusLegend.append(getString(labels[i]));
            statusLegend.setSpan(new android.text.style.ForegroundColorSpan(theme.statuses.color(statuses[i])),
                    start, start + 1, android.text.Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        }
        int selectedStart = statusLegend.length();
        statusLegend.append("   ").append(getString(R.string.status_selected));
        statusLegend.setSpan(new android.text.style.ForegroundColorSpan(getColor(R.color.seat_selected)),
                selectedStart + 3, selectedStart + 4, android.text.Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        ((TextView) findViewById(R.id.status_legend)).setText(statusLegend);
        ((TextView) findViewById(R.id.status_legend)).setTextSize(11);
        ((TextView) findViewById(R.id.status_legend)).setTextColor(0xffb3c1d1);
        applyUiTheme();
    }

    private void applyUiTheme() {
        if (arenaCatalog == null || themePreferences == null) return;
        com.example.nbatickethub.state.UiTheme.Settings settings = themePreferences.read();
        com.example.nbatickethub.state.UiTheme user = com.example.nbatickethub.state.UiTheme.resolve(arenaCatalog, settings, null, false);
        com.example.nbatickethub.ui.arena.UiSurfaces.tint(findViewById(R.id.browse_shell), user);
        findViewById(R.id.browse_shell).setBackgroundColor(com.example.nbatickethub.state.UiTheme.BACKGROUND);
        for (int id : new int[]{R.id.browse_home, R.id.browse_teams, R.id.my_tickets, R.id.game_picker})
            findViewById(id).setBackgroundColor(com.example.nbatickethub.state.UiTheme.BACKGROUND);
        com.example.nbatickethub.state.UiTheme match = com.example.nbatickethub.state.UiTheme.resolve(arenaCatalog, settings,
                currentGame == null ? null : currentGame.homeTeamId, !com.example.nbatickethub.data.mock.RubricDemo.isDemo(currentGame));
        findViewById(R.id.arena_screen).setBackgroundColor(com.example.nbatickethub.state.UiTheme.BACKGROUND);
        findViewById(R.id.arena_header).setBackgroundColor(com.example.nbatickethub.state.UiTheme.BACKGROUND);
        com.example.nbatickethub.ui.arena.UiSurfaces.tint(findViewById(R.id.arena_screen), match);
        findViewById(R.id.seat_sheet).setBackgroundColor(com.example.nbatickethub.state.UiTheme.SURFACE);
        sheet.setUiPalette(match);
        finder.setUiPalette(match);
        filters.setUiPalette(match);
        if (booking != null) booking.applyUiTheme();
        if (model.navigation.page == com.example.nbatickethub.state.BrowseNavigation.Page.DETAIL) {
            for (com.example.nbatickethub.model.Game game : games) if (game.id.equals(model.navigation.detailMatchId)) {
                com.example.nbatickethub.state.UiTheme detail = com.example.nbatickethub.state.UiTheme.resolve(arenaCatalog, settings, game.homeTeamId, true);
                findViewById(R.id.browse_detail).setBackgroundColor(detail.hero);
                com.example.nbatickethub.ui.arena.UiSurfaces.tint(findViewById(R.id.browse_detail), detail);
            }
        }
    }

    private void renderSelection() {
        if (currentRender == null) { return; }
        if (booking != null) booking.selectionChanged();
        filters.refresh();
        com.example.nbatickethub.state.ArenaSelection state = model.selection;
        arenaView.setFilter(state.levelId(), state.sectionId());
        arenaView.setSelection(state.selectedIds(), state.candidateId() == null ? state.focusedId() : state.candidateId());
        arenaView.setTicketFilter(state);
        arenaView.highlightSection(state.browsingSection());
        sheet.render();
        applyUiTheme();
        status.setText(com.example.nbatickethub.data.mock.RubricDemo.isDemo(currentGame)
                ? getString(state.matchingCount(false) == 0 ? R.string.demo_empty : R.string.demo_filter, state.matchingCount(false), state.outsideFilterCount())
                : state.replacingId() != null ? getString(R.string.changing_hint)
                : getString(R.string.section_tap_hint));
        status.setVisibility(state.category()!=null || state.budget()!=Long.MAX_VALUE || state.levelId()!=null || state.sectionId()!=null ? View.VISIBLE : View.GONE);
    }

    private void showFailure(Exception error) {
        android.util.Log.e("ArenaPreview", "Cannot load preview", error);
        findViewById(R.id.main).setVisibility(View.VISIBLE);
        status.setText(R.string.preview_error);
        selectedId = null;
    }

    @Override protected void onSaveInstanceState(Bundle state) {
        if (finder == null || arenaView == null) { super.onSaveInstanceState(state); return; }
        finder.saveState();
        float[] snapshot = arenaView.cameraSnapshot();
        if (snapshot != null) { model.camera = snapshot; model.cameraArenaId = selectedId; }
        model.arenaId = selectedId; model.themeId = themeOverride;
        super.onSaveInstanceState(state);
        state.putString(STATE_ARENA, selectedId);
        state.putString(STATE_THEME, themeOverride);
    }

    @Override public void onConfigurationChanged(@androidx.annotation.NonNull android.content.res.Configuration configuration) {
        super.onConfigurationChanged(configuration);
        // The Canvas and all open controllers keep their current state. Recreating
        // this screen would reload the venue and discard transient dialog state.
        if (arenaView == null) return;
        arenaView.setPadding(arenaView.getPaddingLeft(), arenaView.getPaddingTop(),
                arenaView.getPaddingRight(), getResources().getDimensionPixelSize(R.dimen.arena_map_bottom_padding));
        View dock = findViewById(R.id.booking_dock);
        android.view.ViewGroup.LayoutParams params = dock.getLayoutParams();
        params.height = getResources().getDimensionPixelSize(R.dimen.arena_dock_height);
        dock.setLayoutParams(params);
        dock.setPadding(dock.getPaddingLeft(), getResources().getDimensionPixelSize(R.dimen.arena_dock_padding_top),
                dock.getPaddingRight(), getResources().getDimensionPixelSize(R.dimen.arena_dock_padding_bottom));
        ViewCompat.requestApplyInsets(findViewById(R.id.main));
    }

    @Override protected void onResume() {
        super.onResume();
        if (sessionLease == null || !sessionLease.isCurrent(this) || !authSession.signedIn()) {
            leaveChangedSession();
            return;
        }
        if (matchPicker != null) matchPicker.resume();
        if (currentRender != null) applyTheme();
        if (browse != null) browse.render();
    }

    @Override protected void onStart() {
        super.onStart();
        if (authSession != null && authSession.firebase() != null && sessionLease != null) {
            authListener = auth -> {
                if (!sessionLease.isCurrent(this) || !authSession.signedIn()) leaveChangedSession();
            };
            authSession.firebase().addAuthStateListener(authListener);
        }
    }

    @Override protected void onStop() {
        if (authListener != null && authSession != null && authSession.firebase() != null)
            authSession.firebase().removeAuthStateListener(authListener);
        authListener = null;
        super.onStop();
    }

    private void leaveChangedSession() {
        if (leavingSession || isFinishing() || isDestroyed()) return;
        prepareForSignOut();
        com.example.nbatickethub.data.AccountScope.invalidateSession();
        startActivity(new android.content.Intent(this, AuthActivity.class)
                .addFlags(android.content.Intent.FLAG_ACTIVITY_NEW_TASK | android.content.Intent.FLAG_ACTIVITY_CLEAR_TASK));
        finish();
    }

    /** Keep this hidden Activity alive until Credential Manager finishes clearing its session. */
    public void prepareForSignOut() {
        if (leavingSession) return;
        leavingSession = true;
        View root = findViewById(R.id.main);
        if (root != null) root.setVisibility(View.INVISIBLE);
        closeSessionViews();
        getViewModelStore().clear();
    }

    @Override protected void onPause() {
        if (browse != null) browse.capture();
        if (matchPicker != null) matchPicker.pause();
        super.onPause();
    }

    private void closeSessionViews() {
        ++openGeneration;
        if (account != null) account.close();
        if (studio != null) studio.close();
        if (matchPicker != null) matchPicker.close();
        if (booking != null) booking.close();
        if (finder != null) finder.close();
        if (sheet != null) { sheet.close(); }
        if (loader != null) { loader.close(); }
        if (teamScene != null) { teamScene.close(); }
    }

    @Override protected void onDestroy() {
        closeSessionViews();
        super.onDestroy();
    }
}
