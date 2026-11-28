package com.example.nbatickethub.ui.arena;

import android.app.Activity;
import android.app.Dialog;
import android.view.View;
import android.widget.TextView;
import com.example.nbatickethub.R;
import com.example.nbatickethub.data.ThemePreferences;

/** Local demonstration session. Never authenticates a user or owns tickets/seat state. */
public final class DemoAccountController implements AutoCloseable {
    private final Activity activity;
    private final ThemePreferences preferences;
    private final Runnable changed;
    private final com.example.nbatickethub.data.ArenaCatalog catalog;
    private final com.example.nbatickethub.data.AuthSession session;
    private Dialog dialog;
    private Runnable browseAction = () -> { };
    public void setBrowseAction(Runnable action) { browseAction = action; }
    private Runnable demoAction = () -> { };
    public void setDemoAction(Runnable action) { demoAction = action; }

    public DemoAccountController(Activity activity, ThemePreferences preferences, com.example.nbatickethub.data.ArenaCatalog catalog, Runnable changed) {
        this.activity = activity;
        this.preferences = preferences;
        this.changed = changed;
        this.catalog = catalog;
        session = new com.example.nbatickethub.data.AuthSession(activity);
        activity.findViewById(R.id.browse_account).setOnClickListener(v -> show(false));
        refreshHeader();
    }

    public void refreshHeader() {
        ((TextView) activity.findViewById(R.id.account_greeting)).setText(session.signedIn()
                ? activity.getString(R.string.auth_greeting,session.name()) : activity.getString(R.string.account_guest_name));
    }

    public void show(boolean signIn) {
        close();
        if (!session.signedIn()) {
            activity.startActivity(new android.content.Intent(activity,com.example.nbatickethub.AuthActivity.class));return;
        }
        dialog = new Dialog(activity, androidx.appcompat.R.style.Theme_AppCompat_NoActionBar);
        dialog.setContentView(R.layout.account_screen);
        dialog.findViewById(R.id.open_demo).setOnClickListener(v -> { close(); demoAction.run(); });
        dialog.findViewById(R.id.account_browse).setOnClickListener(v -> {
            // Prepare Games underneath Account before dismissing its window.
            browseAction.run();
            close();
        });
        dialog.findViewById(R.id.account_logout).setOnClickListener(v -> {
            // Hide/dispose old state while retaining a foreground Activity for the clear callback.
            ((com.example.nbatickethub.MainActivity) activity).prepareForSignOut();
            session.signOut();
            Runnable openAuth = () -> {
                activity.startActivity(new android.content.Intent(activity,com.example.nbatickethub.AuthActivity.class)
                        .addFlags(android.content.Intent.FLAG_ACTIVITY_NEW_TASK|android.content.Intent.FLAG_ACTIVITY_CLEAR_TASK));
                activity.finish();
            };
            androidx.credentials.CredentialManager.create(activity).clearCredentialStateAsync(
                    new androidx.credentials.ClearCredentialStateRequest(),null,
                    androidx.core.content.ContextCompat.getMainExecutor(activity),
                    new androidx.credentials.CredentialManagerCallback<Void,androidx.credentials.exceptions.ClearCredentialException>() {
                        @Override public void onResult(Void unused) { openAuth.run(); }
                        @Override public void onError(androidx.credentials.exceptions.ClearCredentialException error) {
                            android.util.Log.w("TicketHubAuth", "credential.clear.failure code=" + error.getClass().getSimpleName());
                            openAuth.run();
                        }
                    });
        });
        dialog.findViewById(R.id.account_back).setOnClickListener(v -> close());
        dialog.show();
        dialog.getWindow().setBackgroundDrawableResource(R.color.account_ticket_bg);
        dialog.getWindow().setLayout(-1, -1);
        androidx.core.view.WindowCompat.setDecorFitsSystemWindows(dialog.getWindow(), false);
        androidx.core.view.WindowCompat.getInsetsController(dialog.getWindow(), dialog.getWindow().getDecorView())
                .setAppearanceLightStatusBars(false);
        View root = dialog.findViewById(R.id.account_root);
        androidx.core.view.ViewCompat.setOnApplyWindowInsetsListener(root, (v, insets) -> {
            androidx.core.graphics.Insets bars = insets.getInsets(androidx.core.view.WindowInsetsCompat.Type.systemBars());
            v.setPadding(bars.left, bars.top, bars.right, bars.bottom);
            return insets;
        });
        androidx.core.view.ViewCompat.requestApplyInsets(root);
        android.widget.ImageView photo = dialog.findViewById(R.id.account_photo);
        photo.addOnLayoutChangeListener((v, left, top, right, bottom, oldLeft, oldTop, oldRight, oldBottom) -> {
            android.graphics.Matrix crop = new android.graphics.Matrix();
            float scale = (float) photo.getWidth() / photo.getDrawable().getIntrinsicWidth();
            crop.setScale(scale, scale);
            photo.setImageMatrix(crop);
        });
        render();
    }

    private void render() {
        ((TextView) dialog.findViewById(R.id.account_name)).setText(session.name());
        ((TextView) dialog.findViewById(R.id.account_avatar)).setText(AccountTicketUi.initial(session.name()));
        TextView status = dialog.findViewById(R.id.account_status);
        status.setText(session.isDemo() ? R.string.account_demo_status : R.string.auth_account_status);
        AccountTicketUi.status(status);
        UiShapes.card(dialog.findViewById(R.id.account_avatar), 0xff1d2c34, 99, 0xff83c7cd);
        ((android.graphics.drawable.GradientDrawable) dialog.findViewById(R.id.account_avatar).getBackground())
                .setStroke(AccountTicketUi.dp(activity, 2.5f), 0xff83c7cd);
        UiShapes.card(dialog.findViewById(R.id.account_back), 0xff19232c, 99, 0xff293644);
        UiShapes.card(dialog.findViewById(R.id.account_browse), 0xff83c7cd, 18, 0);
        UiShapes.card(dialog.findViewById(R.id.open_demo), 0xff16212a, 22, 0xff283646);
        UiShapes.card(dialog.findViewById(R.id.account_map_icon), 0xff233740, 13, 0);
        TextView logout = dialog.findViewById(R.id.account_logout);
        UiShapes.card(logout, 0xff211f25, 18, 0xff825859);
        android.graphics.drawable.Drawable icon = activity.getDrawable(R.drawable.ic_account_logout);
        icon.setBounds(0, 0, AccountTicketUi.dp(activity, 22), AccountTicketUi.dp(activity, 22));
        logout.setCompoundDrawables(icon, null, null, null);
        logout.setCompoundDrawablePadding(AccountTicketUi.dp(activity, 10));
        // Keep the icon and label centered as a group at every available width.
        logout.post(() -> {
            int group = Math.round(logout.getPaint().measureText(logout.getText().toString())) + AccountTicketUi.dp(activity, 32);
            int padding = Math.max(0, (logout.getWidth() - group) / 2);
            logout.setPadding(padding, 0, padding, 0);
        });
    }

    @Override public void close() {
        if (dialog != null) { dialog.dismiss(); dialog = null; }
    }
}
