# Native authentication - 2026-11-28

Current account-data behavior: [ACCOUNT_DATA.md](ACCOUNT_DATA.md). Firebase UID now owns
theme/favorite/profile and My Tickets; unowned legacy data stays exclusively offline.
Logout waits for Credential Manager state clearing before offering a new login.

## Google callback diagnosis — 2026-11-28

`TicketHubAuth` logs only stages and typed error codes: `credential.request`,
`credential.result`, `firebase.signInWithCredential.start`,
`firebase.signInWithCredential.success`, `navigation.home`, or `failure stage=... code=...`.
No account email, password, credential bundle, exception message or token is logged.
Google failures appear as general errors on both Welcome and the login/signup form.

AuthViewModel owns the pending request and its cancellation signal. Activity recreation
does not cancel it; ViewModel clearing does. The current Activity is passed to both
CredentialManager creation and getCredentialAsync. Busy state blocks duplicate requests.
Firebase success requires a current Firebase user, clears only the offline-session flag,
and reaches the same guarded AuthActivity.openHome() used by Continue offline.
Firebase owns the Google profile/session; demoSignIn()/signOut() are not called on this path.

Samsung evidence so far: credential requests returned
`android.credentials.GetCredentialException.TYPE_USER_CANCELED`; these attempts did not
reach Firebase exchange. This code alone does not prove deliberate user cancellation or
identify the underlying provider/configuration cause. No live Google success is claimed.

The installed public APK was inspected: applicationId `com.example.nbatickethub`, signing
SHA-1 `F7:46:53:A4:FD:5F:B2:9B:CA:94:D8:F8:22:10:D1:9C:4C:F1:7D:6D`, matching signingReport.
Generated default_web_client_id equals the JSON type-3 Web OAuth client; its numeric
project prefix, generated project_id and google_app_id match the same local JSON project.
The supplied JSON has no type-1 Android OAuth entry. Firebase Console registration of
package/SHA-1 was not accessible for verification; absence in JSON is a configuration
warning to investigate, not proof that the Console registration is missing.

If cancellation repeats after account selection, verify this package and SHA-1 under
Firebase Project settings → General → Android app, and the corresponding Android OAuth
client in the same Google Cloud project. Verify the Google provider is enabled, download
an updated google-services.json, rebuild and retry explicitly. Do not auto-retry a
cancelled authorization or bypass Firebase by opening Home on credential failure.

Scope: Android Java/Views/XML/resources only. HTML preview is unchanged in this task.

## Screens and navigation

- AuthActivity is the launcher. No Firebase/demo session opens Welcome. A retained Firebase SDK session or existing local demo session opens Home.
- Welcome uses the user-supplied JPG unchanged (`drawable-nodpi/auth_welcome.jpg`), centerCrop, with the existing NBA logo in the image and a bottom scrim. No second NBA logo is overlaid. Actions: login, system Google sign-in, signup, offline demo.
- Login/signup share a native scrolling form: 24dp side padding, 48dp minimum touch areas, 56dp input fields, inline TextInputLayout errors and password visibility control. IME/system-bar insets reduce the scrollable viewport. Names/email survive rotation in ViewModel; passwords are not saved in preferences, bundles, logs or ViewModel fields.
- Duplicate submission is blocked in AuthViewModel and controls are disabled while a request is pending. Firebase handles email/password verification and Google ID-token exchange. Cancellation of the Google system flow is handled separately from failures.
- Signup stores the display name locally by Firebase uid and requests a Firebase profile update. If that optional profile update fails after account creation, the local name still supplies the greeting on this device. Authentication itself must have succeeded before Home opens.
- Demo sign-in is explicitly local/offline, uses the existing demo session preference and opens Home. Account contains the separate 200-position assessment shortcut. Logout signs out Firebase/demo, clears Credential Manager state, clears the navigation task and returns to Welcome. Local simulated tickets are not deleted by application logout.
- MainActivity also verifies the session when opened directly. The `open_demo` intent extra opens the assessment route only with an existing authenticated/demo session; it does not bypass authentication. Existing regression fixtures now seed the explicit offline session through DemoLaunch and request this route instead of assuming that an unsigned launcher goes straight to the map. Assertions are unchanged.

