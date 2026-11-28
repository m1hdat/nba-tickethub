package com.example.nbatickethub.ui.arena;

import android.app.Activity;
import android.app.Dialog;
import android.content.res.ColorStateList;
import android.view.*;
import android.widget.*;
import com.google.android.material.bottomsheet.BottomSheetBehavior;
import com.google.android.material.snackbar.Snackbar;
import com.example.nbatickethub.R;
import com.example.nbatickethub.model.*;
import com.example.nbatickethub.state.*;
import java.math.BigDecimal;
import java.text.NumberFormat;
import java.util.*;

/** Section browsing and ticket preview share one scroll surface; confirmation is explicit. */
public final class SeatSheetController {
    private final Activity activity;
    private final ArenaSelectionViewModel model;
    private final View sheet, stage, header;
    private final BottomSheetBehavior<View> behavior;
    private final SeatListView list;
    private final LinearLayout body;
    private final TicketAdapter adapter = new TicketAdapter();
    private final SeatPerspectiveView preview;
    private ArenaRenderData data;
    private CourtRenderData court;
    private String lastPreviewId, scrollKey;
    private Dialog largePreview;
    private boolean restoring;
    private boolean fullscreen;
    private ViewGroup dockParent;
    private ViewGroup.LayoutParams dockParams;
    private int dockIndex;
    public boolean isFullscreen() { return fullscreen; }
    public void setFullscreen(boolean full) {
        if (full == fullscreen || (full && data == null)) return;
        fullscreen = full;
        if (full) {
            dockParent = (ViewGroup) sheet.getParent(); dockParams = sheet.getLayoutParams(); dockIndex = dockParent.indexOfChild(sheet);
            behavior.setDraggable(false); dockParent.removeView(sheet);
            ((FrameLayout) activity.findViewById(R.id.main)).addView(sheet, new FrameLayout.LayoutParams(-1, -1));
            body.setOrientation(LinearLayout.VERTICAL);
            header.setLayoutParams(new LinearLayout.LayoutParams(-1, -2));
            list.setLayoutParams(new LinearLayout.LayoutParams(-1, 0, 1));
            sheet.setVisibility(View.VISIBLE); model.sheetExpanded = true;
        } else {
            ((ViewGroup) sheet.getParent()).removeView(sheet); dockParent.addView(sheet, dockIndex, dockParams);
            behavior.setDraggable(true); layoutPanel(stage.getWidth(), stage.getHeight());
            sheet.post(() -> behavior.setState(model.sheetExpanded ? BottomSheetBehavior.STATE_EXPANDED : BottomSheetBehavior.STATE_COLLAPSED));
        }
        UiShapes.card(sheet, UiTheme.SURFACE, full ? 0 : 24, UiTheme.DIVIDER);
        activity.findViewById(R.id.sheet_fullscreen).setContentDescription(activity.getString(full ? R.string.sheet_return_map : R.string.sheet_fullscreen));
        ((Button) activity.findViewById(R.id.toggle_sheet)).setText(model.sheetExpanded ? R.string.collapse_details : R.string.details);
    }
    private com.example.nbatickethub.state.UiTheme palette;
    public void setUiPalette(com.example.nbatickethub.state.UiTheme value) {
        palette = value;
        list.setIndicatorColor(value.accent);
        sheet.setForegroundTintList(ColorStateList.valueOf((value.accent & 0x00ffffff) | 0x66000000));
        adapter.notifyDataSetChanged();
    }

