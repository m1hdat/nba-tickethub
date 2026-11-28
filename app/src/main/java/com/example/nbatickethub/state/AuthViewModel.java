package com.example.nbatickethub.state;

import android.app.Application;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.MutableLiveData;
import com.example.nbatickethub.R;
import com.example.nbatickethub.data.AuthSession;
import com.google.firebase.auth.*;

/** Survives rotation/request completion without retaining an Activity or password. */
public final class AuthViewModel extends AndroidViewModel {
    public enum Screen { WELCOME, LOGIN, SIGNUP }
    public final AuthSession session;
    public final MutableLiveData<Integer> changes = new MutableLiveData<>(0);
    public Screen screen = Screen.WELCOME;
    public boolean busy, success;
    public int nameError, emailError, passwordError, generalError;
    public String googleErrorCode = "", googleErrorStage = "";
    private android.os.CancellationSignal googleCancellation;
    private boolean closed;
    private int requestGeneration;
    private long requestRevision;

    private int beginRequest() {
        requestRevision = com.example.nbatickethub.data.AccountScope.sessionRevision();
        return ++requestGeneration;
    }
    private boolean active(int request) {
        return !closed && request == requestGeneration
                && requestRevision == com.example.nbatickethub.data.AccountScope.sessionRevision();
    }
    public String draftName = "", draftEmail = "";

    public AuthViewModel(Application application) { super(application); session = new AuthSession(application); }
    public void changed() { changes.setValue(changes.getValue() + 1); }
    public void navigate(Screen value) { if (!busy) { screen = value; clearErrors(); changed(); } }
    private void clearErrors() {
        nameError = emailError = passwordError = generalError = 0;
        googleErrorCode = googleErrorStage = "";
    }
    public void submit(String name, String email, String password) {
        if (busy) return;
        clearErrors(); boolean signup = screen == Screen.SIGNUP;
        draftName = name == null ? "" : name.trim(); draftEmail = email == null ? "" : email.trim();
        if (signup && !AuthValidation.validName(name)) nameError = R.string.auth_error_name;
        if (!AuthValidation.validEmail(email)) emailError = R.string.auth_error_email;
        if (!AuthValidation.validPassword(password,signup)) passwordError = signup ? R.string.auth_error_weak : R.string.auth_error_password;
        if (nameError != 0 || emailError != 0 || passwordError != 0) { changed(); return; }
        if (!session.configured()) { generalError = R.string.auth_config_missing; changed(); return; }
        busy = true; changed();
        final int request = beginRequest();
        if (!signup) {
            session.firebase().signInWithEmailAndPassword(draftEmail,password).addOnCompleteListener(task -> {
                if (!active(request)) return;
                if (task.isSuccessful()) complete(); else fail(task.getException());
            });
        } else {
            final String displayName = draftName;
            session.firebase().createUserWithEmailAndPassword(draftEmail,password).addOnCompleteListener(task -> {
                if (!active(request)) return;
                if (!task.isSuccessful()) { fail(task.getException()); return; }
                FirebaseUser user = task.getResult().getUser();
                if (user == null || session.firebase().getCurrentUser() == null
                        || !user.getUid().equals(session.firebase().getCurrentUser().getUid())) {
                    fail(null); return;
                }
                session.saveName(displayName);
                // Name is retained locally by uid even if the optional remote profile write fails.
                user.updateProfile(new UserProfileChangeRequest.Builder().setDisplayName(displayName).build())
                        .addOnCompleteListener(profile -> { if (active(request)) complete(); });
            });
        }
    }
    /** Request/result state belongs to the ViewModel so rotation cannot cancel sign-in. */
    public void signInWithGoogle(android.app.Activity activity) {
        if (busy) {
            android.util.Log.i("TicketHubAuth", "credential.request.ignored busy");
            return;
        }
        clearErrors();
        if (!session.configured() || session.webClientId().isEmpty()) {
            generalError = R.string.auth_google_missing; changed(); return;
        }
        busy = true; success = false; changed();
        final int requestId = beginRequest();
        android.util.Log.i("TicketHubAuth", "credential.request");
        googleCancellation = new android.os.CancellationSignal();
        try {
            androidx.credentials.GetCredentialRequest request = new androidx.credentials.GetCredentialRequest.Builder()
                    .addCredentialOption(new com.google.android.libraries.identity.googleid.GetSignInWithGoogleOption.Builder(session.webClientId()).build()).build();
            androidx.credentials.CredentialManager.create(activity).getCredentialAsync(activity, request,
                    googleCancellation, androidx.core.content.ContextCompat.getMainExecutor(activity),
                    new androidx.credentials.CredentialManagerCallback<androidx.credentials.GetCredentialResponse,
                            androidx.credentials.exceptions.GetCredentialException>() {
                        @Override public void onResult(androidx.credentials.GetCredentialResponse result) {
                            if (!active(requestId)) return;
                            googleCancellation = null;
                            android.util.Log.i("TicketHubAuth", "credential.result");
                            try {
                                androidx.credentials.Credential credential = result.getCredential();
                                if (!(credential instanceof androidx.credentials.CustomCredential)
                                        || !com.google.android.libraries.identity.googleid.GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL.equals(credential.getType())) {
                                    googleFailure("credential.type", "UNSUPPORTED_CREDENTIAL_TYPE", R.string.auth_error_google);
                                    return;
                                }
                                String token = com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
                                        .createFrom(((androidx.credentials.CustomCredential) credential).getData()).getIdToken();
                                android.util.Log.i("TicketHubAuth", "firebase.signInWithCredential.start");
                                session.firebase().signInWithCredential(GoogleAuthProvider.getCredential(token, null))
                                        .addOnCompleteListener(task -> {
                                            if (!active(requestId)) return;
                                            if (task.isSuccessful() && session.firebase().getCurrentUser() != null) {
                                                android.util.Log.i("TicketHubAuth", "firebase.signInWithCredential.success");
                                                complete();
                                            } else {
                                                Exception error = task.getException();
                                                googleFailure("firebase", googleCode(error),
                                                        error instanceof com.google.firebase.FirebaseNetworkException ? R.string.auth_error_network
                                                        : error instanceof com.google.firebase.FirebaseTooManyRequestsException ? R.string.auth_error_rate
                                                        : R.string.auth_error_google);
                                            }
                                        });
                            } catch (Exception error) {
                                googleFailure("credential.parse_or_exchange", googleCode(error), R.string.auth_error_google);
                            }
                        }
                        @Override public void onError(androidx.credentials.exceptions.GetCredentialException error) {
                            if (!active(requestId)) return;
                            googleCancellation = null;
                            googleFailure("credential", credentialErrorCode(error),
                                    error instanceof androidx.credentials.exceptions.GetCredentialCancellationException ? R.string.auth_google_cancelled
                                    : error instanceof androidx.credentials.exceptions.NoCredentialException ? R.string.auth_google_no_account
                                    : R.string.auth_error_google);
                        }
                    });
        } catch (Exception error) {
            googleCancellation = null;
            googleFailure("credential.launch", googleCode(error), R.string.auth_error_google);
        }
    }

