package com.runverse.endless.ui;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.RectF;
import android.graphics.Typeface;
import android.view.View;

/** Chunky game text with an optional outline and rounded background. Shrinks to fit, so it is never cut off. */
class Label extends View {
    private static final Typeface FONT = Typeface.create("sans-serif-black", Typeface.NORMAL);
    protected final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    protected final RectF box = new RectF();
    protected int background;
    private final Paint text = new Paint(Paint.ANTI_ALIAS_FLAG);
    private String[] lines = {""};
    private float sizeRatio = 0.7f, startInset;
    private int color, outline;

    /** @param sizeRatio text height as a share of the view height */
    Label(Context context, String content, float sizeRatio, int color) {
        super(context);
        this.sizeRatio = sizeRatio;
        this.color = color;
        text.setTypeface(FONT);
        text.setTextAlign(Paint.Align.CENTER);
        setText(content);
    }

    Label align(Paint.Align align) { text.setTextAlign(align); return this; }
    Label outlined() { outline = 0xFF1A1F59; return this; }
    Label on(int backgroundColor) { background = backgroundColor; return this; }
    /** Leaves room on the left, as a share of the width. */
    Label inset(float share) { startInset = share; return this; }
    void setColor(int value) { color = value; invalidate(); }

    void setText(String content) {
        String[] next = content.split("\n");
        if (java.util.Arrays.equals(next, lines)) return;
        lines = next;
        setContentDescription(content.isEmpty() ? null : content.replace('\n', ' '));
        invalidate();
    }

    @Override protected void onDraw(Canvas canvas) {
        if (Color.alpha(background) > 0) {
            paint.setColor(background);
            box.set(0, 0, getWidth(), getHeight());
            float radius = Math.min(getHeight() * 0.4f, getWidth() * 0.06f + getHeight() * 0.05f);
            canvas.drawRoundRect(box, radius, radius, paint);
        }
        drawText(canvas, getHeight(), 0);
    }

    protected final void drawText(Canvas canvas, float height, float top) {
        float pad = getHeight() * 0.12f, left = getWidth() * startInset + pad, width = getWidth() - left - pad;
        float size = height * sizeRatio / lines.length;
        text.setTextSize(size);
        float widest = 1;
        for (String line : lines) widest = Math.max(widest, text.measureText(line));
        if (widest > width) text.setTextSize(size *= width / widest);
        float x = text.getTextAlign() == Paint.Align.LEFT ? left : text.getTextAlign() == Paint.Align.RIGHT ? left + width : left + width / 2;
        float lineHeight = size * 1.15f, y = top + height / 2 - lineHeight * (lines.length - 1) / 2 + size * 0.36f;
        for (String line : lines) {
            if (outline != 0) {
                text.setStyle(Paint.Style.STROKE);
                text.setStrokeJoin(Paint.Join.ROUND);
                text.setStrokeWidth(size * 0.16f);
                text.setColor(outline);
                canvas.drawText(line, x, y + size * 0.03f, text);
                text.setStyle(Paint.Style.FILL);
            }
            text.setColor(color);
            canvas.drawText(line, x, y, text);
            y += lineHeight;
        }
    }
}
