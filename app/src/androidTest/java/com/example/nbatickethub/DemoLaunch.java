package com.example.nbatickethub;

/** Explicit offline session/assessment route for existing Canvas regression fixtures.
 * New auth tests use the public welcome/demo flow instead of this fixture. */
public final class DemoLaunch {
    private DemoLaunch() { }
    public static androidx.test.core.app.ActivityScenario<MainActivity> launch() {
        android.content.Context context = androidx.test.platform.app.InstrumentationRegistry.getInstrumentation().getTargetContext();
        new com.example.nbatickethub.data.AuthSession(context).demoSignIn();
        return androidx.test.core.app.ActivityScenario.launch(new android.content.Intent(context,MainActivity.class)
                .putExtra(MainActivity.EXTRA_OPEN_DEMO,true));
    }
}
