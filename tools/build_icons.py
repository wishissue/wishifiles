#!/usr/bin/env python3
"""Builds assets/icons.bin from Material Symbols Rounded (Apache-2.0).

Glyphs that Orion Store ships are read from its generated Symbols.kt (the same paths its UI draws);
the few it does not have come from the @material-symbols/svg-400 npm package.

    npm i @material-symbols/svg-400            (in any scratch dir)
    python3 tools/build_icons.py <Orion-Store checkout> <scratch>/node_modules/@material-symbols/svg-400/rounded [out.bin]

The 960 unit icons are rescaled to a 256 grid and stored as filled path layers, so there is no SVG parser at runtime.
Paths are flattened to absolute M/L/Q/C/Z and written as zig-zag varint deltas in 1/16 units.

File format:  u16 iconCount, then per icon: u8 layers, then per layer: u8 alpha, u8 style (0 fill, 1 stroke), u16 opCount, opCount op bytes
(0=M 1=L 2=Q 3=C 4=Z), then varint coordinates for all ops in order.
"""
import math, re, struct, sys, os, xml.etree.ElementTree as ET

# (name used by Icons.java, Orion Sym name or None, Material Symbols file)  -- ORDER MUST MATCH the id constants in Icons.java
SPEC = [
    ("FOLDER", "FolderFilled", "folder-fill"), ("FILE", None, "draft"), ("IMAGE", "Image", "image"), ("VIDEO", "Movie", "movie"),
    ("AUDIO", "MusicNote", "music_note"), ("APK", None, "apk_document"), ("DOC", "Description", "description"), ("HTML", None, "html"),
    ("ZIP", None, "folder_zip"), ("PDF", None, "picture_as_pdf"),
    ("USB", None, "usb"), ("TV", "Tv", "tv"), ("SEARCH", "Search", "search"), ("SORT", "SwapVert", "swap_vert"), ("NEWFOLDER", None, "create_new_folder"),
    ("BACK", "ArrowBack", "arrow_back"), ("SWAP", "SwapHoriz", "swap_horiz"), ("INSTALL", "InstallMobile", "install_mobile"), ("TUNE", "Palette", "palette"), ("INFO", "Info", "info"),
    ("HEART", "Favorite", "favorite"), ("SHIELD", "VerifiedUser", "verified_user"), ("CODE", "Code", "code"), ("GLOBE", "Public", "public"), ("CHECK", "Check", "check"),
    ("COPY", "ContentCopy", "content_copy"), ("CUT", None, "content_cut"), ("PASTE", None, "content_paste"), ("TRASH", "Delete", "delete"), ("EDIT", "Edit", "edit"),
    ("SHARE", "Share", "share"), ("WIFI", "Wifi", "wifi"), ("REFRESH", "Refresh", "refresh"), ("CLOSE", "Close", "close"), ("MORE", "MoreVert", "more_vert"),
    ("PLAY", "PlayArrow", "play_arrow-fill"), ("UP", "ArrowUpward", "arrow_upward"), ("HOME", "Home", "home"), ("SELECT", None, "checklist"), ("STOP", None, "stop-fill"),
    ("UPLOAD", "Upload", "upload"), ("CHEVRON", "ChevronRight", "chevron_right"), ("PAUSE", None, "pause-fill"), ("PREV", None, "skip_previous-fill"), ("NEXT", "SkipNext", "skip_next-fill"),
    ("WARN", "Warning", "warning"), ("CHECKED", "CheckCircleFilled", "check_circle-fill"), ("ERROR", "ErrorOutline", "error"), ("EYE", "Visibility", "visibility"), ("EYE_OFF", "VisibilityOff", "visibility_off"),
    ("STORAGE", None, "hard_drive"), ("FOLDER_OPEN", "FolderOpen", "folder_open"), ("CPU", "Memory", "memory"), ("PACKAGE", "Package2", "package_2"),
    ("GRID", "GridView", "grid_view"), ("LIST", None, "view_list"), ("GEAR", "Settings", "settings"),
    ("FOLDER_LINE", "Folder", "folder"), ("DOWNLOADS", "Download", "download"), ("PICTURES", None, "photo_library"), ("MOVIES", "Movie", "movie"),
    ("MUSIC", None, "album"), ("DOCUMENTS", "Description", "description"), ("INBOX", None, "inbox"), ("QR", "QrCode2", "qr_code_2"),
    ("LINK", "Link", "link"), ("DEVICES", None, "devices"), ("HISTORY", "History", "history"), ("STAR", "Star", "star"), ("ADD", "Add", "add"),
    ("SD", None, "sd_card"), ("WIFI_OFF", "WifiOff", "wifi_off"), ("POWER", None, "power_settings_new"), ("LOCK", "Lock", "lock"), ("DARK", "DarkMode", "dark_mode"),
    ("CONTRAST", "Contrast", "contrast"), ("AUDIOFILE", None, "audio_file"), ("VIDEOFILE", None, "video_file"), ("SPECIAL", None, "folder_special"),
    ("INSTALL_FILL", "InstallMobile", "install_mobile"), ("SYNC", None, "repeat"), ("UPLOAD_CLOUD", None, "cloud_upload"),
    ("DOWNLOAD_CLOUD", None, "cloud_download"), ("SELECT_ALL", None, "select_all"), ("MOVE", None, "drive_file_move"), ("APPS", "Apps", "apps"),
    ("OPEN_NEW", "OpenInNew", "open_in_new"), ("DONE_ALL", "DoneAll", "done_all"), ("SCHEDULE", "Schedule", "schedule"), ("BOLT", "Bolt", "bolt"),
    ("EXPAND", "ExpandMore", "keyboard_arrow_down"),
]

