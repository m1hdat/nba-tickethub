package com.example.nbatickethub.ui.arena;

import android.app.Dialog;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.view.*;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.ColorUtils;
import androidx.lifecycle.ViewModelProvider;
import com.example.nbatickethub.R;
import com.example.nbatickethub.data.*;
import com.example.nbatickethub.model.ArenaTheme;
import com.example.nbatickethub.state.*;
import org.json.*;
import java.math.BigDecimal;
import java.text.NumberFormat;
import java.util.*;

/** Native Views checkout and stored ticket cards; no payment or account surface. */
public final class BookingController implements AutoCloseable {
    private final AppCompatActivity activity;
    private final ArenaSelectionViewModel arena;
    private final BookingViewModel model;
    private final ArenaCatalog catalog;
    private final Runnable refreshArena, showTickets;
    private Dialog dialog;
    private LinearLayout content;
    private Button confirm, back;
    private String renderedOrder;
    private TextView dialogTitle, dialogSubtitle;
    private Runnable backHome = () -> { };
    public void setBackHomeAction(Runnable action) { backHome = action; }
    private UiTheme palette(String home, boolean booking) {
        return UiTheme.resolve(catalog, new ThemePreferences(activity).read(), home, booking);
    }
    private boolean emptyTickets, ticketsNavStyled;
    private android.graphics.drawable.Drawable originalTicketsNavBackground;
    public void applyUiTheme() {
        if (emptyTickets && arena.navigation.page == BrowseNavigation.Page.TICKETS) {
            if (!ticketsNavStyled) originalTicketsNavBackground = activity.findViewById(R.id.browse_nav).getBackground();
            AccountTicketUi.navigation(activity);
            ticketsNavStyled = true;
        } else if (ticketsNavStyled) {
            View nav = activity.findViewById(R.id.browse_nav);
            nav.setBackground(originalTicketsNavBackground);
            UiSurfaces.tint(nav, palette(null, false));
            ticketsNavStyled = false;
        }
        if (dialog != null && dialog.getWindow() != null && model.draft != null) {
            android.view.View root = dialog.getWindow().getDecorView();
            root.setBackgroundColor(UiTheme.BACKGROUND);
            UiSurfaces.tint(root, palette(model.draft.optString("homeTeamId"), true));
        }
    }
    public BookingController(AppCompatActivity activity, ArenaSelectionViewModel arena, ArenaCatalog catalog, ArenaPreviewLoader ticketLoader,
                             Runnable refreshArena, Runnable showTickets) {
        this.activity = activity; this.arena = arena; this.catalog = catalog; this.ticketLoader = ticketLoader;
        this.refreshArena = refreshArena; this.showTickets = showTickets;
        model = new ViewModelProvider(activity).get(BookingViewModel.class);
        activity.findViewById(R.id.booking_continue).setOnClickListener(v -> {
            if (arena.selection.game() != null && arena.selection.game().id.equals(arena.matchId)) {
                model.begin(arena.selection.dataset(), arena.selection.game(), arena.selection.selectedIds());
            }
        });
        model.changes.observe(activity, revision -> render());
    }
    private Runnable accountAction = () -> { };
    public void setAccountAction(Runnable action) { accountAction = action; }
    public void tickets() { renderTickets(); model.loadOrders(); renderTickets(); }
    public void selectionChanged() {
        activity.findViewById(R.id.booking_continue).setVisibility(View.VISIBLE);
        ((TextView) activity.findViewById(R.id.dock_count)).setText(activity.getString(R.string.pdf_seat_count, arena.selection.selectedIds().size()));
        ((TextView) activity.findViewById(R.id.dock_total)).setText(arena.selection.game() == null ? activity.getString(R.string.pdf_zero_total) : money(arena.selection.totalMinor(), arena.selection.currency()));
        activity.findViewById(R.id.booking_continue).setEnabled(!arena.selection.selectedIds().isEmpty() && !model.busy);
    }
    private ArenaTheme theme(JSONObject order) {
        for (ArenaTheme theme : catalog.themes) if (theme.teamId.equals(order.optString("homeTeamId"))) return theme;
        return null;
    }
    private String money(long minor, String currency) {
        NumberFormat format = NumberFormat.getCurrencyInstance(Locale.US);
        format.setCurrency(Currency.getInstance(currency)); format.setMinimumFractionDigits(2); format.setMaximumFractionDigits(2);
        return format.format(BigDecimal.valueOf(minor, 2));
    }
    private TextView text(LinearLayout parent, String value, int size, boolean bold) {
        TextView view = new TextView(activity); view.setText(value); view.setTextSize(size);
        view.setTextColor(UiTheme.TEXT);
        if (bold) view.setTypeface(null, android.graphics.Typeface.BOLD);
        view.setPadding(dp(8), dp(8), dp(8), dp(8)); parent.addView(view); return view;
    }
    private LinearLayout column() { LinearLayout layout = new LinearLayout(activity); layout.setOrientation(LinearLayout.VERTICAL); return layout; }
    private TextView ticketLabel(LinearLayout parent, String value, int size, boolean strong) {
        TextView view = text(parent, value, size, strong); view.setPadding(0, 0, 0, 0); return view;
    }
    private void card(LinearLayout parent, JSONObject order, boolean saved) {
        ArenaTheme home = TicketTeams.find(catalog.themes, order.optString("homeTeamId"), order.optString("match"), false);
        ArenaTheme away = TicketTeams.find(catalog.themes, order.optString("awayTeamId"), order.optString("match"), true);
        if (away == null && arena.sampleGames != null) for (com.example.nbatickethub.model.Game game : arena.sampleGames) if (game.id.equals(order.optString("matchId")))
            for (ArenaTheme t : catalog.themes) if (t.teamId.equals(game.awayTeamId)) away = t;
        LinearLayout card = column(); UiShapes.card(card, activity.getColor(R.color.pdf_card), 24, activity.getColor(R.color.pdf_card_line)); card.setClipToOutline(true);
        LinearLayout.LayoutParams cp = new LinearLayout.LayoutParams(-1, -2); cp.bottomMargin = dp(18); parent.addView(card, cp);
        android.widget.FrameLayout banner = new android.widget.FrameLayout(activity);
        banner.setBackground(new TicketSplit(away == null ? UiTheme.SURFACE : away.primaryColor, home == null ? UiTheme.RAISED : home.primaryColor));
        card.addView(banner, new LinearLayout.LayoutParams(-1, dp(116)));
        LinearLayout logos = new LinearLayout(activity); logos.setGravity(android.view.Gravity.CENTER);
        if (away != null) { android.widget.ImageView image = new android.widget.ImageView(activity); image.setImageDrawable(MatchPoster.badge(activity, nullSafeLoader(), away, 52)); image.setContentDescription(away.name); logos.addView(image, new LinearLayout.LayoutParams(dp(52), dp(52))); }
        TextView versus = new TextView(activity); versus.setText(R.string.ticket_versus); versus.setTextSize(11); versus.setTypeface(null, android.graphics.Typeface.BOLD); versus.setGravity(android.view.Gravity.CENTER); versus.setTextColor(UiTheme.TEXT); UiShapes.card(versus, UiTheme.BACKGROUND, 99, UiTheme.DIVIDER); LinearLayout.LayoutParams iconParams = new LinearLayout.LayoutParams(dp(34), dp(34)); iconParams.setMargins(dp(16), 0, dp(16), 0); logos.addView(versus, iconParams);
        if (home != null) { android.widget.ImageView image = new android.widget.ImageView(activity); image.setImageDrawable(MatchPoster.badge(activity, nullSafeLoader(), home, 52)); image.setContentDescription(home.name); logos.addView(image, new LinearLayout.LayoutParams(dp(52), dp(52))); }
        banner.addView(logos, new android.widget.FrameLayout.LayoutParams(-1, -1));
        LinearLayout body = column(); body.setPadding(dp(20), dp(16), dp(20), dp(10)); card.addView(body);
        if (!saved) { TextView label = ticketLabel(body, activity.getString(R.string.pdf_review).toUpperCase(Locale.ROOT), 11, true); label.setTextColor(activity.getColor(R.color.pdf_ok)); }
        String matchup = away != null && home != null ? TeamDirectory.nickname(away.teamId, away.name) + " @ " + TeamDirectory.nickname(home.teamId, home.name) : order.optString("match");
        TextView title = ticketLabel(body, matchup, 23, true); title.setPadding(0, dp(8), 0, dp(8));
        String time = order.optLong("startsAt") > 0 ? MatchListState.display(order.optLong("startsAt"), "EEE M/d Â· h:mm a", com.example.nbatickethub.data.NbaScheduleRepository.VIETNAM) : order.optString("time");
        ticketLabel(body, time, 13, false).setTextColor(UiTheme.MUTED);
        String venueName = order.optString("venue");
        if (venueName.toLowerCase(Locale.ROOT).startsWith("demo")) venueName = activity.getString(R.string.demo_title);
        TextView venue = ticketLabel(body, venueName.toUpperCase(Locale.ROOT), 12, true); venue.setTextColor(palette(order.optString("homeTeamId"), true).accentText); venue.setPadding(0, dp(4), 0, dp(12)); venue.setTag("accent-text");
        JSONArray tickets = order.optJSONArray("tickets");
        if (tickets != null) for (int i = 0; i < tickets.length(); i++) {
            JSONObject ticket = tickets.optJSONObject(i); if (ticket == null) continue;
            String[] values = ticket.optString("label").split("/");
            LinearLayout boxes = new LinearLayout(activity); body.addView(boxes);
            int[] labels = {R.string.pdf_section, R.string.pdf_row, R.string.pdf_seat};
            for (int k = 0; k < 3; k++) { LinearLayout box = column(); box.setPadding(dp(9), dp(9), dp(6), dp(9)); UiShapes.card(box, activity.getColor(R.color.pdf_inset), 12, 0); ticketLabel(box, activity.getString(labels[k]), 9, true).setTextColor(UiTheme.MUTED); ticketLabel(box, k < values.length ? values[k].trim() : "", 14, true); LinearLayout.LayoutParams bp = new LinearLayout.LayoutParams(0, -2, 1); bp.setMargins(0, 0, dp(k < 2 ? 8 : 0), 0); boxes.addView(box, bp); }
        }
        LinearLayout total = new LinearLayout(activity); total.setGravity(android.view.Gravity.CENTER_VERTICAL); total.setPadding(0, dp(18), 0, dp(18)); body.addView(total);
        TextView label = new TextView(activity); label.setText(R.string.pdf_total); label.setTextColor(UiTheme.MUTED); label.setTextSize(13); total.addView(label, new LinearLayout.LayoutParams(0, -2, 1));
        TextView price = new TextView(activity); price.setText(money(order.optLong("total"), order.optString("currency"))); price.setTextSize(26); price.setTypeface(null, android.graphics.Typeface.BOLD); price.setTextColor(UiTheme.TEXT); total.addView(price);
        View tear = new View(activity); tear.setBackgroundColor(activity.getColor(R.color.pdf_line3)); card.addView(tear, new LinearLayout.LayoutParams(-1, dp(1)));
        LinearLayout stub = column(); stub.setPadding(dp(20), dp(14), dp(20), dp(14)); stub.setBackgroundColor(activity.getColor(R.color.pdf_stub)); card.addView(stub);
        TextView demo = ticketLabel(stub, activity.getString(R.string.pdf_demo_mode), 12, true); demo.setTextColor(activity.getColor(R.color.pdf_stub_ink));
        TextView notice = ticketLabel(stub, activity.getString(R.string.pdf_demo_stub), 11, false); notice.setTextColor(activity.getColor(R.color.pdf_stub_ink));
        TextView code = ticketLabel(stub, activity.getString(R.string.booking_order, order.optString("id")), 9, false); code.setTypeface(android.graphics.Typeface.MONOSPACE); code.setTextColor(activity.getColor(R.color.pdf_stub_ink)); code.setSingleLine(); code.setEllipsize(android.text.TextUtils.TruncateAt.END);
    }
    private final ArenaPreviewLoader ticketLoader;
    private ArenaPreviewLoader nullSafeLoader() { return ticketLoader; }
    private static final class TicketSplit extends android.graphics.drawable.Drawable {
        private final android.graphics.Paint paint = new android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG);
        private final android.graphics.Path split = new android.graphics.Path();
        private final int away, home;
        TicketSplit(int away, int home) { this.away = away; this.home = home; }
        @Override protected void onBoundsChange(android.graphics.Rect b) { split.reset(); split.moveTo(b.left, b.top); split.lineTo(b.left + b.width() * .55f, b.top); split.lineTo(b.left + b.width() * .45f, b.bottom); split.lineTo(b.left, b.bottom); split.close(); }
        @Override public void draw(android.graphics.Canvas c) { paint.setColor(home); c.drawRect(getBounds(), paint); paint.setColor(away); c.drawPath(split, paint); }
        @Override public void setAlpha(int a) { paint.setAlpha(a); }
        @Override public void setColorFilter(android.graphics.ColorFilter f) { paint.setColorFilter(f); }
        @Override public int getOpacity() { return android.graphics.PixelFormat.OPAQUE; }
    }
    private void renderTickets() {
        LinearLayout list = activity.findViewById(R.id.my_tickets_list); list.removeAllViews();
        emptyTickets = !model.loadingOrders && (model.error == null || model.showing) && model.orders.isEmpty();
        list.setPadding(dp(emptyTickets ? 0 : 16), dp(emptyTickets ? 0 : 16), dp(emptyTickets ? 0 : 16), dp(emptyTickets ? 0 : 16));
        if (emptyTickets) {
            View empty = activity.getLayoutInflater().inflate(R.layout.tickets_empty, list, false);
            list.addView(empty);
            AuthSession session = new AuthSession(activity);
            ((TextView) empty.findViewById(R.id.tickets_name)).setText(session.name());
            ((TextView) empty.findViewById(R.id.tickets_avatar)).setText(AccountTicketUi.initial(session.name()));
            TextView status = empty.findViewById(R.id.tickets_status);
            status.setText(session.isDemo() ? R.string.account_demo_status : session.signedIn() ? R.string.auth_account_status : R.string.ui_ticket_signin);
            AccountTicketUi.dot(status);
            UiShapes.card(empty.findViewById(R.id.tickets_account), 0xff16212a, 99, 0xff283646);
            UiShapes.card(empty.findViewById(R.id.tickets_avatar), 0xff273c45, 99, 0);
            UiShapes.card(empty.findViewById(R.id.tickets_browse), 0xff83c7cd, 18, 0);
            empty.findViewById(R.id.tickets_account).setOnClickListener(v -> accountAction.run());
            empty.findViewById(R.id.tickets_browse).setOnClickListener(v -> activity.findViewById(R.id.nav_schedule).performClick());
            applyUiTheme();
            return;
        }
        TextView heading = text(list, activity.getString(R.string.booking_my_tickets), 32, true); heading.setTag("display-heading"); heading.setPadding(dp(4),dp(8),dp(4),0);
        TextView ticketsHint=text(list, activity.getString(R.string.pdf_tickets_hint), 14, false);ticketsHint.setTextColor(UiTheme.MUTED);ticketsHint.setPadding(dp(4),dp(8),dp(4),dp(8));
        Button account = new Button(activity); account.setId(R.id.tickets_account); account.setAllCaps(false); account.setTextSize(12);
        com.example.nbatickethub.data.AuthSession session = new com.example.nbatickethub.data.AuthSession(activity);
        account.setText(session.signedIn() ? (session.isDemo() ? activity.getString(R.string.account_demo_status) : activity.getString(R.string.auth_account_status)) + " / " + session.name() : activity.getString(R.string.ui_ticket_signin));
        account.setOnClickListener(v -> accountAction.run()); LinearLayout.LayoutParams accountParams = new LinearLayout.LayoutParams(-2,dp(48)); accountParams.bottomMargin=dp(16); list.addView(account,accountParams);
        if (model.loadingOrders) text(list, activity.getString(R.string.booking_loading), 16, false);
        else if (model.error != null && !model.showing) text(list, activity.getString(R.string.booking_load_error), 16, false);
        else if (model.orders.isEmpty()) text(list, activity.getString(R.string.booking_empty), 16, false).setPadding(0,dp(16),0,0);
        for (JSONObject order : model.orders) card(list, order, true);
        applyUiTheme();
    }
    private void render() {
        selectionChanged(); renderTickets();
        if (!model.showing || model.draft == null || activity.isFinishing()) return;
        if (dialog == null) {
            dialog = new Dialog(activity, androidx.appcompat.R.style.Theme_AppCompat_Light_NoActionBar);
            LinearLayout root = column(); root.setPadding(dp(16), dp(12), dp(16), dp(12));
            UiTheme ui = palette(model.draft.optString("homeTeamId"), true); root.setBackgroundColor(UiTheme.BACKGROUND);
            dialogTitle = text(root, activity.getString(R.string.pdf_review), 22, true); dialogTitle.setTag("display-heading");
            dialogSubtitle = text(root, activity.getString(R.string.pdf_review_hint), 13, false); dialogSubtitle.setTextColor(UiTheme.MUTED);
            back = new Button(activity); back.setText(R.string.booking_back);
            ScrollView scroll = new ScrollView(activity); scroll.setFillViewport(true); content = column(); scroll.addView(content); root.addView(scroll, new LinearLayout.LayoutParams(-1, 0, 1));
            confirm = new Button(activity); confirm.setId(R.id.booking_confirm);
            confirm.setBackgroundTintList(ColorStateList.valueOf(ui.accent));
            confirm.setTextColor(ui.onAccent);
            LinearLayout dock = new LinearLayout(activity); dock.setGravity(android.view.Gravity.CENTER_VERTICAL); dock.setPadding(0, dp(14), 0, dp(30)); dock.setBackgroundColor(activity.getColor(R.color.pdf_nav));
            LinearLayout.LayoutParams backParams = new LinearLayout.LayoutParams(0, dp(52), 1); backParams.rightMargin = dp(12); dock.addView(back, backParams);
            dock.addView(confirm, new LinearLayout.LayoutParams(0, dp(52), 1)); root.addView(dock, new LinearLayout.LayoutParams(-1, dp(112)));
            dialog.setContentView(root); dialog.setOnCancelListener(d -> leave());
            back.setOnClickListener(v -> { boolean saved = model.result != null; leave(); if (saved) backHome.run(); });
            confirm.setOnClickListener(v -> { if (model.result != null) { leave(); showTickets.run(); } else model.confirm(); });
            dialog.show(); dialog.getWindow().setLayout(-1, -1);
            androidx.core.view.ViewCompat.setOnApplyWindowInsetsListener(root, (v, insets) -> {
                androidx.core.graphics.Insets bars = insets.getInsets(androidx.core.view.WindowInsetsCompat.Type.systemBars());
                v.setPadding(dp(16) + bars.left, dp(12) + bars.top, dp(16) + bars.right, dp(12) + bars.bottom); return insets;
            });
        }
        dialog.setCancelable(!model.busy); back.setEnabled(!model.busy);
        String key = model.result == null ? "draft" : model.result.optString("id");
        if (!key.equals(renderedOrder) || model.error != null) {
            content.removeAllViews();
            dialogTitle.setVisibility(model.result == null ? View.VISIBLE : View.GONE); dialogSubtitle.setVisibility(model.result == null ? View.VISIBLE : View.GONE);
            if (model.result == null) card(content, model.draft, false); else savedConfirmation(content, model.result);
            if (model.error instanceof BookingStore.Conflict) text(content, activity.getString(R.string.booking_conflict, model.error.getMessage()), 17, true);
            else if (model.error != null) text(content, activity.getString(R.string.booking_error), 17, true);
            renderedOrder = key;
        }
        confirm.setText(model.result != null ? R.string.booking_view_tickets : model.busy ? R.string.booking_saving : R.string.booking_confirm);
        confirm.setEnabled(!model.busy && !(model.error instanceof BookingStore.Conflict));
        back.setText(model.result != null ? R.string.pdf_back_home : model.error instanceof BookingStore.Conflict ? R.string.booking_reselect : R.string.booking_back);
        applyUiTheme();
    }
    private void savedConfirmation(LinearLayout parent, JSONObject order) {
        parent.setMinimumHeight(Math.max(dp(500), activity.getResources().getDisplayMetrics().heightPixels - dp(160)));
        View space = new View(activity); parent.addView(space, new LinearLayout.LayoutParams(-1, dp(140)));
        TextView check = new TextView(activity); check.setText(R.string.ui_check); check.setTextSize(48); check.setGravity(android.view.Gravity.CENTER); check.setTextColor(activity.getColor(R.color.pdf_ok));
        UiShapes.card(check, activity.getColor(R.color.pdf_ok_bg), 45, activity.getColor(R.color.pdf_ok)); LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(dp(90), dp(90)); lp.gravity = android.view.Gravity.CENTER_HORIZONTAL; parent.addView(check, lp);
        TextView title = text(parent, activity.getString(R.string.pdf_saved), 30, true); title.setGravity(android.view.Gravity.CENTER); title.setTag("display-heading");
        TextView hint = text(parent, activity.getString(R.string.pdf_saved_hint), 14, false); hint.setTextColor(UiTheme.MUTED); hint.setGravity(android.view.Gravity.CENTER);
        LinearLayout code = column(); code.setPadding(dp(14), dp(14), dp(14), dp(14)); UiShapes.card(code, activity.getColor(R.color.pdf_inset), 14, activity.getColor(R.color.pdf_line3)); parent.addView(code);
        ticketLabel(code, activity.getString(R.string.pdf_order_id), 10, true).setTextColor(UiTheme.MUTED);
        TextView value = ticketLabel(code, order.optString("id"), 11, false); value.setTypeface(android.graphics.Typeface.MONOSPACE);
        View flexible = new View(activity); parent.addView(flexible, new LinearLayout.LayoutParams(-1, 0, 1));
        LinearLayout summary = column(); summary.setPadding(dp(16), dp(16), dp(16), dp(16)); UiShapes.card(summary, UiTheme.SURFACE, 20, UiTheme.DIVIDER); parent.addView(summary);
        ticketLabel(summary, order.optString("match"), 14, true);
        JSONArray tickets = order.optJSONArray("tickets"); if (tickets != null && tickets.length() > 0) ticketLabel(summary, tickets.optJSONObject(0).optString("label"), 12, false).setTextColor(UiTheme.MUTED);
        TextView price = ticketLabel(summary, money(order.optLong("total"), order.optString("currency")), 16, true); price.setTextColor(palette(order.optString("homeTeamId"), true).accentText); price.setTag("accent-text");
    }
    private void leave() {
        if (model.busy) return;
        boolean refresh = model.result != null || model.error instanceof BookingStore.Conflict;
        model.showing = false; if (dialog != null) { dialog.dismiss(); dialog = null; } renderedOrder = null;
        if (refresh) refreshArena.run();
    }
    private int dp(int value) { return Math.round(value * activity.getResources().getDisplayMetrics().density); }
    @Override public void close() { if (dialog != null) { dialog.dismiss(); dialog = null; } }
}
