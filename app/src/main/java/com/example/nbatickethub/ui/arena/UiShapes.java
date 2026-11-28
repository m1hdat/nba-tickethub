package com.example.nbatickethub.ui.arena;

import android.content.Context;
import android.graphics.drawable.GradientDrawable;
import android.view.View;

/** Shape sizes are density-independent counterparts of the supplied theme.css. */
public final class UiShapes {
    private UiShapes() { }
    public static GradientDrawable rounded(Context context, int color, int radiusDp, int lineColor) {
        GradientDrawable shape = new GradientDrawable();
        shape.setColor(color);
        shape.setCornerRadius(radiusDp * context.getResources().getDisplayMetrics().density);
        if (lineColor != 0) shape.setStroke(Math.max(1, Math.round(context.getResources().getDisplayMetrics().density)), lineColor);
        return shape;
    }
    public static void card(View view, int fill, int radius, int line) {
        // Material/AppCompat tint survives setBackground() and otherwise repaints custom
        // surfaces with the theme's default purple. Shapes own their fill explicitly.
        if (view instanceof android.widget.Button) {
            view.setBackgroundTintList(null);
            view.setStateListAnimator(null);
            view.setElevation(0);
            if (view instanceof com.google.android.material.button.MaterialButton) {
                com.google.android.material.button.MaterialButton button = (com.google.android.material.button.MaterialButton) view;
                button.setInsetTop(0); button.setInsetBottom(0);
            }
        }
        view.setBackground(rounded(view.getContext(), fill, radius, line));
    }
}
