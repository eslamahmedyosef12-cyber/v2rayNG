import re

RES = '/workspace/android/goovpn-src/V2rayNG/app/src/main/res'


def setstr(path, name, value):
    txt = open(path, encoding='utf-8').read()
    pat = re.compile(r'(<string\s[^>]*name="%s"[^>]*>)(.*?)(</string>)' % re.escape(name), re.S)
    new, n = pat.subn(lambda m: m.group(1) + value + m.group(3), txt)
    open(path, 'w', encoding='utf-8').write(new)
    return n


PAIRS = [
    ('title_pref_vpn_dns', 'DNS (افتراضي: زي السيرفر)', 'DNS (default: same as the server)'),
    ('title_system_vpn_settings', 'قفل الشبكة (Kill switch)', 'Kill switch'),
    ('summary_system_vpn_settings',
     'يفتح إعدادات VPN في أندرويد: شغّل «VPN دائم» و«حظر الاتصالات بدون VPN» فيقفل النت خالص لو التونل وقع.',
     'Opens Android VPN settings: turn on always-on VPN and block connections without VPN so nothing leaks when the tunnel drops.'),
]
for key, ar, en in PAIRS:
    print(key, setstr(RES + '/values/strings.xml', key, ar), setstr(RES + '/values-en/strings.xml', key, en))
