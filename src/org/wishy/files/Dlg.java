package org.wishy.files;

import android.app.Dialog;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.text.InputType;
import android.view.*;
import android.view.inputmethod.EditorInfo;
import android.widget.*;

/** Material 3 dialogs and bottom sheets, D-pad friendly. */
public final class Dlg {
    public interface Text { void got(String s); }
    public interface Pick { void picked(int i); }

    /** Dialogs on screen, so they can be refitted when the window changes size and closed with their activity. */
    private static final java.util.ArrayList<B> OPEN = new java.util.ArrayList<B>();

    /** The dialog's column. It never grows past the safe height of the screen; the body inside it scrolls instead. */
    private static final class Box extends LinearLayout {
        boolean sheet;
        Box() { super(App.ctx); setOrientation(VERTICAL); setClipChildren(false); setClipToPadding(false); }
        @Override protected void onMeasure(int w, int h) {
            int max = sheet ? Theme.hPx - Math.max(UI.dp(48), Theme.padY()) : Fit.dialogMaxH(Theme.hPx, Theme.padY());
            if (MeasureSpec.getMode(h) != MeasureSpec.UNSPECIFIED) max = Math.min(max, MeasureSpec.getSize(h));
            super.onMeasure(w, MeasureSpec.makeMeasureSpec(max, MeasureSpec.AT_MOST));
        }
    }

    public static final class B {
        final Dialog d; final Box box; final LinearLayout body; final UI.SafeScroll scroll; final Flow btns;
        View firstFocus; private boolean sheet, any, top;
        B(String title) { this(title, false); }
        B(String title, boolean bottomSheet) {
            sheet = bottomSheet;
            d = new Dialog(App.ctx);
            d.requestWindowFeature(Window.FEATURE_NO_TITLE);
            box = new Box(); box.sheet = sheet;
            if (sheet) {
                box.setPadding(UI.dp(12), 0, UI.dp(12), UI.dp(12));
                box.setBackground(UI.rr(Theme.c(Theme.CONT_L), 28, 0));
                View handle = new View(App.ctx); handle.setBackground(UI.rr(Theme.c(Theme.ON_SV), 2));
                LinearLayout.LayoutParams hl = new LinearLayout.LayoutParams(UI.dp(32), UI.dp(4)); hl.gravity = Gravity.CENTER_HORIZONTAL; hl.setMargins(0, UI.dp(16), 0, UI.dp(16));
                box.addView(handle, hl);
            } else {
                box.setPadding(UI.dp(24), UI.dp(20), UI.dp(24), UI.dp(16));
                box.setBackground(UI.rr(Theme.c(Theme.CONT_H), 28));
            }
            TextView t = UI.tv(title, sheet ? 16 : 24, sheet, Theme.c(Theme.ON_SURF));
            t.setMaxLines(2); t.setEllipsize(android.text.TextUtils.TruncateAt.END);
            t.setPadding(sheet ? UI.dp(12) : 0, 0, 0, UI.dp(12));
            box.addView(t);
            // the body takes the space left between the title and the buttons; the 6dp around it is room for the focus zoom
            body = UI.vbox();
            scroll = new UI.SafeScroll();
            int pad = UI.dp(6); scroll.setPadding(pad, pad, pad, pad); scroll.setClipToPadding(false);
            scroll.setFocusable(false);
            scroll.addView(body, new FrameLayout.LayoutParams(-1, -2));
            LinearLayout.LayoutParams sl = new LinearLayout.LayoutParams(-1, -2, 1f); sl.leftMargin = sl.rightMargin = -pad;
            box.addView(scroll, sl);
            btns = UI.flow();
            btns.align = Flow.END;
            btns.hGap = UI.dp(8);
            btns.setPadding(0, UI.dp(sheet ? 8 : 12), 0, 0);
        }
        public B msg(String s) { TextView t = UI.tv(s, 14, false, Theme.c(Theme.ON_SV)); t.setLineSpacing(0, 1.25f); body.addView(t); return this; }
        public B view(View v) { body.addView(v); return this; }
        public B btn(String label, boolean primary, final UI.Act a) {
            View c = UI.textBtn(label, new UI.Act() { @Override public void run() { d.dismiss(); if (a != null) a.run(); } });
            btns.addView(c); any = true;
            if (primary || firstFocus == null) firstFocus = c;
            return this;
        }
        /** Place the window: a sheet along the bottom, otherwise centred; with a text field, at the top so the keyboard stays clear. */
        private void fit() {
            Window w = d.getWindow();
            if (sheet) {
                w.setGravity(Gravity.BOTTOM);
                w.setLayout(Math.min(UI.dp(640), Theme.wPx), -2);
            } else {
                w.setGravity(top ? Gravity.TOP : Gravity.CENTER);
                if (top) { WindowManager.LayoutParams lp = w.getAttributes(); lp.y = Theme.padY(); w.setAttributes(lp); }
                w.setLayout(Fit.dialogW(UI.dp(560), Theme.wPx, Math.max(UI.dp(24), Theme.padX())), -2);
            }
        }
        public Dialog show() {
            if (any) box.addView(btns, new LinearLayout.LayoutParams(-1, -2));
            d.setContentView(box);
            Window w = d.getWindow();
            w.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
            w.setDimAmount(0.5f);
            fit();
            OPEN.add(this);
            d.setOnDismissListener(new android.content.DialogInterface.OnDismissListener() {
                @Override public void onDismiss(android.content.DialogInterface x) { OPEN.remove(B.this); } });
            d.show();
            if (sheet) {
                box.setTranslationY(UI.dp(120)); box.setAlpha(0f);
                box.animate().alpha(1).translationY(0).setDuration(UI.SLOW).setInterpolator(UI.EASE).start();
            } else {
                box.setScaleX(0.95f); box.setScaleY(0.95f); box.setAlpha(0f);
                box.animate().scaleX(1).scaleY(1).alpha(1).setDuration(UI.SLOW).setInterpolator(UI.EASE).start();
            }
            // long text with nothing to focus in it: let the remote scroll it
            scroll.post(new Runnable() { @Override public void run() {
                if (body.getHeight() > scroll.getHeight() && !body.hasFocusable()) scroll.setFocusable(true);
            } });
            if (firstFocus != null) firstFocus.requestFocus();
            return d;
        }
    }

