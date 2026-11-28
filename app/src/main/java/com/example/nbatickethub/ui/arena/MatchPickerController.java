package com.example.nbatickethub.ui.arena;

import android.app.Activity;
import android.app.DatePickerDialog;
import android.os.Handler;
import android.os.Looper;
import android.view.*;
import android.widget.*;
import androidx.appcompat.app.AlertDialog;
import com.example.nbatickethub.R;
import com.example.nbatickethub.data.ArenaCatalog;
import com.example.nbatickethub.model.*;
import com.example.nbatickethub.state.*;
import java.util.*;
import java.util.function.Consumer;

/** Match UI only. Filtering is pure Java; arena/seat state remains in the existing ViewModel. */
public final class MatchPickerController {
    private final Activity activity;
    private final ArenaSelectionViewModel model;
    private final ArenaCatalog catalog;
    private final ArenaPreviewLoader loader;
    private final List<Game> games;
    private final Consumer<Game> open;
    private final Handler handler = new Handler(Looper.getMainLooper());
    private final Runnable ticker = () -> refresh();
    private boolean resumed;
    private android.app.Dialog teamDialog;
    private DatePickerDialog dateDialog;

    public MatchPickerController(Activity activity, ArenaSelectionViewModel model, ArenaCatalog catalog,
                                 ArenaPreviewLoader loader, List<Game> games, Consumer<Game> open) {
        this.activity = activity; this.model = model; this.catalog = catalog;
        this.loader = loader; this.games = games; this.open = open;
        for (int id : new int[]{R.id.match_seven_days, R.id.match_today}) {
            Button chip = activity.findViewById(id);
            chip.setBackgroundTintList(new android.content.res.ColorStateList(new int[][]{{android.R.attr.state_selected},{}},
                    new int[]{activity.getColor(R.color.preview_accent),activity.getColor(R.color.preview_surface)}));
            chip.setTextColor(new android.content.res.ColorStateList(new int[][]{{android.R.attr.state_selected},{}},
                    new int[]{0xffffffff,activity.getColor(R.color.preview_text)}));
        }
        activity.findViewById(R.id.match_seven_days).setOnClickListener(v -> { model.matchList.sevenDays(); refresh(); });
        activity.findViewById(R.id.match_today).setOnClickListener(v -> { model.matchList.today(); refresh(); });
        activity.findViewById(R.id.match_clear).setOnClickListener(v -> { model.matchList.clear(); refresh(); });
        activity.findViewById(R.id.match_date).setOnClickListener(v -> pickDate());
        activity.findViewById(R.id.month_previous).setOnClickListener(v -> moveMonth(-1));
        activity.findViewById(R.id.month_next).setOnClickListener(v -> moveMonth(1));
        activity.findViewById(R.id.match_team).setOnClickListener(v -> pickTeam());
        activity.findViewById(R.id.remove_team).setOnClickListener(v -> { model.matchList.selectTeam(null); refresh(); });
        ((CompoundButton) activity.findViewById(R.id.match_home_only)).setOnCheckedChangeListener((button, checked) -> {
            boolean homeOnly = checked && model.matchList.teamId != null;
            if (model.matchList.homeOnly != homeOnly) { model.matchList.homeOnly = homeOnly; refresh(); }
        });
    }