TOK = re.compile(r"([MmLlHhVvCcSsQqTtAaZz])|(-?(?:\d+\.?\d*|\.\d+)(?:[eE][-+]?\d+)?)")


def arc_to_cubics(x1, y1, rx, ry, phi, fa, fs, x2, y2):
    if rx == 0 or ry == 0:
        return [("L", x2, y2)]
    rx, ry = abs(rx), abs(ry)
    cp, sp = math.cos(math.radians(phi)), math.sin(math.radians(phi))
    dx, dy = (x1 - x2) / 2, (y1 - y2) / 2
    x1p, y1p = cp * dx + sp * dy, -sp * dx + cp * dy
    lam = x1p ** 2 / rx ** 2 + y1p ** 2 / ry ** 2
    if lam > 1:
        s = math.sqrt(lam); rx *= s; ry *= s
    num = rx ** 2 * ry ** 2 - rx ** 2 * y1p ** 2 - ry ** 2 * x1p ** 2
    den = rx ** 2 * y1p ** 2 + ry ** 2 * x1p ** 2
    co = math.sqrt(max(0, num / den)) * (-1 if fa == fs else 1)
    cxp, cyp = co * rx * y1p / ry, -co * ry * x1p / rx
    cx, cy = cp * cxp - sp * cyp + (x1 + x2) / 2, sp * cxp + cp * cyp + (y1 + y2) / 2

    def ang(ux, uy, vx, vy):
        a = math.atan2(ux * vy - uy * vx, ux * vx + uy * vy)
        return a
    t1 = ang(1, 0, (x1p - cxp) / rx, (y1p - cyp) / ry)
    dt = ang((x1p - cxp) / rx, (y1p - cyp) / ry, (-x1p - cxp) / rx, (-y1p - cyp) / ry)
    if not fs and dt > 0: dt -= 2 * math.pi
    if fs and dt < 0: dt += 2 * math.pi
    n = max(1, int(math.ceil(abs(dt) / (math.pi / 2) - 1e-9)))
    d = dt / n
    k = 4 / 3 * math.tan(d / 4)
    out = []
    for i in range(n):
        a1, a2 = t1 + i * d, t1 + (i + 1) * d
        def pt(a):
            return (cx + rx * math.cos(a) * cp - ry * math.sin(a) * sp, cy + rx * math.cos(a) * sp + ry * math.sin(a) * cp)
        def dv(a):
            return (-rx * math.sin(a) * cp - ry * math.cos(a) * sp, -rx * math.sin(a) * sp + ry * math.cos(a) * cp)
        p1, p2 = pt(a1), pt(a2); d1, d2 = dv(a1), dv(a2)
        out.append(("C", p1[0] + k * d1[0], p1[1] + k * d1[1], p2[0] - k * d2[0], p2[1] - k * d2[1], p2[0], p2[1]))
    return out