    static void relayout() { for (B b : OPEN) { b.fit(); b.box.requestLayout(); } }

    /** Close every dialog belonging to an activity that is going away. */
    static void closeAll(android.app.Activity a) {
        for (B b : new java.util.ArrayList<B>(OPEN)) if (b.d.getOwnerActivity() == a || b.d.getOwnerActivity() == null) { try { b.d.dismiss(); } catch (Exception ignored) { } OPEN.remove(b); }
    }

    public static B make(String title) { return new B(title); }

    public static void info(String title, String msg) { make(title).msg(msg).btn("OK", true, null).show(); }

    public static void confirm(String title, String msg, String yes, UI.Act onYes) {
        make(title).msg(msg).btn("Cancel", false, null).btn(yes, true, onYes).show();
    }

    /** A list of actions: a modal bottom sheet on phones, a dialog on TVs and tablets. */
    public static void menu(String title, String[] labels, int[] icons, final Pick p) {
        boolean sheet = Tiles.narrow();
        final B b = new B(title, sheet);
        LinearLayout list = UI.vbox();
        final Dialog[] dd = new Dialog[1];
        java.util.ArrayList<View> rows = new java.util.ArrayList<View>();
        for (int i = 0; i < labels.length; i++) {
            final int idx = i;
            LinearLayout r = UI.rowPlain(icons[i], labels[i], null, null, new UI.Act() { @Override public void run() { dd[0].dismiss(); p.picked(idx); } });
            r.setPadding(UI.dp(16), UI.dp(8), UI.dp(16), UI.dp(8));
            rows.add(r);
        }
        UI.group(list, rows);
        b.view(list);
        if (!sheet) b.btn("Close", false, null);
        b.firstFocus = rows.isEmpty() ? null : rows.get(0);
        dd[0] = b.show();
    }

    public static void input(String title, String hint, String initial, String ok, final Text t) {
        final EditText e = new EditText(App.ctx);
        e.setText(initial == null ? "" : initial);
        e.setHint(hint);
        e.setSingleLine(true);
        e.setTextColor(Theme.c(Theme.ON_SURF));
        e.setHintTextColor(Theme.c(Theme.ON_SV));
        e.setTypeface(Theme.reg);
        e.setTextSize(android.util.TypedValue.COMPLEX_UNIT_PX, UI.dp(16));
        e.setInputType(InputType.TYPE_CLASS_TEXT);
        e.setImeOptions(EditorInfo.IME_ACTION_DONE);
        // outlined text field: 1dp outline, 2dp primary while focused
        android.graphics.drawable.StateListDrawable field = new android.graphics.drawable.StateListDrawable();
        android.graphics.drawable.GradientDrawable on = UI.rr(0x00000000, 4); on.setStroke(UI.dp(2), Theme.c(Theme.P));
        field.addState(new int[]{android.R.attr.state_focused}, on);
        field.addState(new int[]{}, UI.outlined(0x00000000, Theme.c(Theme.OUT), 4));
        e.setBackground(field);
        e.setHighlightColor(Theme.alpha(Theme.c(Theme.P), 0.35f));
        e.setPadding(UI.dp(16), UI.dp(16), UI.dp(16), UI.dp(16));
        if (initial != null) e.setSelection(0, Math.max(0, initial.lastIndexOf('.') > 0 ? initial.lastIndexOf('.') : initial.length()));
        final B b = make(title).view(e).btn("Cancel", false, null);
        b.top = true;
        b.btn(ok, true, new UI.Act() { @Override public void run() { t.got(e.getText().toString().trim()); } });
        final Dialog d = b.show();
        e.setOnEditorActionListener(new TextView.OnEditorActionListener() {
            @Override public boolean onEditorAction(TextView v, int a, KeyEvent ev) { d.dismiss(); t.got(e.getText().toString().trim()); return true; }
        });
        e.requestFocus();
    }
}
