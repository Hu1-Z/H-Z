"""Resolve exact direct modpack compile dependencies, not all modpack JARs."""
import pathlib
import re
import subprocess
import zipfile
repo = pathlib.Path(subprocess.check_output(['git','rev-parse','--show-toplevel'],text=True).strip())
patterns = {
    'tacz': r'^tacz-neoforge-1\.21\.1-1\.2\.0-hotfix\.jar$',
    'fracturepoint': r'^fracturepoint-neoforge-1\.21\.1-4\.0\.0\.jar$',
    'packengine': r'^packengine-neoforge-1\.21\.1-1\.3\.0\.jar$',
    'customnpcs': r'^CustomNPCs-Unofficial-NeoForge-1\.21\.1\.20251230\.jar$',
    'curios': r'^curios-neoforge-9\.6\.1-1\.21\.1\.jar$',
    'lrtactical': r'(lrtactical|lesraisins|les_raisins|les-raisins|lrtactical)[^/]*\.jar$',
    'bloodoverlay': r'(better.?blood.?overlay|blood.?overlay)[^/]*\.jar$',
}
tracked = subprocess.check_output(['git','ls-files','modpack/mods'], cwd=repo,text=True).splitlines()
paths=[]
for label,pattern in patterns.items():
    matches = [p for p in tracked if re.search(pattern,pathlib.Path(p).name,re.I)]
    if not matches and label in ('lrtactical','bloodoverlay'):
        print(f'No filename match for {label}. Candidate JAR names in modpack:')
        print('\n'.join(p for p in tracked if any(x in p.lower() for x in ('tactical','blood','raisin'))))
    assert len(matches)==1, f'{label}: {matches}'
    paths.extend(matches)
subprocess.run(['git','lfs','pull','--include='+','.join(paths),'--exclude='],cwd=repo,check=True)
for path in paths:
    assert zipfile.is_zipfile(repo/path), f'Not a JAR: {path}'
pathlib.Path('dependencies.txt').write_text('\n'.join(str(repo/p) for p in paths)+'\n')
