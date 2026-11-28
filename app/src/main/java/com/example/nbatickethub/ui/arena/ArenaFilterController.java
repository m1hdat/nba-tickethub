package com.example.nbatickethub.ui.arena;

import android.app.Activity;
import android.view.View;
import android.widget.Button;
import com.example.nbatickethub.R;
import com.example.nbatickethub.state.*;
import com.google.android.material.chip.*;
import android.content.res.ColorStateList;
import java.math.BigDecimal;

/** Applied conditions only. The shared sheet owns a separate draft. */
public final class ArenaFilterController {
    private final Activity activity;
    private final ArenaSelectionViewModel model;
    private final Button open, clear;
    private final ChipGroup chips;
    private UiTheme palette;
    private ArenaRenderData data;

    public ArenaFilterController(Activity activity, ArenaSelectionViewModel model, SeatFinderController finder) {
        this.activity=activity; this.model=model;
        open=activity.findViewById(R.id.seat_filters_open); clear=activity.findViewById(R.id.clear_filter);
        chips=activity.findViewById(R.id.seat_applied_chips);
        open.setOnClickListener(v -> finder.show(false));
        clear.setOnClickListener(v -> { if(data!=null) { model.selection.clearFilter(); model.changed(); } });
    }
    public void setUiPalette(UiTheme value) { palette=value; refresh(); }
    public void setData(ArenaRenderData value) { data=value; open.setEnabled(value!=null); refresh(); }
    public static int typeLabel(String value) {
        if(value==null) return R.string.seat_filters_all;
        switch(value) {
            case "COURTSIDE": return R.string.seat_filters_courtside;
            case "LOWER": return R.string.seat_filters_lower;
            case "UPPER": return R.string.seat_filters_upper;
            case "STANDING": return R.string.seat_filters_standing;
            case "VIP": return R.string.seat_filters_vip;
            default: return R.string.seat_filters_standard;
        }
    }
    public void refresh() {
        chips.removeAllViews();
        if(data!=null) {
            ArenaSelection state=model.selection;
            if(state.category()!=null) chip(activity.getString(typeLabel(state.category())), () -> state.filterTickets(null,state.budget()));
            if(state.budget()!=Long.MAX_VALUE) chip(activity.getString(R.string.seat_filters_max,BigDecimal.valueOf(state.budget(),2).stripTrailingZeros().toPlainString()), () -> state.filterTickets(state.category(),Long.MAX_VALUE));
            if(state.levelId()!=null) chip(data.dataset().levels.get(state.levelId()).code, () -> state.filterLevel(null));
            if(state.sectionId()!=null) chip(data.dataset().sections.get(state.sectionId()).code, () -> state.filterSection(null));
        }
        int count=chips.getChildCount(); open.setText(activity.getString(R.string.seat_filters_count,count));
        chips.setVisibility(count>0 ? View.VISIBLE : View.GONE); clear.setVisibility(count>0 ? View.VISIBLE : View.GONE);
        int accent=palette==null ? UiTheme.EMBER : palette.accent;
        int text=palette==null ? UiTheme.TEXT : palette.accentText;
        open.setAllCaps(false); open.setTextSize(13); open.setBackgroundTintList(null);
        UiShapes.card(open,UiTheme.SURFACE,16,count>0 ? accent : UiTheme.DIVIDER); open.setTextColor(count>0 ? text : UiTheme.TEXT);
        clear.setAllCaps(false); clear.setTextSize(12); clear.setBackgroundTintList(null); clear.setBackgroundColor(android.graphics.Color.TRANSPARENT); clear.setTextColor(UiTheme.MUTED);
        Button together=activity.findViewById(R.id.suggest_seats); together.setAllCaps(false); together.setTextSize(13); together.setBackgroundTintList(null);
        UiShapes.card(together,UiTheme.SURFACE,16,UiTheme.DIVIDER); together.setTextColor(UiTheme.TEXT);
    }
    private void chip(String label, Runnable remove) {
        Chip chip=new Chip(activity); chip.setText(activity.getString(R.string.seat_filters_chip,label));
        chip.setContentDescription(activity.getString(R.string.seat_filters_remove,label));
        int accent=palette==null ? UiTheme.EMBER : palette.accent;
        chip.setTextColor(palette==null ? UiTheme.TEXT : palette.accentText);
        chip.setChipBackgroundColor(ColorStateList.valueOf(androidx.core.graphics.ColorUtils.blendARGB(UiTheme.SURFACE,accent,.18f)));
        chip.setChipStrokeColor(ColorStateList.valueOf(accent)); chip.setChipStrokeWidth(activity.getResources().getDisplayMetrics().density);
        chip.setEnsureMinTouchTargetSize(true); chips.addView(chip);
        chip.setOnClickListener(v -> { remove.run(); model.changed(); });
    }
}