## Firebase configuration with Google Services (2026-11-28)

The user supplied a local `app/google-services.json` after enabling Google in Firebase Authentication. The Google Services Gradle plugin is now declared through the version catalog and applied to the app module. Debug builds process this file and generate the Firebase string resources; no configuration values are copied into tracked source files. The earlier resource-only/offline setup described in historical handoffs has been replaced by this build integration.

1. Register Android application `com.example.nbatickethub` in your Firebase project.
2. Enable **Email/Password** and **Google** in Firebase Authentication. Register your debug/release signing SHA-1 (and SHA-256 as applicable). `./gradlew.bat signingReport` prints public signing fingerprints.
3. Download the updated Android configuration to **app/google-services.json**. The plugin selects the client matching `com.example.nbatickethub` and generates `default_web_client_id` from its OAuth **Web application** entry (`client_type == 3`). Do not add the old manual `firebase_config.xml` alongside the generated resources: duplicate names can override the intended configuration. The example XML remains a reference for custom setups only.
4. Run `./gradlew.bat assembleDebug` and install the resulting APK. The build now requires the local JSON file. Firebase initializes from the generated resources. `AuthSession.webClientId()` reads `default_web_client_id`; `AuthActivity.google()` passes it to `GetSignInWithGoogleOption.Builder(serverClientId)` in the Credential Manager request. The returned ID token is exchanged through `GoogleAuthProvider.getCredential(token, null)` and Firebase `signInWithCredential`, without logging it. Both local config files remain gitignored; never add service-account secrets or an OAuth client secret to Android resources.
5. On a device with Google Play services and a Google account, test the real system account chooser/consent, Firebase sign-in, signup, display-name profile update, session reopen and logout. The build/resource verification does not establish live provider success. The existing AuthUi/AuthBranding fixtures explicitly skip when Firebase is configured because they target missing-configuration behavior; do not count those skips as real Google sign-in coverage.

Integration references: [Firebase password auth](https://firebase.google.com/docs/auth/android/password-auth), [Firebase Google auth](https://firebase.google.com/docs/auth/android/google-signin), [Credential Manager](https://developer.android.com/identity/sign-in/credential-manager-siwg), [Firebase setup](https://firebase.google.com/docs/android/setup). Dependencies use the version catalog: Firebase BoM35.2.0, Credential Manager stable1.6.0, googleid1.1.1. Existing AGP/Gradle/SDK/Java versions are unchanged.

## Files and evidence

- Backend/session/state: AuthSession.java, AuthViewModel.java, AuthValidation.java.
- Screens/resources: AuthActivity.java, activity_auth.xml, values/auth.xml, auth_field_stroke.xml, auth_court_decor.xml, auth_welcome_scrim.xml and the original JPG.
- App integration: AndroidManifest.xml, MainActivity.java, DemoAccountController.java, account_screen.xml, BookingController.java, UiTheme.defaultTheme(), dependency catalog/app build file and local config ignore rules.
- Tests: AuthValidationTest, AuthUiInstrumentedTest; existing Android launch setup now uses DemoLaunch. No assertion was removed to obtain green results.
- Screenshot/validation artifacts: output/auth-review-2026-11-28 (populated on delivery). Final test counts, device status, APK hash and any remaining issues are recorded in PROGRESS/README.

Samsung is updated only with `adb install -r`; no connected instrumentation test, uninstall, app-data reset or private-data export is used on the physical phone for this task. An attempted private-data backup was rejected by automatic approval review and was not performed. Emulator tests temporarily show the soft keyboard with a hardware keyboard and restore the original setting afterward.


## UI v2 identity

Login and Signup share the original stadium photo, matching crop and276dp hero. Authentication always uses the default #7FC0CB app palette; saved team/follow-home settings only affect the signed-in app/booking. A scrollable rounded panel keeps three-field Signup usable with IME. Final evidence: output/auth-v2-review-2026-11-28.
