package com.example.nbatickethub;

import android.content.Intent;
import android.content.res.ColorStateList;
import android.os.Bundle;
import android.view.View;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import com.example.nbatickethub.state.AuthViewModel;
import com.example.nbatickethub.state.UiTheme;
import com.example.nbatickethub.ui.arena.UiShapes;
import com.google.android.material.textfield.TextInputLayout;

/** Native welcome/login/signup; real tokens are exchanged only by Firebase's SDK. */
public final class AuthActivity extends AppCompatActivity {
    private AuthViewModel model;
    private EditText name, email, password;
    private boolean homeOpened;
    private View authRoot;
    private final android.view.ViewTreeObserver.OnGlobalFocusChangeListener focusListener =
            (oldFocus,newFocus) -> styleFieldLabels();
    // Authentication is app identity, independent of booking/team personalization.
    private final UiTheme palette = UiTheme.defaultTheme();

    @Override public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        model = new androidx.lifecycle.ViewModelProvider(this).get(AuthViewModel.class);
        if (model.session.signedIn()) { openHome(); return; }
        androidx.activity.EdgeToEdge.enable(this,androidx.activity.SystemBarStyle.dark(0xff0d141a),androidx.activity.SystemBarStyle.dark(0xff0d141a));
        setContentView(R.layout.activity_auth);
        authRoot = findViewById(R.id.auth_root);
        ViewCompat.setAccessibilityHeading(findViewById(R.id.auth_form_title),true);
        name = findViewById(R.id.auth_name); email = findViewById(R.id.auth_email); password = findViewById(R.id.auth_password);
        name.setText(model.draftName); email.setText(model.draftEmail);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.auth_root),(view,insets) -> {
            androidx.core.graphics.Insets bars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            androidx.core.graphics.Insets keyboard = insets.getInsets(WindowInsetsCompat.Type.ime());
            findViewById(R.id.auth_welcome_actions).setPadding(dp(24),0,dp(24),bars.bottom+dp(8));
            findViewById(R.id.auth_form_screen).setPadding(bars.left,bars.top,bars.right,Math.max(bars.bottom,keyboard.bottom));
            return insets;
        });
        findViewById(R.id.auth_open_login).setOnClickListener(v -> navigate(AuthViewModel.Screen.LOGIN));
        findViewById(R.id.auth_open_signup).setOnClickListener(v -> navigate(AuthViewModel.Screen.SIGNUP));
        findViewById(R.id.auth_switch_form).setOnClickListener(v -> navigate(model.screen == AuthViewModel.Screen.LOGIN ? AuthViewModel.Screen.SIGNUP : AuthViewModel.Screen.LOGIN));
        findViewById(R.id.auth_back).setOnClickListener(v -> navigate(AuthViewModel.Screen.WELCOME));
        findViewById(R.id.auth_demo).setOnClickListener(v -> { if (!model.busy) { model.session.demoSignIn(); openHome(); } });
        findViewById(R.id.auth_submit).setOnClickListener(v -> submit());
        password.setOnEditorActionListener((v,action,event) -> { if (action == android.view.inputmethod.EditorInfo.IME_ACTION_DONE) { submit(); return true; } return false; });
        findViewById(R.id.auth_google).setOnClickListener(v -> google());
        findViewById(R.id.auth_form_google).setOnClickListener(v -> google());
        findViewById(R.id.auth_form_demo).setOnClickListener(v -> {
            if (!model.busy) { model.session.demoSignIn(); openHome(); }
        });
        ImageView hero = findViewById(R.id.auth_form_photo);
        hero.addOnLayoutChangeListener((v,left,top,right,bottom,oldLeft,oldTop,oldRight,oldBottom) -> {
            if (hero.getDrawable() == null || hero.getWidth() == 0) return;
            float width = hero.getDrawable().getIntrinsicWidth(), height = hero.getDrawable().getIntrinsicHeight();
            float scale = Math.max(hero.getWidth() / width, hero.getHeight() / height) * 1.65f;
            android.graphics.Matrix crop = new android.graphics.Matrix();
            crop.setScale(scale, scale);
            crop.postTranslate(hero.getWidth() / 2f - width * .5f * scale,
                    hero.getHeight() / 2f - height * .28f * scale);
            hero.setImageMatrix(crop);
        });
        getOnBackPressedDispatcher().addCallback(this,new androidx.activity.OnBackPressedCallback(true) {
            @Override public void handleOnBackPressed() {
                if (model.busy) return;
                if (model.screen != AuthViewModel.Screen.WELCOME) navigate(AuthViewModel.Screen.WELCOME);
                else { setEnabled(false); getOnBackPressedDispatcher().onBackPressed(); }
            }
        });
        authRoot.getViewTreeObserver().addOnGlobalFocusChangeListener(focusListener);
        model.changes.observe(this,ignored -> render());
    }

    private void navigate(AuthViewModel.Screen screen) {
        if (model.busy) return;
        model.draftName = name.getText().toString(); model.draftEmail = email.getText().toString();
        // Let Material update both its toggle state and the input transformation together.
        if (!(password.getTransformationMethod() instanceof android.text.method.PasswordTransformationMethod))
            findViewById(R.id.auth_password_layout).findViewById(com.google.android.material.R.id.text_input_end_icon).performClick();
        password.setText(""); hideKeyboard(); model.navigate(screen);
        ((ScrollView)findViewById(R.id.auth_form_scroll)).scrollTo(0,0);
    }
    private void submit() { model.submit(name.getText().toString(),email.getText().toString(),password.getText().toString()); }
    private void render() {
        if (model.success) { password.setText(""); openHome(); return; }
        boolean welcome = model.screen == AuthViewModel.Screen.WELCOME, signup = model.screen == AuthViewModel.Screen.SIGNUP;
        findViewById(R.id.auth_welcome_screen).setVisibility(welcome ? View.VISIBLE : View.GONE);
        findViewById(R.id.auth_form_screen).setVisibility(welcome ? View.GONE : View.VISIBLE);
        findViewById(R.id.auth_name_group).setVisibility(signup ? View.VISIBLE : View.GONE);
        ((TextView)findViewById(R.id.auth_form_title)).setText(signup ? R.string.auth_signup : R.string.auth_login);
        ((TextView)findViewById(R.id.auth_form_subtitle)).setText(signup ? R.string.auth_signup_subtitle : R.string.auth_login_subtitle);
        ((TextInputLayout)findViewById(R.id.auth_name_layout)).setError(model.nameError == 0 ? null : getString(model.nameError));
        ((TextInputLayout)findViewById(R.id.auth_email_layout)).setError(model.emailError == 0 ? null : getString(model.emailError));
        ((TextInputLayout)findViewById(R.id.auth_password_layout)).setError(model.passwordError == 0 ? null : getString(model.passwordError));
        for (int id : new int[]{R.id.auth_form_error,R.id.auth_welcome_error}) {
            TextView error = findViewById(id); error.setVisibility(model.generalError == 0 ? View.GONE : View.VISIBLE);
            if (model.generalError != 0) error.setText(model.googleErrorCode.isEmpty()
                    ? getString(model.generalError)
                    : getString(R.string.auth_google_error_detail, getString(model.generalError),
                            model.googleErrorStage, model.googleErrorCode));
        }
        for (int id : new int[]{R.id.auth_submit,R.id.auth_google,R.id.auth_form_google,R.id.auth_demo,R.id.auth_form_demo,R.id.auth_open_login,R.id.auth_open_signup,R.id.auth_switch_form,R.id.auth_back,R.id.auth_name,R.id.auth_email,R.id.auth_password}) findViewById(id).setEnabled(!model.busy);
        ((Button)findViewById(R.id.auth_submit)).setText(model.busy ? R.string.auth_sending : signup ? R.string.auth_signup : R.string.auth_login);
        primary(R.id.auth_open_login); primary(R.id.auth_submit);
        for (int id : new int[]{R.id.auth_google, R.id.auth_form_google}) {
            Button google = findViewById(id); UiShapes.card(google,0x3319222b,28,0xff65727c);google.setTextColor(UiTheme.TEXT);
            if (google instanceof com.google.android.material.button.MaterialButton) {
                com.google.android.material.button.MaterialButton material = (com.google.android.material.button.MaterialButton) google;
                material.setIcon(androidx.appcompat.content.res.AppCompatResources.getDrawable(this,R.drawable.ic_auth_google));
                material.setIconTint(null);
                material.setIconSize(dp(22));
                material.setIconPadding(dp(12));
                material.setIconGravity(com.google.android.material.button.MaterialButton.ICON_GRAVITY_TEXT_START);
            } else google.setCompoundDrawablesRelativeWithIntrinsicBounds(R.drawable.ic_auth_google,0,0,0);
        }
        UiShapes.card(findViewById(R.id.auth_back),0x9919222b,24,getColor(R.color.auth_line));
        View hero = findViewById(R.id.auth_form_hero);
        android.view.ViewGroup.LayoutParams heroSize = hero.getLayoutParams();
        int heroHeight = dp(276);
        if (heroSize.height != heroHeight) { heroSize.height = heroHeight; hero.setLayoutParams(heroSize); }
        for (int id : new int[]{R.id.auth_open_signup,R.id.auth_demo,R.id.auth_form_demo,R.id.auth_switch_form}) {
            Button link = findViewById(id); UiShapes.card(link,android.graphics.Color.TRANSPARENT,0,0); link.setTextColor(id == R.id.auth_demo || id == R.id.auth_form_demo ? getColor(R.color.auth_muted) : palette.accentText);
        }
        Button toggle = findViewById(R.id.auth_switch_form);
        String text = getString(signup ? R.string.auth_login_link : R.string.auth_create_link);
        android.text.SpannableString label = new android.text.SpannableString(text);
        String suffix = getString(signup ? R.string.auth_login : R.string.auth_signup);
        label.setSpan(new android.text.style.ForegroundColorSpan(getColor(R.color.auth_muted)),0,text.length()-suffix.length(),0);
        label.setSpan(new android.text.style.StyleSpan(android.graphics.Typeface.BOLD),text.length()-suffix.length(),text.length(),0);toggle.setText(label);
        int[][] states = {{android.R.attr.state_focused},{}};
        for (int id : new int[]{R.id.auth_name_layout,R.id.auth_email_layout,R.id.auth_password_layout}) {
            TextInputLayout field = findViewById(id);
            field.setBoxStrokeColorStateList(new ColorStateList(states,new int[]{palette.accent,getColor(R.color.auth_line)}));
            field.setStartIconTintList(new ColorStateList(states,new int[]{palette.accent,getColor(R.color.auth_muted)}));
        }
        styleFieldLabels();
    }
    private void styleFieldLabels() {
        if (authRoot == null || isDestroyed()) return;
        for (int[] pair : new int[][]{{R.id.auth_name,R.id.auth_name_label},{R.id.auth_email,R.id.auth_email_label},{R.id.auth_password,R.id.auth_password_label}}) {
            View input = authRoot.findViewById(pair[0]);
            TextView label = authRoot.findViewById(pair[1]);
            if (input != null && label != null)
                label.setTextColor(input.hasFocus() ? palette.accent : getColor(R.color.auth_muted));
        }
    }
    private void primary(int id) { Button button = findViewById(id);UiShapes.card(button,model.busy?UiTheme.DIVIDER:palette.accent,28,0);button.setTextColor(model.busy?UiTheme.MUTED:palette.onAccent); }
    private void google() { model.signInWithGoogle(this); }
    private int dp(int value) { return Math.round(value * getResources().getDisplayMetrics().density); }
    private void hideKeyboard() {
        androidx.core.view.WindowInsetsControllerCompat controller = ViewCompat.getWindowInsetsController(findViewById(R.id.auth_root));
        if (controller != null) controller.hide(WindowInsetsCompat.Type.ime());
    }
    private void openHome() {
        if (homeOpened || isFinishing() || isDestroyed()) return;
        homeOpened = true;
        android.util.Log.i("TicketHubAuth", "navigation.home session=" + (model.session.isDemo() ? "offline" : "firebase"));
        startActivity(new Intent(this,MainActivity.class).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK|Intent.FLAG_ACTIVITY_CLEAR_TASK)); finish(); }
    @Override protected void onSaveInstanceState(Bundle state) {
        if (name != null) { model.draftName = name.getText().toString(); model.draftEmail = email.getText().toString(); }
        super.onSaveInstanceState(state);
    }
    @Override protected void onDestroy() {
        if (authRoot != null && authRoot.getViewTreeObserver().isAlive())
            authRoot.getViewTreeObserver().removeOnGlobalFocusChangeListener(focusListener);
        super.onDestroy();
    }
}
