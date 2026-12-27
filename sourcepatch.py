"""Applies the GOO VPN rebrand to the v2rayNG 2.3.15 source tree.

Run from anywhere:  python3 sourcepatch.py
Idempotent enough to re-run on a fresh checkout.
"""
import os
import re
from PIL import Image, ImageDraw, ImageFont

SRC = '/workspace/android/goovpn-src/V2rayNG'
RES = os.path.join(SRC, 'app/src/main/res')
JAVA = os.path.join(SRC, 'app/src/main/java/com/v2ray/ang')

BLOCK_RE = re.compile(
    r'<(?P<tag>string|plurals|string-array|integer-array|array)\s(?P<attrs>(?:[^>"]|"[^"]*")*)'
    r'(?:/>|>(?P<body>.*?)</(?P=tag)>)', re.S)


def parse(path):
    txt = open(path, encoding='utf-8').read()
    blocks = []
    for m in BLOCK_RE.finditer(txt):
        nm = re.search(r'name="([^"]+)"', m.group('attrs'))
        if nm:
            blocks.append((m.group('tag'), nm.group(1), m.group(0)))
    return blocks


def write(path, blocks):
    with open(path, 'w', encoding='utf-8') as f:
        f.write('<?xml version="1.0" encoding="utf-8"?>\n<resources>\n')
        f.write('\n'.join(b[2] for b in blocks))
        f.write('\n</resources>\n')


def setstr(path, name, value):
    txt = open(path, encoding='utf-8').read()
    pat = re.compile(r'(<string\s[^>]*name="%s"[^>]*>)(.*?)(</string>)' % re.escape(name), re.S)
    new, n = pat.subn(lambda m: m.group(1) + value + m.group(3), txt)
    open(path, 'w', encoding='utf-8').write(new)
    return n


# 1. Arabic becomes the default resource set, English moves to values-en
os.makedirs(RES + '/values-en', exist_ok=True)
for fn in ['strings.xml', 'arrays.xml', 'plurals.xml']:
    pd = RES + '/values/' + fn
    par = RES + '/values-ar/' + fn
    if not os.path.exists(pd):
        continue
    dflt = parse(pd)
    ar = parse(par) if os.path.exists(par) else []
    armap = {(t, n): b for t, n, b in ar}
    merged = []
    used = set()
    for t, n, b in dflt:
        k = (t, n)
        if k in armap:
            merged.append((t, n, armap[k]))
            used.add(k)
        else:
            merged.append((t, n, b))
    for t, n, b in ar:
        if (t, n) not in used:
            merged.append((t, n, b))
    if not os.path.exists(RES + '/values-en/' + fn):
        write(RES + '/values-en/' + fn, dflt)
    write(pd, merged)
    print('merged', fn, len(merged))

# 2. names and labels
LABELS = [
    ('app_name', 'GOO VPN', 'GOO VPN'),
    ('app_tile_name', 'GOO VPN', 'GOO VPN'),
    ('notification_channel_service', 'خدمة GOO VPN', 'GOO VPN service'),
    ('title_about', 'حول التطبيق (يوسف اسلام)', 'About (Yousef Eslam)'),
    ('title_logcat', 'السجل', 'Log'),
    ('title_vpn_settings', 'إعدادات الاتصال - MTU وغيره', 'Connection settings - MTU and more'),
    ('title_pref_vpn_mtu', 'MTU (الافتراضي 1500)', 'MTU (default 1500)'),
    ('title_source_code', 'تليجرام', 'Telegram'),
    ('title_pref_feedback', 'فيسبوك', 'Facebook'),
    ('title_tg_channel', 'واتساب', 'WhatsApp'),
]
for name, ar, en in LABELS:
    setstr(RES + '/values/strings.xml', name, ar)
    if os.path.exists(RES + '/values-ar/strings.xml'):
        setstr(RES + '/values-ar/strings.xml', name, ar)
    setstr(RES + '/values-en/strings.xml', name, en)
print('labels set')

# 3. strings for the new screen
GOO_STRINGS = [
    ('goo_state_idle', 'غير متصل', 'Not connected'),
    ('goo_state_connecting', 'بيتصل...', 'Connecting...'),
    ('goo_state_connected', 'متصل', 'Connected'),
    ('goo_state_failed', 'فشل الاتصال', 'Connection failed'),
    ('goo_empty_title', 'الصق كود السيرفر وابدأ', 'Paste a server code to start'),
    ('goo_empty_sub', 'من أي قناة أو من صاحب السيرفر', 'From any channel or from the server owner'),
    ('goo_add', 'إضافة كود', 'Add a code'),
    ('goo_your_codes', 'أكوادك', 'Your codes'),
    ('goo_retry', 'جرّب تاني', 'Try again'),
    ('goo_open_log', 'شوف السجل', 'Open the log'),
    ('goo_search_hint', 'دوّر على كود', 'Search codes'),
    ('goo_log', 'السجل', 'Log'),
    ('goo_settings', 'الإعدادات', 'Settings'),
    ('goo_menu_edit', 'تعديل', 'Edit'),
    ('goo_menu_set_active', 'تحديد كالسيرفر الحالي', 'Use as current server'),
    ('goo_menu_copy', 'نسخ الرابط', 'Copy the link'),
    ('goo_menu_share', 'مشاركة', 'Share'),
    ('goo_menu_delete', 'حذف', 'Delete'),
    ('goo_pick_fastest', 'اختار الأسرع', 'Pick the fastest'),
]
for key, ar, en in GOO_STRINGS:
    for path, val in ((RES + '/values/strings.xml', ar), (RES + '/values-en/strings.xml', en)):
        txt = open(path, encoding='utf-8').read()
        if 'name="%s"' % key in txt:
            setstr(path, key, val)
        else:
            txt = txt.replace('</resources>',
                              '    <string name="%s">%s</string>\n</resources>' % (key, val))
            open(path, 'w', encoding='utf-8').write(txt)
