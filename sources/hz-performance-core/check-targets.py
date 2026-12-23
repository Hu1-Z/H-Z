"""Check actual pinned class files, including invocation owners and descriptors."""
from pathlib import Path
import subprocess
mods = Path("../../modpack/mods")
def check(jar, name, expected):
    target = next(mods.glob(jar+"*.jar"))
    dis = subprocess.check_output(["javap","-p","-c","-s","-classpath",str(target),name], text=True)
    for symbol, count in expected.items():
        found = dis.count(symbol)
        print(name, symbol, found, flush=True)
        if found < count:
            raise RuntimeError(f"Missing target: {symbol}, expected >= {count}, got {found}")
mc = "net.karto.mc2.mc2_interactivefoliage.gpu.GpuFoliageRenderer"
check("mc2_",mc,{"java/nio/ByteBuffer.put:(ILjava/nio/ByteBuffer;II)Ljava/nio/ByteBuffer;":2,
    "SodiumBridge.markActive:([Lnet/minecraft/client/renderer/texture/TextureAtlasSprite;)V":1,
    "weightScratch":1,"meshSection(":1})
check("mc2_",mc+"$SwayAnchor",{"curveAt:(FIZ)F":1,"weightAt(float)":1})
check("particlerain","pigcart.particlerain.particle.CustomParticle",
      {"ClientLevel.getBlockState:(Lnet/minecraft/core/BlockPos;)Lnet/minecraft/world/level/block/state/BlockState;":2,"onPositionUpdate()":1})
check("particlerain","pigcart.particlerain.particle.WeatherParticle",{"turnBackfaceFlipways(":1})
check("xaeroworldmap","xaero.map.MapWriter",{"getSectionBasedHeight(net.minecraft.world.level.chunk.LevelChunk, int)":1})
check("superbwarfare","com.atsuishio.superbwarfare.client.ItemModelHelper",{"java/lang/String.split:(Ljava/lang/String;)[Ljava/lang/String;":4})
check("superbwarfare","com.atsuishio.superbwarfare.client.layer.vehicle.DroneLayer",{"RenderType.energySwirl:":1})
