import json, sys, zipfile
with zipfile.ZipFile(sys.argv[1]) as z:
    files=set(z.namelist())
    assert "META-INF/neoforge.mods.toml" in files
    mixins=json.loads(z.read("hzbloodcompat.mixins.json"))
    for name in mixins["client"]:
        assert mixins["package"].replace(".","/")+"/"+name+".class" in files
    for f in ["BloodCompat","SnowSurface","BleedSync","FieldBleed","BleedPolicy"]:
        assert f"dev/hz/blood/{f}.class" in files
    assert not any(p.startswith(("tailorworks/","dev/fieldmed/","assets/betterbloodoverlay")) for p in files)
    assert 'version="0.1.0"' in z.read("META-INF/neoforge.mods.toml").decode()
print("Original standalone add-on only; all expected client Mixins packaged.")