    private java.util.function.Consumer<Game> seatAction;
    public void setSeatAction(java.util.function.Consumer<Game> action) { seatAction = action; }
    private void renderDays() {
        LinearLayout strip = activity.findViewById(R.id.match_day_strip);
        strip.removeAllViews();
        UiTheme dayPalette=UiTheme.resolve(catalog,new com.example.nbatickethub.data.ThemePreferences(activity).read(),null,false);
        Button all = new Button(activity); all.setText(R.string.pdf_all_7d); all.setTextSize(12); all.setAllCaps(false);
        boolean allSelected = model.matchList.range == MatchListState.Range.NEXT_SEVEN;
        styleDay(all,activity.getString(R.string.seat_filters_all),"7d",allSelected,dayPalette);
        all.setOnClickListener(v -> { model.matchList.sevenDays(); refresh(); }); LinearLayout.LayoutParams allParams=new LinearLayout.LayoutParams(dp(54),dp(72));allParams.rightMargin=dp(8);strip.addView(all,allParams);
        Calendar day = Calendar.getInstance(com.example.nbatickethub.data.NbaScheduleRepository.VIETNAM);
        for (int i = 0; i < 7; i++) {
            String key = MatchListState.dayKey(day.getTimeInMillis(), day.getTimeZone());
            Button button = new Button(activity);
            button.setAllCaps(false); button.setTextSize(12);
            button.setText(MatchListState.display(day.getTimeInMillis(), "EEE\ndd", day.getTimeZone()));
            boolean selected = model.matchList.range == MatchListState.Range.DAY && key.equals(model.matchList.selectedDay);
            button.setTextColor(selected ? com.example.nbatickethub.state.UiTheme.BACKGROUND : com.example.nbatickethub.state.UiTheme.TEXT);
            styleDay(button,MatchListState.display(day.getTimeInMillis(),"EEE",day.getTimeZone()),Integer.toString(day.get(Calendar.DAY_OF_MONTH)),selected,dayPalette);
            button.setOnClickListener(v -> { model.matchList.selectDay(key); refresh(); });
            LinearLayout.LayoutParams dayParams=new LinearLayout.LayoutParams(dp(54),dp(72));dayParams.rightMargin=dp(8);strip.addView(button,dayParams);
            day.add(Calendar.DAY_OF_YEAR, 1);
        }
    }
    private void styleDay(Button button,String title,String value,boolean selected,UiTheme palette) {
        button.setTag(R.id.month_grid,Boolean.TRUE);button.setSelected(selected);button.setPadding(0,0,0,0);button.setMinWidth(0);button.setMinimumWidth(0);
        android.text.SpannableString label=new android.text.SpannableString(title+"\n"+value+"\n\ufffc");
        label.setSpan(new android.text.style.AbsoluteSizeSpan(19,true),title.length()+1,title.length()+1+value.length(),0);
        label.setSpan(new android.text.style.StyleSpan(android.graphics.Typeface.BOLD),title.length()+1,title.length()+1+value.length(),0);
        label.setSpan(new android.text.style.ForegroundColorSpan(selected?palette.onAccent:UiTheme.TEXT),title.length()+1,title.length()+1+value.length(),0);
        // A drawable gives every indicator the same physical size, independent of font glyphs.
        android.graphics.drawable.GradientDrawable indicator=new android.graphics.drawable.GradientDrawable();
        indicator.setShape(android.graphics.drawable.GradientDrawable.OVAL);
        indicator.setColor(selected?palette.onAccent:palette.accent);
        int indicatorSize=Math.round(5.5f*activity.getResources().getDisplayMetrics().density);
        indicator.setBounds(0,0,indicatorSize,indicatorSize);
        // Keep the dot in the centered text block; bottom compound drawables are
        // anchored to the chip edge by TextView rather than to the last text line.
        label.setSpan(new android.text.style.ImageSpan(indicator,android.text.style.DynamicDrawableSpan.ALIGN_BASELINE),label.length()-1,label.length(),0);
        label.setSpan(new android.text.style.AbsoluteSizeSpan(8,true),label.length()-1,label.length(),0);
        button.setText(label);
        button.setCompoundDrawables(null,null,null,null);
        button.setLineSpacing(dp(2),1);
        button.setGravity(Gravity.CENTER);
        UiShapes.card(button,selected?palette.accent:UiTheme.RAISED,16,selected?palette.accent:UiTheme.DIVIDER);button.setTextColor(selected?palette.onAccent:UiTheme.MUTED);
    }
    public void resume() { resumed = true; refresh(); }
    public void pause() { resumed = false; handler.removeCallbacks(ticker); }
    public void close() { pause(); if (filtersDialog != null) filtersDialog.dismiss(); if (teamDialog != null) teamDialog.dismiss(); if (dateDialog != null) dateDialog.dismiss(); }

