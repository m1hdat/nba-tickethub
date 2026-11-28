package com.example.nbatickethub;

import android.widget.TextView;
import androidx.lifecycle.ViewModelProvider;
import androidx.test.core.app.ActivityScenario;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.platform.app.InstrumentationRegistry;
import com.example.nbatickethub.data.*;
import com.example.nbatickethub.state.AuthViewModel;
import org.junit.*;
import org.junit.runner.RunWith;
import static org.junit.Assert.*;

/** Callback/UI-state checks only. No fabricated Firebase success or real account credentials. */
@RunWith(AndroidJUnit4.class)
public class AuthCallbackStateInstrumentedTest {
    private boolean oldDemo;
    private boolean prepared;
    private android.content.Context context;
    @Before public void prepare() {
        context = InstrumentationRegistry.getInstrumentation().getTargetContext();
        AuthSession session = new AuthSession(context);
        Assume.assumeTrue(session.firebase() == null || session.firebase().getCurrentUser() == null);
        ThemePreferences preferences = new ThemePreferences(context);
        oldDemo = preferences.demoSignedIn(); preferences.setDemoSignedIn(false);
        prepared = true;
    }
    @After public void restore() { if (prepared) new ThemePreferences(context).setDemoSignedIn(oldDemo); }

    private android.app.Activity waitFor(Class<?> type) {
        final java.util.concurrent.atomic.AtomicReference<android.app.Activity> result = new java.util.concurrent.atomic.AtomicReference<>();
        long deadline = android.os.SystemClock.uptimeMillis() + 45000;
        while (result.get() == null && android.os.SystemClock.uptimeMillis() < deadline) {
            InstrumentationRegistry.getInstrumentation().runOnMainSync(() -> {
                for (android.app.Activity activity : androidx.test.runner.lifecycle.ActivityLifecycleMonitorRegistry.getInstance()
                        .getActivitiesInStage(androidx.test.runner.lifecycle.Stage.RESUMED))
                    if (type.isInstance(activity)) result.set(activity);
            });
            if (result.get() == null) android.os.SystemClock.sleep(100);
        }
        assertNotNull("Expected resumed " + type.getSimpleName(), result.get()); return result.get();
    }

    @Test public void offlineHomeAndLogoutClearOldSessionAndAuthBackStack() {
        try (ActivityScenario<AuthActivity> scenario = ActivityScenario.launch(AuthActivity.class)) {
            scenario.onActivity(activity -> activity.findViewById(R.id.auth_demo).performClick());
            MainActivity home = (MainActivity) waitFor(MainActivity.class);
            long deadline = android.os.SystemClock.uptimeMillis() + 45000;
            java.util.concurrent.atomic.AtomicBoolean ready = new java.util.concurrent.atomic.AtomicBoolean();
            while (!ready.get() && android.os.SystemClock.uptimeMillis() < deadline) {
                InstrumentationRegistry.getInstrumentation().runOnMainSync(() -> ready.set(
                        home.findViewById(R.id.main).isShown() && home.findViewById(R.id.browse_account).hasOnClickListeners()));
                if (!ready.get()) android.os.SystemClock.sleep(100);
            }
            assertTrue(ready.get());
            AccountScope.Lease lease = AccountScope.capture(context);
            InstrumentationRegistry.getInstrumentation().runOnMainSync(() -> home.findViewById(R.id.browse_account).performClick());
            androidx.test.espresso.Espresso.onView(androidx.test.espresso.matcher.ViewMatchers.withId(R.id.account_logout))
                    .perform(androidx.test.espresso.action.ViewActions.click());
            AuthActivity auth = (AuthActivity) waitFor(AuthActivity.class);
            assertFalse(new AuthSession(context).signedIn()); assertFalse(lease.isCurrent(context));
            assertTrue(home.isFinishing() || home.isDestroyed());
            android.app.ActivityManager manager = (android.app.ActivityManager) context.getSystemService(android.content.Context.ACTIVITY_SERVICE);
            assertTrue(manager.getAppTasks().stream().anyMatch(task -> task.getTaskInfo().baseActivity != null
                    && AuthActivity.class.getName().equals(task.getTaskInfo().baseActivity.getClassName())));
            InstrumentationRegistry.getInstrumentation().runOnMainSync(auth::finish);
        }
    }

    @Test public void credentialCancellationOnSignupSurvivesRotationAndCanRetryWithoutPasswordError() {
        try (ActivityScenario<AuthActivity> scenario = ActivityScenario.launch(AuthActivity.class)) {
            scenario.onActivity(activity -> {
                AuthViewModel vm = new ViewModelProvider(activity).get(AuthViewModel.class);
                vm.navigate(AuthViewModel.Screen.SIGNUP);
                vm.busy = true;
                vm.googleFailure("credential", "android.credentials.GetCredentialException.TYPE_USER_CANCELED", R.string.auth_google_cancelled);
            });
            scenario.recreate();
            scenario.onActivity(activity -> {
                AuthViewModel vm = new ViewModelProvider(activity).get(AuthViewModel.class);
                assertEquals(AuthViewModel.Screen.SIGNUP, vm.screen);
                assertFalse(vm.busy); assertFalse(vm.success); assertEquals(0, vm.passwordError);
                String text = ((TextView) activity.findViewById(R.id.auth_form_error)).getText().toString();
                assertTrue(text.contains("TYPE_USER_CANCELED")); assertTrue(text.contains("credential"));
                assertTrue(activity.findViewById(R.id.auth_form_google).isEnabled());
                vm.navigate(AuthViewModel.Screen.LOGIN);
                assertTrue(vm.googleErrorCode.isEmpty());
            });
        }
    }

    @Test public void firebaseFailureIsVisibleOnSignupAndBusyGuardDoesNotLaunchDuplicateRequest() {
        try (ActivityScenario<AuthActivity> scenario = ActivityScenario.launch(AuthActivity.class)) {
            scenario.onActivity(activity -> {
                AuthViewModel vm = new ViewModelProvider(activity).get(AuthViewModel.class);
                vm.navigate(AuthViewModel.Screen.SIGNUP);
                vm.busy = true; vm.changed(); vm.signInWithGoogle(activity);
                assertTrue(vm.busy); assertFalse(activity.findViewById(R.id.auth_form_google).isEnabled());
                vm.googleFailure("firebase", "ERROR_NETWORK_REQUEST_FAILED", R.string.auth_error_network);
                assertFalse(vm.busy); assertEquals(0, vm.passwordError);
                assertTrue(((TextView) activity.findViewById(R.id.auth_form_error)).getText().toString().contains("ERROR_NETWORK_REQUEST_FAILED"));
            });
        }
    }
}
