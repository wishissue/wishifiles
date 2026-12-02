package org.wishy.files;

import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Typeface;
import android.os.Build;
import java.io.DataInputStream;
import java.io.InputStream;
import java.util.Arrays;

/**
 * Material 3 colour system: every colour role for every palette in four modes (assets/themes.bin, built by tools/build_themes.mjs).
 * The default is the Wishy Apps website palette; Expressive Kit and fourteen palettes from Orion Store follow. On Android 12+ a "Dynamic" palette follows the wallpaper (Material You).
 */
public final class Theme {
    // ORDER MUST MATCH ROLES in tools/build_themes.mjs
    public static final int P = 0, ON_P = 1, PC = 2, ON_PC = 3, S = 4, ON_S = 5, SC = 6, ON_SC = 7, T = 8, ON_T = 9, TC = 10, ON_TC = 11,
            ERR = 12, ON_ERR = 13, ERRC = 14, ON_ERRC = 15, SURF = 16, ON_SURF = 17, SV = 18, ON_SV = 19, SURF_DIM = 20, SURF_BRIGHT = 21,
            CONT_LOWEST = 22, CONT_L = 23, CONT = 24, CONT_H = 25, CONT_HIGHEST = 26, OUT = 27, OUTV = 28, INV_SURF = 29, INV_ON_SURF = 30, INV_P = 31;
    /** The page is the surface role. */
    public static final int BG = SURF, ON_BG = ON_SURF;
    static final int ROLES = 32;
    public static final String[] MODES = {"Dark", "Light", "Dusk", "AMOLED"};
    public static String[] ids, labels;
    public static int[] seeds;
    static int[][][] cols;
    public static int pal, mode;
    public static float density = 1f, scale = 1f;
    static int wPx = 1920, hPx = 1080;   // the area the app actually draws in
    static boolean tv;
    /** The system typeface (Roboto on stock Android): regular and medium, as in the Material type scale. */
    public static Typeface reg = Typeface.DEFAULT, semi = Typeface.DEFAULT_BOLD;
    static SharedPreferences sp;

    public static void init(Context c) {
        measure(c);
        sp = c.getSharedPreferences("wishi", Context.MODE_PRIVATE);
        reg = Typeface.create("sans-serif", Typeface.NORMAL);
        semi = Typeface.create("sans-serif-medium", Typeface.NORMAL);
        try {
            InputStream is = c.getAssets().open("themes.bin");
            DataInputStream d = new DataInputStream(is);
            int n = d.readUnsignedShort();
            ids = new String[n]; labels = new String[n]; seeds = new int[n]; cols = new int[n][4][ROLES];
            for (int i = 0; i < n; i++) {
                byte[] b = new byte[d.readUnsignedByte()]; d.readFully(b); ids[i] = new String(b, "UTF-8");
                b = new byte[d.readUnsignedByte()]; d.readFully(b); labels[i] = new String(b, "UTF-8");
                seeds[i] = d.readInt();
                for (int m = 0; m < 4; m++) for (int k = 0; k < ROLES; k++) cols[i][m][k] = d.readInt();
            }
            is.close();
        } catch (Throwable t) { throw new RuntimeException(t); }
        if (Build.VERSION.SDK_INT >= 31) addDynamic(c);
        pal = savedPalette();
        // first run: follow the system. TVs are dark unless the system says otherwise.
        int ui = c.getResources().getConfiguration().uiMode;
        boolean night = (ui & android.content.res.Configuration.UI_MODE_NIGHT_MASK) == android.content.res.Configuration.UI_MODE_NIGHT_YES;
        mode = Math.min(sp.getInt("mode", tv || night ? 0 : 1), 3);
    }

    /**
     * The chosen palette, remembered by id so adding palettes never moves anyone's choice. Earlier builds saved a position instead; the
     * Wishy Apps palette was then added in front, so position 0 (the old default) becomes the new default and the others move down one.
     */
    private static int savedPalette() {
        String id = sp.getString("palId", null);
        if (id == null) {
            if (!sp.contains("pal")) return 0;
            int old = sp.getInt("pal", 0);
            int now = Math.max(0, Math.min(old <= 0 ? 0 : old + 1, ids.length - 1));
            sp.edit().putString("palId", ids[now]).remove("pal").apply();
            return now;
        }
        for (int i = 0; i < ids.length; i++) if (ids[i].equals(id)) return i;
        return 0;
    }

