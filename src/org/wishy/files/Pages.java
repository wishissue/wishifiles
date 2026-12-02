package org.wishy.files;

import android.view.*;
import android.widget.*;

/** Shared helpers for the small static pages. */
final class Pages {
    static final String DONATE_URL = "https://wishissue.github.io/wishy-apps/donate.html";
    static final String GITHUB = "https://github.com/wishissue";
    static final String REPO = "https://github.com/wishissue/WishiFiles";

    /** Material 3 switch: 52x32 track; the thumb grows from 16 to 24 and gains a check when on. */
    static final class Sw extends View {
        boolean on; float pos; android.animation.ValueAnimator va;
        final android.graphics.Paint p = new android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG); final android.graphics.RectF r = new android.graphics.RectF();
        Sw(boolean on) { super(App.ctx); this.on = on; pos = on ? 1f : 0f; setLayoutParams(new LinearLayout.LayoutParams(UI.dp(52), UI.dp(32))); }
        void set(boolean v) {
            on = v;
            if (va != null) va.cancel();
            va = android.animation.ValueAnimator.ofFloat(pos, v ? 1f : 0f);
            va.setDuration(UI.MEDIUM); va.setInterpolator(UI.EASE);
            va.addUpdateListener(new android.animation.ValueAnimator.AnimatorUpdateListener() {
                @Override public void onAnimationUpdate(android.animation.ValueAnimator x) { pos = (Float) x.getAnimatedValue(); invalidate(); } });
            va.start();
        }
        @Override protected void onDraw(android.graphics.Canvas c) {
            float w = getWidth(), h = getHeight(), line = h / 16f;
            p.setStyle(android.graphics.Paint.Style.FILL);
            p.setColor(mix(Theme.c(Theme.CONT_HIGHEST), Theme.c(Theme.P), pos));
            r.set(0, 0, w, h); c.drawRoundRect(r, h / 2f, h / 2f, p);
            if (pos < 1f) {
                p.setStyle(android.graphics.Paint.Style.STROKE); p.setStrokeWidth(line);
                p.setColor(Theme.alpha(Theme.c(Theme.OUT), 1f - pos));
                r.inset(line / 2f, line / 2f); c.drawRoundRect(r, h / 2f, h / 2f, p);
                p.setStyle(android.graphics.Paint.Style.FILL);
            }
            float kr = h * (0.25f + 0.125f * pos), cx = h / 2f + (w - h) * pos;
            p.setColor(mix(Theme.c(Theme.OUT), Theme.c(Theme.ON_P), pos));
            c.drawCircle(cx, h / 2f, kr, p);
            if (pos > 0.45f) {
                int tick = Theme.c(Theme.ON_PC);
                int al = Math.min(255, (int) ((pos - 0.45f) / 0.55f * 255));
                Icons.draw(c, Icons.CHECK, cx - h / 4f, h / 4f, h / 2f, (tick & 0xFFFFFF) | (al << 24));
            }
        }
    }

    static int mix(int a, int b, float t) {
        int r = 0;
        for (int sh = 24; sh >= 0; sh -= 8) { int x = (a >>> sh) & 255, y = (b >>> sh) & 255; r |= (x + Math.round((y - x) * t)) << sh; }
        return r;
    }

    /** A settings row with a switch persisted in SharedPreferences. */
    static View switchRow(int icon, String title, String sub, final String key, boolean def) {
        final Sw sw = new Sw(Theme.prefs().getBoolean(key, def));
        return UI.rowPlain(icon, title, sub, sw, new UI.Act() { @Override public void run() {
            boolean n = !sw.on; sw.set(n); Theme.prefs().edit().putBoolean(key, n).apply(); } });
    }

    static LinearLayout col() { LinearLayout l = UI.vbox(); l.setPadding(0, UI.dp(4), 0, UI.dp(30)); return l; }

    static void add(LinearLayout l, View v) { LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, -2); lp.bottomMargin = UI.dp(8); l.addView(v, lp); }

    /** A large header card: an expressive shape with an icon, a headline and supporting text on the primary container. */
    static LinearLayout hero(View glyph, String title, String body) {
        LinearLayout card = UI.hbox(); card.setPadding(UI.dp(24), UI.dp(24), UI.dp(24), UI.dp(24)); card.setBackground(UI.rr(Theme.c(Theme.PC), 28));
        if (glyph != null) card.addView(glyph);
        LinearLayout t = UI.vbox(); t.setPadding(glyph == null ? 0 : UI.dp(20), 0, 0, 0);
        // without a glyph the title carries the card on its own, so it is set one step larger
        t.addView(UI.tv(title, glyph == null ? 32 : 24, glyph == null, Theme.c(Theme.ON_PC)));
        TextView s = UI.tv(body, 14, false, Theme.c(Theme.ON_PC)); s.setPadding(0, UI.dp(6), 0, 0); s.setLineSpacing(0, 1.2f); t.addView(s);
        card.addView(t, new LinearLayout.LayoutParams(0, -2, 1f));
        return card;
    }
}