def parse_path(d):
    toks = [(m.group(1), m.group(2)) for m in TOK.finditer(d)]
    i = 0; cmd = None; x = y = sx = sy = 0.0; lastc = None; out = []; prev = None

    def num():
        nonlocal i
        v = float(toks[i][1]); i += 1; return v

    def flag():  # arc flags may be glued: "a8,8,0,0,1-8" or "0 01"
        nonlocal i
        t = toks[i][1]
        if len(t) > 1:   # flags are one digit, so "01.471" is flag 0, flag 1, then .471
            toks[i] = (None, t[1:]); return float(t[0])
        i += 1; return float(t)

    while i < len(toks):
        if toks[i][0]:
            cmd = toks[i][0]; i += 1
            if cmd in "Zz":
                out.append(("Z",)); x, y = sx, sy; prev = "Z"; continue
        rel = cmd.islower(); c = cmd.upper()
        ox, oy = (x, y) if rel else (0, 0)
        if c == "M":
            x, y = num() + ox, num() + oy; sx, sy = x, y; out.append(("M", x, y)); cmd = "l" if rel else "L"; prev = "M"
        elif c == "L":
            x, y = num() + ox, num() + oy; out.append(("L", x, y)); prev = "L"
        elif c == "H":
            x = num() + (x if rel else 0); out.append(("L", x, y)); prev = "L"
        elif c == "V":
            y = num() + (y if rel else 0); out.append(("L", x, y)); prev = "L"
        elif c == "C":
            a = [num() for _ in range(6)]
            p = (a[0] + ox, a[1] + oy, a[2] + ox, a[3] + oy, a[4] + ox, a[5] + oy)
            out.append(("C",) + p); lastc = (p[2], p[3]); x, y = p[4], p[5]; prev = "C"
        elif c == "S":
            a = [num() for _ in range(4)]
            c1 = (2 * x - lastc[0], 2 * y - lastc[1]) if prev == "C" else (x, y)
            p = c1 + (a[0] + ox, a[1] + oy, a[2] + ox, a[3] + oy)
            out.append(("C",) + p); lastc = (p[2], p[3]); x, y = p[4], p[5]; prev = "C"
        elif c == "Q":
            a = [num() for _ in range(4)]
            p = (a[0] + ox, a[1] + oy, a[2] + ox, a[3] + oy)
            out.append(("Q",) + p); lastc = (p[0], p[1]); x, y = p[2], p[3]; prev = "Q"
        elif c == "T":
            a = [num() for _ in range(2)]
            c1 = (2 * x - lastc[0], 2 * y - lastc[1]) if prev == "Q" else (x, y)
            p = c1 + (a[0] + ox, a[1] + oy)
            out.append(("Q",) + p); lastc = c1; x, y = p[2], p[3]; prev = "Q"
        elif c == "A":
            rx, ry, phi = num(), num(), num(); fa = flag(); fs = flag(); ex, ey = num() + ox, num() + oy
            out += arc_to_cubics(x, y, rx, ry, phi, int(fa), int(fs), ex, ey); x, y = ex, ey; prev = "A"
        else:
            raise ValueError(cmd)
    return out


def varint(n):
    z = (n << 1) ^ (n >> 63); b = bytearray()
    while True:
        c = z & 0x7F; z >>= 7
        if z: b.append(c | 0x80)
        else: b.append(c); return bytes(b)


OPN = {"M": 0, "L": 1, "Q": 2, "C": 3, "Z": 4}
Q = 16  # fixed point


def encode(ls):
    out = bytearray([len(ls)])
    for alpha, style, ops in ls:
        out += bytes([alpha, style]) + struct.pack(">H", len(ops)) + bytes(OPN[o[0]] for o in ops)
        px = py = 0
        for o in ops:
            v = o[1:]
            for j in range(0, len(v), 2):
                nx, ny = round(v[j] * Q), round(v[j + 1] * Q)
                out += varint(nx - px) + varint(ny - py); px, py = nx, ny
    return bytes(out)



def orion_paths(checkout):
    """name -> path data for every 960 unit glyph in Orion's generated Symbols.kt."""
    src = open(os.path.join(checkout, "app/src/main/java/com/orion/store/ui/Symbols.kt"), encoding="utf-8").read()
    return dict(re.findall(r'val (\w+) get\(\) = s\("\w+", "([^"]+)"', src))


def layers(d):
    """Material Symbols live in a "0 -960 960 960" box; move them onto the 0..256 grid."""
    out = []
    for o in parse_path(d):
        if o[0] == "Z": out.append(o); continue
        v = o[1:]; pts = []
        for j in range(0, len(v), 2): pts += [v[j] * 256 / 960, (v[j + 1] + 960) * 256 / 960]
        out.append((o[0],) + tuple(pts))
    return [(255, 0, out)]


def main():
    orion = orion_paths(sys.argv[1]); npm = sys.argv[2]
    dst = sys.argv[3] if len(sys.argv) > 3 else os.path.join(os.path.dirname(__file__), "..", "assets", "icons.bin")
    blob = struct.pack(">H", len(SPEC)); n_orion = 0
    for name, sym, file in SPEC:
        if sym:
            d = orion[sym]; n_orion += 1
        else:
            d = ET.parse(os.path.join(npm, file + ".svg")).getroot()[0].get("d")
        blob += encode(layers(d))
    open(dst, "wb").write(blob)
    print("icons: %d (%d from Orion) bytes: %d -> %s" % (len(SPEC), n_orion, len(blob), dst))


if __name__ == "__main__":
    main()
