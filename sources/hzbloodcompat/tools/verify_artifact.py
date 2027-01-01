import json, sys, zipfile
with zipfile.ZipFile(sys.argv[1]) as z:
    files=set(z.namelist())
    assert "META-INF/neoforge.mods.toml" in files
    mixins=json.loads(z.read("hzbloodcompat.mixins.json"))
    for name in mixins["client"]+mixins["mixins"]:
        assert mixins["package"].replace(".","/")+"/"+name+".class" in files
    for f in ["BloodCompat","SnowSurface","BleedSync","FieldBleed","BleedPolicy","DropletBudget","FlightLaunch","TrailPath","TrailPixels","TrailStore","TrailSurface","TrailNetwork","TrailServer","TrailClient"]:
        assert f"dev/hz/blood/{f}.class" in files
    assert z.read("assets/hzbloodcompat/textures/trail/streak.png").startswith(b"\x89PNG\r\n\x1a\n")
    assert not any(p.startswith(("tailorworks/","dev/fieldmed/","assets/betterbloodoverlay")) for p in files)
    meta = z.read("META-INF/neoforge.mods.toml").decode()
    assert 'version="0.2.1"' in meta
    assert 'versionRange="[2.1.3-ruslan.5]"' in meta
print("Original standalone add-on only; all expected common and client Mixins packaged.")



