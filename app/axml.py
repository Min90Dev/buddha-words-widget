# Binary AndroidManifest.xml, layouts and resources.arsc without aapt.
# (Same approach as Min's other offline APK builds.)
import struct, sys

ANDROID_NS = 'http://schemas.android.com/apk/res/android'
ATTR = {
    'theme': 0x01010000, 'label': 0x01010001, 'icon': 0x01010002, 'name': 0x01010003,
    'exported': 0x01010010, 'launchMode': 16842781, 'configChanges': 0x0101001f, 'description': 16842784,
    'resource': 16842789, 'minSdkVersion': 0x0101020c,
    'versionCode': 0x0101021b, 'versionName': 0x0101021c, 'targetSdkVersion': 16843376,
    'allowBackup': 0x01010280, 'hardwareAccelerated': 0x010102d3,
    'textSize': 16842901, 'textStyle': 16842903, 'textColor': 16842904, 'ellipsize': 16842923,
    'gravity': 16842927, 'layout_gravity': 16842931, 'orientation': 16842948, 'id': 16842960, 'background': 16842964,
    'padding': 16842965, 'paddingLeft': 16842966, 'paddingTop': 16842967, 'paddingRight': 16842968, 'paddingBottom': 16842969,
    'layout_width': 16842996, 'layout_height': 16842997, 'layout_margin': 16842998, 'layout_marginLeft': 16842999,
    'layout_marginTop': 16843000, 'layout_marginRight': 16843001, 'layout_marginBottom': 16843002,
    'minWidth': 16843071, 'minHeight': 16843072, 'text': 16843087, 'maxLines': 16843091, 'includeFontPadding': 16843103,
    'layout_weight': 16843137, 'shape': 16843162, 'color': 16843173, 'radius': 16843176,
    'lineSpacingMultiplier': 16843288, 'updatePeriodMillis': 16843344, 'initialLayout': 16843345,
    'previewImage': 16843482, 'resizeMode': 16843619, 'minResizeWidth': 16843669, 'minResizeHeight': 16843670,
    'fontFamily': 16843692,
    'initialKeyguardLayout': 16843714, 'widgetCategory': 16843716,
}
T_REF, T_STR, T_FLOAT, T_DEC, T_HEX, T_BOOL = 0x01, 0x03, 0x04, 0x10, 0x11, 0x12
T_DIM, T_COLOR = 0x05, 0x1c
def dp(n): return (T_DIM, (n << 8) | 1)
def sp(n): return (T_DIM, (n << 8) | 2)
def col(x): return (T_COLOR, x)
def flt(f): return (T_FLOAT, struct.unpack('<I', struct.pack('<f', f))[0])
MATCH, WRAP = (T_DEC, -1), (T_DEC, -2)
TRUE = (T_BOOL, 0xffffffff)

def pad4(b): return b + b'\0' * ((4 - len(b) % 4) % 4)

def strpool(strings, utf8=True):
    data, offs = b'', []
    for s in strings:
        offs.append(len(data))
        if utf8:
            e = s.encode('utf-8'); n = len(s)
            def ln(x): return bytes([x]) if x < 0x80 else bytes([0x80 | (x >> 8), x & 0xff])
            data += ln(n) + ln(len(e)) + e + b'\0'
        else:
            u = s.encode('utf-16-le'); n = len(u) // 2
            data += struct.pack('<H', n) + u + b'\0\0'
    data = pad4(data)
    hdr = 28
    start = hdr + 4 * len(strings)
    body = b''.join(struct.pack('<I', o) for o in offs) + data
    flags = 0x100 if utf8 else 0
    return struct.pack('<HHIIIIII', 0x0001, hdr, hdr + len(body), len(strings), 0, flags, start, 0) + body

class AXML:
    def build(self, tree):
        self.attr_names = []
        def walk(n):
            tag, attrs, kids = n
            for (ns, k, v) in attrs:
                if ns == 'android' and k not in self.attr_names: self.attr_names.append(k)
            for c in kids: walk(c)
        walk(tree)
        self.attr_names.sort(key=lambda k: ATTR[k])
        self.strings = list(self.attr_names)
        def s(x):
            if x not in self.strings: self.strings.append(x)
        for x in ['android', ANDROID_NS]: s(x)
        def walk2(n):
            tag, attrs, kids = n
            s(tag)
            for (ns, k, v) in attrs:
                s(k)
                if isinstance(v, str): s(v)
            for c in kids: walk2(c)
        walk2(tree)
        idx = {x: i for i, x in enumerate(self.strings)}
        nsi, uri = idx['android'], idx[ANDROID_NS]
        out = [struct.pack('<HHIIiII', 0x0100, 16, 24, 1, -1, nsi, uri)]
        line = [1]
        def node(n):
            tag, attrs, kids = n
            line[0] += 1
            enc = []
            def key(a): return ATTR[a[1]] if a[0] == 'android' else 0x7fffffff
            for (ns, k, v) in sorted(attrs, key=key):
                nsx = uri if ns == 'android' else 0xffffffff
                if isinstance(v, str): raw, typ, data = idx[v], T_STR, idx[v]
                else: typ, data = v; raw = 0xffffffff
                enc.append(struct.pack('<IIIHBBI', nsx, idx[k], raw, 8, 0, typ, data & 0xffffffff))
            id_index = 0
            for i, (ns, k, v) in enumerate(sorted(attrs, key=key)):
                if ns == 'android' and k == 'id': id_index = i + 1
            body = struct.pack('<IIHHHHHH', 0xffffffff, idx[tag], 20, 20, len(enc), id_index, 0, 0) + b''.join(enc)
            out.append(struct.pack('<HHIIi', 0x0102, 16, 16 + len(body), line[0], -1) + body)
            for c in kids: node(c)
            out.append(struct.pack('<HHIIiII', 0x0103, 16, 24, line[0], -1, 0xffffffff, idx[tag]))
        node(tree)
        out.append(struct.pack('<HHIIiII', 0x0101, 16, 24, 1, -1, nsi, uri))
        pool = strpool(self.strings, utf8=True)
        rmap = struct.pack('<HHI', 0x0180, 8, 8 + 4 * len(self.attr_names)) + b''.join(struct.pack('<I', ATTR[k]) for k in self.attr_names)
        body = pool + rmap + b''.join(out)
        return struct.pack('<HHI', 0x0003, 8, 8 + len(body)) + body

