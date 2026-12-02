package org.wishy.files;

import android.animation.ValueAnimator;
import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.Canvas;
import android.graphics.Outline;
import android.graphics.Paint;
import android.graphics.Rect;
import android.graphics.RectF;
import android.graphics.drawable.*;
import android.os.SystemClock;
import android.text.TextUtils;
import android.view.*;
import android.view.animation.Interpolator;
import android.view.animation.PathInterpolator;
import android.widget.*;

/**
 * Material 3 components on plain Views: state layers, buttons, icon buttons, FAB, list items, top app bar, progress indicators and
 * snackbar. Focus follows the Material focus indicator (3dp secondary outline) so every control works from a remote.
 * Every surface is a solid colour: no gradients, ripples, fading edges or soft shadows.
 */
public final class UI {
    public interface Act { void run(); }

    /** Material "emphasized decelerate": quick start, long soft landing. Used for everything that arrives. */
    public static final Interpolator EASE = new PathInterpolator(0.2f, 0f, 0f, 1f);
    /** Material "emphasized accelerate": things leaving the screen speed away. */
    public static final Interpolator EASE_OUT = new PathInterpolator(0.3f, 0f, 0.8f, 0.15f);

    /** The three durations every animation uses: leaving and press feedback, small changes, things arriving. */
    static final int FAST = 120, MEDIUM = 180, SLOW = 260;

    public static int dp(float v) { return Theme.dp(v); }

    /** A filled rounded rectangle. Radii follow the Material shape scale: 4, 8, 12, 16, 20, 28 and full. */
    public static GradientDrawable rr(int color, float rdp) {
        GradientDrawable g = new GradientDrawable();
        g.setColor(color);
        g.setCornerRadius(dp(rdp));
        return g;
    }

    /** Different radius for the top and bottom corners (segmented lists, bottom sheets). */
    public static GradientDrawable rr(int color, float topDp, float bottomDp) {
        GradientDrawable g = new GradientDrawable();
        g.setColor(color);
        float t = dp(topDp), b = dp(bottomDp);
        g.setCornerRadii(new float[]{t, t, t, t, b, b, b, b});
        return g;
    }

    /** Outline-only or filled shape with a 1dp outline. */
    public static GradientDrawable outlined(int fill, int line, float rdp) {
        GradientDrawable g = rr(fill, rdp);
        g.setStroke(Math.max(1, dp(1)), line);
        return g;
    }

    /** State layer: [content] laid over [container] at [a]. A transparent container just gets the tint. */
    static int layer(int container, int content, float a) {
        return (container >>> 24) == 0 ? Theme.alpha(content, a) : Theme.over(content, container, a);
    }

    /**
     * The interactive surface every control uses: resting container, pressed (16% state layer), focus (10% state layer + 3dp focus
     * indicator) and activated (secondary container).
     */
    static Drawable state(int container, int content, float topDp, float bottomDp, int line) {
        StateListDrawable s = new StateListDrawable();
        int ring = container == Theme.c(Theme.P) ? Theme.c(Theme.ON_SURF) : Theme.c(Theme.S);
        GradientDrawable pf = rr(layer(container, content, 0.18f), topDp, bottomDp);
        pf.setStroke(dp(3), ring);
        GradientDrawable pr = rr(layer(container, content, 0.16f), topDp, bottomDp);
        GradientDrawable f = rr(layer(container, content, 0.10f), topDp, bottomDp);
        f.setStroke(dp(3), ring);
        GradientDrawable a = rr(Theme.c(Theme.SC), topDp, bottomDp);
        GradientDrawable n = rr(container, topDp, bottomDp);
        if (line != 0) n.setStroke(Math.max(1, dp(1)), line);
        s.addState(new int[]{android.R.attr.state_pressed, android.R.attr.state_focused}, pf);
        s.addState(new int[]{android.R.attr.state_pressed}, pr);
        s.addState(new int[]{android.R.attr.state_focused}, f);
        s.addState(new int[]{android.R.attr.state_selected}, f);
        s.addState(new int[]{android.R.attr.state_activated}, a);
        s.addState(new int[]{}, n);
        s.setExitFadeDuration(FAST);
        return s;
    }

