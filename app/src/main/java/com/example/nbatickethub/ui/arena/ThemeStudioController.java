package com.example.nbatickethub.ui.arena;

import android.app.Activity;
import android.content.res.ColorStateList;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.*;
import android.widget.*;
import com.example.nbatickethub.R;
import com.example.nbatickethub.data.*;
import com.example.nbatickethub.model.ArenaTheme;
import com.example.nbatickethub.state.UiTheme;
import com.google.android.material.bottomsheet.BottomSheetDialog;
import java.util.*;

/** Draft is scoped to the sheet: dismiss/Back/swipe never writes preferences or app state. */
public final class ThemeStudioController implements AutoCloseable {
    private final Activity activity;
    private final ArenaCatalog catalog;
    private final ArenaPreviewLoader loader;
    private final ThemePreferences preferences;
    private final AccountScope.Lease sessionLease;
    private final Runnable applied;
    private android.app.Dialog dialog;
    private UiTheme.Settings saved;
    private String draftTeam;
    private LinearLayout root, grid;

    private EditText search;
    private androidx.appcompat.widget.SwitchCompat followHome;

    public ThemeStudioController(Activity activity, ArenaCatalog catalog, ArenaPreviewLoader loader, Runnable applied) {
        this.activity = activity; this.catalog = catalog; this.loader = loader;
        this.applied = applied; preferences = new ThemePreferences(activity);
        sessionLease = AccountScope.capture(activity);
    }

    public void show(String previewTeam) {
        close(); saved = preferences.read(); draftTeam = previewTeam == null ? saved.teamId : previewTeam;
        if (saved.teamId != null && catalog.themes.stream().noneMatch(t -> t.teamId.equals(saved.teamId))) saved = new UiTheme.Settings(null, saved.followHome);
        if (draftTeam != null && catalog.themes.stream().noneMatch(t -> t.teamId.equals(draftTeam))) draftTeam = null;
        dialog = new android.app.Dialog(activity);
        root = new LinearLayout(activity); root.setOrientation(LinearLayout.VERTICAL); root.setPadding(dp(20), dp(20), dp(20), dp(12));
        TextView heading = new TextView(activity); heading.setText(R.string.pdf_theme_title); heading.setTag("display-heading"); heading.setTypeface(androidx.core.content.res.ResourcesCompat.getFont(activity, R.font.archivo_900)); heading.setTextSize(26); heading.setTextColor(UiTheme.TEXT); root.addView(heading);
        TextView description = new TextView(activity); description.setText(R.string.pdf_theme_description); description.setTextSize(13); description.setTextColor(UiTheme.MUTED); description.setPadding(0, dp(6), 0, dp(16)); root.addView(description);
        search = new EditText(activity); search.setSingleLine(); search.setHint(R.string.theme_search); search.setTextColor(UiTheme.TEXT); search.setHintTextColor(UiTheme.MUTED);
        search.setBackground(UiShapes.rounded(activity, activity.getColor(R.color.pdf_inset), 12, activity.getColor(R.color.pdf_line2))); search.setPadding(dp(12), 0, dp(12), 0); search.setTextSize(13); root.addView(search, new LinearLayout.LayoutParams(-1, dp(44)));
        ScrollView scroll = new ScrollView(activity); grid = new LinearLayout(activity); grid.setOrientation(LinearLayout.VERTICAL); scroll.addView(grid);
        LinearLayout.LayoutParams gridParams = new LinearLayout.LayoutParams(-1,0,1); gridParams.topMargin=dp(14); root.addView(scroll,gridParams);
        followHome = new androidx.appcompat.widget.SwitchCompat(activity); followHome.setText(R.string.theme_follow_home); followHome.setTextColor(UiTheme.TEXT);
        followHome.setTrackTintList(new ColorStateList(new int[][]{new int[]{android.R.attr.state_checked}, new int[]{}}, new int[]{activity.getColor(R.color.pdf_teal), UiTheme.DIVIDER}));
        followHome.setChecked(saved.followHome); followHome.setMinHeight(dp(52)); followHome.setTextSize(12); root.addView(followHome);
        followHome.setThumbTintList(ColorStateList.valueOf(UiTheme.TEXT));

        LinearLayout actions = new LinearLayout(activity);
        Button cancel = new Button(activity); cancel.setText(R.string.theme_cancel); cancel.setOnClickListener(v -> dialog.dismiss());
        Button apply = new Button(activity); apply.setId(R.id.theme_apply); apply.setText(R.string.theme_apply);
        apply.setOnClickListener(v -> {
            if (!sessionLease.isCurrent(activity)) { close(); return; }
            preferences.save(new UiTheme.Settings(draftTeam, followHome.isChecked())); dialog.dismiss(); applied.run();
        });
        actions.addView(cancel, new LinearLayout.LayoutParams(0, dp(48), 1)); LinearLayout.LayoutParams applyParams = new LinearLayout.LayoutParams(0,dp(48),1); applyParams.leftMargin=dp(10); actions.addView(apply, applyParams); root.addView(actions);
        search.addTextChangedListener(new TextWatcher() {
            public void beforeTextChanged(CharSequence s, int start, int count, int after) { }
            public void onTextChanged(CharSequence s, int start, int before, int count) { render(); }
            public void afterTextChanged(Editable value) { }
        });
        dialog.setContentView(root); render(); dialog.show();
        dialog.getWindow().setBackgroundDrawableResource(android.R.color.transparent);
        int width=Math.min(dp(390),activity.getResources().getDisplayMetrics().widthPixels-dp(16));
        int height=Math.min(dp(844),activity.getResources().getDisplayMetrics().heightPixels-dp(72));
        dialog.getWindow().setLayout(width,height);
        WindowManager.LayoutParams attributes=dialog.getWindow().getAttributes();attributes.dimAmount=.75f;dialog.getWindow().setAttributes(attributes);
        UiShapes.card(root,UiTheme.SURFACE,26,activity.getColor(R.color.pdf_line2));
    }

