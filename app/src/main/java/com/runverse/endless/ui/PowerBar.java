package com.runverse.endless.ui;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.graphics.Typeface;
import android.view.View;
import com.runverse.endless.game.PowerUp;

/** Icons for the power-ups in use, each inside a ring that empties as time runs out. */
final class PowerBar extends View {
    private static final int[] COLORS = {0xFFFF4D5E, 0xFF2F6BFF, 0xFFFF7A1A, 0xFFFFA800, 0xFF2EC46B};
    private final Paint fill = new Paint(Paint.ANTI_ALIAS_FLAG), line = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF ring = new RectF();
    private final Path path = new Path();
    private float[] remaining = new float[COLORS.length];

    PowerBar(Context context) {
        super(context);
        line.setStyle(Paint.Style.STROKE);
        fill.setTypeface(Typeface.create("sans-serif-black", Typeface.NORMAL));
        fill.setTextAlign(Paint.Align.CENTER);
    }

    void set(float[] values) { remaining = values; invalidate(); }

    @Override protected void onDraw(Canvas canvas) {
        float size = getWidth(), y = size / 2;
        for (PowerUp p : PowerUp.values()) {
            float left = remaining[p.ordinal()];
            if (left <= 0) continue;
            float r = size * 0.44f, x = size / 2;
            fill.setColor(0xD9262A5C);
            canvas.drawCircle(x, y, r, fill);
            line.setStrokeCap(Paint.Cap.ROUND);
            line.setStrokeWidth(size * 0.085f);
            line.setColor(COLORS[p.ordinal()]);
            ring.set(x - r, y - r, x + r, y + r);
            canvas.drawArc(ring, -90, 360 * left, false, line);
            icon(canvas, p, x, y, r * 0.52f);
            y += size * 1.08f;
        }
    }

    private void icon(Canvas canvas, PowerUp type, float x, float y, float s) {
        int color = COLORS[type.ordinal()];
        path.rewind();
        fill.setColor(color);
        line.setColor(color);
        line.setStrokeCap(Paint.Cap.BUTT);
        switch (type) {
            case MAGNET:
                line.setStrokeWidth(s * 0.55f);
                ring.set(x - s * 0.65f, y - s * 0.55f, x + s * 0.65f, y + s * 0.75f);
                canvas.drawArc(ring, 0, 180, false, line);
                canvas.drawLine(x - s * 0.65f, y + s * 0.12f, x - s * 0.65f, y - s * 0.35f, line);
                canvas.drawLine(x + s * 0.65f, y + s * 0.12f, x + s * 0.65f, y - s * 0.35f, line);
                line.setColor(0xFFFFFFFF);
                canvas.drawLine(x - s * 0.65f, y - s * 0.35f, x - s * 0.65f, y - s * 0.8f, line);
                canvas.drawLine(x + s * 0.65f, y - s * 0.35f, x + s * 0.65f, y - s * 0.8f, line);
                break;
            case SHIELD:
                path.moveTo(x, y - s);
                path.quadTo(x + s * 0.4f, y - s * 0.65f, x + s * 0.85f, y - s * 0.65f);
                path.quadTo(x + s * 0.95f, y + s * 0.55f, x, y + s);
                path.quadTo(x - s * 0.95f, y + s * 0.55f, x - s * 0.85f, y - s * 0.65f);
                path.quadTo(x - s * 0.4f, y - s * 0.65f, x, y - s);
                fill.setColor(0xFFFFFFFF);
                canvas.drawPath(path, fill);
                break;
            case ROCKET:
                path.moveTo(x, y - s);
                path.quadTo(x + s * 0.6f, y - s * 0.3f, x + s * 0.35f, y + s * 0.45f);
                path.lineTo(x + s * 0.8f, y + s * 0.85f);
                path.lineTo(x - s * 0.8f, y + s * 0.85f);
                path.lineTo(x - s * 0.35f, y + s * 0.45f);
                path.quadTo(x - s * 0.6f, y - s * 0.3f, x, y - s);
                fill.setColor(0xFFFFFFFF);
                canvas.drawPath(path, fill);
                fill.setColor(color);
                canvas.drawCircle(x, y - s * 0.15f, s * 0.2f, fill);
                break;
            case DOUBLE_COINS:
                fill.setColor(0xFFFFFFFF);
                fill.setTextSize(s * 1.45f);
                canvas.drawText("x2", x, y + s * 0.5f, fill);
                break;
            case JUMP_BOOST:
                line.setColor(0xFFFFFFFF);
                line.setStrokeWidth(s * 0.38f);
                line.setStrokeCap(Paint.Cap.ROUND);
                for (int i = 0; i < 2; i++) {
                    float top = y - s * 0.7f + i * s * 0.75f;
                    canvas.drawLine(x - s * 0.65f, top + s * 0.6f, x, top, line);
                    canvas.drawLine(x, top, x + s * 0.65f, top + s * 0.6f, line);
                }
                break;
        }
    }
}
