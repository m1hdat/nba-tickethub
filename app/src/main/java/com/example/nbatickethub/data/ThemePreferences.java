package com.example.nbatickethub.data;

import android.content.Context;
import android.content.SharedPreferences;
import com.example.nbatickethub.state.UiTheme;

/** Stable team ID and mode; malformed stored values safely fall back to Midnight Arena. */
public final class ThemePreferences {
    private final SharedPreferences preferences;
    private final SharedPreferences sessionPreferences;
    public ThemePreferences(Context context) {
        this(context, AccountScope.current(context));
    }
    public ThemePreferences(Context context, AccountScope owner) {
        preferences = context.getApplicationContext().getSharedPreferences(owner.preferencesName(), Context.MODE_PRIVATE);
        // Offline-session presence is global; personalization is always owned by the captured UID.
        sessionPreferences = context.getApplicationContext().getSharedPreferences("ui-theme", Context.MODE_PRIVATE);
    }
    public boolean demoSignedIn() {
        try { return sessionPreferences.getBoolean("demoSignedIn", false); }
        catch (ClassCastException error) { return false; }
    }
    public void setDemoSignedIn(boolean signedIn) {
        sessionPreferences.edit().putBoolean("demoSignedIn", signedIn).apply();
    }
    public UiTheme.Settings read() {
        try {
            String mode = preferences.getString("mode", "midnight");
            if (!"midnight".equals(mode) && !"team".equals(mode)) return new UiTheme.Settings(null, true);
            return new UiTheme.Settings("team".equals(mode) ? preferences.getString("teamId", null) : null,
                    preferences.getBoolean("followHome", true));
        } catch (ClassCastException error) { return new UiTheme.Settings(null, true); }
    }
    public void save(UiTheme.Settings settings) {
        SharedPreferences.Editor edit = preferences.edit().putString("mode", settings.teamId == null ? "midnight" : "team")
                .putBoolean("followHome", settings.followHome);
        if (settings.teamId == null) edit.remove("teamId").remove("favoriteTeamId");
        else edit.putString("teamId", settings.teamId).putString("favoriteTeamId", settings.teamId);
        edit.apply();
    }
    public String favoriteTeamId() {
        try { return preferences.getString("favoriteTeamId", read().teamId); }
        catch (ClassCastException error) { return null; }
    }
    public String displayName() {
        try { return preferences.getString("displayName", null); }
        catch (ClassCastException error) { return null; }
    }
    public void saveDisplayName(String name) {
        if (name != null && !name.trim().isEmpty()) preferences.edit().putString("displayName", name.trim()).apply();
    }
}
