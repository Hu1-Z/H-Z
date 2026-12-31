"""Validate the exact user-provided HZSurvival binary without executing its code."""
import hashlib
import json
import subprocess
import sys
import tomllib
import zipfile
from pathlib import Path

JAR_SHA256 = "963cfc118916f9a77bd3dba7b0eb4f883bcfe8a9135bc92859067e10daa60921"
VERSION = "2.1.3-ruslan.5"
jar = Path(sys.argv[1])
assert hashlib.sha256(jar.read_bytes()).hexdigest() == JAR_SHA256, "HZSurvival binary hash differs"
with zipfile.ZipFile(jar) as z:
    names = z.namelist()
    assert len(set(names)) == len(names), "duplicate JAR entries"
    assert z.testzip() is None, "corrupt JAR entry"
    meta = tomllib.loads(z.read("META-INF/neoforge.mods.toml").decode())
    mod = next(m for m in meta["mods"] if m["modId"] == "fieldmed")
    assert mod["version"] == VERSION, "incorrect HZSurvival version"
    deps = {d["modId"]: d for d in meta["dependencies"]["fieldmed"]}
    assert deps["minecraft"]["versionRange"] == "[1.21.1]"
    assert deps["neoforge"]["versionRange"] == "[21.1.265,21.2)"
    for config in meta["mixins"]:
        mix = json.loads(z.read(config["config"]))
        for kind in ("mixins", "client", "server"):
            for name in mix.get(kind, []):
                assert mix["package"].replace(".", "/") + "/" + name.replace(".", "/") + ".class" in names, name

# The consumers rely on these public methods; the blood-only reflection targets
# and Night Threat / temperature targets are verified separately in their jobs.
for cls, signatures in {
    "Kit": ["public static boolean active(net.minecraft.world.entity.player.Player);"],
    "Pockets": [
        "public static final boolean FP;",
        "public static int group(net.minecraft.world.item.ItemStack);",
        "public static net.minecraft.core.NonNullList<net.minecraft.world.item.ItemStack> contents(net.minecraft.world.item.ItemStack);",
        "public static void collect(net.minecraft.server.level.ServerPlayer, net.minecraft.world.item.ItemStack);",
    ],
    "Stamina": [
        "public static double current(net.minecraft.server.level.ServerPlayer);",
        "public static double balance(net.minecraft.server.level.ServerPlayer);",
        "public static double spend(net.minecraft.server.level.ServerPlayer, double, boolean);",
        "public static double resist(net.minecraft.server.level.ServerPlayer);",
        "public static void greyHit(net.minecraft.server.level.ServerPlayer);",
        "public static void invalidate(net.minecraft.server.level.ServerPlayer);",
    ],
}.items():
    listing = subprocess.check_output(["javap", "-p", "-s", "-classpath", str(jar), "dev.fieldmed." + cls], text=True)
    for signature in signatures:
        assert signature in listing, f"Missing API in {cls}: {signature}"
print(f"Verified exact HZSurvival {VERSION} binary, ZIP integrity, Mixin resources and public integration APIs.")
