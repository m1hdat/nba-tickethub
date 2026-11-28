package com.example.nbatickethub.data;

import android.content.Context;
import com.example.nbatickethub.R;
import com.google.firebase.FirebaseApp;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

/** Firebase owns real credentials; the existing local preference owns only the offline demo session. */
public final class AuthSession {
    private final Context context;
    private final ThemePreferences preferences;
    private final FirebaseAuth firebase;

    public AuthSession(Context context) {
        this.context = context.getApplicationContext();
        preferences = new ThemePreferences(this.context);
        FirebaseApp app = FirebaseApp.initializeApp(this.context);
        firebase = app == null ? null : FirebaseAuth.getInstance(app);
    }

    public FirebaseAuth firebase() { return firebase; }
    public boolean configured() { return firebase != null; }
    public boolean signedIn() { return user() != null || preferences.demoSignedIn(); }
    public boolean isDemo() { return user() == null && preferences.demoSignedIn(); }
    private FirebaseUser user() { return firebase == null ? null : firebase.getCurrentUser(); }

    public String name() {
        FirebaseUser user = user();
        if (user == null) return context.getString(isDemo() ? R.string.account_demo_name : R.string.account_guest_name);
        if (user.getDisplayName() != null && !user.getDisplayName().trim().isEmpty()) return user.getDisplayName();
        ThemePreferences profile = new ThemePreferences(context, AccountScope.forUid(user.getUid()));
        String cached = profile.displayName();
        if (cached == null) {
            // Only this UID's previously owned profile is eligible; never import unowned data.
            cached = context.getSharedPreferences("auth-profile",Context.MODE_PRIVATE).getString(user.getUid(),null);
        }
        if (cached != null) return cached;
        return user.getEmail() == null ? context.getString(R.string.auth_brand) : user.getEmail().split("@",2)[0];
    }

    public void saveName(String name) {
        FirebaseUser current = user();
        if (current != null) new ThemePreferences(context, AccountScope.forUid(current.getUid())).saveDisplayName(name);
    }

    public void realSignInComplete() {
        if (user() == null) throw new IllegalStateException("Firebase user is required");
        saveName(user().getDisplayName());
        preferences.setDemoSignedIn(false);
        AccountScope.invalidateSession();
    }
    public void demoSignIn() {
        AccountScope.invalidateSession();
        if (firebase != null) firebase.signOut();
        preferences.setDemoSignedIn(true);
    }
    public void signOut() {
        AccountScope.invalidateSession();
        if (firebase != null) firebase.signOut();
        preferences.setDemoSignedIn(false);
    }

    public String webClientId() {
        int id = context.getResources().getIdentifier("default_web_client_id","string",context.getPackageName());
        return id == 0 ? "" : context.getString(id).trim();
    }
}
