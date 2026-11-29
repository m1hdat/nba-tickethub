package com.example.nbatickethub.ui.arena;

import android.content.res.ColorStateList;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import com.example.nbatickethub.state.UiTheme;

/** Native UI tinting deliberately skips all diagram/perspective Views and their render data. */
public final class UiSurfaces {
    private UiSurfaces() { }
    private static android.graphics.Typeface regular, semibold, bold, heavy, black, display;
    static void typography(TextView view) {
        if (regular == null) {
            regular = androidx.core.content.res.ResourcesCompat.getFont(view.getContext(), com.example.nbatickethub.R.font.inter_400);
            bold = androidx.core.content.res.ResourcesCompat.getFont(view.getContext(), com.example.nbatickethub.R.font.inter_700);
            semibold = androidx.core.content.res.ResourcesCompat.getFont(view.getContext(), com.example.nbatickethub.R.font.inter_600);
            heavy = androidx.core.content.res.ResourcesCompat.getFont(view.getContext(), com.example.nbatickethub.R.font.inter_800);
            black = androidx.core.content.res.ResourcesCompat.getFont(view.getContext(), com.example.nbatickethub.R.font.inter_900);
            display = androidx.core.content.res.ResourcesCompat.getFont(view.getContext(), com.example.nbatickethub.R.font.archivo_900);
        }
        boolean heading = "display-heading".equals(view.getTag()) || view.getId() == com.example.nbatickethub.R.id.venue_title;
        view.setTypeface(heading ? display : "body-heading".equals(view.getTag()) ? heavy
                : view instanceof Button ? semibold
                : "accent-text".equals(view.getTag()) && view.getTypeface() != null && view.getTypeface().isBold() ? heavy
                : view.getTypeface() != null && view.getTypeface().isBold() ? bold : regular);
        view.setIncludeFontPadding(false);
        if (view.getId() == com.example.nbatickethub.R.id.match_from_price) {
            view.setTypeface(black); view.setLetterSpacing(-.02f);
        }
        if (view.getId() == com.example.nbatickethub.R.id.hero_headline) view.setLetterSpacing(-.02f);
    }
    public static <T> android.widget.ArrayAdapter<T> spinner(android.content.Context context, java.util.List<T> values) {
        android.widget.ArrayAdapter<T> adapter = new android.widget.ArrayAdapter<T>(context, android.R.layout.simple_spinner_item, values) {
            @Override public View getView(int position, View recycled, ViewGroup parent) {
                View view = super.getView(position, recycled, parent);
                ((TextView) view).setTextColor(UiTheme.TEXT);
                ((TextView) view).setTextSize(14);
                typography((TextView) view);
                return view;
            }
        };
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        return adapter;
    }
    public static void tint(View view, UiTheme palette) {
        if (view.getVisibility() == View.GONE) return;
        if (view instanceof ArenaView || view instanceof SeatPerspectiveView) return;
        if (view instanceof android.widget.ImageButton) {
            UiShapes.card(view, UiTheme.SURFACE, view.getId() == com.example.nbatickethub.R.id.browse_account ? 99 : 14, UiTheme.DIVIDER);
            if (view.getId() == com.example.nbatickethub.R.id.browse_account) {
                int inset=Math.round(2*view.getResources().getDisplayMetrics().density);
                view.setBackground(new android.graphics.drawable.InsetDrawable(UiShapes.rounded(view.getContext(),UiTheme.SURFACE,99,UiTheme.DIVIDER),inset));
            }
            ((android.widget.ImageButton) view).setImageTintList(ColorStateList.valueOf(UiTheme.TEXT));
        }
        if (view instanceof TextView) typography((TextView) view);
        if (view instanceof androidx.appcompat.widget.SwitchCompat) {
            androidx.appcompat.widget.SwitchCompat toggle=(androidx.appcompat.widget.SwitchCompat)view;
            toggle.setBackgroundColor(android.graphics.Color.TRANSPARENT);toggle.setTextColor(UiTheme.TEXT);toggle.setTextSize(13);
            toggle.setThumbTintList(ColorStateList.valueOf(UiTheme.TEXT));
            toggle.setTrackTintList(new ColorStateList(new int[][]{{android.R.attr.state_checked},{}},new int[]{view.getResources().getColor(com.example.nbatickethub.R.color.pdf_teal,null),0xff34465b}));
            return;
        }
        View featureHeader = view instanceof android.widget.LinearLayout && view.getTag() instanceof String
                ? view.findViewById(com.example.nbatickethub.R.id.match_feature_header) : null;
        if (featureHeader != null && featureHeader.getParent() == view && featureHeader.getVisibility() == View.VISIBLE) {
            float density = view.getResources().getDisplayMetrics().density;
            android.graphics.drawable.Drawable art = androidx.appcompat.content.res.AppCompatResources.getDrawable(view.getContext(), com.example.nbatickethub.R.drawable.home_hero_decor).mutate();
            art.setTint(palette.accent);
            android.graphics.drawable.LayerDrawable layers = new android.graphics.drawable.LayerDrawable(new android.graphics.drawable.Drawable[]{UiShapes.rounded(view.getContext(),0xff1b222b,24,0xff2a3340),art});
            layers.setLayerWidth(1,Math.round(210*density)); layers.setLayerHeight(1,Math.round(250*density)); layers.setLayerGravity(1,android.view.Gravity.TOP|android.view.Gravity.RIGHT);
            view.setBackground(layers); view.setClipToOutline(true);
        }
        // Calendar owns its selected/empty-day colors; generic button tint must not erase them.
        if (Boolean.TRUE.equals(view.getTag(com.example.nbatickethub.R.id.month_grid))) return;
        if (view.getId() == com.example.nbatickethub.R.id.conference_tabs)
            UiShapes.card(view,0xff131b24,16,UiTheme.DIVIDER);
        if (view.getId() == com.example.nbatickethub.R.id.hero_kicker) {
            TextView text=(TextView)view;
            text.setCompoundDrawables(dot(view,palette.accent,7),null,null,null);
            text.setCompoundDrawablePadding(Math.round(7*view.getResources().getDisplayMetrics().density));
        }
        if (view instanceof Button) {
            int id = view.getId();
            boolean primary = id == com.example.nbatickethub.R.id.open_match
                    || id == com.example.nbatickethub.R.id.detail_choose_seats
                    || id == com.example.nbatickethub.R.id.booking_continue
                    || id == com.example.nbatickethub.R.id.booking_confirm
                    || id == com.example.nbatickethub.R.id.toggle_seat
                    || id == com.example.nbatickethub.R.id.account_use_demo
                    || id == com.example.nbatickethub.R.id.account_sign_in
                    || id == com.example.nbatickethub.R.id.theme_apply
                    || id == com.example.nbatickethub.R.id.teams_east && view.isSelected()
                    || id == com.example.nbatickethub.R.id.teams_west && view.isSelected();
            UiShapes.card(view, primary ? view.isEnabled() ? palette.accent : UiTheme.DIVIDER : UiTheme.SURFACE, primary ? 16 : 14, primary ? 0 : UiTheme.DIVIDER);
            ((Button) view).setTextColor(!view.isEnabled() ? UiTheme.MUTED : primary ? palette.onAccent : view.isSelected() ? palette.accentText : UiTheme.TEXT);
            ((Button) view).setAllCaps(false);
            ((Button) view).setLetterSpacing(0);
            if (primary) ((Button) view).setTypeface(heavy);
            view.setMinimumHeight(Math.round(48 * view.getResources().getDisplayMetrics().density));
            if (id == com.example.nbatickethub.R.id.browse_all_matches || id == com.example.nbatickethub.R.id.account_guest
                    || id == com.example.nbatickethub.R.id.account_back || id == com.example.nbatickethub.R.id.match_clear
                    || id == com.example.nbatickethub.R.id.fullscreen_view) {
                UiShapes.card(view, android.graphics.Color.TRANSPARENT, 0, 0);
                ((Button) view).setTextColor(palette.accentText);
                if (id == com.example.nbatickethub.R.id.match_clear) {
                    ((Button)view).setMinWidth(0);view.setMinimumWidth(0);view.setPadding(0,0,0,0);
                }
            }
            if (id == com.example.nbatickethub.R.id.browse_theme_studio || id == com.example.nbatickethub.R.id.open_demo) {
                int inset=Math.round(4*view.getResources().getDisplayMetrics().density);
                android.graphics.drawable.Drawable shape=UiShapes.rounded(view.getContext(),UiTheme.SURFACE,id == com.example.nbatickethub.R.id.browse_theme_studio ? 99 : 14,UiTheme.DIVIDER);
                view.setBackground(new android.graphics.drawable.InsetDrawable(shape,0,inset,0,inset));
                ((Button) view).setTextSize(12);
                if (id == com.example.nbatickethub.R.id.browse_theme_studio) {
                    Button button=(Button)view; button.setTextSize(13);button.setTypeface(bold);
                    int padding=Math.round(13*view.getResources().getDisplayMetrics().density);
                    button.setPadding(padding,0,padding,0);button.setMinWidth(0);
                    button.setCompoundDrawables(dot(view,palette.accent,9),null,null,null);
                    button.setCompoundDrawablePadding(Math.round(8*view.getResources().getDisplayMetrics().density));
                }
            }
            if (id == com.example.nbatickethub.R.id.reset_view) {
                int inset=Math.round(11*view.getResources().getDisplayMetrics().density);
                view.setBackground(new android.graphics.drawable.InsetDrawable(UiShapes.rounded(view.getContext(),UiTheme.SURFACE,14,UiTheme.DIVIDER),0,inset,0,inset));
                ((Button)view).setTextSize(11);((Button)view).setMinWidth(0);view.setPadding(0,0,0,0);
            }
            if (id == com.example.nbatickethub.R.id.tickets_account) {
                int inset=Math.round(8*view.getResources().getDisplayMetrics().density);
                view.setBackground(new android.graphics.drawable.InsetDrawable(UiShapes.rounded(view.getContext(),UiTheme.SURFACE,99,UiTheme.DIVIDER),0,inset,0,inset));
                ((Button)view).setTextSize(12);
            }
            if (id == com.example.nbatickethub.R.id.match_team) {
                UiShapes.card(view,view.getResources().getColor(com.example.nbatickethub.R.color.pdf_teal_bg,null),99,view.getResources().getColor(com.example.nbatickethub.R.color.pdf_teal_line,null));
                int inset=Math.round(5*view.getResources().getDisplayMetrics().density);
                view.setBackground(new android.graphics.drawable.InsetDrawable(view.getBackground(),0,inset,0,inset));
            }
            if (id == com.example.nbatickethub.R.id.teams_east || id == com.example.nbatickethub.R.id.teams_west) {
                int inset=Math.round(2*view.getResources().getDisplayMetrics().density);
                view.setBackground(new android.graphics.drawable.InsetDrawable(UiShapes.rounded(view.getContext(),view.isSelected()?palette.accent:android.graphics.Color.TRANSPARENT,12,0),0,inset,0,inset));
                ((Button)view).setTextSize(14);((Button)view).setTypeface(semibold);
                ((Button)view).setTextColor(view.isSelected()?palette.onAccent:UiTheme.MUTED);
            }
            int icon = id == com.example.nbatickethub.R.id.nav_home ? com.example.nbatickethub.R.drawable.ic_nav_home
                    : id == com.example.nbatickethub.R.id.nav_schedule ? com.example.nbatickethub.R.drawable.ic_calendar
                    : id == com.example.nbatickethub.R.id.nav_teams ? com.example.nbatickethub.R.drawable.ic_nav_teams
                    : id == com.example.nbatickethub.R.id.nav_tickets ? com.example.nbatickethub.R.drawable.ic_nav_ticket : 0;
            if (icon != 0) navigation((Button) view, palette, icon);
            if (id == com.example.nbatickethub.R.id.theme_studio || id == com.example.nbatickethub.R.id.show_games) {
                Button button = (Button) view;
                button.setText(""); button.setMinWidth(0); button.setMinimumWidth(0); button.setPadding(0,0,0,0);
                android.graphics.drawable.Drawable glyph = androidx.appcompat.content.res.AppCompatResources.getDrawable(view.getContext(),
                        id == com.example.nbatickethub.R.id.theme_studio ? com.example.nbatickethub.R.drawable.ic_colors : com.example.nbatickethub.R.drawable.ic_calendar).mutate();
                glyph.setTint(UiTheme.TEXT);
                int size = Math.round(23 * view.getResources().getDisplayMetrics().density); glyph.setBounds(0,0,size,size);
                button.setCompoundDrawables(glyph,null,null,null);
                button.setGravity(android.view.Gravity.CENTER); button.setPadding(Math.round(12*view.getResources().getDisplayMetrics().density),0,0,0);
            }
        } else if (view instanceof TextView && "accent-text".equals(view.getTag())) ((TextView) view).setTextColor(palette.accentText);
        if (view instanceof ViewGroup) for (int i = 0; i < ((ViewGroup) view).getChildCount(); i++) {
            tint(((ViewGroup) view).getChildAt(i), palette);
        }
    }
    private static android.graphics.drawable.Drawable dot(View view,int color,int size) {
        android.graphics.drawable.GradientDrawable shape=new android.graphics.drawable.GradientDrawable();
        shape.setShape(android.graphics.drawable.GradientDrawable.OVAL);shape.setColor(color);
        int pixels=Math.round(size*view.getResources().getDisplayMetrics().density);shape.setBounds(0,0,pixels,pixels);
        return shape;
    }
    public static void fitSheet(com.google.android.material.bottomsheet.BottomSheetDialog dialog, View content, float fraction) {
        View app=dialog.getOwnerActivity()==null ? null : dialog.getOwnerActivity().findViewById(com.example.nbatickethub.R.id.main);
        if (app == null && content.getContext() instanceof android.app.Activity)
            app=((android.app.Activity)content.getContext()).findViewById(com.example.nbatickethub.R.id.main);
        int available=app!=null && app.getHeight()>0 ? app.getHeight()-app.getPaddingTop()-app.getPaddingBottom()
                : content.getResources().getDisplayMetrics().heightPixels;
        int navigation=app==null ? 0 : app.getPaddingBottom();
        int height = Math.round(available * fraction)+navigation;
        android.widget.FrameLayout container = dialog.findViewById(com.google.android.material.R.id.design_bottom_sheet);
        if (container != null) {
            container.getLayoutParams().height = height;
            // The container also paints the gesture-navigation inset. A transparent
            // container reveals Material's light window surface below a dark sheet.
            UiShapes.card(container,0xff0f161e,28,0);
            float corner=28*content.getResources().getDisplayMetrics().density;
            ((android.graphics.drawable.GradientDrawable)container.getBackground()).setCornerRadii(new float[]{corner,corner,corner,corner,0,0,0,0});
            content.getLayoutParams().height = ViewGroup.LayoutParams.MATCH_PARENT;
            container.requestLayout();
        }
        if (app != null && container != null) {
            View owner = app;
            // MainActivity keeps the existing dialog during rotation. Resize its
            // container from the new viewport without replacing draft controls.
            View.OnLayoutChangeListener resize = (view, l, t, r, b, ol, ot, or, ob) -> {
                if (!dialog.isShowing()) return;
                int viewport = owner.getHeight() - owner.getPaddingTop() - owner.getPaddingBottom();
                int target = Math.round(viewport * fraction) + owner.getPaddingBottom();
                if (viewport > 0 && container.getLayoutParams().height != target) {
                    container.getLayoutParams().height = target;
                    dialog.getBehavior().setMaxHeight(target);
                    container.requestLayout();
                }
            };
            owner.addOnLayoutChangeListener(resize);
            content.addOnAttachStateChangeListener(new View.OnAttachStateChangeListener() {
                @Override public void onViewAttachedToWindow(View view) { }
                @Override public void onViewDetachedFromWindow(View view) {
                    owner.removeOnLayoutChangeListener(resize);
                    view.removeOnAttachStateChangeListener(this);
                }
            });
        }
        int left = content.getPaddingLeft(), top = content.getPaddingTop(), right = content.getPaddingRight();
        androidx.core.view.ViewCompat.setOnApplyWindowInsetsListener(content, (view, insets) -> {
            int bottom = insets.getInsets(androidx.core.view.WindowInsetsCompat.Type.systemBars()).bottom;
            int parentInset=container==null ? 0 : container.getPaddingBottom();
            view.setPadding(left, top, right, Math.max(0,bottom-parentInset));
            return insets;
        });
        androidx.core.view.ViewCompat.requestApplyInsets(content);
        if (dialog.getWindow() != null) {
            android.view.WindowManager.LayoutParams attributes=dialog.getWindow().getAttributes(); attributes.dimAmount=.6f; dialog.getWindow().setAttributes(attributes);
            dialog.getWindow().setNavigationBarColor(0xff0f161e);
            if (android.os.Build.VERSION.SDK_INT >= 29) dialog.getWindow().setNavigationBarContrastEnforced(false);
            androidx.core.view.WindowCompat.getInsetsController(dialog.getWindow(),dialog.getWindow().getDecorView()).setAppearanceLightNavigationBars(false);
        }
        dialog.getBehavior().setMaxHeight(height);
        dialog.getBehavior().setSkipCollapsed(true);
        dialog.getBehavior().setState(com.google.android.material.bottomsheet.BottomSheetBehavior.STATE_EXPANDED);
    }
    private static void navigation(Button button, UiTheme palette, int resource) {
        float density = button.getResources().getDisplayMetrics().density;
        int color = button.isSelected() ? palette.accentText : UiTheme.MUTED;
        android.graphics.drawable.Drawable icon = androidx.appcompat.content.res.AppCompatResources.getDrawable(button.getContext(), resource).mutate();
        icon.setBounds(0, 0, Math.round(24 * density), Math.round(24 * density)); icon.setTint(color);
        button.setCompoundDrawables(null, icon, null, null); button.setCompoundDrawablePadding(Math.round(4 * density));
        button.setTextColor(color); button.setTextSize(11); button.setPadding(0, Math.round(8 * density), 0, Math.round(4 * density));
        button.setGravity(android.view.Gravity.CENTER); button.setMinWidth(0);
        UiShapes.card(button, android.graphics.Color.TRANSPARENT, 0, 0);
        if (button.isSelected()) {
            android.graphics.drawable.LayerDrawable marker = new android.graphics.drawable.LayerDrawable(new android.graphics.drawable.Drawable[]{UiShapes.rounded(button.getContext(), palette.accent, 2, 0)});
            marker.setLayerWidth(0, Math.round(28 * density)); marker.setLayerHeight(0, Math.round(3 * density));
            marker.setLayerGravity(0, android.view.Gravity.TOP | android.view.Gravity.CENTER_HORIZONTAL);
            button.setBackground(marker);
        }
    }
}
