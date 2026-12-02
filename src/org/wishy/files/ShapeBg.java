package org.wishy.files;

import android.graphics.*;
import android.graphics.drawable.Drawable;

/** A Material 3 Expressive shape used as a background (icon containers, avatars, empty states). */
final class ShapeBg extends Drawable {
    private final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Path path = new Path();
    private final int shape;
    private int alpha = 255, color;

    ShapeBg(int shape, int color) { this.shape = shape; this.color = color; }

    @Override public void draw(Canvas c) {
        Rect b = getBounds();
        M3Shapes.path(path, shape, shape, 0f, b.exactCenterX(), b.exactCenterY(), Math.min(b.width(), b.height()) / 2f, 0f);
        p.setColor(color);
        p.setAlpha((color >>> 24) * alpha / 255);
        c.drawPath(path, p);
    }

    @Override public void setAlpha(int a) { alpha = a; invalidateSelf(); }
    @Override public void setColorFilter(ColorFilter f) { p.setColorFilter(f); invalidateSelf(); }
    @Override public int getOpacity() { return PixelFormat.TRANSLUCENT; }
}
