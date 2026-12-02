package org.wishy.files;

import android.animation.ValueAnimator;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.view.View;

/**
 * A folder as a Material 3 Expressive shape holding a Material Symbol. It tells you what is inside at a glance and reacts when opened.
 *  - empty folder: an outlined shape with an outlined folder
 *  - folder with items: a filled container with a filled folder; the more it holds, the more scalloped the shape
 *  - open fraction 0..1: the shape turns as one solid piece (its outline never changes) and the folder swaps to its open form
 * Drives (storage, USB) show their own symbol instead of a folder; known folders print a small emblem on the folder.
 */
public final class FolderGlyph extends View {
    private int items = -1;          // -1 unknown, 0 empty, n items
    private int color = 0xFF888888;  // container colour; content uses the colour Material pairs with it
    private int emblem = -1;
    private float open;              // 0 closed .. 1 open
    /** How far the shape turns between closed and open, in degrees. */
    private static final float TURN = 30f;
    private ValueAnimator va;
    private final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Path path = new Path();

    public FolderGlyph(Context c) { super(c); }

    public FolderGlyph(Context c, int color, int items) { super(c); this.color = color; this.items = items; }

    public void set(int color, int items) { this.color = color; this.items = items; invalidate(); }

    public void emblem(int icon) { emblem = icon; invalidate(); }

    public boolean isEmpty() { return items == 0; }

    public void setOpenNow(float v) { cancel(); open = v; invalidate(); }

    /** Animate to [to] (0..1) with emphasized easing; opening is a touch slower than closing. */
    public void openTo(float to) {
        cancel();
        if (Math.abs(to - open) < 0.01f) return;
        va = ValueAnimator.ofFloat(open, to);
        va.setDuration(to > open ? UI.SLOW : UI.MEDIUM);
        va.setInterpolator(UI.EASE);
        va.addUpdateListener(new ValueAnimator.AnimatorUpdateListener() {
            @Override public void onAnimationUpdate(ValueAnimator a) { open = (Float) a.getAnimatedValue(); invalidate(); }
        });
        va.start();
    }

    private void cancel() { if (va != null) { va.cancel(); va = null; } }

    @Override protected void onDetachedFromWindow() { super.onDetachedFromWindow(); cancel(); }

    @Override protected void onDraw(Canvas c) {
        float w = getWidth(), h = getHeight(), d = Math.min(w, h);
        if (d <= 0) return;
        float cx = w / 2f, cy = h / 2f, rad = d * 0.48f, o = Math.max(0f, Math.min(1f, open));
        boolean empty = items == 0, drive = emblem == Icons.STORAGE || emblem == Icons.USB;
        int from = empty ? M3Shapes.CIRCLE : items >= 10 ? M3Shapes.COOKIE9 : items >= 1 ? M3Shapes.COOKIE6 : M3Shapes.SQUIRCLE;
        // a rigid rotation: the same outline at every frame. Blending one shape into another here made the lobes pull apart.
        M3Shapes.path(path, from, from, 0f, cx, cy, rad, TURN * o);
        int content;
        if (empty) {
            content = Theme.c(Theme.ON_SV);
            p.setStyle(Paint.Style.STROKE); p.setStrokeWidth(Math.max(1f, d * 0.022f)); p.setColor(Theme.c(Theme.OUTV));
        } else {
            content = Theme.onFor(color);
            p.setStyle(Paint.Style.FILL); p.setColor(color);
        }
        c.drawPath(path, p);

        float s = d * (0.52f + 0.04f * o), x = cx - s / 2f, y = cy - s / 2f;
        if (drive) { Icons.draw(c, emblem, x, y, s, content); return; }
        boolean opened = o > 0.5f;
        int icon = opened ? Icons.FOLDER_OPEN : empty ? Icons.FOLDER_LINE : Icons.FOLDER;
        Icons.draw(c, icon, x, y, s, content);
        if (emblem >= 0 && !opened) {
            float e = s * 0.40f;
            Icons.draw(c, emblem, cx - e / 2f, cy - e / 2f + s * 0.04f, e, empty ? content : color);
        }
    }
}
