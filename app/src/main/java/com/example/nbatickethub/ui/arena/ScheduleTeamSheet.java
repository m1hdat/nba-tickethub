package com.example.nbatickethub.ui.arena;

import android.app.Activity;
import android.content.res.ColorStateList;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.*;
import android.widget.*;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import com.example.nbatickethub.R;
import com.example.nbatickethub.data.ArenaCatalog;
import com.example.nbatickethub.model.ArenaTheme;
import com.example.nbatickethub.state.UiTheme;
import com.google.android.material.bottomsheet.*;
import java.util.*;
import java.util.function.Consumer;

/** Browse tabs/search are transient; only tapping a team changes the applied filter. */
public final class ScheduleTeamSheet {
    private final Activity activity;
    private final ArenaPreviewLoader loader;
    private final String appliedTeam;
    private final Consumer<String> apply;
    private final List<ArenaTheme> teams;
    private final BottomSheetDialog dialog;
    private final View root;
    private int conference;
    private final int accent = UiTheme.defaultTheme().accent;

    public ScheduleTeamSheet(Activity activity, ArenaCatalog catalog, ArenaPreviewLoader loader,
                             String appliedTeam, Consumer<String> apply) {
        this.activity = activity; this.loader = loader; this.appliedTeam = appliedTeam; this.apply = apply;
        teams = new ArrayList<>(catalog.themes);
        teams.sort(Comparator.comparing(team -> team.name));
        dialog = new BottomSheetDialog(activity);
        root = activity.getLayoutInflater().inflate(R.layout.schedule_team_sheet, null);
        dialog.setContentView(root);
        ViewCompat.setAccessibilityHeading(root.findViewById(R.id.team_sheet_title), true);
        int[] tabs = {R.id.team_sheet_all, R.id.team_sheet_east, R.id.team_sheet_west};
        for (int i = 0; i < tabs.length; i++) {
            final int value = i;
            root.findViewById(tabs[i]).setOnClickListener(v -> { conference = value; render(); });
        }
        ((EditText)root.findViewById(R.id.team_sheet_search)).addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s,int start,int count,int after) { }
            @Override public void onTextChanged(CharSequence s,int start,int before,int count) { render(); }
            @Override public void afterTextChanged(Editable text) { }
        });
        root.findViewById(R.id.team_sheet_cancel).setOnClickListener(v -> dialog.dismiss());
        UiShapes.card(root.findViewById(R.id.team_sheet_cancel), 0xff111b23, 14, UiTheme.DIVIDER);
        ((Button)root.findViewById(R.id.team_sheet_cancel)).setTextColor(UiTheme.TEXT);
        ViewCompat.setOnApplyWindowInsetsListener(root, (view,insets) -> {
            androidx.core.graphics.Insets bars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            int keyboard = insets.getInsets(WindowInsetsCompat.Type.ime()).bottom;
            int available = activity.getResources().getDisplayMetrics().heightPixels
                    - bars.top - Math.max(bars.bottom,keyboard) - dp(16);
            ViewGroup.LayoutParams params = root.getLayoutParams();
            int height = Math.min(dp(700), Math.max(dp(300), available));
            if (params.height != height) { params.height = height; root.setLayoutParams(params); }
            root.findViewById(R.id.team_sheet_footer).setPadding(dp(16),dp(12),dp(16),dp(12)+bars.bottom);
            return insets;
        });
        dialog.setOnShowListener(ignored -> {
            FrameLayout sheet = dialog.findViewById(com.google.android.material.R.id.design_bottom_sheet);
            if (sheet != null) {
                sheet.setBackgroundColor(android.graphics.Color.TRANSPARENT);
                BottomSheetBehavior<FrameLayout> behavior = BottomSheetBehavior.from(sheet);
                behavior.setState(BottomSheetBehavior.STATE_EXPANDED);
                behavior.setSkipCollapsed(true);
            }
            dialog.getWindow().setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE);
            ViewCompat.requestApplyInsets(root);
            root.post(() -> {
                View selected = appliedTeam == null ? null : ((GridLayout) root.findViewById(R.id.team_sheet_grid)).findViewWithTag(appliedTeam);
                if (selected != null) ((ScrollView)root.findViewById(R.id.team_sheet_scroll)).scrollTo(0,Math.max(0,selected.getTop()-dp(98)));
            });
        });
        render();
    }

    public BottomSheetDialog show() { dialog.show(); return dialog; }

    private void render() {
        int[] tabs = {R.id.team_sheet_all,R.id.team_sheet_east,R.id.team_sheet_west};
        for (int i=0;i<tabs.length;i++) {
            Button tab = root.findViewById(tabs[i]);
            tab.setSelected(i == conference);
            UiShapes.card(tab,i == conference ? 0xff1c353e : 0xff162029,12,
                    i == conference ? accent : UiTheme.DIVIDER);
            tab.setTextColor(i == conference ? accent : UiTheme.MUTED);
        }
        String query = ((EditText)root.findViewById(R.id.team_sheet_search)).getText().toString().trim().toLowerCase(Locale.ROOT);
        GridLayout grid = root.findViewById(R.id.team_sheet_grid);
        grid.removeAllViews();
        int count = 0;
        for (ArenaTheme team : teams) {
            if (conference != 0 && eastern(team.teamId) != (conference == 1)) continue;
            if (!(team.name + " " + team.teamId).toLowerCase(Locale.ROOT).contains(query)) continue;
            View tile = activity.getLayoutInflater().inflate(R.layout.schedule_team_tile,grid,false);
            tile.setTag(team.teamId);
            boolean selected = team.teamId.equals(appliedTeam);
            tile.setSelected(selected);
            tile.setContentDescription(team.name);
            UiShapes.card(tile, selected ? 0xff1c353e : 0xff18232d,14,selected ? accent : UiTheme.DIVIDER);
            ((ImageView)tile.findViewById(R.id.team_tile_logo)).setImageDrawable(new TeamBadgeDrawable(
                    loader.teamLogo(team),team.teamId.toUpperCase(Locale.ROOT),team.primaryColor,dp(36)));
            ((TextView)tile.findViewById(R.id.team_tile_city)).setText(TeamDirectory.city(team.teamId,team.name));
            ((TextView)tile.findViewById(R.id.team_tile_name)).setText(TeamDirectory.nickname(team.teamId,team.name));
            ImageView tick = tile.findViewById(R.id.team_tile_tick);
            tick.setVisibility(selected ? View.VISIBLE : View.GONE);
            tick.setImageTintList(ColorStateList.valueOf(accent));
            tile.setOnClickListener(v -> { apply.accept(team.teamId); dialog.dismiss(); });
            GridLayout.LayoutParams params = new GridLayout.LayoutParams();
            params.width=0; params.height=dp(88); params.columnSpec=GridLayout.spec(count % 2,1f);
            params.rowSpec=GridLayout.spec(count / 2); params.setMargins(count % 2 == 0 ? 0 : dp(5),0,count % 2 == 0 ? dp(5) : 0,dp(10));
            grid.addView(tile,params); count++;
        }
        if (count % 2 == 1) {
            View spacer = new View(activity);
            GridLayout.LayoutParams params = new GridLayout.LayoutParams();
            params.width=0; params.height=dp(88); params.columnSpec=GridLayout.spec(1,1f);
            params.rowSpec=GridLayout.spec(count / 2); params.setMargins(dp(5),0,0,dp(10));
            grid.addView(spacer,params);
        }
        root.findViewById(R.id.team_sheet_empty).setVisibility(count == 0 ? View.VISIBLE : View.GONE);
    }

    private static boolean eastern(String id) {
        for (String[] division : TeamDirectory.EAST) for (String team : division) if (team.equals(id)) return true;
        return false;
    }
    private int dp(int value) { return Math.round(value * activity.getResources().getDisplayMetrics().density); }
}
