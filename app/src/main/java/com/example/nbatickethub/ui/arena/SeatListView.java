package com.example.nbatickethub.ui.arena;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;
import android.util.AttributeSet;
import android.widget.ListView;

import com.example.nbatickethub.state.UiTheme;

/** A slim theme-colored scroll indicator without changing ListView touch handling. */
public final class SeatListView extends ListView {
    private final Paint indicatorPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF indicatorBounds = new RectF();
    private final float density;
    private int indicatorColor = 0xfff2a45a;

    public SeatListView(Context context, AttributeSet attrs) {
        super(context, attrs);
        density = getResources().getDisplayMetrics().density;
        setVerticalScrollBarEnabled(false);
        setSmoothScrollbarEnabled(true);
    }

    public void setIndicatorColor(int color) {
        indicatorColor = color;
        invalidate();
    }

    @Override
    public void onDrawForeground(Canvas canvas) {
        super.onDrawForeground(canvas);
        int range = computeVerticalScrollRange();
        int extent = computeVerticalScrollExtent();
        if (extent <= 0 || range <= extent) return;

        float inset = 4 * density;
        float trackHeight = getHeight() - 2 * inset;
        if (trackHeight <= 0) return;
        float width = 3 * density;
        float left = getLayoutDirection() == LAYOUT_DIRECTION_RTL
                ? density : getWidth() - width - density;
        indicatorBounds.set(left, inset, left + width, inset + trackHeight);
        indicatorPaint.setColor(UiTheme.DIVIDER);
        canvas.drawRoundRect(indicatorBounds, width / 2, width / 2, indicatorPaint);

        float thumbHeight = Math.min(trackHeight,
                Math.max(28 * density, trackHeight * extent / range));
        float progress = Math.max(0, Math.min(1,
                computeVerticalScrollOffset() / (float) (range - extent)));
        float top = inset + progress * (trackHeight - thumbHeight);
        indicatorBounds.set(left, top, left + width, top + thumbHeight);
        indicatorPaint.setColor(indicatorColor);
        canvas.drawRoundRect(indicatorBounds, width / 2, width / 2, indicatorPaint);
    }
}