    public static Drawable sel(int normal, float rdp) { return state(normal, Theme.onFor((normal >>> 24) == 0 ? Theme.c(Theme.SURF) : normal), rdp, rdp, 0); }

    public static TextView tv(String s, float sp, boolean bold, int color) {
        TextView t = new TextView(App.ctx);
        t.setText(s);
        t.setTextSize(android.util.TypedValue.COMPLEX_UNIT_PX, Theme.dp(sp));
        t.setTextColor(color);
        t.setTypeface(bold ? Theme.semi : Theme.reg);
        t.setIncludeFontPadding(false);
        return t;
    }

    public static TextView body(String s) { return tv(s, 15, false, Theme.c(Theme.ON_SV)); }

    /** Room (in dp) around scrolling content so a focus-zoomed item is never cut off by its scroller. */
    public static int grow() { return dp(12); }

    /** Zoom actually used: the requested scale, limited to ~8dp of growth per side, so it always fits inside [grow]. */
    static float eff(View x) {
        Object o = x.getTag(R.id.k_scale);
        float base = o instanceof Float ? (Float) o : 1f;
        return Fit.zoom(base, x.getWidth(), x.getHeight(), dp(8));
    }

    /** Make a view D-pad focusable with a gentle zoom when focused. Zoomed items also rise above their neighbours.
     *  Only transforms are animated (no layout, no colour), so it stays smooth on weak TV GPUs. */
    public static <T extends View> T focusable(T v, final float scale) {
        v.setFocusable(true);
        v.setClickable(true);
        v.setTag(R.id.k_scale, Float.valueOf(scale));
        v.setOutlineProvider(null);
        v.setOnFocusChangeListener(new View.OnFocusChangeListener() {
            @Override public void onFocusChange(View x, boolean has) { focusAnim(x, has); }
        });
        return v;
    }

    static void focusAnim(final View x, boolean has) {
        if (has) x.post(new Runnable() { @Override public void run() {
            if (!x.isFocused()) return;
            keepVisible(x);
            zoom(x, eff(x), dp(6));   // sized after layout: a view focused before its first layout has no width yet
        } });
        else zoom(x, 1f, 0);
    }

    private static void zoom(View x, float s, float z) {
        x.animate().setStartDelay(0).scaleX(s).scaleY(s).translationZ(z).setDuration(MEDIUM).setInterpolator(EASE).start();
    }

    /** A list does not leave room for the zoom and can stop with a tall tile half shown: scroll the rest of the way. */
    private static void keepVisible(View x) {
        ViewParent p = x.getParent();
        while (p instanceof View && !(p instanceof ListView)) p = p.getParent();
        if (!(p instanceof ListView)) return;
        ListView l = (ListView) p;
        Rect r = new Rect(0, 0, x.getWidth(), x.getHeight());
        l.offsetDescendantRectToMyCoords(x, r);
        int d = Fit.revealDelta(r.top, r.bottom, l.getHeight(), grow());
        View first = l.getChildAt(0);
        // near the very top, go all the way back so the heading above the first row shows again
        if (first != null && l.getFirstVisiblePosition() == 0 && r.bottom - first.getTop() < l.getHeight() - dp(32))
            d = first.getTop() - l.getPaddingTop();
        if (d != 0) l.smoothScrollBy(d, MEDIUM);
    }

    /** A short press-in and release. */
    static void pop(final View x) {
        final float back = x.isFocused() ? eff(x) : 1f;
        x.animate().setStartDelay(0).scaleX(back * 0.97f).scaleY(back * 0.97f).setDuration(FAST / 2).setInterpolator(EASE).withEndAction(new Runnable() {
            @Override public void run() {
                float now = x.isFocused() ? eff(x) : 1f;
                x.animate().setStartDelay(0).scaleX(now).scaleY(now).setDuration(MEDIUM).setInterpolator(EASE).start();
            }
        }).start();
    }