def arsc_multi(pkg, types):
    """types: [(typename, [(key, path or None)])]; path None = id entry. Type ids start at 1."""
    paths = [p for _, es in types for _, p in es if p]
    keys = [k for _, es in types for k, _ in es]
    gpool, tpool, kpool = strpool(paths, False), strpool([t for t, _ in types], False), strpool(keys, False)
    chunks = b''
    for ti, (tname, es) in enumerate(types, 1):
        n = len(es)
        chunks += struct.pack('<HHIBBHI', 0x0202, 16, 16 + 4 * n, ti, 0, 0, n) + b'\0' * (4 * n)
        config = struct.pack('<I', 64) + b'\0' * 60
        hsz = 20 + len(config)
        offs, ent = b'', b''
        for k, p in es:
            offs += struct.pack('<I', len(ent))
            val = struct.pack('<HBBI', 8, 0, T_STR, paths.index(p)) if p else struct.pack('<HBBI', 8, 0, T_BOOL, 0)
            ent += struct.pack('<HHI', 8, 0, keys.index(k)) + val
        start = hsz + len(offs)
        chunks += struct.pack('<HHIBBHII', 0x0201, hsz, start + len(ent), ti, 0, 0, n, start) + config + offs + ent
    name = pkg.encode('utf-16-le').ljust(256, b'\0')
    phdr = 288
    pbody = tpool + kpool + chunks
    package = struct.pack('<HHII', 0x0200, phdr, phdr + len(pbody), 0x7f) + name + struct.pack('<IIIII', phdr, len(types), phdr + len(tpool), len(keys), 0) + pbody
    body = gpool + package
    return struct.pack('<HHII', 0x0002, 12, 12 + len(body), 1) + body

# ---------------------------------------------------------------- this app
LANG = (sys.argv[2] if len(sys.argv) > 2 else 'ko')
PKG = 'net.maeum.buddha' if LANG == 'ko' else 'net.maeum.buddha.' + LANG
LABELS = {'ko': ('부처님 말씀', '오늘의 부처님 말씀'), 'en': ("Buddha's Words", 'Daily Buddha Words')}
APP_LABEL, WIDGET_LABEL = LABELS[LANG]
VERSION_CODE, VERSION_NAME = 3, '1.2'
TYPES = [
    ('drawable', [('widget_bg', 'res/drawable/widget_bg.xml'), ('btn_bg', 'res/drawable/btn_bg.xml')]),
    ('layout', [('widget', 'res/layout/widget.xml')]),
    ('mipmap', [('ic_launcher', 'res/mipmap/ic_launcher.png')]),
    ('xml', [('widget_info', 'res/xml/widget_info.xml')]),
    ('id', [('body', None), ('text', None), ('src', None), ('next', None)]),
]
RID = {}
for ti, (t, es) in enumerate(TYPES, 1):
    for ei, (k, _) in enumerate(es): RID[t + '/' + k] = 0x7f000000 | (ti << 16) | ei
def ref(n): return (T_REF, RID[n])
A = lambda k, v: ('android', k, v)

