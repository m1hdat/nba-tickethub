package com.example.nbatickethub;

import android.os.SystemClock;
import android.view.View;
import android.widget.*;
import androidx.test.core.app.ActivityScenario;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.platform.app.InstrumentationRegistry;
import com.example.nbatickethub.data.*;
import com.example.nbatickethub.state.AuthViewModel;
import org.junit.*;
import org.junit.runner.RunWith;
import static org.junit.Assert.*;
import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.action.ViewActions.*;
import static androidx.test.espresso.matcher.ViewMatchers.*;

/** Offline auth UI tests never submit real credentials or require a Firebase project. */
@RunWith(AndroidJUnit4.class)
public class AuthUiInstrumentedTest {
    private boolean previousDemo;
    private boolean prepared;
    private String previousKeyboard;
    private android.content.Context context;
    @Before public void setup() throws Exception {
        context=InstrumentationRegistry.getInstrumentation().getTargetContext();
        Assume.assumeFalse("These fixtures target the unconfigured offline build",new AuthSession(context).configured());
        ThemePreferences preferences=new ThemePreferences(context);previousDemo=preferences.demoSignedIn();preferences.setDemoSignedIn(false);prepared=true;
        previousKeyboard=android.provider.Settings.Secure.getString(context.getContentResolver(),"show_ime_with_hard_keyboard");
        command("settings put secure show_ime_with_hard_keyboard 1");
    }
    @After public void restore() throws Exception {
        if (!prepared) return;
        InstrumentationRegistry.getInstrumentation().runOnMainSync(()->{
            for(android.app.Activity activity:new java.util.ArrayList<>(androidx.test.runner.lifecycle.ActivityLifecycleMonitorRegistry.getInstance().getActivitiesInStage(androidx.test.runner.lifecycle.Stage.RESUMED))) activity.finish();
        });
        new ThemePreferences(context).setDemoSignedIn(previousDemo);
        command(previousKeyboard==null ? "settings delete secure show_ime_with_hard_keyboard" : "settings put secure show_ime_with_hard_keyboard "+Integer.parseInt(previousKeyboard));
    }
    private void command(String command) throws Exception {
        android.os.ParcelFileDescriptor fd=InstrumentationRegistry.getInstrumentation().getUiAutomation().executeShellCommand(command);
        try(java.io.InputStream in=new android.os.ParcelFileDescriptor.AutoCloseInputStream(fd)) {byte[] bytes=new byte[512];while(in.read(bytes)>=0) { }}
    }
    private void photo(String name) throws Exception {
        InstrumentationRegistry.getInstrumentation().waitForIdleSync();SystemClock.sleep(250);
        for(String command:new String[]{"mkdir -p /sdcard/Download/tickethub-auth","screencap -p /sdcard/Download/tickethub-auth/"+name+".png"}) {
            android.os.ParcelFileDescriptor fd=InstrumentationRegistry.getInstrumentation().getUiAutomation().executeShellCommand(command);
            try(java.io.InputStream input=new android.os.ParcelFileDescriptor.AutoCloseInputStream(fd)) {byte[] bytes=new byte[1024];while(input.read(bytes)>=0) { }}
        }
    }
    @Test public void formsValidateTogglePasswordAndReportMissingConfiguration() {
        try(ActivityScenario<AuthActivity> scenario=ActivityScenario.launch(AuthActivity.class)) {
            onView(withId(R.id.auth_open_login)).perform(click());onView(withId(R.id.auth_submit)).perform(click());
            scenario.onActivity(a->{assertNotNull(((com.google.android.material.textfield.TextInputLayout)a.findViewById(R.id.auth_email_layout)).getError());assertNotNull(((com.google.android.material.textfield.TextInputLayout)a.findViewById(R.id.auth_password_layout)).getError());});
            onView(withId(R.id.auth_email)).perform(replaceText("fan@example.com"));onView(withId(R.id.auth_password)).perform(replaceText("demo-only"));
            androidx.test.espresso.Espresso.closeSoftKeyboard();
            SystemClock.sleep(500); // Wait for the native IME inset/scroll animation, not just app idleness.
            onView(withId(R.id.auth_password)).perform(scrollTo());
            SystemClock.sleep(250);
            scenario.onActivity(a->assertTrue(((EditText)a.findViewById(R.id.auth_password)).getTransformationMethod() instanceof android.text.method.PasswordTransformationMethod));
            onView(withContentDescription(com.google.android.material.R.string.password_toggle_content_description)).perform(click());
            scenario.onActivity(a->assertFalse(((EditText)a.findViewById(R.id.auth_password)).getTransformationMethod() instanceof android.text.method.PasswordTransformationMethod));
            onView(withContentDescription(com.google.android.material.R.string.password_toggle_content_description)).perform(click());
            scenario.onActivity(a->assertTrue(((EditText)a.findViewById(R.id.auth_password)).getTransformationMethod() instanceof android.text.method.PasswordTransformationMethod));
            onView(withId(R.id.auth_submit)).perform(scrollTo(),click());
            scenario.onActivity(a->assertEquals(a.getString(R.string.auth_config_missing),((TextView)a.findViewById(R.id.auth_form_error)).getText().toString()));
            onView(withId(R.id.auth_switch_form)).perform(scrollTo(),click());
            onView(withId(R.id.auth_submit)).perform(scrollTo(),click());
            scenario.onActivity(a->assertNotNull(((com.google.android.material.textfield.TextInputLayout)a.findViewById(R.id.auth_name_layout)).getError()));
            scenario.onActivity(a->{AuthViewModel vm=new androidx.lifecycle.ViewModelProvider(a).get(AuthViewModel.class);vm.busy=true;vm.changed();assertFalse(a.findViewById(R.id.auth_submit).isEnabled());vm.busy=false;vm.changed();});
            scenario.onActivity(a->{AuthViewModel vm=new androidx.lifecycle.ViewModelProvider(a).get(AuthViewModel.class);vm.fail(new com.google.firebase.auth.FirebaseAuthInvalidCredentialsException("ERROR_INVALID_EMAIL","Invalid email"));assertEquals(a.getString(R.string.auth_error_email),((com.google.android.material.textfield.TextInputLayout)a.findViewById(R.id.auth_email_layout)).getError().toString());});
        }
    }
    @Test public void layoutsFit360390412AndKeyboardCanScrollToAction() throws Exception {
        try(ActivityScenario<AuthActivity> scenario=ActivityScenario.launch(AuthActivity.class)) {
            for(int width:new int[]{360,390,412}) {
                scenario.onActivity(a->{View root=a.findViewById(R.id.auth_root);android.view.ViewGroup.LayoutParams p=root.getLayoutParams();p.width=Math.round(width*a.getResources().getDisplayMetrics().density);root.setLayoutParams(p);});SystemClock.sleep(250);
                photo("welcome-"+width);
                onView(withId(R.id.auth_open_login)).perform(click());photo("login-"+width);
                onView(withId(R.id.auth_switch_form)).perform(scrollTo(),click());photo("signup-"+width);
                scenario.onActivity(a->{View root=a.findViewById(R.id.auth_root);for(int id:new int[]{R.id.auth_submit,R.id.auth_email_layout,R.id.auth_password_layout}) {View v=a.findViewById(id);android.graphics.Rect bounds=new android.graphics.Rect();v.getDrawingRect(bounds);((android.view.ViewGroup)root).offsetDescendantRectToMyCoords(v,bounds);assertTrue(bounds.left>=0);assertTrue(bounds.right<=root.getWidth());assertTrue(v.getWidth()>0);}});
                onView(withId(R.id.auth_password)).perform(scrollTo(),click(),replaceText("offline-preview"));
                scenario.onActivity(a->{android.view.inputmethod.InputMethodManager ime=(android.view.inputmethod.InputMethodManager)a.getSystemService(android.content.Context.INPUT_METHOD_SERVICE);ime.showSoftInput(a.findViewById(R.id.auth_password),android.view.inputmethod.InputMethodManager.SHOW_IMPLICIT);});
                java.util.concurrent.atomic.AtomicBoolean keyboard=new java.util.concurrent.atomic.AtomicBoolean();long end=SystemClock.uptimeMillis()+5000;
                while(!keyboard.get()&&SystemClock.uptimeMillis()<end){scenario.onActivity(a->{androidx.core.view.WindowInsetsCompat insets=androidx.core.view.ViewCompat.getRootWindowInsets(a.findViewById(R.id.auth_root));keyboard.set(insets!=null&&insets.isVisible(androidx.core.view.WindowInsetsCompat.Type.ime()));});if(!keyboard.get())SystemClock.sleep(100);}
                assertTrue("Capture must contain the real soft keyboard",keyboard.get());
                photo("signup-keyboard-"+width);
                onView(withId(R.id.auth_submit)).perform(scrollTo());
                onView(withId(R.id.auth_submit)).check(androidx.test.espresso.assertion.ViewAssertions.matches(isDisplayed()));
                androidx.test.espresso.Espresso.closeSoftKeyboard();onView(withId(R.id.auth_back)).perform(scrollTo(),click());
            }
        }
    }
    private android.app.Activity resumed() {
        final java.util.concurrent.atomic.AtomicReference<android.app.Activity> value=new java.util.concurrent.atomic.AtomicReference<>();
        InstrumentationRegistry.getInstrumentation().runOnMainSync(()->{for(android.app.Activity activity:androidx.test.runner.lifecycle.ActivityLifecycleMonitorRegistry.getInstance().getActivitiesInStage(androidx.test.runner.lifecycle.Stage.RESUMED))value.set(activity);});return value.get();
    }
    private android.app.Activity waitFor(Class<?> type) {
        long end=SystemClock.uptimeMillis()+60000;
        while(SystemClock.uptimeMillis()<end) {
            android.app.Activity activity=resumed();java.util.concurrent.atomic.AtomicBoolean ready=new java.util.concurrent.atomic.AtomicBoolean();
            if(type.isInstance(activity))InstrumentationRegistry.getInstrumentation().runOnMainSync(()->ready.set(activity instanceof MainActivity ? activity.findViewById(R.id.browse_account).hasOnClickListeners() && activity.findViewById(R.id.main).isShown() : activity.findViewById(R.id.auth_root)!=null));
            if(ready.get())return activity;SystemClock.sleep(100);
        }
        throw new AssertionError("Expected resumed "+type.getSimpleName());
    }
    @Test public void demoHomePersistedSessionAssessmentEntryAndLogoutKeepLocalOrders() throws Exception {
        String fixture="auth-fixture-"+java.util.UUID.randomUUID();
        com.example.nbatickethub.data.ArenaDataset base=new com.example.nbatickethub.data.mock.MockArenaRepository(new AndroidAssetSource(context.getAssets())).load("mock/arena-small.json");
        com.example.nbatickethub.model.Game original=base.games.values().iterator().next();
        com.example.nbatickethub.model.Game game=new com.example.nbatickethub.model.Game(fixture,original.homeTeamId,original.awayTeamId,original.arenaId,original.displayTime,original.provenance);
        java.util.List<com.example.nbatickethub.model.GameSeat> offers=new java.util.ArrayList<>();String seatId=null;
        for(com.example.nbatickethub.model.GameSeat offer:base.inventory.get(original.id).values()) {
            offers.add(new com.example.nbatickethub.model.GameSeat(fixture,offer.seatId,offer.baseStatus,offer.price,offer.provenance,offer.ticketCategory));
            if(seatId==null&&offer.baseStatus==com.example.nbatickethub.model.SeatStatus.AVAILABLE)seatId=offer.seatId;
        }
        assertNotNull(seatId);
        com.example.nbatickethub.data.ArenaDataset data=base.withInventory(new java.util.ArrayList<>(base.teams.values()),java.util.Collections.singletonList(game),offers);
        String before;
        try(BookingStore store=new BookingStore(context)){store.book(data,game,java.util.Collections.singletonList(seatId),fixture);before=store.orders().toString();}
        try {
        try(ActivityScenario<AuthActivity> scenario=ActivityScenario.launch(AuthActivity.class)) {
            onView(withId(R.id.auth_demo)).perform(click());waitFor(MainActivity.class);
            onView(withId(R.id.nav_home)).check(androidx.test.espresso.assertion.ViewAssertions.matches(isDisplayed()));assertTrue(new AuthSession(context).isDemo());
            onView(withId(R.id.browse_account)).perform(click());onView(withId(R.id.open_demo)).perform(click());
            android.app.Activity main=waitFor(MainActivity.class);
            InstrumentationRegistry.getInstrumentation().runOnMainSync(()->assertEquals(200,new androidx.lifecycle.ViewModelProvider((MainActivity)main).get(com.example.nbatickethub.state.ArenaSelectionViewModel.class).selection.dataset().capacity()));
            InstrumentationRegistry.getInstrumentation().runOnMainSync(()->main.findViewById(R.id.nav_home).performClick());
            onView(withId(R.id.browse_account)).perform(click());onView(withId(R.id.account_logout)).perform(click());waitFor(AuthActivity.class);
            assertFalse(new AuthSession(context).signedIn());onView(withId(R.id.auth_open_login)).check(androidx.test.espresso.assertion.ViewAssertions.matches(isDisplayed()));
            try(BookingStore store=new BookingStore(context)){assertEquals(before,store.orders().toString());}
        }
        new AuthSession(context).demoSignIn();
        InstrumentationRegistry.getInstrumentation().runOnMainSync(()->context.startActivity(new android.content.Intent(context,AuthActivity.class).addFlags(android.content.Intent.FLAG_ACTIVITY_NEW_TASK)));
        waitFor(MainActivity.class);onView(withId(R.id.nav_home)).check(androidx.test.espresso.assertion.ViewAssertions.matches(isDisplayed()));
        } finally {
            try(BookingStore store=new BookingStore(context)) {
                store.getWritableDatabase().delete("tickets","order_id=?",new String[]{fixture});
                store.getWritableDatabase().delete("orders","id=?",new String[]{fixture});
            }
        }
    }
    @Test public void googleWithoutConfigShowsClearMessageAndFormSurvivesRotation() {
        try(ActivityScenario<AuthActivity> scenario=ActivityScenario.launch(AuthActivity.class)) {
            onView(withId(R.id.auth_google)).perform(click());scenario.onActivity(a->assertEquals(a.getString(R.string.auth_google_missing),((TextView)a.findViewById(R.id.auth_welcome_error)).getText().toString()));
            scenario.onActivity(a->{AuthViewModel vm=new androidx.lifecycle.ViewModelProvider(a).get(AuthViewModel.class);vm.fail(new com.google.firebase.auth.FirebaseAuthInvalidCredentialsException("ERROR_INVALID_CREDENTIAL","Invalid provider credential"));assertEquals(a.getString(R.string.auth_error_google),((TextView)a.findViewById(R.id.auth_welcome_error)).getText().toString());});
            onView(withId(R.id.auth_open_signup)).perform(click());onView(withId(R.id.auth_name)).perform(replaceText("Offline Fan"));onView(withId(R.id.auth_email)).perform(replaceText("fan@example.com"));
            scenario.recreate();scenario.onActivity(a->{assertEquals(a.getString(R.string.auth_signup),((TextView)a.findViewById(R.id.auth_form_title)).getText().toString());assertEquals("Offline Fan",((EditText)a.findViewById(R.id.auth_name)).getText().toString());assertEquals("fan@example.com",((EditText)a.findViewById(R.id.auth_email)).getText().toString());});
        }
    }
}
