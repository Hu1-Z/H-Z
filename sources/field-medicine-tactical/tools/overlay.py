"""Build the patched JAR without recompiling unrelated decompiled classes."""
import hashlib
import io
import json
from PIL import Image, ImageStat
from pathlib import Path
import struct
import sys
import tempfile
import zipfile
from icons import build as build_icons

PIN="f47bf8efe6c9d3e6930ebad079570201de424cf29da661bafdcaa033e1435eac"
VERSION="1.9.0-alpha.8"

def protocol9(data):
    # The pinned HealthNetwork.class uses registrar("8"). Only replace the
    # unique CONSTANT_String payload, leaving code, indices and handlers intact.
    if data[:4]!=bytes.fromhex("cafebabe"):raise ValueError("not a class")
    count=struct.unpack_from(">H",data,8)[0]
    p=10;i=1;utf={};strings=[]
    while i<count:
        start=p;tag=data[p];p+=1
        if tag==1:
            size=struct.unpack_from(">H",data,p)[0];p+=2
            utf[i]=(start,p+size,data[p:p+size]);p+=size
        elif tag in (3,4):p+=4
        elif tag in (5,6):p+=8;i+=1
        elif tag in (7,8,16,19,20):
            if tag==8:strings.append(struct.unpack_from(">H",data,p)[0])
            p+=2
        elif tag in (9,10,11,12,17,18):p+=4
        elif tag==15:p+=3
        else:raise ValueError("unknown constant tag "+str(tag))
        i+=1
    matches={index for index in strings if utf[index][2]==b"8"}
    if len(matches)!=1:raise ValueError("expected exact one old network protocol constant")
    index=matches.pop();a,b,_=utf[index]
    value=b"9-tactical"
    return data[:a]+b"\x01"+struct.pack(">H",len(value))+value+data[b:]

def patch_resources(source,assets):
    # Keep old registry IDs and old mixins. The new server hooks have no new packets.
    with zipfile.ZipFile(source) as jar:
        config=json.loads(jar.read("fieldmed.mixins.json"))
        for name in ("NoNewRemainsMixin","GearDelayMixin"):
            if name not in config["mixins"]:config["mixins"].append(name)
        (assets/"fieldmed.mixins.json").write_text(json.dumps(config,indent=2)+"\n",encoding="utf-8")
        name="assets/fieldmed/textures/gui/skeleton_regions.png"
        atlas=Image.open(io.BytesIO(jar.read(name))).convert("RGBA")
        if atlas.size!=(216,314*9):raise ValueError("unexpected skeleton atlas size")
        # Simplify the distal hand/foot interiors, preserving the original silhouettes
        # and all body region alpha / independent damage coloring.
        for region in (2,3,4,5):
            y=region*314
            layer=atlas.crop((0,y,216,y+314))
            bounds=layer.getchannel("A").getbbox()
            if not bounds:continue
            x0,y0,x1,y1=bounds
            cut=y1-max(6,round((y1-y0)*.20))
            area=layer.crop((x0,cut,x1,y1))
            alpha=area.getchannel("A")
            if not alpha.getbbox():continue
            mean=ImageStat.Stat(area.convert("RGB"),mask=alpha).mean
            rgb=tuple(round(v) for v in mean)
            solid=Image.new("RGBA",area.size,(*rgb,255));solid.putalpha(alpha)
            # Feather only the seam above the wrist/ankle; leave outer shape intact.
            blend=Image.new("L",area.size)
            px=blend.load()
            for row in range(area.height):
                strength=min(255,round(255*row/max(1,min(5,area.height-1))))
                for col in range(area.width):px[col,row]=strength
            layer.paste(Image.composite(solid,area,blend),(x0,cut))
            atlas.paste(layer,(0,y))
        path=assets/name;path.parent.mkdir(parents=True,exist_ok=True);atlas.save(path)

def main():
    source,classes,target=map(Path,sys.argv[1:4])
    if hashlib.sha256(source.read_bytes()).hexdigest()!=PIN:
        raise SystemExit("Field Medicine base SHA-256 mismatch; refusing to patch another build")
    compiled={p.relative_to(classes).as_posix():p for p in classes.rglob("*.class")}
    required={"dev/fieldmed/KitMenu.class","dev/fieldmed/client/KitScreen.class","dev/fieldmed/client/HealthScreen.class",
              "dev/fieldmed/client/KitClient.class","dev/fieldmed/client/HealthHud.class","dev/fieldmed/client/VitalGauges.class",
              "dev/fieldmed/client/GunPreview.class","dev/fieldmed/KitEquipmentRouting.class",
              "dev/fieldmed/HudSync.class","dev/fieldmed/client/HealthRatio.class",
              "dev/fieldmed/client/BloodVision.class","dev/fieldmed/GearOpenDelay.class",
              "dev/fieldmed/mixin/GearDelayMixin.class","dev/fieldmed/mixin/NoNewRemainsMixin.class",
              "dev/fieldmed/mixin/FlatDropMixin.class","dev/fieldmed/client/TacticalExternalScreens.class"}
    if not required<=compiled.keys():raise SystemExit("required compiled replacement classes are missing")
    roots={p[:-6].split("$",1)[0] for p in compiled}
    target.parent.mkdir(parents=True,exist_ok=True)
    with tempfile.TemporaryDirectory() as td:
        assets=Path(td);build_icons(assets);patch_resources(source,assets)
        generated={p.relative_to(assets).as_posix():p for p in assets.rglob("*") if p.is_file()}
        with zipfile.ZipFile(source) as old,zipfile.ZipFile(target,"w",compression=zipfile.ZIP_DEFLATED) as new:
            if len(old.namelist())!=len(set(old.namelist())):raise ValueError("duplicate base entries")
            if any(n.upper().startswith("META-INF/") and n.upper().endswith((".SF",".RSA",".DSA",".EC")) for n in old.namelist()):
                raise ValueError("signed base requires separate release process")
            for info in old.infolist():
                name=info.filename
                if name in generated or name.endswith(".class") and name[:-6].split("$",1)[0] in roots:continue
                data=old.read(info)
                if name=="META-INF/neoforge.mods.toml":
                    text=data.decode("utf-8")
                    if text.count('version="1.8.0"')!=1:raise ValueError("base version mismatch")
                    data=text.replace('version="1.8.0"','version="'+VERSION+'"').encode("utf-8")
                elif name=="dev/fieldmed/HealthNetwork.class":data=protocol9(data)
                new.writestr(info,data)
            for name,p in sorted(compiled.items()):new.write(p,name)
            for name,p in sorted(generated.items()):new.write(p,name)
    with zipfile.ZipFile(source) as old,zipfile.ZipFile(target) as jar:
        assert jar.testzip() is None
        assert required<=set(jar.namelist())
        assert len(jar.namelist())==len(set(jar.namelist()))
        assert b'version="1.9.0-alpha.8"' in jar.read("META-INF/neoforge.mods.toml")
        assert b"9-tactical" in jar.read("dev/fieldmed/HealthNetwork.class")
        for name in old.namelist():
            if name in generated or name in ("META-INF/neoforge.mods.toml","dev/fieldmed/HealthNetwork.class"):continue
            if name.endswith(".class") and name[:-6].split("$",1)[0] in roots:continue
            assert old.read(name)==jar.read(name),name
    print(target.name,hashlib.sha256(target.read_bytes()).hexdigest(),target.stat().st_size,"bytes")

if __name__=="__main__":main()
