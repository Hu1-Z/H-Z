"""Small, hash-locked development overlay on the user's actual 2.1.3-ruslan.5 JAR."""
import hashlib
import pathlib
import struct
import sys
import zipfile

BASE_SHA = '963cfc118916f9a77bd3dba7b0eb4f883bcfe8a9135bc92859067e10daa60921'
CLASS = 'dev/fieldmed/client/BackRifleLayer.class'
# Exact constant-pool indexes verified against the supplied class with javap.
CHANGES = {83: (-.095, -.17), 84: (.095, .17), 89: (.175, .145),
           105: (-55., 90.), 106: (55., 90.)}

def patch(data):
    data = bytearray(data)
    assert data[:4] == b'\xca\xfe\xba\xbe'
    count, = struct.unpack_from('>H', data, 8)
    i, at, seen = 1, 10, set()
    sizes = {3: 4, 4: 4, 5: 8, 6: 8, 7: 2, 8: 2, 9: 4, 10: 4,
             11: 4, 12: 4, 15: 3, 16: 2, 17: 4, 18: 4, 19: 2, 20: 2}
    while i < count:
        tag = data[at]
        at += 1
        if i in CHANGES:
            old, new = CHANGES[i]
            assert tag == 4 and data[at:at+4] == struct.pack('>f', old), (i, tag)
            struct.pack_into('>f', data, at, new)
            seen.add(i)
        if tag == 1:
            length, = struct.unpack_from('>H', data, at)
            at += 2 + length
        else:
            at += sizes[tag]
        i += 2 if tag in (5, 6) else 1
    assert seen == set(CHANGES)
    return bytes(data)

def main(src, dst):
    assert src.resolve() != dst.resolve()
    assert hashlib.sha256(src.read_bytes()).hexdigest() == BASE_SHA, 'Unexpected source JAR'
    with zipfile.ZipFile(src) as z, zipfile.ZipFile(dst, 'w') as out:
        out.comment = z.comment
        for info in z.infolist():
            content = z.read(info.filename)
            out.writestr(info, patch(content) if info.filename == CLASS else content)
    with zipfile.ZipFile(src) as a, zipfile.ZipFile(dst) as b:
        assert a.namelist() == b.namelist()
        assert b.testzip() is None
        differences = [n for n in a.namelist() if a.read(n) != b.read(n)]
        assert differences == [CLASS], differences
        print(f'{len(a.namelist()) - 1} unchanged entries; one patched class: {CLASS}')

if __name__ == '__main__':
    main(*map(pathlib.Path, sys.argv[1:]))