    public void refresh() {
        handler.removeCallbacks(ticker);
        if (resumed) { handler.postDelayed(ticker, nextRefresh()); }
        if (model.navigation.page != BrowseNavigation.Page.SCHEDULE) { return; }
        ScrollView scroll = activity.findViewById(R.id.game_picker);
        int scrollY = scroll.getScrollY();
        renderDays();
        renderMonth();
        UiShapes.card(activity.findViewById(R.id.calendar_filter_panel),activity.getColor(R.color.pdf_inset),20,UiTheme.DIVIDER);
        MatchListState state = model.matchList;
        TimeZone zone = com.example.nbatickethub.data.NbaScheduleRepository.VIETNAM; long now = System.currentTimeMillis();
        ArenaTheme selectedTeam = theme(state.teamId);
        Button team = activity.findViewById(R.id.match_team);
        team.setText(selectedTeam == null ? activity.getString(R.string.all_teams) : selectedTeam.name);
        team.setCompoundDrawablesRelativeWithIntrinsicBounds(selectedTeam == null ? null : badge(selectedTeam, 32), null, null, null);
        CompoundButton home = activity.findViewById(R.id.match_home_only);
        home.setVisibility(View.VISIBLE);
        if (state.teamId == null) state.homeOnly = false;
        home.setEnabled(state.teamId != null);
        home.setAlpha(state.teamId == null ? .45f : 1f);
        activity.findViewById(R.id.remove_team).setVisibility(state.teamId == null ? View.GONE : View.VISIBLE); home.setChecked(state.homeOnly);
        activity.findViewById(R.id.match_seven_days).setSelected(state.range == MatchListState.Range.NEXT_SEVEN);
        activity.findViewById(R.id.match_today).setSelected(state.range == MatchListState.Range.TODAY);
        String period = state.range == MatchListState.Range.NEXT_SEVEN ? activity.getString(R.string.next_seven_days)
                : state.range == MatchListState.Range.TODAY ? activity.getString(R.string.match_today)
                : state.range == MatchListState.Range.DAY ? state.selectedDay : activity.getString(R.string.all_upcoming);

        ((TextView) activity.findViewById(R.id.match_filter_summary)).setText(activity.getString(R.string.match_filter_summary,
                period, team.getText(), state.homeOnly ? activity.getString(R.string.home_only) : activity.getString(R.string.home_away), zone.getID()));
        LinearLayout cards = activity.findViewById(R.id.game_cards); cards.removeAllViews();
        List<Game> visible = state.filter(games, now, zone);
        activity.findViewById(R.id.match_empty).setVisibility(visible.isEmpty() ? View.VISIBLE : View.GONE);
        String lastDay = null;
        for (Game game : visible) {
            String day = MatchListState.dayKey(game.startsAtMillis, zone);
            if (!day.equals(lastDay)) {
                TextView group = new TextView(activity);
                group.setText(MatchListState.display(game.startsAtMillis, "EEEE, M/d", zone));
                group.setTextColor(activity.getColor(R.color.browse_text)); group.setTextSize(16);
                group.setTypeface(android.graphics.Typeface.DEFAULT_BOLD); group.setPadding(0, dp(16), 0, dp(8));
                cards.addView(group); lastDay = day;
            }
            cards.addView(card(game, zone));
        }
        // Restore at the same layout boundary as BrowseController. A posted old offset
        // can otherwise run after navigation restores the retained calendar offset.
        scroll.getViewTreeObserver().addOnPreDrawListener(new android.view.ViewTreeObserver.OnPreDrawListener() {
            @Override public boolean onPreDraw() {
                if (scroll.getViewTreeObserver().isAlive()) scroll.getViewTreeObserver().removeOnPreDrawListener(this);
                if (model.navigation.page == BrowseNavigation.Page.SCHEDULE) scroll.scrollTo(0, scrollY);
                return true;
            }
        });
    }

    private long nextRefresh() {
        long now = System.currentTimeMillis(), delay = 60000;
        for (Game game : games) if (game.startsAtMillis > now) delay = Math.min(delay, game.startsAtMillis - now + 1);
        return Math.max(1, delay);
    }

    private View card(Game game, TimeZone zone) {
        View card = activity.getLayoutInflater().inflate(R.layout.match_card, null);
        card.setTag(game.id);
        Runnable detail = () -> {
            model.matchListScroll = ((ScrollView) activity.findViewById(R.id.game_picker)).getScrollY(); open.accept(game);
        };
        MatchPoster.bind(activity, card, game, catalog, loader, activity.getString(R.string.browse_choose_seats), () -> { if (seatAction != null) seatAction.accept(game); else detail.run(); });
        card.setOnClickListener(v -> detail.run());
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(-1, -2); params.bottomMargin = dp(12); card.setLayoutParams(params);
        return card;
    }

