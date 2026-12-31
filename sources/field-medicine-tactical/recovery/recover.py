"""Reconstruct source and resources; no executable input is copied into source output."""
import hashlib
import pathlib
import sys
import zipfile

jar, generated, destination = map(pathlib.Path, sys.argv[1:])
assert hashlib.sha256(jar.read_bytes()).hexdigest() == '963cfc118916f9a77bd3dba7b0eb4f883bcfe8a9135bc92859067e10daa60921'
src = destination / 'src/main/java'
res = destination / 'src/main/resources'
def safe_write(root, name, data):
    p = root / name
    assert p.resolve().is_relative_to(root.resolve()), name
    p.parent.mkdir(parents=True, exist_ok=True)
    p.write_bytes(data)
with zipfile.ZipFile(jar) as input_jar:
    expect = {n.rsplit('.',1)[0]+'.java' for n in input_jar.namelist()
              if n.startswith('dev/fieldmed/') and n.endswith('.class') and '$' not in n}
    sources = {}
    for p in generated.rglob('*.java'):
        path = p.as_posix()
        if 'dev/fieldmed/' in path:
            sources[path[path.index('dev/fieldmed/'):]] = p.read_bytes()
    for p in generated.rglob('*.jar'):
        with zipfile.ZipFile(p) as output_jar:
            for n in output_jar.namelist():
                if n.startswith('dev/fieldmed/') and n.endswith('.java'):
                    sources[n] = output_jar.read(n)
    missing = expect - sources.keys()
    assert not missing, f'Missing {len(missing)} source roots: {sorted(missing)}'
    for name in sorted(sources):
        safe_write(src, name, sources[name])
    resources = 0
    for name in input_jar.namelist():
        if not name.endswith(('/', '.class')) and name != 'META-INF/MANIFEST.MF':
            safe_write(res, name, input_jar.read(name))
            resources += 1
    print(f'Recovered {len(sources)} Java source files (expected {len(expect)}); extracted {resources} resources verbatim.')