    public SeatSheetController(Activity activity, ArenaSelectionViewModel model, ArenaView arena) {
        this.activity = activity; this.model = model;
        sheet = activity.findViewById(R.id.seat_sheet); stage = activity.findViewById(R.id.arena_stage);
        behavior = BottomSheetBehavior.from(sheet); behavior.setPeekHeight(dp(96));
        UiShapes.card(sheet, UiTheme.SURFACE, 24, UiTheme.DIVIDER);
        list = activity.findViewById(R.id.selected_list);
        body = activity.findViewById(R.id.ticket_body);
        header = activity.getLayoutInflater().inflate(R.layout.section_sheet_header, list, false);
        preview = header.findViewById(R.id.seat_perspective);
        body.addView(header, 0); list.setAdapter(adapter);
        stage.addOnLayoutChangeListener((v,l,t,r,b,ol,ot,or,ob) -> layoutPanel(r-l, b-t));
        behavior.addBottomSheetCallback(new BottomSheetBehavior.BottomSheetCallback() {
            @Override public void onSlide(View view, float offset) { }
            @Override public void onStateChanged(View view, int state) {
                if (fullscreen) return;
                if (state == BottomSheetBehavior.STATE_EXPANDED || state == BottomSheetBehavior.STATE_COLLAPSED) {
                    model.sheetExpanded = state == BottomSheetBehavior.STATE_EXPANDED;
                    ((Button) activity.findViewById(R.id.toggle_sheet)).setText(model.sheetExpanded ? R.string.collapse_details : R.string.details);
                }
            }
        });
        activity.findViewById(R.id.toggle_sheet).setOnClickListener(v -> { if (model.sheetExpanded) collapse(); else expand(); });
        activity.findViewById(R.id.sheet_fullscreen).setOnClickListener(v -> setFullscreen(!fullscreen));
        activity.findViewById(R.id.change_seat).setOnClickListener(v -> { model.selection.beginReplace(); model.changed(); expand(); });
        activity.findViewById(R.id.cancel_change).setOnClickListener(v -> { model.selection.cancelReplace(); model.changed(); });
        activity.findViewById(R.id.toggle_seat).setOnClickListener(v -> {
            if (data == null) { return; }
            ArenaSelection.Result result = model.selection.confirm();
            if (result == ArenaSelection.Result.UNAVAILABLE) { message(R.string.blocked_seat); }
            model.changed();
        });
        header.findViewById(R.id.clear_selection).setOnClickListener(v -> { model.selection.clearSelection(); model.changed(); });
        preview.setOnClickListener(v -> openLargePreview());
        header.findViewById(R.id.fullscreen_view).setOnClickListener(v -> openLargePreview());
        list.setOnItemClickListener((parent, view, position, id) -> {
            int index = position - list.getHeaderViewsCount();
            if (index < 0 || index >= adapter.ids.size()) { return; }
            String seatId = adapter.ids.get(index);
            model.selection.preview(seatId);
            if (isDemo()) model.selection.focus(seatId);
            model.changed();
        });
        list.setOnScrollListener(new AbsListView.OnScrollListener() {
            @Override public void onScrollStateChanged(AbsListView view, int state) { }
            @Override public void onScroll(AbsListView view, int first, int visible, int total) {
                if (!restoring && scrollKey != null && list.getChildCount() > 0) {
                    model.ticketScroll.put(scrollKey, new int[]{first, list.getChildAt(0).getTop()});
                }
            }
        });
    }
    private void layoutPanel(int width, int height) {
        if (fullscreen) return;
        if (width <= 0 || height <= 0) { return; }
        boolean landscape = width > height * 1.3f;
        boolean demo = isDemo();
        boolean compact = landscape || height < dp(500);
        int summaryHeight = dp(compact ? 64 : 88);
        int actionsHeight = demo ? 0 : dp(compact ? 48 : 56);
        ViewGroup.LayoutParams params = sheet.getLayoutParams();
        int w = landscape ? Math.min(dp(680), Math.round(width * .72f)) : -1;
        int h = demo ? Math.round(height * .55f) : landscape ? Math.round(height * .80f) : Math.min(dp(480), Math.round(height * (model.selection.candidateId() == null ? .55f : .80f)));
        // In landscape the map remains interactive beside the end-aligned sheet.
        // Reserve a complete ticket row instead of letting fixed chrome consume it.
        if (landscape) h = Math.min(height, Math.max(h, summaryHeight + actionsHeight + dp(72)));
        else {
            View map = activity.findViewById(R.id.arena_view);
            // Stage also contains filters and legend. Leave actual Canvas exposed,
            // rather than counting those controls as the remaining map area.
            int mapTop = height - map.getHeight();
            if (map.getHeight() > 0) h = Math.min(h, Math.max(0, height - mapTop - dp(48)));
        }
        if (params.width != w || params.height != h) { params.width = w; params.height = h; sheet.setLayoutParams(params); }
        ((View) header.findViewById(R.id.selection_outside).getParent()).setVisibility(compact ? View.GONE : View.VISIBLE);
        header.findViewById(R.id.seat_details).setVisibility(compact || model.selection.candidateId() == null ? View.GONE : View.VISIBLE);
        LinearLayout previewRow = (LinearLayout) ((LinearLayout) header).getChildAt(0);
        LinearLayout previewActions = (LinearLayout) previewRow.getChildAt(1);
        previewActions.getChildAt(0).setVisibility(compact ? View.GONE : View.VISIBLE);
        LinearLayout.LayoutParams previewRowParams = (LinearLayout.LayoutParams) previewRow.getLayoutParams();
        int previewGap = dp(compact ? 4 : 12);
        if (previewRowParams.bottomMargin != previewGap) {
            previewRowParams.bottomMargin = previewGap; previewRow.setLayoutParams(previewRowParams);
        }
        ViewGroup.LayoutParams image = preview.getLayoutParams();
        LinearLayout panel = (LinearLayout) sheet;
        ViewGroup.LayoutParams summary = panel.getChildAt(0).getLayoutParams();
        ViewGroup.LayoutParams actions = panel.getChildAt(2).getLayoutParams();
        panel.getChildAt(2).setVisibility(demo ? View.GONE : View.VISIBLE);
        if (summary.height != summaryHeight) { summary.height = summaryHeight; panel.getChildAt(0).setLayoutParams(summary); }
        if (actions.height != actionsHeight) { actions.height = actionsHeight; panel.getChildAt(2).setLayoutParams(actions); }
        body.setOrientation(landscape ? LinearLayout.HORIZONTAL : LinearLayout.VERTICAL);
        int previewWidth = landscape ? Math.min(Math.round(w * .44f), Math.max(dp(100), Math.round((h - summaryHeight - actionsHeight - dp(24)) * 16f / 9))) : width;
        LinearLayout.LayoutParams headerParams = (LinearLayout.LayoutParams) header.getLayoutParams();
        int headerWidth = landscape ? previewWidth : -1, headerHeight = landscape ? -1 : -2;
        if (headerParams.width != headerWidth || headerParams.height != headerHeight) {
            headerParams.width = headerWidth; headerParams.height = headerHeight; header.setLayoutParams(headerParams);
        }
        LinearLayout.LayoutParams listParams = (LinearLayout.LayoutParams) list.getLayoutParams();
        int listWidth = landscape ? 0 : -1, listHeight = landscape ? -1 : 0;
        if (listParams.width != listWidth || listParams.height != listHeight) {
            listParams.width = listWidth; listParams.height = listHeight; listParams.weight = 1; list.setLayoutParams(listParams);
        }
        int imageWidth = dp(104), imageHeight = Math.round(imageWidth * 9f / 16);
        // This callback runs during layout. Reapplying unchanged params schedules another
        // layout forever and prevents input/instrumentation from reaching an idle frame.
        if (image.width != imageWidth || image.height != imageHeight) {
            image.width = imageWidth; image.height = imageHeight; preview.setLayoutParams(image);
        }
    }

