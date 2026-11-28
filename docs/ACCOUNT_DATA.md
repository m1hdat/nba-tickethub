# Account-local Android data — 2026-11-28

This is a user-assigned extension. It does not add a requirement to the Canvas rubric,
change the HTML preview, or provide cloud ticket synchronization.

## Storage and defaults

- Firebase UID is the account identity. AccountScope hashes the UID with SHA-256 for
  stable, filename-safe local namespaces; raw email/token/password is never a key.
- Each signed-in UID has its own SharedPreferences profile and SQLite booking database.
  ThemePreferences captures its owner when created. BookingStore captures its database
  before work starts. The existing schema/transaction/conflict/idempotency rules are reused.
- New UID: default theme, follow-home enabled, no favorite, empty My Tickets. Firebase's
  display name is cached in that UID's profile; the old auth-profile entry is eligible
  only when it was already explicitly keyed by the same UID.
- Existing unowned `ui-theme` and `simulated-bookings.db` remain the offline/demo region.
  They are neither copied nor reassigned to the first Google account. Offline-session
  presence remains a global flag, separate from account personalization.
- The existing Theme Studio team choice saves both team theme and favorite team. Choosing
  the default clears both. This keeps the current UI; there is no second favorites picker.
  Home stably prioritizes upcoming home/away games involving the favorite, preserving
  chronological order within each group. Calendar filters do not change Home priority.
- Arena/court/logo/seat art remains controlled by the existing home-team renderer.
  Follow-home controls the surrounding match UI exactly as before, per account.

## Session boundaries

- AuthActivity uses the existing guarded openHome() with NEW_TASK/CLEAR_TASK for both
  new and returning Firebase users. Google success needs no additional Create account tap.
- A successful authentication clears only the offline flag and caches the owned profile.
  MainActivity resolves the UID before constructing its preference/booking controllers;
  content stays hidden until catalog/Home setup applies the current account theme/name.
- AccountScope.Lease includes a process revision as well as owner. Sign-out, offline entry
  and real-sign-in completion invalidate old leases, including A → logout → A callbacks.
- MainActivity listens for Firebase identity changes and checks again on resume. On mismatch
  it hides content, closes old loaders/dialogs/controllers, clears ViewModels and routes
  through AuthActivity with a clean task. A new account never reuses the old selection,
  navigation, orders or theme ViewModel.
- Booking, arena loading and seat-finder callbacks reject expired leases. Booking work
  uses its captured owner even if identity changes during a SQLite transaction. A transaction
  already committed before cancellation stays in its original owner's database; it cannot
  become a ticket in the next account. Pending callbacks do not publish into the new UI.
- Logout hides/disposes the old account state before signing out, retains the foreground
  Activity while Credential Manager clears its session, then opens authentication and
  finishes the old Activity. A clear-state failure is
  logged by exception class only, then authentication is offered again.

## Google diagnostic boundary

The native button uses GetSignInWithGoogleOption with the generated Web OAuth client ID,
current Activity context and a busy guard. Request state lives in AuthViewModel; rotation
does not cancel it. Cleared/stale ViewModel requests cannot publish results or navigate.
Safe `TicketHubAuth` stages distinguish credential result, Firebase exchange and Home.
Credential cancellation is not treated as proof that the user deliberately pressed Cancel.

Local JSON currently has one matching Android package block and one Web OAuth type-3
client, but zero type-1 Android OAuth clients. Generated Web client/project IDs match.
The last inspected Samsung APK and current signingReport use package
`com.example.nbatickethub` and debug SHA-1
`F7:46:53:A4:FD:5F:B2:9B:CA:94:D8:F8:22:10:D1:9C:4C:F1:7D:6D`.
Remote Firebase/Google Cloud settings remain unverified, so the JSON observation is not
a proven diagnosis of the provider cancellation.

Required Console comparison if selecting Gmail still fails:

1. Firebase Project settings → General → Your apps → the Android app: exact package above,
   SHA certificate fingerprints includes the current debug SHA-1.
2. Firebase Authentication → Sign-in method → Google enabled, support email configured.
3. In the same Google Cloud project, APIs & Services → Credentials: Android OAuth client
   has that package/SHA-1; Web OAuth client corresponds to the generated server client ID.
4. Download the updated google-services.json into app/, rebuild and explicitly retry.
   Do not manually fabricate OAuth entries or auto-retry cancelled consent.

References: [Firebase Google auth](https://firebase.google.com/docs/auth/android/google-signin),
[Credential Manager troubleshooting](https://developer.android.com/identity/sign-in/credential-manager-troubleshooting-guide).

## Verification boundary

AccountIsolationInstrumentedTest uses real SQLite/preferences and synthetic UIDs. It checks
A/Lakers/order → new B/default/no A order → B/Celtics → reopened A/Lakers/original order,
independent inventory, unowned offline preservation and stale-lease invalidation.
AuthCallbackStateInstrumentedTest checks Signup error routing, rotation retention, retry
availability, the duplicate-request busy guard, offline Home and logout/back-stack cleanup.
These tests do not claim live Google
authentication. FavoriteGamesTest covers stable home/away priority and excludes started games.

Final command results, Samsung availability and remaining manual acceptance are recorded in
[PROGRESS.md](PROGRESS.md). Manual acceptance still requires two real Gmail accounts on the
same Samsung, including force-close/reopen and signing back into A.