    private void render() {
        UiTheme palette = UiTheme.resolve(catalog, new UiTheme.Settings(draftTeam, false), null, false);
        UiShapes.card(root,UiTheme.SURFACE,26,activity.getColor(R.color.pdf_line2));
        UiSurfaces.tint(root.getChildAt(root.getChildCount() - 1), palette);
        LinearLayout footer=(LinearLayout)root.getChildAt(root.getChildCount()-1);
        for(int i=0;i<footer.getChildCount();i++)((Button)footer.getChildAt(i)).setTextSize(13);
        grid.removeAllViews(); option(null, null, grid);
        String query = search.getText().toString().trim().toLowerCase(Locale.ROOT);
        List<ArenaTheme> teams = new ArrayList<>();
        for (ArenaTheme team : catalog.themes) if ((team.name + " " + team.teamId).toLowerCase(Locale.ROOT).contains(query)) teams.add(team);
        for (int i = 0; i < teams.size(); i += 2) {
            LinearLayout row = new LinearLayout(activity);
            // Multiline labels must not move one card down to align text baselines.
            row.setBaselineAligned(false);
            grid.addView(row);
            for (int j = i; j < Math.min(i + 2, teams.size()); j++) option(teams.get(j).teamId, teams.get(j), row);
            if (row.getChildCount() == 1) {
                LinearLayout.LayoutParams space = new LinearLayout.LayoutParams(0, 0, 1);
                space.setMargins(dp(2), dp(4), dp(2), dp(4));
                row.addView(new View(activity), space);
            }
        }
        if (teams.isEmpty()) { TextView empty = new TextView(activity); empty.setText(R.string.theme_empty); empty.setTextColor(UiTheme.TEXT); grid.addView(empty); }
    }

    private void option(String id, ArenaTheme team, LinearLayout parent) {
        Button tile = new Button(activity); tile.setAllCaps(false); tile.setMinHeight(dp(58)); tile.setTextSize(13); tile.setPadding(dp(8),dp(8),dp(8),dp(8)); tile.setTag(id == null ? "midnight" : id);
        if(id==null)tile.setMinHeight(dp(48));
        String name = team == null ? activity.getString(R.string.theme_midnight) : team.name;
        tile.setTextSize(13); tile.setPadding(dp(8), dp(6), dp(8), dp(6));
        tile.setText(activity.getString(R.string.theme_option, Objects.equals(id, draftTeam) ? "✓ " : "", name,
                ""));
        tile.setContentDescription(tile.getText()); tile.setSelected(Objects.equals(id, draftTeam));
        UiTheme palette = UiTheme.resolve(catalog, new UiTheme.Settings(id, false), null, false);
        tile.setTextColor(UiTheme.TEXT);
        boolean selected = Objects.equals(id, draftTeam);
        UiShapes.card(tile, selected ? activity.getColor(R.color.pdf_teal_bg) : UiTheme.RAISED, 14,
                selected ? activity.getColor(R.color.pdf_teal_line) : UiTheme.DIVIDER);
        tile.setTypeface(null,android.graphics.Typeface.BOLD); UiSurfaces.typography(tile);
        tile.setMaxLines(2);
        tile.setEllipsize(android.text.TextUtils.TruncateAt.END);
        tile.setGravity(Gravity.CENTER_VERTICAL|Gravity.START);
        android.graphics.drawable.GradientDrawable swatch = new android.graphics.drawable.GradientDrawable();
        swatch.setShape(android.graphics.drawable.GradientDrawable.OVAL); swatch.setColor(palette.accent); swatch.setSize(dp(7), dp(7));
        tile.setCompoundDrawablePadding(dp(8)); tile.setCompoundDrawablesRelativeWithIntrinsicBounds(team == null ? null : MatchPoster.badge(activity, loader, team, 30), null, swatch, null);
        tile.setOnClickListener(v -> { draftTeam = id; render(); });
        // Reserve two text lines in every team card, including at larger font scales.
        int height = team == null ? dp(48)
                : Math.max(dp(58), (int) Math.ceil(tile.getPaint().getFontSpacing() * 2) + dp(12));
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(parent == grid ? -1 : 0, height, parent == grid ? 0 : 1);
        params.setMargins(dp(2), dp(4), dp(2), dp(4)); parent.addView(tile, params);
    }
    private int dp(int value) { return Math.round(value * activity.getResources().getDisplayMetrics().density); }
    public void close() { if (dialog != null) { dialog.dismiss(); dialog = null; } }
}