    private void text(View parent, int id, String value, int color) { TextView view = parent.findViewById(id); view.setText(value); view.setTextColor(color); }
    private ArenaTheme theme(String id) { for (ArenaTheme theme : catalog.themes) if (theme.teamId.equals(id)) return theme; return null; }
    private TeamBadgeDrawable badge(ArenaTheme theme, int size) {
        return new TeamBadgeDrawable(loader.teamLogo(theme), theme.teamId.toUpperCase(Locale.ROOT), theme.primaryColor, dp(size));
    }
    private int dp(int value) { return Math.round(value * activity.getResources().getDisplayMetrics().density); }

    private void moveMonth(int amount) {
        Calendar day=Calendar.getInstance(com.example.nbatickethub.data.NbaScheduleRepository.VIETNAM);
        String month=model.matchList.calendarMonth;
        if(month!=null)day.set(Integer.parseInt(month.substring(0,4)),Integer.parseInt(month.substring(5,7))-1,1);
        day.add(Calendar.MONTH,amount);
        model.matchList.calendarMonth=MatchListState.dayKey(day.getTimeInMillis(),day.getTimeZone()).substring(0,7);
        model.matchList.selectDay(model.matchList.calendarMonth+"-01");refresh();
    }

    private void renderMonth() {
        MatchListState state=model.matchList;
        if(state.selectedDay!=null)state.calendarMonth=state.selectedDay.substring(0,7);
        if(state.calendarMonth==null)state.calendarMonth=MatchListState.dayKey(System.currentTimeMillis(),com.example.nbatickethub.data.NbaScheduleRepository.VIETNAM).substring(0,7);
        Calendar titleMonth=Calendar.getInstance(com.example.nbatickethub.data.NbaScheduleRepository.VIETNAM);
        titleMonth.clear();titleMonth.set(Integer.parseInt(state.calendarMonth.substring(0,4)),Integer.parseInt(state.calendarMonth.substring(5))-1,1,12,0);
        ((TextView)activity.findViewById(R.id.month_title)).setText(activity.getString(R.string.month_label,MatchListState.display(titleMonth.getTimeInMillis(),"MMMM yyyy",com.example.nbatickethub.data.NbaScheduleRepository.VIETNAM)));
        UiShapes.card(activity.findViewById(R.id.month_calendar_card),UiTheme.SURFACE,20,UiTheme.DIVIDER);
        ((TextView) activity.findViewById(R.id.month_legend)).setText(state.teamId == null
                ? R.string.month_all_legend : R.string.month_home_away_legend);
        GridLayout grid=activity.findViewById(R.id.month_grid);grid.removeAllViews();
        for(String title:activity.getResources().getStringArray(R.array.month_weekdays)){
            TextView label=new TextView(activity);label.setText(title);label.setTextSize(10);label.setTextColor(UiTheme.MUTED);label.setGravity(Gravity.CENTER);
            GridLayout.LayoutParams lp=new GridLayout.LayoutParams();lp.width=0;lp.height=dp(30);lp.columnSpec=GridLayout.spec(GridLayout.UNDEFINED,1f);grid.addView(label,lp);
        }
        Map<String,List<Game>> monthGames=MonthCalendar.index(games,state.teamId,state.homeOnly);
        for(String day:MonthCalendar.days(state.calendarMonth)){
            Button cell=new Button(activity);cell.setTag(R.id.month_grid,Boolean.TRUE);cell.setAllCaps(false);cell.setTextSize(10);cell.setPadding(dp(1),dp(3),dp(1),dp(3));cell.setMinimumWidth(0);cell.setMinWidth(0);
            String text="";
            List<Game> matches = day == null ? Collections.emptyList()
                    : monthGames.getOrDefault(day, Collections.emptyList());
            boolean away = matches.size() == 1 && state.teamId != null
                    && state.teamId.equals(matches.get(0).awayTeamId);
            int teamColor = UiTheme.DIVIDER;
            if(day!=null){
                text=Integer.toString(Integer.parseInt(day.substring(8)));
                if (matches.size() == 1) {
                    Game game = matches.get(0);
                    String colorTeam = state.teamId == null || away ? game.homeTeamId : game.awayTeamId;
                    teamColor = calendarTeamColor(colorTeam);
                    text += "\n" + (away ? "@" : "") + colorTeam.toUpperCase(Locale.ROOT)
                            + "\n" + (game.startsAtMillis == 0 ? "TBD" : MatchListState.display(
                            game.startsAtMillis, "HH:mm", com.example.nbatickethub.data.NbaScheduleRepository.VIETNAM));
                } else if (!matches.isEmpty()) {
                    text += "\n" + activity.getString(R.string.month_game_count, matches.size()) + "\n\ufffc \ufffc";
                }
                String location = matches.size() == 1 && state.teamId != null
                        ? activity.getString(away ? R.string.month_away_game : R.string.month_home_game) : "";
                cell.setContentDescription(day + " / " + text.replace('\n', ' ').replace("\ufffc", "") + " / " + location);
                cell.setTag(day);
                cell.setSelected(day.equals(state.selectedDay));
                cell.setOnClickListener(v->{state.selectDay(day);refresh();});
            }else cell.setEnabled(false);
            android.text.SpannableString dayText=new android.text.SpannableString(text);
            int firstLine=text.indexOf('\n');if(firstLine<0)firstLine=text.length();
            if(firstLine>0){
                dayText.setSpan(new android.text.style.AbsoluteSizeSpan(11,true),0,firstLine,0);
                dayText.setSpan(new android.text.style.StyleSpan(android.graphics.Typeface.BOLD),0,firstLine,0);
            }
            if(firstLine<text.length())dayText.setSpan(new android.text.style.AbsoluteSizeSpan(9,true),firstLine,text.length(),0);
            if (matches.size() > 1) {
                int countEnd = text.indexOf('\n', firstLine + 1);
                dayText.setSpan(new android.text.style.AbsoluteSizeSpan(8,true), firstLine + 1, countEnd, 0);
            }
            if (matches.size() > 1) {
                int dotsStart = text.indexOf('\ufffc');
                for (int i = 0; i < Math.min(2, matches.size()); i++) {
                    android.graphics.drawable.GradientDrawable dot = new android.graphics.drawable.GradientDrawable();
                    dot.setShape(android.graphics.drawable.GradientDrawable.OVAL);
                    dot.setColor(calendarTeamColor(matches.get(i).homeTeamId));
                    dot.setStroke(dp(1), androidx.core.graphics.ColorUtils.blendARGB(
                            calendarTeamColor(matches.get(i).homeTeamId), UiTheme.TEXT, .5f));
                    dot.setBounds(0, 0, dp(5), dp(5));
                    dayText.setSpan(new android.text.style.ImageSpan(dot), dotsStart + i * 2, dotsStart + i * 2 + 1, 0);
                }
            }
            cell.setText(dayText);cell.setGravity(Gravity.TOP|Gravity.START);cell.setPadding(dp(3),dp(6),dp(1),dp(3));
            cell.setIncludeFontPadding(false);
            cell.setLineSpacing(dp(3), 1);
            boolean selected=day!=null&&day.equals(state.selectedDay);
            int fill = activity.getColor(R.color.pdf_inset);
            int border = UiTheme.DIVIDER;
            if (matches.size() == 1) {
                fill = androidx.core.graphics.ColorUtils.blendARGB(fill, teamColor, away ? .15f : .38f);
                border = androidx.core.graphics.ColorUtils.blendARGB(teamColor, UiTheme.TEXT, away ? .25f : .45f);
            }
            UiShapes.card(cell, fill, 8, 0);
            android.graphics.drawable.GradientDrawable surface = UiShapes.rounded(activity, fill, 8, 0);
            if (away) surface.setStroke(dp(1), border, dp(3), dp(2));
            else surface.setStroke(dp(1), border);
            if (selected) {
                // An outer white ring stays independent of the home/away inner border.
                android.graphics.drawable.GradientDrawable ring = UiShapes.rounded(activity, fill, 8, 0);
                ring.setStroke(dp(2), UiTheme.TEXT);
                android.graphics.drawable.LayerDrawable layers = new android.graphics.drawable.LayerDrawable(
                        new android.graphics.drawable.Drawable[]{ring, surface});
                layers.setLayerInset(1, dp(3), dp(3), dp(3), dp(3));
                cell.setBackground(layers);
            } else cell.setBackground(surface);
            cell.setTextColor(UiTheme.TEXT);
            GridLayout.LayoutParams lp=new GridLayout.LayoutParams();lp.width=0;lp.height=dp(72);lp.columnSpec=GridLayout.spec(GridLayout.UNDEFINED,1f);lp.setMargins(dp(1),dp(1),dp(1),dp(1));grid.addView(cell,lp);
        }
    }

