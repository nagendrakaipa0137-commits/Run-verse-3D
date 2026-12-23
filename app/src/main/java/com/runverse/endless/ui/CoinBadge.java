package com.runverse.endless.ui;

import android.content.Context;
import android.graphics.Canvas;

/** Coin total with a drawn coin icon. */
final class CoinBadge extends Label {
    private int shown;

    CoinBadge(Context context) {
        super(context, "0", 0.52f, 0xFFFFFFFF);
        on(0xCC262A5C).inset(0.3f);
    }

    void setCoins(int coins) {
        if (coins > shown) {
            animate().cancel();
            setScaleX(1.12f);
            setScaleY(1.12f);
            animate().scaleX(1).scaleY(1).setDuration(160);
        }
        shown = coins;
        setText(coins < 100000 ? String.format("%,d", coins) : String.format("%,dK", coins / 1000));
    }

    @Override protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        float r = getHeight() * 0.35f, x = getHeight() * 0.55f, y = getHeight() * 0.5f;
        paint.setColor(0xFFFFB300);
        canvas.drawCircle(x, y, r, paint);
        paint.setColor(0xFFFFE066);
        canvas.drawCircle(x, y, r * 0.72f, paint);
        paint.setColor(0xFFFF9F1C);
        canvas.drawRect(x - r * 0.14f, y - r * 0.4f, x + r * 0.14f, y + r * 0.4f, paint);
    }
}