    // ------------------------------------------------------------------ Material You (Android 12+)
    /** Tone (0..100) of one of the system's wallpaper palettes. The build uses an old android.jar, so the colours are looked up by name. */
    private static int systemTone(Context c, String family, int tone) {
        int[] tones = {0, 10, 20, 30, 40, 50, 60, 70, 80, 90, 95, 99, 100};
        int[] names = {1000, 900, 800, 700, 600, 500, 400, 300, 200, 100, 50, 10, 0};
        int hi = 1;
        while (tones[hi] < tone) hi++;
        int lo = hi - 1;
        int a = systemColor(c, family, names[lo]), b = systemColor(c, family, names[hi]);
        return mix(a, b, (tone - tones[lo]) / (float) (tones[hi] - tones[lo]));
    }

    private static int systemColor(Context c, String family, int name) {
        int id = c.getResources().getIdentifier("system_" + family + "_" + name, "color", "android");
        if (id == 0) throw new IllegalStateException("no system palette");
        return c.getResources().getColor(id);
    }

    private static void addDynamic(Context c) {
        try {
            int[][] d = new int[4][];
            // family: a = accent1, s = accent2, t = accent3, n = neutral1, v = neutral2
            String[] fam = {"accent1", "accent2", "accent3", "neutral1", "neutral2"};
            for (int m = 0; m < 4; m++) {
                boolean light = m == 1;
                int[] o = cols[0][m].clone();   // error roles are not wallpaper-driven
                for (int g = 0; g < 3; g++) {
                    int base = g == 0 ? P : g == 1 ? S : T;
                    o[base] = systemTone(c, fam[g], light ? 40 : 80);
                    o[base + 1] = systemTone(c, fam[g], light ? 100 : 20);
                    o[base + 2] = systemTone(c, fam[g], light ? 90 : 30);
                    o[base + 3] = systemTone(c, fam[g], light ? 10 : 90);
                }
                String n = fam[3], v = fam[4];
                int[] roles = {SURF, SURF_DIM, SURF_BRIGHT, CONT_LOWEST, CONT_L, CONT, CONT_H, CONT_HIGHEST};
                int[] lt = {98, 87, 98, 100, 96, 94, 92, 90}, dk = {6, 6, 24, 4, 10, 12, 17, 22};
                int[] dusk = {12, 12, 32, 8, 15, 18, 22, 26}, oled = {0, 0, 20, 0, 4, 7, 10, 14};
                for (int k = 0; k < roles.length; k++) o[roles[k]] = systemTone(c, m == 2 ? v : n, (light ? lt : m == 2 ? dusk : m == 3 ? oled : dk)[k]);
                o[ON_SURF] = systemTone(c, n, light ? 10 : 90);
                o[SV] = systemTone(c, v, light ? 90 : 30);
                o[ON_SV] = systemTone(c, v, light ? 30 : 80);
                o[OUT] = systemTone(c, v, light ? 50 : 60);
                o[OUTV] = systemTone(c, v, light ? 80 : 30);
                o[INV_SURF] = systemTone(c, n, light ? 20 : 90);
                o[INV_ON_SURF] = systemTone(c, n, light ? 95 : 20);
                o[INV_P] = systemTone(c, fam[0], light ? 80 : 40);
                d[m] = o;
            }
            int n = ids.length;
            ids = Arrays.copyOf(ids, n + 1); labels = Arrays.copyOf(labels, n + 1); seeds = Arrays.copyOf(seeds, n + 1); cols = Arrays.copyOf(cols, n + 1);
            ids[n] = "dynamic"; labels[n] = "Dynamic"; seeds[n] = d[1][P]; cols[n] = d;
        } catch (Throwable ignored) { }   // a vendor build without the system palettes just doesn't offer "Dynamic"
    }

    static int mix(int a, int b, float t) {
        int r = 0xFF000000;
        for (int sh = 16; sh >= 0; sh -= 8) { int x = (a >> sh) & 255, y = (b >> sh) & 255; r |= (x + Math.round((y - x) * t)) << sh; }
        return r;
    }

    /** Dark or light ink, whichever reads better on [bg]. */
    public static int on(int bg) {
        float l = (0.299f * ((bg >> 16) & 255) + 0.587f * ((bg >> 8) & 255) + 0.114f * (bg & 255)) / 255f;
        return l > 0.56f ? 0xFF1B1B1F : 0xFFFFFFFF;
    }

