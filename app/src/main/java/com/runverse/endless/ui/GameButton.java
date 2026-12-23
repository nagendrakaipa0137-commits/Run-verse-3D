package com.runverse.endless.ui;

import android.content.Context;
import android.graphics.Canvas;

/** Raised, rounded button that presses down when touched. */
final class GameButton extends Label {
    private int face;
    private final boolean pauseIcon;

    GameButton(Context context, String label, float sizeRatio, int face, Runnable onClick) {
        super(context, label, sizeRatio, 0xFFFFFFFF);
        this.face = face;
        pauseIcon = label.isEmpty();
        if (pauseIcon) setContentDescription("Pause");
        setClickable(true);
        setFocusable(true);
        setOnClickListener(v -> onClick.run());
    }

    void setFace(int color) { face = color; invalidate(); }

    @Override protected void drawableStateChanged() { super.drawableStateChanged(); invalidate(); }
    @Override public CharSequence getAccessibilityClassName() { return "android.widget.Button"; }

    @Override protected void onDraw(Canvas canvas) {
        float depth = getHeight() * 0.09f, press = isPressed() ? depth * 0.7f : 0, height = getHeight() - depth;
        float radius = Math.min(getHeight() * 0.32f, getWidth() * 0.3f);
        paint.setColor(darker(face));
        box.set(0, press, getWidth(), getHeight());
        canvas.drawRoundRect(box, radius, radius, paint);
        paint.setColor(face);
        box.set(0, press, getWidth(), press + height);
        canvas.drawRoundRect(box, radius, radius, paint);
        if (!pauseIcon) { drawText(canvas, height, press); return; }
        paint.setColor(0xFFFFFFFF);
        for (int side = -1; side <= 1; side += 2) {
            float x = getWidth() / 2f + side * getWidth() * 0.13f, bar = getWidth() * 0.07f, y = press + height / 2;
            box.set(x - bar, y - height * 0.23f, x + bar, y + height * 0.23f);
            canvas.drawRoundRect(box, bar * 0.5f, bar * 0.5f, paint);
        }
    }

    private static int darker(int c) {
        return 0xFF000000 | (int) ((c >> 16 & 255) * 0.6f) << 16 | (int) ((c >> 8 & 255) * 0.6f) << 8 | (int) ((c & 255) * 0.7f);
    }
}