    private boolean isDemo() { return com.example.nbatickethub.data.mock.RubricDemo.isDemo(model.selection.game()); }

    public void setData(ArenaRenderData value, CourtRenderData graphics) {
        if (fullscreen && value == null) setFullscreen(false);
        data = value; court = graphics; lastPreviewId = null;
        if (value == null) {
            scrollKey = null;
            adapter.ids = Collections.emptyList(); adapter.notifyDataSetChanged();
            preview.setPerspective(null, null);
            sheet.setVisibility(View.INVISIBLE); return;
        }
        boolean expanded = model.sheetExpanded;
        render(); sheet.post(() -> { layoutPanel(stage.getWidth(), stage.getHeight()); if (expanded) expand(); else collapse(); });
    }
    public void setAccent(int color, int ink) {
        for (int id : new int[]{R.id.change_seat, R.id.toggle_seat}) {
            Button button = activity.findViewById(id);
            button.setBackgroundTintList(ColorStateList.valueOf(color)); button.setTextColor(ink);
        }
    }
    public void expand() {
        if (data == null || (!isDemo() && model.selection.browsingSection() == null)) return;
        sheet.setVisibility(View.VISIBLE);
        if (!fullscreen) behavior.setState(BottomSheetBehavior.STATE_EXPANDED);
        model.sheetExpanded = true;
        // Restored Behavior can already be expanded, so no state callback will fire.
        ((Button) activity.findViewById(R.id.toggle_sheet)).setText(R.string.collapse_details);
    }
    public void collapse() {
        model.sheetExpanded = false;
        if (fullscreen) setFullscreen(false);
        behavior.setState(BottomSheetBehavior.STATE_COLLAPSED);
        ((Button) activity.findViewById(R.id.toggle_sheet)).setText(R.string.details);
    }
    public void message(int resource) { Snackbar.make(stage, resource, Snackbar.LENGTH_SHORT).show(); }