print('goo strings added')

# 4. links in AppConfig.kt
ac = JAVA + '/AppConfig.kt'
t = open(ac, encoding='utf-8').read()
t = t.replace('const val APP_URL = "$GITHUB_URL/2dust/v2rayNG"', 'const val APP_URL = "https://t.me/Gx_o5"')
t = t.replace('const val APP_ISSUES_URL = "$APP_URL/issues"',
              'const val APP_ISSUES_URL = "https://facebook.com/profile.php?id=61597513671526"')
t = t.replace('const val TG_CHANNEL_URL = "https://t.me/github_2dust"',
              'const val TG_CHANNEL_URL = "https://wa.me/201144864084"')
open(ac, 'w', encoding='utf-8').write(t)
print('AppConfig links patched')

# 5. dark by default
th = JAVA + '/ui/compose/Theme.kt'
t = open(th, encoding='utf-8').read()
n = t.count('PREF_UI_MODE_NIGHT, "0"')
t = t.replace('PREF_UI_MODE_NIGHT, "0"', 'PREF_UI_MODE_NIGHT, "2"')
open(th, 'w', encoding='utf-8').write(t)
print('theme default patched', n)

# 6. drawer: Settings | Log, About
dr = JAVA + '/ui/main/MainDrawer.kt'
t = open(dr, encoding='utf-8').read()
t = re.sub(r'internal val primaryDrawerItems = listOf\([^)]*\)',
           'internal val primaryDrawerItems = listOf(\n    MainDestination.Settings\n)', t, flags=re.S)
t = re.sub(r'internal val drawerItems = primaryDrawerItems \+ listOf\([^)]*\)',
           'internal val drawerItems = primaryDrawerItems + listOf(\n    MainDestination.Logcat,\n    MainDestination.About\n)', t, flags=re.S)
open(dr, 'w', encoding='utf-8').write(t)
print('drawer trimmed')

# 7. version
bg = SRC + '/app/build.gradle.kts'
t = open(bg, encoding='utf-8').read()
t = re.sub(r'versionCode = \d+', 'versionCode = 4000757', t)
t = re.sub(r'versionName = "[^"]*"', 'versionName = "2.4.1"', t)
open(bg, 'w', encoding='utf-8').write(t)
print('version -> 4000757 / 2.4.1')

# 8. icons
NAVY = (11, 18, 32, 255)
GOLD = (242, 193, 78, 255)
WHITE = (255, 255, 255, 255)
FONT = '/usr/share/fonts/truetype/dejavu/DejaVuSans-Bold.ttf'


def mark(size, scale=1.0):
    img = Image.new('RGBA', (size, size), (0, 0, 0, 0))
    d = ImageDraw.Draw(img)
    S = size * scale
    cx = cy = size / 2
    r = S * 0.40
    w = max(2, int(S * 0.07))
    d.ellipse([cx - r, cy - r, cx + r, cy + r], outline=GOLD, width=w)
    f = ImageFont.truetype(FONT, int(S * 0.50))
    tb = d.textbbox((0, 0), 'G', font=f)
    d.text((cx - (tb[2] - tb[0]) / 2 - tb[0], cy - (tb[3] - tb[1]) / 2 - tb[1]), 'G', font=f, fill=WHITE)
    return img


DENS = {'mdpi': (48, 108), 'hdpi': (72, 162), 'xhdpi': (96, 216), 'xxhdpi': (144, 324), 'xxxhdpi': (192, 432)}
for dens, (lz, fz) in DENS.items():
    d = RES + '/mipmap-' + dens
    if not os.path.isdir(d):
        continue
    im = Image.new('RGBA', (lz, lz), NAVY)
    im.alpha_composite(mark(lz, 0.86))
    im.save(d + '/ic_launcher.png')
    rnd = Image.new('RGBA', (lz, lz), NAVY)
    rnd.alpha_composite(mark(lz, 0.86))
    mask = Image.new('L', (lz, lz), 0)
    ImageDraw.Draw(mask).ellipse([0, 0, lz - 1, lz - 1], fill=255)
    rnd.putalpha(mask)
    rnd.save(d + '/ic_launcher_round.png')
    fg = Image.new('RGBA', (fz, fz), (0, 0, 0, 0))
    fg.alpha_composite(mark(fz, 0.62))
    fg.save(d + '/ic_launcher_foreground.png')
print('icons written')
