"""Verify recovered source coverage and materialize resource files only from original binary."""
import hashlib
import pathlib
import sys
import zipfile

jar = pathlib.Path(sys.argv[1])
root = pathlib.Path(sys.argv[2])
assert hashlib.sha256(jar.read_bytes()).hexdigest() == '963cfc118916f9a77bd3dba7b0eb4f883bcfe8a9135bc92859067e10daa60921'
src=root/'src/main/java'
res=root/'src/main/resources'
with zipfile.ZipFile(jar) as z:
    expected={n.removesuffix('.class')+'.java' for n in z.namelist()
              if n.startswith('dev/fieldmed/') and n.endswith('.class') and '$' not in n}
    actual={p.relative_to(src).as_posix() for p in src.rglob('*.java')}
    additions={"dev/fieldmed/mixin/CarMedkitIndexMixin.java","dev/fieldmed/mixin/ConcussionImmunityMixin.java",
               "dev/fieldmed/HZCreativeTab.java","dev/fieldmed/ClothPocketCapacity.java","dev/fieldmed/PocketAttachments.java","dev/fieldmed/mixin/TaczRefitPacketMixin.java",
               "dev/fieldmed/mixin/TaczRefitScreenMixin.java","dev/fieldmed/mixin/TaczRefitSlotMixin.java"}
    assert expected|additions==actual, (sorted(expected-actual),sorted(actual-expected))
    assert not list(src.rglob('*.class')), 'Precompiled classes in source directory'
    count=0
    for name in z.namelist():
        if name.endswith(('/', '.class')) or name=='META-INF/MANIFEST.MF':
            continue
        p=res/name
        assert p.resolve().is_relative_to(res.resolve())
        p.parent.mkdir(parents=True,exist_ok=True)
        p.write_bytes(z.read(name))
        count+=1
    import json
    mix=res/'fieldmed.mixins.json'
    config=json.loads(mix.read_text())
    config['mixins'].append('CarMedkitIndexMixin')
    config['client'].append('ConcussionImmunityMixin')
    config['mixins'].append('TaczRefitPacketMixin')
    config['client'].extend(['TaczRefitScreenMixin','TaczRefitSlotMixin'])
    mix.write_text(json.dumps(config,indent=2)+'\n')
    print(f'Validated {len(expected)} Java source roots; copied {count} resource files, no class files.')