    /** A new screen eases in (slides [fromX] px while fading); a short delay lets the outgoing screen start fading first. */
    static void enter(View v, float fromX) {
        v.setAlpha(0f); v.setTranslationX(fromX);
        v.animate().alpha(1f).translationX(0).setStartDelay(40).setDuration(SLOW).setInterpolator(EASE).start();
    }

    /** The outgoing screen slides [toX] px and fades, then is removed. It can no longer take focus or clicks. */
    static void leave(final ViewGroup parent, final View v, float toX) {
        if (v instanceof ViewGroup) ((ViewGroup) v).setDescendantFocusability(ViewGroup.FOCUS_BLOCK_DESCENDANTS);
        v.setEnabled(false); v.setClickable(false);
        v.clearFocus();
        v.animate().alpha(0f).translationX(toX).setDuration(FAST).setInterpolator(EASE_OUT).withEndAction(new Runnable() {
            @Override public void run() { parent.removeView(v); }
        }).start();
    }

    /** Scale-and-fade a view in (success ticks, empty states). */
    static void popIn(View v) {
        v.setScaleX(0.8f); v.setScaleY(0.8f); v.setAlpha(0f);
        v.animate().scaleX(1f).scaleY(1f).alpha(1f).setStartDelay(60).setDuration(SLOW).setInterpolator(EASE).start();
    }

    public static View click(View v, final Act a) {
        v.setOnClickListener(new View.OnClickListener() { @Override public void onClick(View x) { pop(x); a.run(); } });
        return v;
    }

    public static LinearLayout.LayoutParams lp(int w, int h) { return new LinearLayout.LayoutParams(w, h); }

    public static LinearLayout.LayoutParams lpw(int wDp, int hDp, float weight) {
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(wDp < 0 ? wDp : dp(wDp), hDp < 0 ? hDp : dp(hDp), weight);
        return p;
    }

    public static LinearLayout vbox() { LinearLayout l = new LinearLayout(App.ctx); l.setOrientation(LinearLayout.VERTICAL); l.setClipChildren(false); l.setClipToPadding(false); return l; }
    public static LinearLayout hbox() { LinearLayout l = new LinearLayout(App.ctx); l.setOrientation(LinearLayout.HORIZONTAL); l.setGravity(Gravity.CENTER_VERTICAL); l.setClipChildren(false); l.setClipToPadding(false); return l; }

    public static Flow flow() { return new Flow(App.ctx); }

    public static View space(int wDp, int hDp) { View v = new View(App.ctx); v.setLayoutParams(lp(dp(wDp), dp(hDp))); return v; }

    /** Round container holding an icon. */
    public static View iconTile(int icon, int sizeDp, int bg, int fg) { return iconIn(rr(bg, sizeDp / 2f), icon, sizeDp, fg); }

    /** Expressive shape holding an icon ([shape] is an M3Shapes id). */
    public static View shapeTile(int shape, int icon, int sizeDp, int bg, int fg) { return iconIn(new ShapeBg(shape, bg), icon, sizeDp, fg); }

    private static View iconIn(Drawable bg, int icon, int sizeDp, int fg) {
        FrameLayout f = new FrameLayout(App.ctx);
        f.setBackground(bg);
        Icons.IconView iv = new Icons.IconView(App.ctx, icon, fg);
        int pad = dp(sizeDp * (sizeDp > 56 ? 0.26f : 0.2f));
        iv.setPadding(pad, pad, pad, pad);
        f.addView(iv, new FrameLayout.LayoutParams(dp(sizeDp), dp(sizeDp)));
        f.setLayoutParams(lp(dp(sizeDp), dp(sizeDp)));
        return f;
    }

    /** Clip a view's drawing to a rounded rectangle (thumbnails). */
    static void roundClip(View v, final float rdp) {
        v.setOutlineProvider(new ViewOutlineProvider() { @Override public void getOutline(View x, Outline o) { o.setRoundRect(0, 0, x.getWidth(), x.getHeight(), dp(rdp)); } });
        v.setClipToOutline(true);
    }