class AboutScreen extends Screen {
    @Override View build() {
        LinearLayout c = Pages.col();
        Pages.add(c, Pages.hero(null, "Wishi Files", "Version 1.5.0  \u00b7  GPL-3.0"));
        c.addView(UI.space(1, 8));
        UI.group(c, java.util.Arrays.asList(
                UI.row(Icons.SHIELD, "Privacy", "What the app can and cannot do", null, new UI.Act() { @Override public void run() { a.push(new PrivacyScreen()); } }),
                UI.row(Icons.CODE, "Credits", "Open source this app builds on", null, new UI.Act() { @Override public void run() { a.push(new CreditsScreen()); } }),
                UI.row(Icons.HEART, "Support", "Optional tip for the developer", null, new UI.Act() { @Override public void run() { a.push(new DonateScreen()); } }),
                UI.row(Icons.GLOBE, "Source code", "github.com/wishissue/WishiFiles", UI.trail(Icons.OPEN_NEW, Theme.c(Theme.ON_SV)), new UI.Act() { @Override public void run() { a.open(Pages.REPO); } })));
        UI.reveal(c);
        return UI.scaffold("About", null, UI.scroll(c), new UI.Act() { @Override public void run() { a.pop(); } });
    }
}

class CreditsScreen extends Screen {
    static final String[][] C = {
        {"Wishy Browser", "Pages and palette list reused from the original", "GPL-3.0", "https://github.com/wishissue/WishyBrowser", "GLOBE"},
        {"Orion Store", "Colour palettes, expressive shapes and icon paths", "GPL-3.0", "https://github.com/RookieEnough/Orion-Store", "TUNE"},
        {"Expressive Kit", "Colour tokens behind the Wishy Apps and Expressive palettes, by Dinoy Raj", "MIT", "https://github.com/dinoy-raj/material-3-expressive-skill", "TUNE"},
        {"Material Symbols", "All icons in the app and on the transfer page", "Apache-2.0", "https://github.com/google/material-design-icons", "IMAGE"},
        {"Material Color Utilities", "Generated the colour themes that Orion does not ship", "Apache-2.0", "https://github.com/material-foundation/material-color-utilities", "TUNE"},
        {"Fossify File Manager", "Studied for file-browser behaviour. No code copied", "GPL-3.0", "https://github.com/FossifyOrg/File-Manager", "CODE"},
        {"Aurora Store", "Studied for PackageInstaller handling. No code copied", "GPL-3.0", "https://github.com/whyorean/AuroraStore", "CODE"},
        {"dropX", "Studied for the QR handshake and threat model. No code copied", "MIT", "https://github.com/flu1d3v/dropX", "CODE"},
        {"android-wifi-fileserver", "Studied for HTTP range and upload handling. No code copied", "MIT", "https://github.com/rafiibrahim8/android-wifi-fileserver", "CODE"},
        {"QR Code specification", "ISO/IEC 18004. The encoder was written from the spec", "n/a", "https://www.iso.org/standard/62021.html", "INFO"},
    };
    /** Icon for a credit row by name; anything unknown falls back to a generic one instead of failing. */
    static int icon(String n) {
        if ("GLOBE".equals(n)) return Icons.GLOBE; if ("TUNE".equals(n)) return Icons.TUNE; if ("HEART".equals(n)) return Icons.HEART;
        if ("DOC".equals(n)) return Icons.DOC; if ("IMAGE".equals(n)) return Icons.IMAGE; if ("CODE".equals(n)) return Icons.CODE;
        return Icons.INFO;
    }
    @Override View build() {
        LinearLayout c = Pages.col();
        java.util.ArrayList<View> rows = new java.util.ArrayList<View>();
        for (final String[] x : C) {
            TextView lic = UI.tv(x[2], 12, true, Theme.c(Theme.ON_SV));
            lic.setPadding(UI.dp(10), UI.dp(8), UI.dp(10), UI.dp(8)); lic.setBackground(UI.outlined(0x00000000, Theme.c(Theme.OUTV), 8));
            rows.add(UI.rowPlain(icon(x[4]), x[0], x[1], lic, new UI.Act() { @Override public void run() { a.open(x[3]); } }));
        }
        UI.group(c, rows);
        UI.reveal(c);
        return UI.scaffold("Credits", null, UI.scroll(c), new UI.Act() { @Override public void run() { a.pop(); } });
    }
}

