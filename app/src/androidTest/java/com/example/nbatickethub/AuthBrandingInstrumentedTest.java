package com.example.nbatickethub;

import android.graphics.*;
import android.graphics.drawable.GradientDrawable;
import android.os.SystemClock;
import android.view.*;
import android.widget.*;
import androidx.test.core.app.ActivityScenario;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.platform.app.InstrumentationRegistry;
import com.example.nbatickethub.data.*;
import com.example.nbatickethub.state.UiTheme;
import com.google.android.material.textfield.TextInputLayout;
import org.junit.Test;
import org.junit.runner.RunWith;
import static org.junit.Assert.*;

@RunWith(AndroidJUnit4.class)
public class AuthBrandingInstrumentedTest {
    @Test public void authenticationKeepsDefaultColorsWithSavedTeamThemes() throws Exception {
        android.content.Context context = InstrumentationRegistry.getInstrumentation().getTargetContext();
        org.junit.Assume.assumeFalse(new AuthSession(context).configured());
        ThemePreferences preferences = new ThemePreferences(context);
        UiTheme.Settings saved = preferences.read();
        boolean demo = preferences.demoSignedIn();
        preferences.setDemoSignedIn(false);
        try {
            for (String team : new String[]{"lal", "det"}) {
                preferences.save(new UiTheme.Settings(team, true));
                try (ActivityScenario<AuthActivity> scenario = ActivityScenario.launch(AuthActivity.class)) {
                    scenario.onActivity(a -> a.findViewById(R.id.auth_open_login).performClick());
                    for (int width : new int[]{360,390,412}) {
                        scenario.onActivity(a -> {
                            View root = a.findViewById(R.id.auth_root);
                            ViewGroup.LayoutParams params = root.getLayoutParams();
                            params.width = Math.round(width * a.getResources().getDisplayMetrics().density);
                            root.setLayoutParams(params);
                            a.findViewById(R.id.auth_email).requestFocus();
                        });
                        InstrumentationRegistry.getInstrumentation().waitForIdleSync();
                        SystemClock.sleep(250);
                        checkAndRender(scenario, "login-" + team + "-" + width);
                        scenario.onActivity(a -> a.findViewById(R.id.auth_switch_form).performClick());
                        InstrumentationRegistry.getInstrumentation().waitForIdleSync();
                        SystemClock.sleep(250);
                        checkAndRender(scenario, "signup-" + team + "-" + width);
                        scenario.onActivity(a -> a.findViewById(R.id.auth_switch_form).performClick());
                    }
                    scenario.recreate();
                    scenario.onActivity(a -> assertEquals(0xff7fc0cb,
                            ((GradientDrawable)a.findViewById(R.id.auth_submit).getBackground()).getColor().getDefaultColor()));
                }
                assertEquals("Auth must not overwrite user's booking theme", team, preferences.read().teamId);
                assertTrue(preferences.read().followHome);
            }
        } finally {
            preferences.save(saved);
            preferences.setDemoSignedIn(demo);
        }
    }

    private void checkAndRender(ActivityScenario<AuthActivity> scenario, String name) throws Exception {
        final String[] source = new String[1];
        scenario.onActivity(a -> {
            View root = a.findViewById(R.id.auth_root);
            assertEquals(0xff7fc0cb, ((GradientDrawable)a.findViewById(R.id.auth_submit)
                    .getBackground()).getColor().getDefaultColor());
            for (int id : new int[]{R.id.auth_name_layout,R.id.auth_email_layout,R.id.auth_password_layout})
                assertEquals(0xff7fc0cb, ((TextInputLayout)a.findViewById(id)).getBoxStrokeColor());
            for (int id : new int[]{R.id.auth_submit,R.id.auth_form_google,R.id.auth_email_layout,R.id.auth_password_layout}) {
                View view = a.findViewById(id);
                Rect bounds = new Rect(); view.getDrawingRect(bounds);
                ((ViewGroup)root).offsetDescendantRectToMyCoords(view,bounds);
                assertTrue("Control fits horizontally", bounds.left >= 0 && bounds.right <= root.getWidth());
                assertTrue("48dp touch target", view.getHeight() >= Math.round(48*a.getResources().getDisplayMetrics().density));
            }
            // Native layout render, explicitly separate from a compositor/device screenshot.
            Bitmap bitmap = Bitmap.createBitmap(root.getWidth(),root.getHeight(),Bitmap.Config.ARGB_8888);
            root.draw(new Canvas(bitmap));
            java.io.File file = new java.io.File(a.getExternalFilesDir(null),"auth-v2-"+name+".png");
            try (java.io.FileOutputStream stream = new java.io.FileOutputStream(file)) {
                assertTrue(bitmap.compress(Bitmap.CompressFormat.PNG,100,stream));
            } catch (java.io.IOException error) { throw new AssertionError(error); }
            finally { bitmap.recycle(); }
            source[0] = file.getAbsolutePath();
        });
        for (String command : new String[]{"mkdir -p /sdcard/Download/tickethub-auth-v2",
                "cp " + source[0] + " /sdcard/Download/tickethub-auth-v2/" + name + ".png"}) {
            android.os.ParcelFileDescriptor descriptor = InstrumentationRegistry.getInstrumentation()
                    .getUiAutomation().executeShellCommand(command);
            try (java.io.InputStream stream = new android.os.ParcelFileDescriptor.AutoCloseInputStream(descriptor)) {
                byte[] bytes = new byte[1024]; while (stream.read(bytes) >= 0) { }
            }
        }
    }
}
