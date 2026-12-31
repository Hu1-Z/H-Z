"""Basic structural guarantee: full source recompilation, no lost original resources."""
import sys
import zipfile
from pathlib import Path
with zipfile.ZipFile(sys.argv[1]) as old, zipfile.ZipFile(sys.argv[2]) as new:
    a=set(old.namelist()); b=set(new.namelist())
    classes=lambda s:{n for n in s if n.startswith('dev/fieldmed/') and n.endswith('.class') and '$' not in n}
    assert classes(a) == classes(b), (sorted(classes(a)-classes(b)),sorted(classes(b)-classes(a)))
    resources={n for n in a if not n.endswith(('/','.class')) and n!='META-INF/MANIFEST.MF'}
    assert all(n in b and old.read(n)==new.read(n) for n in resources)
    assert new.testzip() is None
    print('All',len(classes(a)),'top-level Java class paths and',len(resources),'resource entries match the baseline.')