    /** Icon button, 48dp target. Colours are passed in so the same control serves app bars and the dark media viewers. */
    static View iconButton(int icon, int container, int content, final Act a) {
        FrameLayout f = new FrameLayout(App.ctx);
        f.setBackground(state(container, content, 24, 24, 0));
        Icons.IconView iv = new Icons.IconView(App.ctx, icon, content);
        f.addView(iv, new FrameLayout.LayoutParams(dp(24), dp(24), Gravity.CENTER));
        f.setLayoutParams(lp(dp(48), dp(48)));
        f.setContentDescription(Icons.label(icon));
        focusable(f, 1.08f);
        if (a != null) click(f, a);
        return f;
    }

    /** Filled or filled-tonal icon button. */
    public static View iconBtn(int icon, boolean filled, final Act a) {
        return iconButton(icon, Theme.c(filled ? Theme.P : Theme.SC), Theme.c(filled ? Theme.ON_P : Theme.ON_SC), a);
    }

    /** Standard icon button for the top app bar. */
    public static View barBtn(int icon, final Act a) { return iconButton(icon, 0x00000000, Theme.c(Theme.ON_SV), a); }

    /** Small trailing icon for rows (chevron, tick, close). */
    public static View trail(int icon, int color) {
        Icons.IconView iv = new Icons.IconView(App.ctx, icon, color);
        iv.setLayoutParams(lp(dp(24), dp(24)));
        return iv;
    }

    /** List item: leading icon, headline, supporting text, optional trailing view. Selectable rows get a chevron unless they bring their own. */
    public static LinearLayout row(int icon, String title, String sub, View trailing, final Act a) {
        if (trailing == null && a != null) trailing = trail(Icons.CHEVRON, Theme.c(Theme.ON_SV));
        return rowImpl(iconTile(icon, 40, Theme.c(Theme.SC), Theme.c(Theme.ON_SC)), title, sub, trailing, a);
    }

    /** Row without the automatic chevron (menus, toggles). */
    public static LinearLayout rowPlain(int icon, String title, String sub, View trailing, final Act a) {
        return rowImpl(iconTile(icon, 40, Theme.c(Theme.SC), Theme.c(Theme.ON_SC)), title, sub, trailing, a);
    }

    /** Row with a fixed icon colour (status rows: success, warning, error). */
    public static LinearLayout rowTone(int icon, String title, String sub, int bg, int fg) {
        return rowImpl(iconTile(icon, 40, bg, fg), title, sub, null, null);
    }

    private static LinearLayout rowImpl(View tile, String title, String sub, View trailing, final Act a) {
        LinearLayout r = hbox();
        r.setPadding(dp(16), dp(12), dp(16), dp(12));
        r.setMinimumHeight(dp(sub != null && sub.length() > 0 ? 72 : 56));
        segment(r, 0, 1);
        r.addView(tile);
        LinearLayout t = vbox();
        t.setPadding(dp(16), 0, dp(12), 0);
        TextView a1 = tv(title, 16, false, Theme.c(Theme.ON_SURF));
        a1.setSingleLine(true); a1.setEllipsize(TextUtils.TruncateAt.END);
        t.addView(a1);
        if (sub != null && sub.length() > 0) {
            TextView b = tv(sub, 14, false, Theme.c(Theme.ON_SV));
            b.setLineSpacing(0, 1.1f);
            b.setPadding(0, dp(4), 0, 0);
            t.addView(b);
        }
        r.addView(t, new LinearLayout.LayoutParams(0, -2, 1f));
        if (trailing != null) r.addView(trailing);
        focusable(r, 1.015f);
        if (a != null) click(r, a);
        return r;
    }

    /** Shape a row as item [i] of [n] in a segmented list: large corners on the outside of the group, small ones between items. */
    static void segment(View row, int i, int n) {
        int l = row.getPaddingLeft(), t = row.getPaddingTop(), r = row.getPaddingRight(), b = row.getPaddingBottom();
        row.setBackground(state(Theme.c(Theme.CONT), Theme.c(Theme.ON_SURF), i == 0 ? 20 : 4, i == n - 1 ? 20 : 4, 0));
        row.setPadding(l, t, r, b);
    }

