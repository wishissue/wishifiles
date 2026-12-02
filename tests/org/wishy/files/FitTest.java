package org.wishy.files;

/** The screen rules in Fit, checked on TV and phone resolutions: python-free, runs on a desktop JVM. */
public final class FitTest {
    private static int checks, failed;

    private static void ok(boolean good, String what) { checks++; if (!good) { failed++; System.out.println("FAIL " + what); } }

    public static void run() {
        // {width px, height px, density, tv}
        double[][] screens = {
            {1920, 1080, 2, 1}, {1920, 1080, 1, 1}, {1920, 1080, 1.5, 1}, {1280, 720, 1.33125, 1}, {1280, 720, 2, 1}, {1280, 720, 1, 1},
            {960, 540, 1, 1}, {854, 480, 1, 1}, {3840, 2160, 2, 1}, {3840, 2160, 4, 1}, {3840, 2160, 1, 1}, {1366, 768, 1, 1}, {1024, 768, 1, 1},
            {1280, 800, 1, 1}, {2560, 1080, 1, 1}, {1824, 1026, 2, 1}, {720, 480, 1, 1},
            {1080, 2400, 2.625, 0}, {720, 1280, 2, 0}, {1440, 3200, 4, 0}, {1600, 2560, 2, 0}, {2400, 1080, 2.625, 0}, {2560, 1600, 2, 0}, {480, 800, 1.5, 0},
        };
        for (double[] s : screens) {
            int w = (int) s[0], h = (int) s[1]; float d = (float) s[2]; boolean tv = s[3] > 0;
            String n = w + "x" + h + "@" + d + (tv ? " TV" : " touch");
            float unit = d * Fit.scale(w, h, d, tv), wu = w / unit, hu = h / unit;
            int px = Fit.padX(w, unit, tv), py = Fit.padY(h, unit);
            float pyu = py / unit;
            boolean narrow = wu < 720;
            if (tv) {
                ok(wu >= Fit.TV_W - 0.5f && hu >= Fit.TV_H - 0.5f, n + " TV canvas " + wu + "x" + hu);
                ok(!narrow, n + " a TV must never get the phone layout");
                ok(px >= Math.floor(w * 0.05) && py >= Math.floor(h * 0.05), n + " 5% safe area");
            }
            ok(px * 2 < w / 3 && py * 2 < h / 3, n + " margins leave room");

            // dialogs stay inside the safe area
            int dw = Fit.dialogW(Math.round(560 * unit), w, Math.max(Math.round(24 * unit), px)), dh = Fit.dialogMaxH(h, py);
            ok(dw > 0 && dw <= w - 2 * px, n + " dialog width " + dw);
            ok(dh > 0 && dh + 2 * py <= h, n + " dialog height " + dh);

            // transfer card (code + 40 padding + status, two lines at most + address, two lines at most) fits under the app bar
            if (!narrow) {
                int q = Fit.transferQr(hu, pyu);
                float card = q + 40 + 16 + 2 * 19 + 4 + 2 * 17, room = hu - 2 * pyu - Fit.BAR;
                if (tv || room >= 270) ok(card <= room + 0.5f, n + " transfer card " + card + " in " + room);
                ok(q <= 290 && q >= 130, n + " QR size " + q);
            }
            // support screen: title, caption, code, address and button on one screen
            int dq = Fit.donateQr(wu, hu, pyu, narrow);
            ok(dq <= wu - 2 * (px / unit), n + " support QR width " + dq);
            if (tv) ok(28 + 52 + dq + 49 + 40 <= hu - 2 * pyu - Fit.BAR + 0.5f, n + " support screen height with QR " + dq);

            // home on a TV: four rows exactly fill the height under the header (rows are never below their 64-unit minimum)
            if (tv) {
                float gap = 12, row = (hu - 2 * pyu - Fit.HOME_HEAD - 3 * gap) / 4;
                ok(row >= 64, n + " home row " + row);
                ok(pyu + Fit.HOME_HEAD + 4 * row + 3 * gap <= hu - pyu + 0.5f, n + " home grid stays in the safe area");
            }

            // focus zoom: whatever the size, no side grows past the 12-unit room around scrolling content, ring included
            int grow = Math.round(12 * unit), cap = Math.round(8 * unit);
            for (int[] v : new int[][]{{40, 32}, {97, 103}, {220, 103}, {440, 218}, {440, 440}, {864, 72}, {1800, 90}}) {
                int vw = Math.round(v[0] * unit), vh = Math.round(v[1] * unit);
                for (float want : new float[]{1.015f, 1.06f, 1.12f}) {
                    float z = Fit.zoom(want, vw, vh, cap), side = Math.max(vw, vh) * (z - 1) / 2;
                    ok(z >= 1 && z <= want && side <= cap + 0.5f && side <= grow, n + " zoom " + v[0] + "x" + v[1] + " grows " + side);
                }
            }
        }
        // scrolling a focused item into view
        for (int h : new int[]{300, 540, 1080}) for (int size : new int[]{40, 120, h - 30, h + 200}) for (int top = -700; top <= h + 700; top += 7) {
            int m = 12, d = Fit.revealDelta(top, top + size, h, m), t = top - d, b = t + size;
            if (size + 2 * m < h) ok(t >= m && b <= h - m, "reveal " + size + " at " + top + " in " + h + " gives " + t + ".." + b);
            else ok(t == m, "reveal tall item aligns to the top");
            ok(Fit.revealDelta(t, b, h, m) == 0, "reveal is stable");
        }
        ok(Fit.zoom(1.06f, 0, 0, 16) == 1.06f, "zoom before layout");
        System.out.println("Fit: " + (checks - failed) + "/" + checks + " passed on " + screens.length + " screens");
        if (failed > 0) System.exit(1);
    }
}