def manifest():
    return ('manifest', [A('versionCode', (T_DEC, VERSION_CODE)), A('versionName', VERSION_NAME), (None, 'package', PKG)], [
        ('uses-sdk', [A('minSdkVersion', (T_DEC, 24)), A('targetSdkVersion', (T_DEC, 34))], []),
        ('uses-permission', [A('name', 'android.permission.POST_NOTIFICATIONS')], []),
        ('uses-permission', [A('name', 'android.permission.RECEIVE_BOOT_COMPLETED')], []),
        ('application', [A('label', APP_LABEL), A('icon', ref('mipmap/ic_launcher')), A('allowBackup', TRUE),
                         A('theme', (T_REF, 0x0103012c)), A('hardwareAccelerated', TRUE)], [
            ('activity', [A('name', 'net.maeum.buddha.Main'), A('exported', TRUE), A('launchMode', (T_DEC, 1)),
                          A('configChanges', (T_HEX, 0x0fa0))], [
                ('intent-filter', [], [
                    ('action', [A('name', 'android.intent.action.MAIN')], []),
                    ('category', [A('name', 'android.intent.category.LAUNCHER')], []),
                ]),
            ]),
            ('receiver', [A('label', WIDGET_LABEL), A('name', 'net.maeum.buddha.Widget'), A('exported', TRUE)], [
                ('intent-filter', [], [
                    ('action', [A('name', 'android.appwidget.action.APPWIDGET_UPDATE')], []),
                    ('action', [A('name', 'android.intent.action.TIME_SET')], []),
                    ('action', [A('name', 'android.intent.action.TIMEZONE_CHANGED')], []),
                ]),
                ('meta-data', [A('name', 'android.appwidget.provider'), A('resource', ref('xml/widget_info'))], []),
            ]),
            ('receiver', [A('name', 'net.maeum.buddha.Daily'), A('exported', TRUE)], [
                ('intent-filter', [], [
                    ('action', [A('name', 'android.intent.action.BOOT_COMPLETED')], []),
                    ('action', [A('name', 'android.intent.action.MY_PACKAGE_REPLACED')], []),
                    ('action', [A('name', 'android.intent.action.TIME_SET')], []),
                    ('action', [A('name', 'android.intent.action.TIMEZONE_CHANGED')], []),
                ]),
            ]),
        ]),
    ])

def widget_info():
    return ('appwidget-provider', [A('minWidth', dp(250)), A('minHeight', dp(40)),
        A('updatePeriodMillis', (T_DEC, 3 * 3600 * 1000)), A('initialLayout', ref('layout/widget')),
        A('previewImage', ref('mipmap/ic_launcher')),
        A('resizeMode', (T_HEX, 3)), A('minResizeWidth', dp(180)), A('minResizeHeight', dp(40)),
        # home_screen | keyguard: also offered on the lock screen where the phone supports it
        A('widgetCategory', (T_HEX, 1 | 2)), A('initialKeyguardLayout', ref('layout/widget'))], [])

def shape(color, radius):
    return ('shape', [A('shape', (T_DEC, 0))], [
        ('solid', [A('color', col(color))], []),
        ('corners', [A('radius', dp(radius))], []),
    ])

def layout():
    return ('LinearLayout', [A('id', ref('id/body')), A('orientation', (T_DEC, 0)), A('gravity', (T_HEX, 0x10)),
            A('layout_width', MATCH), A('layout_height', MATCH), A('background', ref('drawable/widget_bg')),
            A('paddingLeft', dp(14)), A('paddingTop', dp(6)), A('paddingRight', dp(6)), A('paddingBottom', dp(6))], [
        ('LinearLayout', [A('orientation', (T_DEC, 1)), A('gravity', (T_HEX, 0x10)),
                          A('layout_width', dp(0)), A('layout_height', MATCH), A('layout_weight', flt(1.0))], [
            ('TextView', [A('id', ref('id/text')), A('layout_width', MATCH), A('layout_height', WRAP),
                          A('textColor', col(0xff3b3127)), A('textSize', sp(14)), A('maxLines', (T_DEC, 3)),
                          A('ellipsize', (T_DEC, 3)), A('lineSpacingMultiplier', flt(1.08)),
                          A('text', '…')], []),
            ('TextView', [A('id', ref('id/src')), A('layout_width', MATCH), A('layout_height', WRAP),
                          A('layout_marginTop', dp(2)), A('textColor', col(0xff9a7b55)), A('textSize', sp(10)),
                          A('maxLines', (T_DEC, 1)), A('ellipsize', (T_DEC, 3)), A('text', '')], []),
        ]),
        ('TextView', [A('id', ref('id/next')), A('layout_width', dp(34)), A('layout_height', dp(34)),
                      A('layout_marginLeft', dp(4)), A('gravity', (T_HEX, 0x11)), A('background', ref('drawable/btn_bg')),
                      A('textColor', col(0xff9a7b55)), A('textSize', sp(17)), A('text', '↻')], []),
    ])

if __name__ == '__main__':
    out = sys.argv[1]
    import os
    for d in ['res/drawable', 'res/layout', 'res/xml']: os.makedirs(out + '/' + d, exist_ok=True)
    w = lambda p, t: open(out + '/' + p, 'wb').write(AXML().build(t))
    w('AndroidManifest.xml', manifest())
    w('res/xml/widget_info.xml', widget_info())
    w('res/layout/widget.xml', layout())
    w('res/drawable/widget_bg.xml', shape(0xf2fffaf0, 18))
    w('res/drawable/btn_bg.xml', shape(0x1f9a7b55, 17))
    open(out + '/resources.arsc', 'wb').write(arsc_multi(PKG, TYPES))
    open(out + '/R.txt', 'w').write('\n'.join('%s=0x%08x' % kv for kv in RID.items()))
    print('written', RID)