    /** Add [rows] to a column as one segmented list with 2dp gaps. */
    static void group(LinearLayout column, java.util.List<? extends View> rows) {
        for (int i = 0; i < rows.size(); i++) {
            View v = rows.get(i);
            segment(v, i, rows.size());
            LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(-1, -2);
            p.bottomMargin = dp(i == rows.size() - 1 ? 8 : 2);
            column.addView(v, p);
        }
    }

    /** Section header: title small in the primary colour. */
    public static TextView section(String s) {
        TextView t = tv(s, 14, true, Theme.c(Theme.P));
        t.setPadding(dp(16), dp(20), 0, dp(8));
        return t;
    }

    /** Common button: filled, or filled tonal. Optional leading icon. */
    public static LinearLayout chip(int icon, String label, boolean filled, final Act a) {
        return button(icon, label, filled ? 0 : 1, a);
    }

    /** Outlined button. */
    public static LinearLayout outlinedBtn(int icon, String label, final Act a) { return button(icon, label, 3, a); }

    /** Text button (dialogs). */
    public static LinearLayout textBtn(String label, final Act a) { return button(-1, label, 2, a); }

    /** kind 0 filled, 1 tonal, 2 text, 3 outlined. 40dp tall, fully rounded, label large. */
    private static LinearLayout button(int icon, String label, int kind, final Act a) {
        LinearLayout c = hbox();
        c.setGravity(Gravity.CENTER);
        c.setMinimumHeight(dp(40));
        int side = kind == 2 ? 16 : 24;
        c.setPadding(dp(icon >= 0 ? 16 : side), dp(8), dp(side), dp(8));
        int bg = kind == 0 ? Theme.c(Theme.P) : kind == 1 ? Theme.c(Theme.SC) : 0x00000000;
        int fg = kind == 0 ? Theme.c(Theme.ON_P) : kind == 1 ? Theme.c(Theme.ON_SC) : Theme.c(Theme.P);
        c.setBackground(state(bg, fg, 20, 20, kind == 3 ? Theme.c(Theme.OUTV) : 0));
        if (icon >= 0) {
            Icons.IconView iv = new Icons.IconView(App.ctx, icon, fg);
            c.addView(iv, new LinearLayout.LayoutParams(dp(18), dp(18)));
            c.addView(space(8, 1));
        }
        TextView t = tv(label, 14, true, fg);
        t.setSingleLine(true);
        c.addView(t);
        focusable(c, 1.06f);
        if (a != null) click(c, a);
        c.setTag(t);
        return c;
    }

    /** Extended floating action button: 56dp, large corners, primary container, elevation level 3. */
    public static LinearLayout fab(int icon, String label, final Act a) {
        LinearLayout c = hbox();
        c.setMinimumHeight(dp(56));
        c.setPadding(dp(16), dp(16), dp(20), dp(16));
        c.setBackground(state(Theme.c(Theme.PC), Theme.c(Theme.ON_PC), 16, 16, 0));
        Icons.IconView iv = new Icons.IconView(App.ctx, icon, Theme.c(Theme.ON_PC));
        c.addView(iv, new LinearLayout.LayoutParams(dp(24), dp(24)));
        c.addView(space(12, 1));
        TextView t = tv(label, 16, true, Theme.c(Theme.ON_PC));
        t.setSingleLine(true);
        c.addView(t);
        focusable(c, 1.06f);
        c.setElevation(dp(8));   // stays above zoomed items; no outline provider, so no shadow
        if (a != null) click(c, a);
        c.setTag(t);
        return c;
    }

    public static void setChipLabel(View chip, String s) { ((TextView) chip.getTag()).setText(s); }

    /** Fade+rise every child of a group in sequence. Capped so long lists never feel slow. */
    public static void reveal(ViewGroup g) {
        for (int i = 0; i < g.getChildCount(); i++) {
            final View v = g.getChildAt(i);
            v.setAlpha(0f);
            v.setTranslationY(dp(12));
            v.animate().alpha(1f).translationY(0).setStartDelay(40 + Math.min(i, 6) * 30L).setDuration(SLOW).setInterpolator(EASE)
                    .withEndAction(new Runnable() { @Override public void run() { v.animate().setStartDelay(0); } }).start();
        }
    }