    /** Same colour with a new alpha (0..1). */
    public static int alpha(int c, float a) { return (c & 0xFFFFFF) | (Math.round(255 * a) << 24); }

    /** Colour [a] blended over [b] by [t] (0 = b, 1 = a), opaque result. */
    public static int over(int a, int b, float t) { return mix(b, a, t); }

    /** Accent role per file-type slot. Only Material roles: primary, secondary, tertiary, error and the neutral. */
    public static int tone(int slot) {
        int[] role = {P, S, T, T, P, S, ERR, T, S};
        return c(slot >= 0 && slot < role.length ? role[slot] : ON_SV);
    }

    /** The container role that belongs to an accent colour (primary -> primaryContainer, and so on). */
    public static int containerOf(int accent) {
        return accent == c(P) ? c(PC) : accent == c(S) ? c(SC) : accent == c(T) ? c(TC) : accent == c(ERR) ? c(ERRC) : c(CONT_HIGHEST);
    }

    /** The content colour Material pairs with a fill colour. */
    public static int onFor(int fill) {
        int[] fills = {P, PC, S, SC, T, TC, ERR, ERRC, SURF, CONT_LOWEST, CONT_L, CONT, CONT_H, CONT_HIGHEST, INV_SURF};
        int[] ons = {ON_P, ON_PC, ON_S, ON_SC, ON_T, ON_TC, ON_ERR, ON_ERRC, ON_SURF, ON_SURF, ON_SURF, ON_SURF, ON_SURF, ON_SV, INV_ON_SURF};
        for (int i = 0; i < fills.length; i++) if (c(fills[i]) == fill) return c(ons[i]);
        return on(fill);
    }

    public static int col(int p, int m, int k) { return cols[p][m][k]; }

    /** Read the screen: density, whether it is a TV (by UI mode, or no touchscreen) and a first guess at the drawing area. */
    public static void measure(Context c) {
        android.util.DisplayMetrics dm = c.getResources().getDisplayMetrics();
        density = dm.density;
        int ui = c.getResources().getConfiguration().uiMode;
        tv = (ui & android.content.res.Configuration.UI_MODE_TYPE_MASK) == android.content.res.Configuration.UI_MODE_TYPE_TELEVISION
                || !c.getPackageManager().hasSystemFeature("android.hardware.touchscreen");
        resize(dm.widthPixels, dm.heightPixels);
    }

    /** Set the drawing area (the window's real size) and pick the UI scale that fills it, from a 720p TV box to a phone. */
    static void resize(int w, int h) {
        wPx = w; hPx = h;
        scale = Fit.scale(w, h, density, tv);
    }

    /** Screen size in the app's own (scaled) dp units. */
    public static float wDp() { return wPx / (density * scale); }
    public static float hDp() { return hPx / (density * scale); }
    /** Page margins: the TV title-safe area, so sets with overscan never lose content. */
    public static int padX() { return Fit.padX(wPx, density * scale, tv); }
    public static int padY() { return Fit.padY(hPx, density * scale); }

    public static int c(int i) { return cols[pal][mode][i]; }
    public static int dp(float v) { return Math.round(v * density * scale); }
    public static boolean dark() { return mode != 1; }

    public static void set(int p, int m) {
        pal = p; mode = m;
        sp.edit().putString("palId", ids[p]).remove("pal").putInt("mode", m).apply();
    }

    public static SharedPreferences prefs() { return sp; }

    static String hex(int c) { return String.format("#%06x", c & 0xFFFFFF); }

    /** CSS custom properties so the TV-hosted web page uses the same Material colour roles as the app. */
    public static String css() {
        String[] n = {"p", "onp", "pc", "onpc", "sc", "onsc", "bg", "on", "onsv", "ctl", "ct", "cth", "ctx", "ol", "out", "err", "errc", "onerrc"};
        int[] r = {P, ON_P, PC, ON_PC, SC, ON_SC, SURF, ON_SURF, ON_SV, CONT_L, CONT, CONT_H, CONT_HIGHEST, OUT, OUTV, ERR, ERRC, ON_ERRC};
        StringBuilder b = new StringBuilder(":root{");
        for (int i = 0; i < n.length; i++) b.append("--").append(n[i]).append(':').append(hex(c(r[i]))).append(i + 1 < n.length ? ";" : "}");
        return b.toString();
    }
}
