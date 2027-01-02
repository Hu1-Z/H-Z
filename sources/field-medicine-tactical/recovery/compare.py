"""Basic structural guarantee: full source recompilation, no lost original resources."""
import sys
import zipfile
from pathlib import Path
with zipfile.ZipFile(sys.argv[1]) as old, zipfile.ZipFile(sys.argv[2]) as new:
    a=set(old.namelist()); b=set(new.namelist())
    classes=lambda s:{n for n in s if n.startswith('dev/fieldmed/') and n.endswith('.class') and '$' not in n}
    assert classes(a)|{"dev/fieldmed/mixin/CarMedkitIndexMixin.class","dev/fieldmed/mixin/ConcussionImmunityMixin.class",
        "dev/fieldmed/HZCreativeTab.class","dev/fieldmed/ClothPocketCapacity.class","dev/fieldmed/PocketAttachments.class","dev/fieldmed/mixin/TaczRefitPacketMixin.class",
        "dev/fieldmed/mixin/TaczRefitScreenMixin.class","dev/fieldmed/mixin/TaczRefitSlotMixin.class"} == classes(b), (sorted(classes(a)-classes(b)),sorted(classes(b)-classes(a)))
    resources={n for n in a if not n.endswith(('/','.class')) and n!='META-INF/MANIFEST.MF'}
    import json
    mix='fieldmed.mixins.json'
    expected=json.loads(old.read(mix)); expected['mixins'].append('CarMedkitIndexMixin'); expected['client'].append('ConcussionImmunityMixin')
    expected['mixins'].append('TaczRefitPacketMixin'); expected['client'].extend(['TaczRefitScreenMixin','TaczRefitSlotMixin'])
    assert json.loads(new.read(mix))==expected
    assert all(n in b and old.read(n)==new.read(n) for n in resources-{mix})
    assert new.testzip() is None
    print('All',len(classes(a)),'top-level Java class paths and',len(resources),'resource entries match the baseline.')