    private static String credentialErrorCode(androidx.credentials.exceptions.GetCredentialException error) {
        // AndroidX 1.6 restricts getType(); use the concrete public exception contract.
        if (error instanceof androidx.credentials.exceptions.GetCredentialCancellationException)
            return "android.credentials.GetCredentialException.TYPE_USER_CANCELED";
        if (error instanceof androidx.credentials.exceptions.NoCredentialException)
            return "android.credentials.GetCredentialException.TYPE_NO_CREDENTIAL";
        if (error instanceof androidx.credentials.exceptions.GetCredentialInterruptedException)
            return "android.credentials.GetCredentialException.TYPE_INTERRUPTED";
        return error.getClass().getSimpleName();
    }

    private static String googleCode(Exception error) {
        if (error instanceof FirebaseAuthException) return ((FirebaseAuthException) error).getErrorCode();
        return error == null ? "MISSING_FIREBASE_USER" : error.getClass().getSimpleName();
    }

    public void googleFailure(String stage, String code, int message) {
        busy = false; success = false;
        nameError = emailError = passwordError = 0;
        generalError = message;
        googleErrorStage = stage;
        googleErrorCode = code;
        // Only typed codes/stages: never exception messages, credentials, tokens or account data.
        android.util.Log.w("TicketHubAuth", "failure stage=" + stage + " code=" + code);
        changed();
    }

    @Override protected void onCleared() {
        closed = true;
        ++requestGeneration;
        if (googleCancellation != null) {
            android.util.Log.i("TicketHubAuth", "credential.cancel owner_cleared");
            googleCancellation.cancel();
        }
    }

    public void complete() { session.realSignInComplete(); busy = false; success = true; changed(); }
    public void fail(Exception error) {
        busy = false;
        // Google errors belong on Welcome, where there are no email/password fields.
        if (screen == Screen.WELCOME && !(error instanceof com.google.firebase.FirebaseNetworkException)
                && !(error instanceof com.google.firebase.FirebaseTooManyRequestsException)) {
            generalError = R.string.auth_error_google; changed(); return;
        }
        if (error instanceof FirebaseAuthUserCollisionException) emailError = R.string.auth_error_email_used;
        else if (error instanceof FirebaseAuthWeakPasswordException) passwordError = R.string.auth_error_weak;
        else if (error instanceof FirebaseAuthInvalidCredentialsException || error instanceof FirebaseAuthInvalidUserException) {
            String code = error instanceof FirebaseAuthException ? ((FirebaseAuthException)error).getErrorCode() : "";
            if ("ERROR_INVALID_EMAIL".equals(code)) emailError = R.string.auth_error_email;
            else if ("ERROR_USER_DISABLED".equals(code)) generalError = R.string.auth_error_disabled;
            else passwordError = R.string.auth_error_credentials;
        } else if (error instanceof com.google.firebase.FirebaseNetworkException) generalError = R.string.auth_error_network;
        else if (error instanceof com.google.firebase.FirebaseTooManyRequestsException) generalError = R.string.auth_error_rate;
        else generalError = R.string.auth_error_general;
        changed();
    }
}
