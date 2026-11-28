package com.example.nbatickethub.data;

import android.content.Context;
import com.google.firebase.FirebaseApp;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.concurrent.atomic.AtomicLong;

/** Immutable storage owner. Unowned legacy files remain exclusively in the offline scope. */
public final class AccountScope {
    private static final AtomicLong REVISION = new AtomicLong();
    private final String key;

    private AccountScope(String key) { this.key = key; }

    public static AccountScope offline() { return new AccountScope("offline"); }

    public static AccountScope forUid(String uid) {
        if (uid == null || uid.isEmpty()) throw new IllegalArgumentException("A Firebase UID is required");
        try {
            byte[] digest = MessageDigest.getInstance("SHA-256").digest(uid.getBytes(StandardCharsets.UTF_8));
            StringBuilder key = new StringBuilder("uid-");
            for (byte value : digest) key.append(String.format(java.util.Locale.ROOT, "%02x", value & 255));
            return new AccountScope(key.toString());
        } catch (NoSuchAlgorithmException error) { throw new IllegalStateException(error); }
    }

    public static AccountScope current(Context context) {
        FirebaseApp app = FirebaseApp.initializeApp(context.getApplicationContext());
        FirebaseUser user = app == null ? null : FirebaseAuth.getInstance(app).getCurrentUser();
        return user == null ? offline() : forUid(user.getUid());
    }

    public String preferencesName() { return isOffline() ? "ui-theme" : "profile-" + key; }
    public String databaseName() { return isOffline() ? "simulated-bookings.db" : "simulated-bookings-" + key + ".db"; }
    public boolean isOffline() { return "offline".equals(key); }
    public boolean sameOwner(AccountScope other) { return other != null && key.equals(other.key); }
    public static void invalidateSession() { REVISION.incrementAndGet(); }
    public static long sessionRevision() { return REVISION.get(); }

    public static Lease capture(Context context) { return new Lease(current(context), REVISION.get()); }

    /** Also rejects A → sign out → A callbacks, even though the UID is unchanged. */
    public static final class Lease {
        public final AccountScope owner;
        private final long revision;
        private Lease(AccountScope owner, long revision) { this.owner = owner; this.revision = revision; }
        public boolean isCurrent(Context context) {
            return revision == REVISION.get() && owner.sameOwner(current(context));
        }
    }
}