    /** Tiles arrive together: each grows from 96% while it fades in, slightly staggered. */
    public static void popAll(ViewGroup g) {
        for (int i = 0; i < g.getChildCount(); i++) {
            final View v = g.getChildAt(i);
            v.setAlpha(0f); v.setScaleX(0.96f); v.setScaleY(0.96f); v.setTranslationY(dp(8));
            v.animate().alpha(1f).scaleX(1f).scaleY(1f).translationY(0).setStartDelay(40 + Math.min(i, 8) * 30L).setDuration(SLOW)
                    .setInterpolator(EASE).withEndAction(new Runnable() { @Override public void run() {
                        v.animate().setStartDelay(0);
                        if (v.isFocused()) focusAnim(v, true);   // the entrance must not undo the focus zoom
                    } }).start();
        }
    }

    /** A page: small top app bar (back, title, actions) over the content. */
    public static final class Page {
        public final LinearLayout root; public final LinearLayout actions; public final TextView title; private final FrameLayout holder;
        private final LinearLayout bar;
        public Page(String t, final Act back) {
            root = vbox();
            root.setBackgroundColor(Theme.c(Theme.BG));
            root.setPadding(Theme.padX(), Theme.padY(), Theme.padX(), Theme.padY());
            bar = hbox();
            bar.setMinimumHeight(dp(64));
            bar.setPadding(0, dp(8), 0, dp(8));
            bar.addView(iconButton(Icons.BACK, 0x00000000, Theme.c(Theme.ON_SURF), back));
            title = tv(t, 22, false, Theme.c(Theme.ON_SURF));
            title.setSingleLine(true); title.setEllipsize(TextUtils.TruncateAt.MIDDLE);
            title.setPadding(dp(8), 0, dp(8), 0);
            bar.addView(title, new LinearLayout.LayoutParams(0, -2, 1f));
            actions = hbox();
            bar.addView(actions);
            root.addView(bar);
            LinearLayout.LayoutParams cl = new LinearLayout.LayoutParams(-1, 0, 1f);
            int g = grow(); cl.setMargins(-g, -g, -g, -g);
            holder = new FrameLayout(App.ctx);
            holder.setClipChildren(true);   // scrolled content never paints over the bar
            root.addView(holder, cl);
        }
        /** Contextual app bar (selection mode): the bar lifts onto a container. */
        public void contextual(boolean on) {
            if (on) bar.setBackground(rr(Theme.c(Theme.CONT_H), 32)); else bar.setBackground(null);
            bar.setPadding(on ? dp(8) : 0, dp(8), on ? dp(8) : 0, dp(8));
        }
        public Page content(View v) { holder.removeAllViews(); holder.addView(v, new FrameLayout.LayoutParams(-1, -1)); return this; }
        public FrameLayout host() { return holder; }
        private String wanted;
        public void setTitle(final String s) {
            if (s.equals(wanted != null ? wanted : title.getText().toString())) return;
            wanted = s;   // the latest request wins, even while an earlier change is still fading
            title.animate().alpha(0f).translationY(-dp(6)).setDuration(FAST).withEndAction(new Runnable() { @Override public void run() {
                title.setText(wanted); title.setTranslationY(dp(6));
                title.animate().alpha(1f).translationY(0).setDuration(MEDIUM).setInterpolator(EASE).start(); } }).start();
        }
    }

    /** Page frame: back button, title, content. Content must pad itself by grow() (scroll() and the Files list do). */
    public static View scaffold(String title, View actions, View content, final Act back) {
        Page p = new Page(title, back);
        if (actions != null) p.actions.addView(actions);
        p.content(content);
        return p.root;
    }