class DonateScreen extends Screen {
    @Override View build() {
        LinearLayout c = Pages.col(); c.setGravity(Gravity.CENTER_HORIZONTAL);
        TextView t = UI.tv("Support Wishi Files", 28, false, Theme.c(Theme.ON_BG)); t.setGravity(Gravity.CENTER); c.addView(t);
        TextView s = UI.tv("Scan with your phone", 16, false, Theme.c(Theme.ON_SV));
        s.setGravity(Gravity.CENTER); s.setPadding(0, UI.dp(8), 0, UI.dp(20)); c.addView(s);
        // the QR stays black on white in every theme so any camera can read it
        ImageView q = new ImageView(a); q.setImageResource(R.drawable.qr_donate); q.setBackground(UI.rr(0xFFFFFFFF, 28)); q.setPadding(UI.dp(16), UI.dp(16), UI.dp(16), UI.dp(16));
        int qs = Fit.donateQr(Theme.wDp(), Theme.hDp(), Theme.padY() / (Theme.density * Theme.scale), Tiles.narrow());
        c.addView(q, new LinearLayout.LayoutParams(UI.dp(qs), UI.dp(qs)));
        TextView u = UI.tv(Pages.DONATE_URL.substring(8), 14, true, Theme.c(Theme.P)); u.setPadding(0, UI.dp(16), 0, UI.dp(16)); c.addView(u);
        View b = UI.chip(Icons.HEART, "Open page", true, new UI.Act() { @Override public void run() { a.open(Pages.DONATE_URL); } });
        c.addView(b, new LinearLayout.LayoutParams(-2, -2));
        UI.reveal(c);
        return UI.scaffold("Donate", null, UI.scroll(c), new UI.Act() { @Override public void run() { a.pop(); } });
    }
}

class PrivacyScreen extends Screen {
    @Override View build() {
        LinearLayout c = Pages.col();
        Pages.add(c, Pages.hero(UI.shapeTile(M3Shapes.COOKIE9, Icons.SHIELD, 72, Theme.c(Theme.P), Theme.c(Theme.ON_P)), "Private by design",
                "No ads, no analytics, no accounts, no cloud. Transfers stay on your home network."));
        c.addView(UI.section("Transfer"));
        UI.group(c, java.util.Arrays.asList(
                Pages.switchRow(Icons.WIFI, "Stop sharing when idle", "Turns the server off after 10 minutes without activity", "autostop", true),
                Pages.switchRow(Icons.TV, "Keep screen on while sharing", "Stops the TV sleeping in the middle of a transfer", "keepon", true)));
        c.addView(UI.section("What the app can do"));
        UI.group(c, java.util.Arrays.asList(
                UI.row(Icons.FOLDER, "Storage access", "Only to browse, copy and save files you choose. Android asks you first.", null, null),
                UI.row(Icons.WIFI, "Network", "Used only by the transfer server, and only while it is on. A secret code in the QR protects each session.", null, null),
                UI.row(Icons.INSTALL, "Installing apps", "Android shows its own confirmation. Nothing installs silently.", null, null),
                UI.row(Icons.SHIELD, "Always on", "No Google services, no telemetry, nothing sent anywhere.", null, null)));
        UI.reveal(c);
        return UI.scaffold("Privacy", null, UI.scroll(c), new UI.Act() { @Override public void run() { a.pop(); } });
    }
}

class ThemeScreen extends Screen {
    private boolean modeChosen;
    @Override boolean placesFocus() { return true; }

