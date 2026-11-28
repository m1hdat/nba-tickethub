package com.example.nbatickethub.ui.arena;

import android.app.Activity;
import android.content.Context;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.LayerDrawable;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import com.example.nbatickethub.R;
import java.util.Locale;

/** Appearance confined to Account and the empty My Tickets surface. */
final class AccountTicketUi {
    private AccountTicketUi() { }

    static int dp(Context context, float value) {
        return Math.round(value * context.getResources().getDisplayMetrics().density);
    }

    static String initial(String name) {
        String value = name == null ? "" : name.trim();
        return value.isEmpty() ? "" : value.substring(0, value.offsetByCodePoints(0, 1)).toUpperCase(Locale.ROOT);
    }

    static void dot(TextView view) {
        GradientDrawable dot = new GradientDrawable();
        dot.setShape(GradientDrawable.OVAL);
        dot.setColor(view.getContext().getColor(R.color.pdf_ok));
        dot.setBounds(0, 0, dp(view.getContext(), 7), dp(view.getContext(), 7));
        view.setCompoundDrawables(dot, null, null, null);
        view.setCompoundDrawablePadding(dp(view.getContext(), 8));
    }

    static void status(TextView view) {
        dot(view);
        UiShapes.card(view, 0xff152d29, 99, 0xff247651);
    }

    static void navigation(Activity activity) {
        activity.findViewById(R.id.my_tickets).setBackgroundColor(activity.getColor(R.color.account_ticket_bg));
        View nav = activity.findViewById(R.id.browse_nav);
        GradientDrawable background = new GradientDrawable();
        background.setColor(0xff0f161e);
        GradientDrawable line = new GradientDrawable();
        line.setColor(0xff283646);
        LayerDrawable layers = new LayerDrawable(new Drawable[]{background, line});
        layers.setLayerHeight(1, dp(activity, 1));
        layers.setLayerGravity(1, Gravity.TOP);
        nav.setBackground(layers);
        int[] ids = {R.id.nav_home, R.id.nav_schedule, R.id.nav_teams, R.id.nav_tickets};
        int[] icons = {R.drawable.ic_nav_home, R.drawable.ic_calendar, R.drawable.ic_nav_teams, R.drawable.ic_nav_ticket};
        for (int i = 0; i < ids.length; i++) {
            Button button = activity.findViewById(ids[i]);
            int color = activity.getColor(i == 3 ? R.color.account_ticket_teal : R.color.browse_muted);
            Drawable icon = activity.getDrawable(icons[i]).mutate();
            icon.setTint(color);
            icon.setBounds(0, 0, dp(activity, 22), dp(activity, 22));
            button.setCompoundDrawables(null, icon, null, null);
            button.setCompoundDrawablePadding(dp(activity, 9));
            button.setTextColor(color);
            if (i == 3) {
                GradientDrawable marker = UiShapes.rounded(activity, color, 2, 0);
                LayerDrawable selected = new LayerDrawable(new Drawable[]{marker});
                selected.setLayerWidth(0, dp(activity, 28));
                selected.setLayerHeight(0, dp(activity, 3));
                selected.setLayerGravity(0, Gravity.TOP | Gravity.CENTER_HORIZONTAL);
                button.setBackground(selected);
            }
        }
    }
}