    /**
     * A vertical scroller that always brings the focused item fully into view with room for its zoom, shows the heading above the
     * first controls again when you go back up, and has no fading edges or overscroll glow.
     */
    static class SafeScroll extends ScrollView {
        SafeScroll() {
            super(App.ctx);
            setVerticalScrollBarEnabled(false);
            setClipChildren(false);
            setClipToPadding(false);
            setOverScrollMode(View.OVER_SCROLL_NEVER);
        }
        @Override protected int computeScrollDeltaToGetChildRectOnScreen(Rect r) {
            if (getChildCount() == 0) return 0;
            int h = getHeight(), at = getScrollY();
            int max = Math.max(0, getChildAt(0).getBottom() + getPaddingBottom() - h);
            int to = at + Fit.revealDelta(r.top - at, r.bottom - at, h, grow());
            if (r.top < dp(96) && r.bottom + grow() <= h) to = 0;
            return Math.max(0, Math.min(max, to)) - at;
        }
    }

    /** The same for a horizontal strip (breadcrumbs). */
    static final class SafeStrip extends HorizontalScrollView {
        SafeStrip() {
            super(App.ctx);
            setHorizontalScrollBarEnabled(false);
            setClipChildren(false);
            setClipToPadding(false);
            setOverScrollMode(View.OVER_SCROLL_NEVER);
        }
        @Override protected int computeScrollDeltaToGetChildRectOnScreen(Rect r) {
            if (getChildCount() == 0) return 0;
            int w = getWidth(), at = getScrollX();
            int max = Math.max(0, getChildAt(0).getRight() + getPaddingRight() - w);
            int to = at + Fit.revealDelta(r.left - at, r.right - at, w, grow());
            return Math.max(0, Math.min(max, to)) - at;
        }
    }

    public static ScrollView scroll(View inner) {
        ScrollView s = new SafeScroll();
        int g = grow();
        s.setPadding(g, g, g, g);
        s.addView(inner, new FrameLayout.LayoutParams(-1, -2));
        return s;
    }

