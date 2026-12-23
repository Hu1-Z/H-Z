"""Inspect pinned runtime entry points before building."""
from pathlib import Path
import tempfile, subprocess, zipfile

mods = Path("../../modpack/mods")
def disassemble(jar, name, code=False):
    return subprocess.check_output(["javap", "-p", "-s", *(["-c"] if code else []), "-classpath", str(jar), name], text=True)
def require(jar, name, symbols, code=False):
    out = disassemble(jar, name, code)
    for symbol in symbols:
        if symbol not in out:
            raise RuntimeError(f"Missing target in {name}: {symbol}")
    print(f"Verified {name}: {len(symbols)} symbols")
    return out
with tempfile.TemporaryDirectory() as temp:
    wrapper = next(mods.glob("sodium-neoforge-*.jar"))
    with zipfile.ZipFile(wrapper) as jar:
        entries = [p for p in jar.namelist() if p.endswith("-mod.jar") and "sodium" in p]
        assert len(entries) == 1, entries
        nested = Path(temp, "sodium.jar")
        nested.write_bytes(jar.read(entries[0]))
    api = "net.caffeinemc.mods.sodium.api.config."
    for name in ["ConfigEntryPoint", "ConfigEntryPointForge", "StorageEventHandler", "structure.ConfigBuilder", "structure.EnumOptionBuilder"]:
        print(disassemble(nested, api+name))
rain = next(mods.glob("particlerain-*.jar"))
lw = next(mods.glob("LivingWind-*.jar"))
pw = next(mods.glob("primalwinter-*.jar"))
spawner = require(rain, "pigcart.particlerain.ParticleSpawner", ["particleAmount:I", "particleStormDensity:F", "particleDistance:I", "tickBlockFX("], True)
for target, expected in {
    "ConfigData$PerformanceOptions.particleAmount:I": 3,
    "ConfigData$PerformanceOptions.particleDistance:I": 3,
    "ConfigData$PerformanceOptions.particleStormDensity:F": 1,
    "ParticleData$ParticleStyle.spawn:(Lnet/minecraft/client/multiplayer/ClientLevel;DDDLpigcart/particlerain/config/ParticleData;)V": 3,
}.items():
    assert spawner.count(target) == expected, (target, spawner.count(target), expected)
require(rain, "pigcart.particlerain.config.ParticleData$SpawnPos", ["particleDistance:I", "renderDistance()"], True)
require(lw, "com.macatmovie.livingwind.client.WindLeafSpawner", ["reset()", "tick(net.minecraft.client.multiplayer.ClientLevel, net.minecraft.world.entity.player.Player)"])
require(lw, "com.macatmovie.livingwind.client.WindStreakSpawner", ["tick(net.minecraft.client.multiplayer.ClientLevel, net.minecraft.world.entity.player.Player)"])
require(lw, "com.macatmovie.livingwind.client.particle.WindLeafParticle", ["tick()"])
require(pw, "com.alcatrazescapee.primalwinter.client.SnowParticle$Provider", ["(Lnet/minecraft/core/particles/SimpleParticleType;Lnet/minecraft/client/multiplayer/ClientLevel;DDDDDD)Lnet/minecraft/client/particle/Particle;"])
