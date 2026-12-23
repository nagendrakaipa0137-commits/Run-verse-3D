package com.runverse.endless.ui;

import android.content.Context;
import android.view.View;
import android.view.ViewGroup;

/**
 * Lays out children on a 1080-wide design canvas that scales to any phone. Each child is placed by its
 * centre, as an offset from an anchor point (0..1 of the screen, y measured up from the bottom).
 */
final class Stage extends ViewGroup {
    private static final class Place extends LayoutParams {
        float anchorX, anchorY, x, y, w, h;
        Place() { super(0, 0); }
    }

    private final boolean card;

    Stage(Context context, boolean card) { super(context); this.card = card; setClipChildren(false); setClipToPadding(false); }

    <T extends View> T put(T view, float anchorX, float anchorY, float x, float y, float w, float h) {
        Place p = new Place();
        p.anchorX = anchorX; p.anchorY = anchorY; p.x = x; p.y = y; p.w = w; p.h = h;
        addView(view, p);
        return view;
    }

    private float unit(int width, int height) {
        // Cards are nested inside another Stage and always keep its scale.
        if (card && getParent() instanceof Stage) { Stage s = (Stage) getParent(); return s.unit(s.getMeasuredWidth(), s.getMeasuredHeight()); }
        return Math.min((width - getPaddingLeft() - getPaddingRight()) / 1080f, (height - getPaddingTop() - getPaddingBottom()) / 1750f);
    }

    @Override protected void onMeasure(int widthSpec, int heightSpec) {
        int width = MeasureSpec.getSize(widthSpec), height = MeasureSpec.getSize(heightSpec);
        setMeasuredDimension(width, height);
        float u = unit(width, height);
        for (int i = 0; i < getChildCount(); i++) {
            Place p = (Place) getChildAt(i).getLayoutParams();
            getChildAt(i).measure(MeasureSpec.makeMeasureSpec(Math.round(p.w * u), MeasureSpec.EXACTLY), MeasureSpec.makeMeasureSpec(Math.round(p.h * u), MeasureSpec.EXACTLY));
        }
    }

    @Override protected void onLayout(boolean changed, int l, int t, int r, int b) {
        float u = unit(r - l, b - t);
        float w = r - l - getPaddingLeft() - getPaddingRight(), h = b - t - getPaddingTop() - getPaddingBottom();
        for (int i = 0; i < getChildCount(); i++) {
            View v = getChildAt(i);
            Place p = (Place) v.getLayoutParams();
            int x = Math.round(getPaddingLeft() + p.anchorX * w + p.x * u - v.getMeasuredWidth() / 2f);
            int y = Math.round(getPaddingTop() + (1 - p.anchorY) * h - p.y * u - v.getMeasuredHeight() / 2f);
            v.layout(x, y, x + v.getMeasuredWidth(), y + v.getMeasuredHeight());
        }
    }
}