    /** Circular indeterminate progress indicator: active arc and track separated by a small gap. Draws only while visible. */
    public static final class Spin extends View {
        final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG); final RectF r = new RectF(); final int color;
        Spin(Context c, int color) { super(c); this.color = color; p.setStyle(Paint.Style.STROKE); p.setStrokeCap(Paint.Cap.ROUND); }
        @Override protected void onDraw(Canvas c) {
            float w = Math.min(getWidth(), getHeight());
            if (w <= 0) return;
            float sw = w * 0.09f, rad = (w - sw) / 2f, cx = getWidth() / 2f, cy = getHeight() / 2f;
            p.setStrokeWidth(sw);
            long t = SystemClock.uptimeMillis();
            float breathe = 0.5f - 0.5f * (float) Math.cos(2 * Math.PI * (t % 1600) / 1600f);
            float sweep = 36f + 220f * breathe, start = -90f + (t % 1100) / 1100f * 360f;
            float gap = (float) Math.toDegrees(sw * 1.9f / rad);
            r.set(cx - rad, cy - rad, cx + rad, cy + rad);
            p.setColor(Theme.c(Theme.SC));
            c.drawArc(r, start + sweep + gap, 360f - sweep - 2 * gap, false, p);
            p.setColor(color);
            c.drawArc(r, start, sweep, false, p);
            postInvalidateOnAnimation();
        }
    }

    public static View spinner(int sizeDp) {
        Spin s = new Spin(App.ctx, Theme.c(Theme.P));
        s.setLayoutParams(lp(dp(sizeDp), dp(sizeDp)));
        return s;
    }

    /** Linear progress indicator, 0..1: active track, gap, inactive track and a stop dot. Fills in with an animation when asked to. */
    public static final class Meter extends View {
        float frac, shown; final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG); final RectF r = new RectF(); int fill = 0, track = 0; ValueAnimator va;
        Meter(Context c) { super(c); }
        public void set(float f) { frac = Math.max(0f, Math.min(1f, f)); shown = frac; invalidate(); }
        public void colors(int fill, int track) { this.fill = fill; this.track = track; invalidate(); }
        public void animateTo(float f) {
            frac = Math.max(0f, Math.min(1f, f));
            if (va != null) va.cancel();
            va = ValueAnimator.ofFloat(shown, frac); va.setStartDelay(220); va.setDuration(800); va.setInterpolator(EASE);
            va.addUpdateListener(new ValueAnimator.AnimatorUpdateListener() { @Override public void onAnimationUpdate(ValueAnimator a) { shown = (Float) a.getAnimatedValue(); invalidate(); } });
            va.start();
        }
        @Override protected void onDetachedFromWindow() { super.onDetachedFromWindow(); if (va != null) va.cancel(); }
        @Override protected void onDraw(Canvas c) {
            float w = getWidth(), h = getHeight(), rad = h / 2f, gap = dp(4);
            int on = fill != 0 ? fill : frac > 0.92f ? Theme.c(Theme.ERR) : Theme.c(Theme.P);
            float end = shown > 0 ? Math.max(h, w * shown) : 0;
            float from = end > 0 ? end + gap : 0;
            if (from < w - 1) {
                p.setColor(track != 0 ? track : Theme.c(Theme.SC)); r.set(from, 0, w, h); c.drawRoundRect(r, rad, rad, p);
                if (w - from > h * 1.5f) { p.setColor(on); c.drawCircle(w - rad, rad, rad * 0.55f, p); }
            }
            if (end > 0) { p.setColor(on); r.set(0, 0, end, h); c.drawRoundRect(r, rad, rad, p); }
        }
    }

    private static View snack;

    /** Snackbar: short message on the inverse surface at the bottom of the window. Call on the UI thread. */
    public static void toast(String s) {
        if (s == null || s.length() == 0) return;
        ViewGroup host = (ViewGroup) App.ctx.findViewById(android.R.id.content);
        if (host == null) { Toast.makeText(App.ctx, s, Toast.LENGTH_SHORT).show(); return; }
        if (snack != null && snack.getParent() instanceof ViewGroup) ((ViewGroup) snack.getParent()).removeView(snack);
        final TextView t = tv(s, 14, false, Theme.c(Theme.INV_ON_SURF));
        t.setMaxLines(3); t.setEllipsize(TextUtils.TruncateAt.END);
        t.setMinimumHeight(dp(48)); t.setGravity(Gravity.CENTER_VERTICAL);
        t.setPadding(dp(16), dp(14), dp(16), dp(14));
        t.setBackground(rr(Theme.c(Theme.INV_SURF), 4));
        t.setOutlineProvider(null);
        t.setElevation(dp(8));   // above the screen, without a shadow
        boolean narrow = Tiles.narrow();
        if (!narrow) { t.setMinimumWidth(dp(344)); t.setMaxWidth(dp(600)); }
        FrameLayout.LayoutParams p = new FrameLayout.LayoutParams(narrow ? -1 : -2, -2, Gravity.BOTTOM | Gravity.CENTER_HORIZONTAL);
        p.setMargins(Math.max(dp(16), Theme.padX()), dp(16), Math.max(dp(16), Theme.padX()), Math.max(dp(16), Theme.padY()));
        host.addView(t, p);
        snack = t;
        t.setAlpha(0f); t.setTranslationY(dp(24));
        t.animate().alpha(1f).translationY(0).setDuration(SLOW).setInterpolator(EASE).start();
        t.announceForAccessibility(s);
        t.postDelayed(new Runnable() { @Override public void run() {
            t.animate().alpha(0f).setDuration(FAST).withEndAction(new Runnable() { @Override public void run() {
                if (t.getParent() instanceof ViewGroup) ((ViewGroup) t.getParent()).removeView(t); } }).start();
        } }, Math.min(7000, 2500 + s.length() * 40L));
    }

    public static String size(long b) {
        if (b < 1024) return b + " B";
        double v = b / 1024.0; String[] u = {"KB", "MB", "GB", "TB"}; int i = 0;
        while (v >= 1024 && i < 3) { v /= 1024; i++; }
        return String.format(v >= 100 ? "%.0f %s" : "%.1f %s", v, u[i]);
    }
}
