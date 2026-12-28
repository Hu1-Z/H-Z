"""Build the patched JAR without recompiling unrelated decompiled classes."""
import hashlib
import io
import json
from PIL import Image
from skeleton import patch_skeleton
from pathlib import Path
import struct
import sys
import tempfile
import zipfile
from icons import build as build_icons

PIN="f47bf8efe6c9d3e6930ebad079570201de424cf29da661bafdcaa033e1435eac"
VERSION="2.1.2"

def protocol10(data):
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
    value=b"10-tactical"
    return data[:a]+b"\x01"+struct.pack(">H",len(value))+value+data[b:]

def patch_resources(source,assets):
    # Keep old registry IDs and old mixins. Stamina uses its own owner-only payload.
    with zipfile.ZipFile(source) as jar:
        config=json.loads(jar.read("fieldmed.mixins.json"))
        for name in ("TaczPocketAmmoMixin","TaczInventoryFeedMixin","KitTargetMixin","PackArmorBalanceMixin","GreyHitMixin","BackpackCuriosMixin","LoadChangeMixin","StaminaSprintMixin","NoNewRemainsMixin","GearDelayMixin","ExternalPocketMenuMixin","ExternalRecipeBookMixin","GearStorageCommitMixin","PlateSnapshotMixin","ExternalSlotPositionMixin","SnowItemCollisionMixin"):
            if name not in config["mixins"]:config["mixins"].append(name)
        for name in ("LegacyChestAudioMixin","TacticalHudMixin","ExternalRecipeScreenMixin"):
            if name not in config["client"]:config["client"].append(name)
        (assets/"fieldmed.mixins.json").write_text(json.dumps(config,indent=2)+"\n",encoding="utf-8")
        # Original audio remains intact except the intentionally replaced client cue.
        audio_name="assets/fieldmed/sounds.json"
        sounds=json.loads(jar.read(audio_name)) if audio_name in jar.namelist() else {}
        names=("head_ring","chest_strain","chest_critical","stamina_breath","exhaustion","heartbeat","limb_pain")
        for event in names:
            sounds["survival."+event]={"sounds":["fieldmed:survival/"+event]}
        (assets/audio_name).parent.mkdir(parents=True,exist_ok=True)
        (assets/audio_name).write_text(json.dumps(sounds,indent=2)+"\n",encoding="utf-8")
        import shutil
        audio_dir=assets/"assets/fieldmed/sounds/survival"
        audio_dir.mkdir(parents=True,exist_ok=True)
        for name in names:
            path=Path(__file__).with_name("sfx")/(name+".ogg")
            if path.read_bytes()[:4]!=b"OggS":raise ValueError("invalid audio "+name)
            shutil.copyfile(path,audio_dir/path.name)
        name="assets/fieldmed/textures/gui/skeleton_regions.png"
        atlas=Image.open(io.BytesIO(jar.read(name))).convert("RGBA")
        atlas=patch_skeleton(atlas)
        path=assets/name;path.parent.mkdir(parents=True,exist_ok=True);atlas.save(path)