    private int calendarTeamColor(String teamId) {
        ArenaTheme team = theme(teamId);
        return team == null ? UiTheme.MUTED : team.primaryColor;
    }

    private void pickDate() {
        Calendar value = Calendar.getInstance(com.example.nbatickethub.data.NbaScheduleRepository.VIETNAM);
        if (model.matchList.selectedDay != null) {
            String[] parts = model.matchList.selectedDay.split("-");
            value.set(Integer.parseInt(parts[0]), Integer.parseInt(parts[1]) - 1, Integer.parseInt(parts[2]));
        }
        dateDialog = new DatePickerDialog(activity, (picker, year, month, day) -> {
            model.matchList.selectDay(String.format(Locale.ROOT, "%04d-%02d-%02d", year, month + 1, day)); refresh();
        }, value.get(Calendar.YEAR), value.get(Calendar.MONTH), value.get(Calendar.DAY_OF_MONTH));
        dateDialog.show();
    }

    private com.google.android.material.bottomsheet.BottomSheetDialog filtersDialog;
    private void showFilters() {
        if (filtersDialog != null) filtersDialog.dismiss();
        filtersDialog = new com.google.android.material.bottomsheet.BottomSheetDialog(activity);
        LinearLayout panel = new LinearLayout(activity); panel.setOrientation(LinearLayout.VERTICAL); panel.setPadding(dp(20), dp(20), dp(20), dp(24)); panel.setBackgroundColor(com.example.nbatickethub.state.UiTheme.SURFACE);
        TextView title = new TextView(activity); title.setText(R.string.calendar_filters); title.setTextSize(20); title.setTypeface(null, android.graphics.Typeface.BOLD); title.setTextColor(com.example.nbatickethub.state.UiTheme.TEXT); panel.addView(title);
        ArenaTheme selected = theme(model.matchList.teamId);
        Button team = new Button(activity); team.setAllCaps(false); team.setText(selected == null ? activity.getString(R.string.all_teams) : selected.name); team.setTextColor(com.example.nbatickethub.state.UiTheme.TEXT);
        team.setBackground(UiShapes.rounded(activity, activity.getColor(R.color.pdf_teal_bg), 20, activity.getColor(R.color.pdf_teal_line)));
        team.setOnClickListener(v -> pickTeam()); panel.addView(team, new LinearLayout.LayoutParams(-1, dp(48)));
        androidx.appcompat.widget.SwitchCompat home = new androidx.appcompat.widget.SwitchCompat(activity); home.setText(R.string.home_only); home.setTextColor(com.example.nbatickethub.state.UiTheme.TEXT); home.setChecked(model.matchList.teamId != null && model.matchList.homeOnly); home.setEnabled(model.matchList.teamId != null); home.setOnCheckedChangeListener((v, checked) -> { model.matchList.homeOnly = checked; refresh(); }); panel.addView(home, new LinearLayout.LayoutParams(-1, dp(56)));
        Button clear = new Button(activity); clear.setText(R.string.clear_filter); clear.setTextColor(com.example.nbatickethub.state.UiTheme.EMBER); clear.setAllCaps(false); clear.setOnClickListener(v -> { model.matchList.clear(); refresh(); filtersDialog.dismiss(); }); panel.addView(clear, new LinearLayout.LayoutParams(-1, dp(48)));
        filtersDialog.setContentView(panel); filtersDialog.show();
    }
    private void pickTeam() {
        if (teamDialog != null) teamDialog.dismiss();
        teamDialog = new ScheduleTeamSheet(activity, catalog, loader, model.matchList.teamId, id -> {
            model.matchList.selectTeam(id);
            refresh();
        }).show();
    }
}