    public void render() {
        if (data == null) { return; }
        ArenaSelection state = model.selection;
        String sectionId = state.browsingSection();
        if (isDemo()) {
            if (fullscreen && state.selectedIds().isEmpty() && state.candidateId() == null) setFullscreen(false);
            sheet.setVisibility(state.selectedIds().isEmpty() && state.candidateId() == null ? View.INVISIBLE : View.VISIBLE);
            String candidate = state.candidateId();
            header.setVisibility(candidate == null ? View.GONE : View.VISIBLE);
            header.findViewById(R.id.clear_selection).setVisibility(View.GONE);
            if (candidate != null) {
                preview.setPerspective(data.perspective(candidate), court);
                preview.setEnabled(true);
                ((TextView) header.findViewById(R.id.seat_details)).setText(describe(candidate) + " / " + money(state.offer(candidate).price.amountMinor));
                ((TextView) header.findViewById(R.id.selection_outside)).setText(activity.getString(R.string.simulated_view_title));
            }
            ((TextView) activity.findViewById(R.id.selection_summary)).setText(activity.getString(R.string.sheet_your_seats, state.selectedIds().size()));
            ((TextView) activity.findViewById(R.id.sheet_subtitle)).setText(money(state.totalMinor()));
            adapter.ids = new ArrayList<>(state.selectedIds()); adapter.notifyDataSetChanged();
            activity.findViewById(R.id.toggle_seat).setVisibility(View.GONE);
            activity.findViewById(R.id.change_seat).setVisibility(View.GONE);
            activity.findViewById(R.id.cancel_change).setVisibility(View.GONE);
            return;
        }
        header.setVisibility(View.VISIBLE);
        header.findViewById(R.id.seat_perspective).setVisibility(View.VISIBLE);
        header.findViewById(R.id.fullscreen_view).setVisibility(View.VISIBLE);
        sheet.setVisibility(sectionId == null ? View.INVISIBLE : View.VISIBLE);
        if (sectionId == null && fullscreen) setFullscreen(false);
        if (sectionId == null) { return; }
        Section section = data.dataset().sections.get(sectionId);
        List<String> ids = state.tickets();
        long minimum = Long.MAX_VALUE;
        for (String id : ids) { if (state.available(id)) minimum = Math.min(minimum, state.offer(id).price.amountMinor); }
        String title = minimum == Long.MAX_VALUE ? activity.getString(R.string.section_no_tickets, section.code)
                : activity.getString(R.string.section_from, section.code, money(minimum));
        ((TextView) activity.findViewById(R.id.selection_summary)).setText(activity.getString(R.string.pdf_section_title, section.code));
        ((TextView) activity.findViewById(R.id.sheet_subtitle)).setText(activity.getString(R.string.pdf_section_subtitle, minimum == Long.MAX_VALUE ? "-" : money(minimum), ids.size()));
        ((TextView) header.findViewById(R.id.selection_outside)).setText(activity.getString(R.string.pdf_section_subtitle, minimum == Long.MAX_VALUE ? "-" : money(minimum), ids.size()));
        activity.findViewById(R.id.cancel_change).setVisibility(state.replacingId() == null ? View.GONE : View.VISIBLE);
        activity.findViewById(R.id.change_seat).setEnabled(state.focusedId() != null && state.replacingId() == null && state.selectedIds().contains(state.focusedId()));
        String candidate = state.candidateId();
        boolean selected = candidate != null && state.selectedIds().contains(candidate);
        Button confirm = activity.findViewById(R.id.toggle_seat);
        confirm.setEnabled(candidate != null && state.available(candidate) && state.matches(candidate) && !selected);
        confirm.setText(selected ? R.string.status_selected : R.string.confirm_seat);
        confirm.setVisibility(candidate == null ? View.INVISIBLE : View.VISIBLE);
        confirm.setAlpha(confirm.isEnabled() ? 1 : .45f);
        View change = activity.findViewById(R.id.change_seat);
        change.setVisibility(state.selectedIds().isEmpty() ? View.INVISIBLE : View.VISIBLE);
        change.setAlpha(change.isEnabled() ? 1 : .45f);
        String representative = state.representative();
        if (representative == null) {
            for (Seat seat : data.dataset().seatOrder) {
                if (sectionId.equals(data.dataset().rows.get(seat.rowId).sectionId)) { representative = seat.id; break; }
            }
        }
        header.findViewById(R.id.seat_details).setVisibility(candidate == null || stage.getWidth() > stage.getHeight() * 1.3f || stage.getHeight() < dp(500) ? View.GONE : View.VISIBLE);
        ((TextView) header.findViewById(R.id.seat_details)).setText(candidate == null ? title : describe(candidate) + " · " + money(state.offer(candidate).price.amountMinor));
        if (!Objects.equals(lastPreviewId, representative)) {
            preview.setPerspective(representative == null ? null : data.perspective(representative), court); lastPreviewId = representative;
            layoutPanel(stage.getWidth(), stage.getHeight());
        }
        preview.setEnabled(representative != null);
        String key = data.arenaId() + ":" + sectionId + ":" + state.category() + ":" + state.budget();
        boolean newSection = !key.equals(scrollKey);
        if (!adapter.ids.equals(ids)) { adapter.ids = ids; adapter.notifyDataSetChanged(); }
        else { adapter.notifyDataSetChanged(); }
        if (newSection) {
            scrollKey = key; restoring = true;
            int[] saved = model.ticketScroll.get(key);
            list.setSelectionFromTop(saved == null ? 0 : saved[0], saved == null ? 0 : saved[1]);
            list.post(() -> restoring = false);
        }
    }
    public void openLargePreview() {
        if (data == null || model.selection.representative() == null) { return; }
        largePreview = new Dialog(activity);
        LinearLayout content = new LinearLayout(activity); content.setOrientation(LinearLayout.VERTICAL); content.setPadding(dp(20),dp(20),dp(20),dp(20));
        UiShapes.card(content,UiTheme.BACKGROUND,26,UiTheme.DIVIDER);
        LinearLayout top = new LinearLayout(activity); top.setGravity(Gravity.CENTER_VERTICAL);
        TextView label = new TextView(activity); label.setText(activity.getString(R.string.view_context, activity.getString(R.string.simulated_view_title), describe(model.selection.representative()))); label.setTextColor(UiTheme.TEXT); label.setTextSize(16);
        top.addView(label,new LinearLayout.LayoutParams(0,-2,1));
        Button close = new Button(activity); close.setText(R.string.fullscreen_close); close.setOnClickListener(v -> largePreview.dismiss()); top.addView(close,new LinearLayout.LayoutParams(-2,dp(48))); content.addView(top);
        SeatPerspectiveView large = new SeatPerspectiveView(activity); large.setPerspective(data.perspective(model.selection.representative()), court);
        int width = Math.min(dp(900),activity.getResources().getDisplayMetrics().widthPixels-dp(24));
        int imageHeight = Math.min(Math.round((width-dp(40))*9f/16),activity.getResources().getDisplayMetrics().heightPixels-dp(200));
        LinearLayout.LayoutParams imageParams = new LinearLayout.LayoutParams(-1,Math.max(dp(100),imageHeight)); imageParams.topMargin=dp(16); content.addView(large,imageParams);
        UiSurfaces.tint(content,palette == null ? UiTheme.resolve(null,new UiTheme.Settings(null,false),null,false) : palette);
        largePreview.setContentView(content); largePreview.show(); largePreview.getWindow().setBackgroundDrawableResource(android.R.color.transparent);
        largePreview.getWindow().setLayout(width,-2);
    }
    public void close() { if (fullscreen) setFullscreen(false); if (largePreview != null) largePreview.dismiss(); }
    private int dp(float value) { return Math.round(value * activity.getResources().getDisplayMetrics().density); }
    private String describe(String id) {
        Seat seat = data.dataset().seats.get(id); SeatRow row = data.dataset().rows.get(seat.rowId);
        return activity.getString(R.string.selection_row, data.dataset().sections.get(row.sectionId).code, row.rowLabel, seat.positionNumber);
    }
    private String money(long minor) {
        NumberFormat format = NumberFormat.getCurrencyInstance(Locale.US);
        Currency currency = Currency.getInstance(model.selection.currency()); format.setCurrency(currency);
        return format.format(BigDecimal.valueOf(minor, currency.getDefaultFractionDigits()));
    }
    private final class TicketAdapter extends BaseAdapter {
        private List<String> ids = Collections.emptyList();
        @Override public int getCount() { return ids.size(); }
        @Override public String getItem(int position) { return ids.get(position); }
        @Override public long getItemId(int position) { return position; }
        @Override public View getView(int position, View recycled, ViewGroup parent) {
            View row = recycled == null ? activity.getLayoutInflater().inflate(R.layout.selection_item, parent, false) : recycled;
            String id = getItem(position); ArenaSelection state = model.selection;
            Seat seat = data.dataset().seats.get(id);
            Section section = data.dataset().sections.get(data.dataset().rows.get(seat.rowId).sectionId);
            String status = activity.getString(state.available(id) ? R.string.available_plain : state.offer(id).baseStatus == SeatStatus.BOOKED ? R.string.booked_plain : R.string.locked_plain);
            TextView text = row.findViewById(R.id.selection_item_text);
            text.setText(activity.getString(R.string.pdf_short_ticket, activity.getString(R.string.pdf_seat_row, data.dataset().rows.get(seat.rowId).rowLabel, seat.positionNumber), activity.getString(state.ticketCategory(id) == Section.Category.VIP ? R.string.seat_type_vip : state.ticketCategory(id) == Section.Category.STANDING ? R.string.seat_type_standing : R.string.seat_type_standard), status));
            ((TextView) row.findViewById(R.id.selection_item_price)).setText(money(state.offer(id).price.amountMinor));
            TextView indicator = row.findViewById(R.id.selection_indicator); indicator.setText(state.selectedIds().contains(id) ? "\u2713" : "");
            UiShapes.card(indicator, state.selectedIds().contains(id) ? activity.getColor(R.color.pdf_ok) : UiTheme.RAISED, 6, UiTheme.DIVIDER);
            String rowText = text.getText().toString();
            String price = money(state.offer(id).price.amountMinor);
            int start = rowText.indexOf(price);
            android.text.SpannableString emphasis = new android.text.SpannableString(rowText);
            int lineEnd = rowText.indexOf('\n');
            if (lineEnd > 0) {
                emphasis.setSpan(new android.text.style.StyleSpan(android.graphics.Typeface.BOLD),0,lineEnd,0);
                emphasis.setSpan(new android.text.style.AbsoluteSizeSpan(12,true),lineEnd,rowText.length(),0);
            }
            if (start >= 0) {
                emphasis.setSpan(new android.text.style.StyleSpan(android.graphics.Typeface.BOLD), start, start + price.length(), 0);
                emphasis.setSpan(new android.text.style.ForegroundColorSpan(palette == null ? com.example.nbatickethub.state.UiTheme.EMBER : palette.accentText), start, start + price.length(), 0);
            }
            text.setText(emphasis);
            text.setTextSize(14); text.setTextColor(com.example.nbatickethub.state.UiTheme.TEXT);
            UiShapes.card(row, state.selectedIds().contains(id) ? activity.getColor(R.color.pdf_ok_bg) : UiTheme.RAISED, 14, state.selectedIds().contains(id) ? activity.getColor(R.color.pdf_ok) : UiTheme.DIVIDER);
            row.setAlpha(state.available(id) ? 1f : .55f);
            if (palette != null) UiSurfaces.tint(row, palette);
            Button remove = row.findViewById(R.id.selection_item_remove);
            remove.setVisibility(state.selectedIds().contains(id) ? View.VISIBLE : View.GONE);
            remove.setOnClickListener(v -> { state.remove(id); model.changed(); });
            return row;
        }
    }
}
