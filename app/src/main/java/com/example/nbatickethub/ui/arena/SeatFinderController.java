package com.example.nbatickethub.ui.arena;

import android.app.Dialog;
import android.content.res.ColorStateList;
import android.os.Handler;
import android.os.Looper;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.*;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;
import com.example.nbatickethub.R;
import com.example.nbatickethub.data.*;
import com.example.nbatickethub.model.*;
import com.example.nbatickethub.state.*;
import com.google.android.material.bottomsheet.BottomSheetDialog;
import com.google.android.material.chip.*;
import java.math.BigDecimal;
import java.text.NumberFormat;
import java.util.*;
import java.util.concurrent.*;

/** One draft-only filter panel; existing adjacency and SQLite revalidation are reused. */
public final class SeatFinderController implements AutoCloseable {
    private final AppCompatActivity activity;
    private final ArenaSelectionViewModel model;
    private final ArenaView view;
    private final SeatSheetController sheet;
    private final AccountScope.Lease sessionLease;
    private final ExecutorService worker = Executors.newSingleThreadExecutor();
    private final Handler main = new Handler(Looper.getMainLooper());
    private Dialog panel;
    private int generation;
    private boolean closed;
    private Runnable saveDraft;
    private int accent = UiTheme.EMBER, ink = 0xff000000, accentText = UiTheme.EMBER;
    public void setAccent(int value) { accent = value; ink = androidx.core.graphics.ColorUtils.calculateLuminance(value) > .179 ? 0xff000000 : 0xffffffff; }
    public void setUiPalette(UiTheme value) { accent = value.accent; ink = value.onAccent; accentText = value.accentText; }
    public void saveState() { if (saveDraft != null && panel != null && panel.isShowing()) saveDraft.run(); }
    public SeatFinderController(AppCompatActivity activity, ArenaSelectionViewModel model, ArenaView view, SeatSheetController sheet) {
        this.activity = activity; this.model = model; this.view = view; this.sheet = sheet;
        sessionLease = AccountScope.capture(activity);
        activity.findViewById(R.id.suggest_seats).setOnClickListener(v -> show(true));
    }
    private int dp(int n) { return Math.round(n * activity.getResources().getDisplayMetrics().density); }
    private TextView text(LinearLayout parent, String value) {
        TextView label = new TextView(activity); label.setText(value); label.setTextColor(UiTheme.TEXT);
        label.setPadding(dp(8), dp(6), dp(8), dp(6)); parent.addView(label); return label;
    }
    private void styleButton(Button button, boolean primary) {
        button.setAllCaps(false); button.setTextSize(14); button.setMinHeight(dp(48));
        button.setMinWidth(0); button.setMinimumWidth(0); button.setPadding(dp(12),0,dp(12),0);
        button.setBackgroundTintList(null); UiShapes.card(button, primary ? accent : UiTheme.BACKGROUND, 16, primary ? accent : UiTheme.DIVIDER);
        button.setTextColor(primary ? ink : UiTheme.TEXT);
    }
    private Button button(LinearLayout parent, int label) {
        Button button = new Button(activity); button.setText(label); parent.addView(button); styleButton(button, true); return button;
    }
    private String money(long minor) {
        NumberFormat format = NumberFormat.getCurrencyInstance(Locale.US);
        format.setCurrency(Currency.getInstance(model.selection.currency()));
        return format.format(BigDecimal.valueOf(minor, 2));
    }
    public void show() { show(!"filter".equals(model.finderDraft.get("mode"))); }
    public void show(boolean together) {
        android.util.Log.d("SeatFilters", "open together="+together+" restoring="+model.finderOpen);
        ArenaSelection state = model.selection;
        if (state.game() == null || !state.game().id.equals(model.matchId)) return;
        boolean restoring = model.finderOpen && state.game().id.equals(model.finderDraft.get("match"));
        Map<String,String> saved = restoring ? new HashMap<>(model.finderDraft) : Collections.emptyMap();
        final boolean[] restoreSearch = {restoring && together};
        if (panel != null && panel.isShowing()) panel.dismiss();
        final String matchId = state.game().id;
        final ArenaDataset dataset = state.dataset();
        model.finderOpen = true;
        panel = new BottomSheetDialog(activity);
        panel.setOwnerActivity(activity);
        if (panel.getWindow() != null) panel.getWindow().setWindowAnimations(0);
        LinearLayout root = (LinearLayout) activity.getLayoutInflater().inflate(R.layout.seat_filters_sheet, null);
        final EditText people = root.findViewById(R.id.finder_people_input);
        people.setText(restoring ? saved.get("people") : "2");
        final EditText budget = new EditText(activity);
        budget.setId(R.id.finder_budget_input); budget.setInputType(android.text.InputType.TYPE_CLASS_NUMBER | android.text.InputType.TYPE_NUMBER_FLAG_DECIMAL);
        budget.setTextColor(UiTheme.TEXT); budget.setHintTextColor(UiTheme.MUTED); budget.setHint(R.string.finder_unlimited);
        budget.setTextSize(14); budget.setSingleLine(); budget.setHint(R.string.ui_custom_max_price);
        budget.setPadding(dp(12),0,dp(12),0); UiShapes.card(budget,activity.getColor(R.color.pdf_inset),14,UiTheme.DIVIDER);
        String initialBudget = restoring ? saved.get("budget") : state.budget() == Long.MAX_VALUE ? "" : BigDecimal.valueOf(state.budget(),2).stripTrailingZeros().toPlainString();
        budget.setText(initialBudget);
        // Custom values remain editable; presets cover the common maximum prices.
        ChipGroup prices = root.findViewById(R.id.seat_price_chips);
        ((LinearLayout) prices.getParent()).addView(budget, ((LinearLayout) prices.getParent()).indexOfChild(prices) + 1, new LinearLayout.LayoutParams(-1,dp(48)));
        budget.setContentDescription(activity.getString(R.string.seat_filters_price));
        people.setBackgroundColor(android.graphics.Color.TRANSPARENT); people.setTextSize(16);
        final String[] selectedType = {restoring ? saved.get("category") : state.category()};
        Spinner level = root.findViewById(R.id.seat_draft_level), section = root.findViewById(R.id.seat_draft_section);
        List<String> levels = new ArrayList<>(), levelNames = new ArrayList<>(), sections = new ArrayList<>();
        levels.add(null); levelNames.add(activity.getString(R.string.seat_filters_all_levels));
        for (ArenaLevel item : dataset.levels.values()) { levels.add(item.id); levelNames.add(item.code); }
        level.setAdapter(UiSurfaces.spinner(activity, levelNames));
        level.setSelection(Math.max(0, levels.indexOf(restoring ? saved.get("level") : state.levelId())));
        final String[] sectionValue = {restoring ? saved.get("section") : state.sectionId()};
        final boolean[] binding = {true};
        Runnable bindSections = () -> {
            List<String> names = new ArrayList<>(); sections.clear(); sections.add(null); names.add(activity.getString(R.string.seat_filters_all_sections));
            String selectedLevel = levels.get(level.getSelectedItemPosition());
            for (Section item : dataset.sections.values()) if (selectedLevel == null || selectedLevel.equals(item.levelId)) { sections.add(item.id); names.add(item.code); }
            section.setAdapter(UiSurfaces.spinner(activity, names));
            section.setSelection(Math.max(0, sections.indexOf(sectionValue[0])));
        };
        bindSections.run();
        final String[] boundLevel = {levels.get(level.getSelectedItemPosition())};
        final String[] boundSection = {sections.get(Math.max(0,section.getSelectedItemPosition()))};
        TextView message = root.findViewById(R.id.finder_message);
        LinearLayout results = root.findViewById(R.id.finder_results);
        Button search = root.findViewById(R.id.finder_search_button);
        for (int id : new int[]{R.id.seat_filters_close,R.id.seat_draft_clear,R.id.seat_people_minus,R.id.seat_people_plus}) styleButton(root.findViewById(id),false);
        styleButton(search,true);
        UiShapes.card(root.findViewById(R.id.seat_people_row),UiTheme.RAISED,16,UiTheme.DIVIDER);
        UiShapes.card(level,UiTheme.BACKGROUND,14,UiTheme.DIVIDER); UiShapes.card(section,UiTheme.BACKGROUND,14,UiTheme.DIVIDER);
        saveDraft = () -> {
            Map<String,String> draft=model.finderDraft; draft.put("match",matchId); draft.put("mode",together ? "together" : "filter");
            draft.put("people",people.getText().toString()); draft.put("budget",budget.getText().toString());
            draft.put("category",selectedType[0]); draft.put("level",levels.get(level.getSelectedItemPosition()));
            draft.put("section",sections.get(Math.max(0,section.getSelectedItemPosition())));
        };
        Runnable update = () -> {
            if(binding[0]) return;
            saveDraft.run(); results.removeAllViews();
            try {
                int count = Integer.parseInt(people.getText().toString());
                if (count < 1 || count > 12) throw new IllegalArgumentException();
                String raw=budget.getText().toString().trim();
                long max=raw.isEmpty() ? Long.MAX_VALUE : new BigDecimal(raw).movePointRight(2).longValueExact();
                SeatFinder.Request request=new SeatFinder.Request(count,max,levels.get(level.getSelectedItemPosition()),sections.get(Math.max(0,section.getSelectedItemPosition())),selectedType[0],SeatFinder.Priority.PRICE);
                search.setEnabled(false); int token=++generation;
                worker.execute(() -> {
                    int matching=SeatFilters.count(dataset,matchId,request);
                    main.post(() -> { if(!active(token,matchId)) return;
                        search.setEnabled(true); search.setText(activity.getString(together ? R.string.seat_filters_find_n : R.string.seat_filters_show,together ? count : matching));
                        message.setText(matching == 0 ? activity.getString(R.string.seat_filters_empty) : activity.getString(R.string.seat_filters_matches,matching));
                        if (restoreSearch[0]) { restoreSearch[0] = false; search.performClick(); }
                    });
                });
            } catch(IllegalArgumentException | ArithmeticException error) { search.setEnabled(false); message.setText(R.string.finder_invalid); }
        };
        ChipGroup types=root.findViewById(R.id.seat_type_chips);
        types.setChipSpacingHorizontal(dp(6)); types.setChipSpacingVertical(dp(6));
        prices.setChipSpacingHorizontal(dp(6)); prices.setChipSpacingVertical(dp(6));
        String[] typeValues={null,"COURTSIDE","LOWER","CLUB","UPPER","STANDING","VIP","STANDARD"};
        int[] typeLabels={R.string.seat_filters_all,R.string.seat_filters_courtside,R.string.seat_filters_lower,R.string.seat_filters_club,R.string.seat_filters_upper,R.string.seat_filters_standing,R.string.seat_filters_vip,R.string.seat_filters_standard};
        List<Chip> typeButtons=new ArrayList<>(), priceButtons=new ArrayList<>();
        Runnable paint = () -> {
            for(int i=0;i<typeButtons.size();i++) paintChip(typeButtons.get(i),Objects.equals(typeValues[i],selectedType[0]));
            for(Chip chip:priceButtons) paintChip(chip,Objects.equals(chip.getTag(),budget.getText().toString()));
        };
        for(int i=0;i<typeValues.length;i++) {
            final String value=typeValues[i]; Chip chip=new Chip(activity); chip.setText(typeLabels[i]); chip.setMinHeight(dp(48)); chip.setEnsureMinTouchTargetSize(true); chip.setCheckable(false);
            chip.setEnabled(!"CLUB".equals(value));
            if("CLUB".equals(value)) chip.setContentDescription(activity.getString(R.string.seat_filters_club_unknown));
            types.addView(chip); typeButtons.add(chip);
            chip.setOnClickListener(v -> { selectedType[0]=value; paint.run(); update.run(); });
        }
        for(String value:new String[]{"100","250","500",""}) {
            Chip chip=new Chip(activity); chip.setText(value.isEmpty() ? activity.getString(R.string.seat_filters_any) : "$"+value); chip.setTag(value); chip.setMinHeight(dp(48)); chip.setEnsureMinTouchTargetSize(true); prices.addView(chip); priceButtons.add(chip);
            chip.setOnClickListener(v -> budget.setText(value));
        }
        TextWatcher watcher=new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s,int start,int count,int after) { }
            @Override public void onTextChanged(CharSequence s,int start,int before,int count) { paint.run(); update.run(); }
            @Override public void afterTextChanged(Editable e) { }
        };
        people.addTextChangedListener(watcher); budget.addTextChangedListener(watcher);
        level.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override public void onNothingSelected(AdapterView<?> p) { }
            @Override public void onItemSelected(AdapterView<?> p,View v,int position,long id) {
                if(binding[0]) return;
                String value=levels.get(level.getSelectedItemPosition());
                if(Objects.equals(boundLevel[0],value)) return;
                boundLevel[0]=value;
                sectionValue[0]=sections.get(Math.max(0,section.getSelectedItemPosition()));
                binding[0]=true; bindSections.run(); boundSection[0]=sections.get(Math.max(0,section.getSelectedItemPosition())); binding[0]=false; update.run();
            }
        });
        section.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override public void onNothingSelected(AdapterView<?> p) { }
            @Override public void onItemSelected(AdapterView<?> p,View v,int position,long id) {
                if(binding[0])return;
                String value=sections.get(Math.max(0,section.getSelectedItemPosition()));
                if(Objects.equals(boundSection[0],value))return;
                boundSection[0]=value;update.run();
            }
        });
        root.findViewById(R.id.seat_people_minus).setOnClickListener(v -> step(people,-1));
        root.findViewById(R.id.seat_people_plus).setOnClickListener(v -> step(people,1));
        root.findViewById(R.id.seat_filters_close).setOnClickListener(v -> panel.dismiss());
        root.findViewById(R.id.seat_draft_clear).setOnClickListener(v -> {
            binding[0]=true; selectedType[0]=null; budget.setText(""); people.setText("2"); sectionValue[0]=null;
            level.setSelection(0); bindSections.run(); boundLevel[0]=null; boundSection[0]=null; binding[0]=false; paint.run(); update.run();
        });
        search.setOnClickListener(v -> {
            saveDraft.run();
            final SeatFinder.Request request;
            try {
                int count = Integer.parseInt(people.getText().toString().trim());
                String raw = budget.getText().toString().trim();
                long max = raw.isEmpty() ? Long.MAX_VALUE : new BigDecimal(raw).movePointRight(2).longValueExact();
                request = new SeatFinder.Request(count, max, levels.get(level.getSelectedItemPosition()), sections.get(section.getSelectedItemPosition()),
                        selectedType[0], SeatFinder.Priority.PRICE);
            } catch (IllegalArgumentException | ArithmeticException error) { message.setText(R.string.finder_invalid); return; }
            if (!together) {
                state.filterLevel(request.levelId); state.filterSection(request.sectionId);
                state.filterTickets(request.category, request.budget); model.changed(); panel.dismiss(); return;
            }
            int token = ++generation; results.removeAllViews(); search.setEnabled(false); message.setText(R.string.booking_loading);
            worker.execute(() -> {
                try (BookingStore store = new BookingStore(activity.getApplicationContext(), sessionLease.owner)) {
                    ArenaDataset fresh = store.overlay(dataset, dataset.games.get(matchId));
                    List<SeatFinder.Suggestion> found = new SeatFinder().find(fresh, matchId, request);
                    main.post(() -> {
                        if (!active(token, matchId)) return;
                        search.setEnabled(true);
                        int matching = SeatFilters.count(fresh, matchId, request);
                        message.setText(found.isEmpty() ? matching == 0 ? activity.getString(R.string.seat_filters_empty)
                                : activity.getString(R.string.seat_filters_no_group, matching, request.people)
                                : activity.getString(R.string.finder_results));
                        for (SeatFinder.Suggestion result : found) {
                            StringBuilder label = new StringBuilder();
                            for (String id : result.ids) label.append(BookingStore.seatLabel(fresh, id)).append(" · ").append(money(fresh.inventory.get(matchId).get(id).price.amountMinor)).append('\n');
                            label.append(activity.getString(R.string.booking_total, money(result.total))).append('\n')
                                    .append(activity.getString(request.priority == SeatFinder.Priority.PRICE ? R.string.finder_reason_price : R.string.finder_reason_court));
                            if (request.people > 1) label.append('\n').append(activity.getString(R.string.finder_reason_group));
                            TextView card = text(results, label.toString()); card.setBackgroundColor(UiTheme.RAISED);
                            card.setOnClickListener(tap -> {
                                state.preview(result.ids.get(0)); model.changed();
                                view.focusSeat(result.ids.get(0));
                                // Existing sheet contains the Canvas perspective and the 6A continue action.
                                sheet.openLargePreview();
                            });
                            Button select = button(results, request.people > 1 ? R.string.finder_select_group : R.string.confirm_seat);
                            if (results.getChildCount() == 2) { card.setId(R.id.finder_preview_first); select.setId(R.id.finder_select_first); }
                            select.setOnClickListener(tap -> {
                                select.setEnabled(false);
                                worker.execute(() -> {
                                    try (BookingStore check = new BookingStore(activity.getApplicationContext(), sessionLease.owner)) {
                                        ArenaDataset latest = check.overlay(dataset, dataset.games.get(matchId));
                                        main.post(() -> {
                                            if (!active(token, matchId)) return;
                                            boolean ok = state.selectSuggestion(result, id -> latest.inventory.get(matchId).get(id).baseStatus == SeatStatus.AVAILABLE);
                                            if (ok) {
                                                state.filterLevel(request.levelId); state.filterSection(request.sectionId); state.filterTickets(request.category, request.budget);
                                                model.changed(); panel.dismiss(); sheet.expand();
                                            }
                                            else { results.removeAllViews(); message.setText(R.string.finder_conflict); }
                                        });
                                    } catch (Exception error) { failure(token, matchId, message, select); }
                                });
                            });
                        }
                    });
                } catch (Exception error) { failure(token, matchId, message, search); }
            });
        });
        panel.setContentView(root);
        panel.setOnDismissListener(d -> {
            android.util.Log.d("SeatFilters", "dismiss current="+(panel==d)+" closed="+closed);
            if (panel != d) return;
            generation++;
            panel = null;
            if(!closed) { model.finderOpen=false; model.finderDraft.clear(); }
        });
        panel.show();
        BottomSheetDialog dialog=(BottomSheetDialog)panel;
        UiShapes.card(root, UiTheme.SURFACE, 28, UiTheme.DIVIDER);
        android.graphics.drawable.GradientDrawable sheetBackground = (android.graphics.drawable.GradientDrawable) root.getBackground();
        float radius=dp(28); sheetBackground.setCornerRadii(new float[]{radius,radius,radius,radius,0,0,0,0});
        UiSurfaces.fitSheet(dialog, root, .84f);
        paint.run(); binding[0]=false; update.run();
        if(together) root.findViewById(R.id.seat_filters_scroll).post(() -> {
            root.findViewById(R.id.seat_people_row).requestRectangleOnScreen(new android.graphics.Rect(0,0,root.getWidth(),dp(64)),false);
        });
    }
    private void paintChip(Chip chip, boolean selected) {
        chip.setTextSize(12); chip.setChipMinHeight(dp(44));
        chip.setCheckable(true); chip.setCheckedIconVisible(true); chip.setChecked(selected);
        chip.setCheckedIcon(androidx.appcompat.content.res.AppCompatResources.getDrawable(activity,R.drawable.ic_check_small));
        chip.setCheckedIconTint(ColorStateList.valueOf(accentText));
        chip.setChipBackgroundColor(ColorStateList.valueOf(selected ? androidx.core.graphics.ColorUtils.blendARGB(UiTheme.SURFACE,accent,.18f) : UiTheme.BACKGROUND));
        chip.setChipStrokeColor(ColorStateList.valueOf(selected ? accent : UiTheme.DIVIDER)); chip.setChipStrokeWidth(dp(1));
        chip.setTextColor(chip.isEnabled() ? selected ? accentText : UiTheme.TEXT : UiTheme.MUTED);
        chip.setAlpha(chip.isEnabled() ? 1 : .4f);
        chip.setChipCornerRadius(dp(16));
    }
    private void step(EditText people,int delta) {
        int count; try { count=Integer.parseInt(people.getText().toString()); } catch(NumberFormatException error) { count=2; }
        people.setText(String.valueOf(Math.max(1,Math.min(12,count+delta))));
    }
    private boolean active(int token, String matchId) {
        return !closed && sessionLease.isCurrent(activity) && token == generation && panel != null && panel.isShowing() && matchId.equals(model.matchId);
    }
    private void failure(int token, String matchId, TextView message, Button button) {
        main.post(() -> { if(active(token,matchId)) { message.setText(R.string.finder_error); button.setEnabled(true); } });
    }
    @Override public void close() { closed=true; generation++; if(panel!=null) panel.dismiss(); worker.shutdownNow(); main.removeCallbacksAndMessages(null); }
}