    @Override View build() {
        LinearLayout c = Pages.col();
        c.addView(UI.section("Mode"));
        // connected button group: outer corners fully round, inner corners small, the selected segment fills with the primary colour
        LinearLayout modes = UI.hbox();
        View chosenMode = null;
        final boolean narrow = Tiles.narrow();
        for (int i = 0; i < 4; i++) {
            final int m = i;
            boolean on = Theme.mode == m;
            LinearLayout b = UI.hbox(); b.setGravity(Gravity.CENTER);
            int bg = Theme.c(on ? Theme.P : Theme.SC), fg = Theme.c(on ? Theme.ON_P : Theme.ON_SC);
            float l = on || i == 0 ? 20 : 8, r = on || i == 3 ? 20 : 8;
            b.setBackground(segmentBg(bg, fg, l, r));
            if (on && !narrow) { Icons.IconView ic = new Icons.IconView(a, Icons.CHECK, fg); b.addView(ic, new LinearLayout.LayoutParams(UI.dp(18), UI.dp(18))); b.addView(UI.space(6, 1)); }
            TextView t = UI.tv(Theme.MODES[m], narrow ? 13 : 14, true, fg); t.setSingleLine(true); b.addView(t);
            b.setSelected(false);
            b.setContentDescription(Theme.MODES[m] + (on ? ", selected" : ""));
            UI.focusable(b, 1.05f);
            UI.click(b, new UI.Act() { @Override public void run() { modeChosen = true; Theme.set(Theme.pal, m); a.rebuild(); } });
            if (on) chosenMode = b;
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, UI.dp(48), 1f); if (i > 0) lp.leftMargin = UI.dp(3);
            modes.addView(b, lp);
        }
        c.addView(modes, new LinearLayout.LayoutParams(narrow ? -1 : UI.dp(560), -2));
        c.addView(UI.section("Colour  \u00b7  " + Theme.labels[Theme.pal]));
        Flow row = UI.flow();
        c.addView(row, new LinearLayout.LayoutParams(-1, -2));
        View current = null;
        for (int i = 0; i < Theme.ids.length; i++) {
            final int p = i;
            View sw = new View(a) {
                final android.graphics.Paint pt = new android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG);
                final android.graphics.RectF r = new android.graphics.RectF();
                @Override protected void onDraw(android.graphics.Canvas cv) {
                    float w = getWidth(), cx = w / 2f, cy = getHeight() / 2f, rad = w * 0.34f;
                    boolean on = p == Theme.pal;
                    // a palette preview: primary on top, secondary container and tertiary below
                    r.set(cx - rad, cy - rad, cx + rad, cy + rad);
                    pt.setColor(Theme.col(p, Theme.mode, Theme.P)); cv.drawArc(r, 180, 180, true, pt);
                    pt.setColor(Theme.col(p, Theme.mode, Theme.SC)); cv.drawArc(r, 90, 90, true, pt);
                    pt.setColor(Theme.col(p, Theme.mode, Theme.T)); cv.drawArc(r, 0, 90, true, pt);
                    if (on) {
                        float d = w * 0.22f;
                        pt.setColor(Theme.c(Theme.ON_SURF)); cv.drawCircle(cx, cy, d, pt);
                        Icons.draw(cv, Icons.CHECK, cx - d * 0.75f, cy - d * 0.75f, d * 1.5f, Theme.c(Theme.SURF));
                    }
                }
            };
            sw.setBackground(UI.state(Theme.c(p == Theme.pal ? Theme.CONT_HIGHEST : Theme.CONT), Theme.c(Theme.ON_SURF), 20, 20, 0));
            sw.setContentDescription(Theme.labels[p] + (p == Theme.pal ? ", selected" : ""));
            UI.focusable(sw, 1.12f);
            UI.click(sw, new UI.Act() { @Override public void run() { modeChosen = false; Theme.set(p, Theme.mode); a.rebuild(); } });
            row.addView(sw, new ViewGroup.LayoutParams(UI.dp(64), UI.dp(64)));
            if (p == Theme.pal) current = sw;
        }
        View page = UI.scaffold("Themes", null, UI.scroll(c), new UI.Act() { @Override public void run() { a.pop(); } });
        // choosing a colour or mode rebuilds the screen: keep the remote's focus on what was chosen
        final View focus = modeChosen ? chosenMode : current;
        if (focus != null) focus.post(new Runnable() { @Override public void run() { if (!focus.isInTouchMode()) focus.requestFocus(); } });
        return page;
    }

    private android.graphics.drawable.Drawable segmentBg(int bg, int fg, float left, float right) {
        android.graphics.drawable.StateListDrawable s = new android.graphics.drawable.StateListDrawable();
        android.graphics.drawable.GradientDrawable f = sides(UI.layer(bg, fg, 0.10f), left, right);
        f.setStroke(UI.dp(3), Theme.c(bg == Theme.c(Theme.P) ? Theme.ON_SURF : Theme.S));
        s.addState(new int[]{android.R.attr.state_pressed}, sides(UI.layer(bg, fg, 0.18f), left, right));
        s.addState(new int[]{android.R.attr.state_focused}, f);
        s.addState(new int[]{}, sides(bg, left, right));
        s.setExitFadeDuration(UI.FAST);
        return s;
    }

    private static android.graphics.drawable.GradientDrawable sides(int color, float left, float right) {
        android.graphics.drawable.GradientDrawable g = UI.rr(color, 0);
        float l = UI.dp(left), r = UI.dp(right);
        g.setCornerRadii(new float[]{l, l, r, r, r, r, l, l});
        return g;
    }
}
