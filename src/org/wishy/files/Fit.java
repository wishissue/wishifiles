package org.wishy.files;

/**
 * Screen geometry with no Android dependency, so every size rule can be checked on any resolution (tests/FitMain.java):
 * UI scale, safe margins, focus zoom, scroll-into-view distance and the sizes of things that must never run off the screen.
 * "Units" are the app's own dp: pixels = units * density * scale.
 */
final class Fit {
    /** The TV layout is drawn on a canvas that is at least this large, whatever density the box reports. */
    static final float TV_W = 960f, TV_H = 540f;
    /** Height of the top app bar and of the home header, in units. */
    static final int BAR = 64, HOME_HEAD = 66;

    /**
     * UI scale. A TV is always scaled to fit the 960 x 540 canvas (so a 720p box that reports a phone-like 640 x 360 dp gets the TV
     * layout, shrunk to fit, not a cropped phone layout). Phones keep their own dp; large touch screens are scaled up a little.
     */
    static float scale(int wPx, int hPx, float density, boolean tv) {
        float w = wPx / density, h = hPx / density;
        if (tv && w >= h) return clamp(Math.min(w / TV_W, h / TV_H), 0.5f, 4f);
        return clamp(Math.min(w, h) / 540f, 1f, 2.2f);
    }

    /** Side margin in pixels. TVs get the 5% title-safe area on every edge so overscan never eats content. */
    static int padX(int wPx, float unitPx, boolean tv) { return Math.max(Math.round(20 * unitPx), Math.round(wPx * (tv ? 0.05f : 0.04f))); }

    static int padY(int hPx, float unitPx) { return Math.max(Math.round(14 * unitPx), Math.round(hPx * 0.05f)); }

    /** Focus zoom: the requested scale, limited so no side grows by more than [growPx] (wide rows and tall tiles stay inside their margin). */
    static float zoom(float wanted, int w, int h, int growPx) {
        int big = Math.max(w, h);
        if (big <= 0) return wanted;
        return Math.max(1f, Math.min(wanted, 1f + 2f * growPx / big));
    }

    /**
     * How far to scroll (positive = content moves up) so that [top]..[bottom], measured in a viewport [height] tall, is fully visible
     * with [margin] to spare. Something taller than the viewport is aligned to its top.
     */
    static int revealDelta(int top, int bottom, int height, int margin) {
        if (bottom - top + 2 * margin >= height) return top - margin;
        if (top < margin) return top - margin;
        if (bottom > height - margin) return bottom - (height - margin);
        return 0;
    }

    /** Width of a dialog: what it would like, but always inside the side margins. */
    static int dialogW(int wanted, int wPx, int padX) { return Math.min(wanted, wPx - 2 * padX); }

    /** Tallest a dialog may be; longer content scrolls inside it. */
    static int dialogMaxH(int hPx, int padY) { return hPx - 2 * padY; }

    /** Side of the transfer QR code in units on a landscape screen: the whole card (code + status + address) fits under the app bar. */
    static int transferQr(float hUnits, float padYUnits) { return (int) clamp(hUnits - 2 * padYUnits - BAR - 140, 130, 290); }

    /** Side of the support QR code in units: fits the width on phones, and leaves room for the text and button on a short screen. */
    static int donateQr(float wUnits, float hUnits, float padYUnits, boolean narrow) {
        float s = Math.min(264, Math.max(160, wUnits - 120));
        if (!narrow) s = Math.min(s, Math.max(120, hUnits - 2 * padYUnits - BAR - 200));
        return (int) s;
    }

    static float clamp(float v, float lo, float hi) { return Math.max(lo, Math.min(hi, v)); }
}