def main():
    source,classes,target=map(Path,sys.argv[1:4])
    if hashlib.sha256(source.read_bytes()).hexdigest()!=PIN:
        raise SystemExit("Field Medicine base SHA-256 mismatch; refusing to patch another build")
    compiled={p.relative_to(classes).as_posix():p for p in classes.rglob("*.class")}
    required={"dev/fieldmed/PocketAmmo.class","dev/fieldmed/PickupTarget.class","dev/fieldmed/mixin/TaczPocketAmmoMixin.class","dev/fieldmed/mixin/TaczInventoryFeedMixin.class","dev/fieldmed/mixin/KitTargetMixin.class","dev/fieldmed/mixin/PackArmorBalanceMixin.class","dev/fieldmed/mixin/GreyHitMixin.class","dev/fieldmed/mixin/LegacyChestAudioMixin.class","dev/fieldmed/client/InjuryAudio.class","dev/fieldmed/GunLoad.class","dev/fieldmed/BackpackSlotPolicy.class","dev/fieldmed/mixin/BackpackCuriosMixin.class","dev/fieldmed/StaminaCadence.class","dev/fieldmed/Stamina.class","dev/fieldmed/StaminaSync.class","dev/fieldmed/client/LoadTooltip.class","dev/fieldmed/mixin/StaminaSprintMixin.class","dev/fieldmed/KitMenu.class","dev/fieldmed/client/KitScreen.class","dev/fieldmed/client/HealthScreen.class",
              "dev/fieldmed/client/KitClient.class","dev/fieldmed/client/HealthHud.class","dev/fieldmed/client/VitalGauges.class",
              "dev/fieldmed/client/GunPreview.class","dev/fieldmed/KitEquipmentRouting.class",
              "dev/fieldmed/HudSync.class","dev/fieldmed/client/HealthRatio.class",
              "dev/fieldmed/client/BloodVision.class","dev/fieldmed/GearOpenDelay.class",
              "dev/fieldmed/mixin/GearDelayMixin.class","dev/fieldmed/mixin/NoNewRemainsMixin.class",
              "dev/fieldmed/mixin/FlatDropMixin.class","dev/fieldmed/client/TacticalExternalScreens.class",
              "dev/fieldmed/mixin/TacticalHudMixin.class","dev/fieldmed/client/TacticalHudPass.class",
              "dev/fieldmed/client/HudPlacement.class","dev/fieldmed/ExternalPockets.class",
              "dev/fieldmed/ExternalPocketLayout.class","dev/fieldmed/ExternalPocketAccess.class",
              "dev/fieldmed/mixin/ExternalPocketMenuMixin.class","dev/fieldmed/mixin/ExternalRecipeBookMixin.class",
              "dev/fieldmed/mixin/ExternalRecipeScreenMixin.class","dev/fieldmed/mixin/GearStorageCommitMixin.class",
              "dev/fieldmed/mixin/PlateSnapshotMixin.class","dev/fieldmed/PlateStatus.class","dev/fieldmed/PlateValues.class",
              "dev/fieldmed/mixin/ExternalSlotPositionMixin.class","dev/fieldmed/mixin/SnowItemCollisionMixin.class",
              "dev/fieldmed/SnowItemSurface.class","dev/fieldmed/SnowLayerHeight.class"}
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
                    text=text.replace('displayName="Field Medicine"', 'displayName="HZSurvival"').replace("Localized health, blood loss and tactical medical treatment.", "Localized medicine, temperature, stamina and equipment load.")
                    data=text.replace('version="1.8.0"','version="'+VERSION+'"').encode("utf-8")
                elif name=="dev/fieldmed/HealthNetwork.class":data=protocol10(data)
                new.writestr(info,data)
            for name,p in sorted(compiled.items()):new.write(p,name)
            for name,p in sorted(generated.items()):new.write(p,name)
    with zipfile.ZipFile(source) as old,zipfile.ZipFile(target) as jar:
        assert jar.testzip() is None
        assert b'displayName="HZSurvival"' in jar.read("META-INF/neoforge.mods.toml")
        assert required<=set(jar.namelist())
        assert all("assets/fieldmed/textures/gui/tactical/"+n+".png" in jar.namelist() for n in ("stamina","load","body_outline","body_head","body_chest","body_left_arm","body_right_arm","body_left_leg","body_right_leg"))
        audio=json.loads(jar.read("assets/fieldmed/sounds.json"))
        for key in ("head_ring","chest_strain","chest_critical","limb_pain","stamina_breath","exhaustion","heartbeat"):
            for file in audio["survival."+key]["sounds"]:
                assert jar.read("assets/"+file.replace(":", "/sounds/")+".ogg")[:4]==b"OggS"
        assert len(jar.namelist())==len(set(jar.namelist()))
        assert b'version="2.1.2"' in jar.read("META-INF/neoforge.mods.toml")
        assert b"10-tactical" in jar.read("dev/fieldmed/HealthNetwork.class")
        cfg=json.loads(jar.read("fieldmed.mixins.json"))
        assert {"LegacyChestAudioMixin","TacticalHudMixin","ExternalRecipeScreenMixin"}<=set(cfg["client"])
        assert {"TaczPocketAmmoMixin","TaczInventoryFeedMixin","KitTargetMixin","PackArmorBalanceMixin","GreyHitMixin","BackpackCuriosMixin","LoadChangeMixin","StaminaSprintMixin","ExternalPocketMenuMixin","ExternalRecipeBookMixin","GearStorageCommitMixin","PlateSnapshotMixin","ExternalSlotPositionMixin","SnowItemCollisionMixin"}<=set(cfg["mixins"])
        for name in old.namelist():
            if name in generated or name in ("META-INF/neoforge.mods.toml","dev/fieldmed/HealthNetwork.class"):continue
            if name.endswith(".class") and name[:-6].split("$",1)[0] in roots:continue
            assert old.read(name)==jar.read(name),name
    print(target.name,hashlib.sha256(target.read_bytes()).hexdigest(),target.stat().st_size,"bytes")

if __name__=="__main__":main()



