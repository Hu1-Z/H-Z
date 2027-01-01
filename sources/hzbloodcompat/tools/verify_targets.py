import sys
import subprocess

blood, fm, srm = sys.argv[1:]
prefix = "tailorworks.betterbloodoverlay_1_20_1."
def javap(jar, cls):
    return subprocess.check_output(["javap", "-p", "-c", "-s", "-classpath", jar, cls], text=True)

def method_section(content, method):
    lines = content.splitlines()
    start = next(i for i, line in enumerate(lines) if line.startswith("  ") and line[2] != " " and f" {method}(" in line)
    end = next((i for i in range(start+1,len(lines)) if lines[i].startswith("  ") and lines[i][2:3]!=" "),len(lines))
    return "\n".join(lines[start:end])
def requires(text, needle, count=1):
    actual=text.count(needle)
    if actual != count:
        raise AssertionError(f"Expected {count} target(s) of {needle}, found {actual}\n{text[:4000]}")
shape = "net/minecraft/world/level/block/state/BlockState.getCollisionShape:(Lnet/minecraft/world/level/BlockGetter;Lnet/minecraft/core/BlockPos;)Lnet/minecraft/world/phys/shapes/VoxelShape;"
d = javap(blood,prefix+"BloodDecalManager")
requires(method_section(d,"blockTopAt"), shape)
requires(method_section(d,"spawnWallSplats"), "descriptor: (Lnet/minecraft/client/multiplayer/ClientLevel;Lnet/minecraft/world/entity/LivingEntity;Ltailorworks/betterbloodoverlay_1_20_1/WoundRecord;)V")
requires(method_section(d,"spawnWallSplats"), "BloodFlight.spatter:")
s = javap(blood,prefix+"BloodSurfaces")
requires(method_section(s,"computeMask"),shape,2)
requires(method_section(s,"faceFor"),"descriptor: (Lnet/minecraft/client/multiplayer/ClientLevel;Lnet/minecraft/core/BlockPos;Lnet/minecraft/core/Direction;Lnet/minecraft/world/phys/Vec3;)Ltailorworks/betterbloodoverlay_1_20_1/BloodSurfaces$Face;")
requires(method_section(s,"floorFaceAt"),"net/minecraft/core/BlockPos.containing:(DDD)Lnet/minecraft/core/BlockPos;")
f = javap(blood,prefix+"BloodFlight")
requires(method_section(f,"tick"),"net/minecraft/client/multiplayer/ClientLevel.clip:(Lnet/minecraft/world/level/ClipContext;)Lnet/minecraft/world/phys/BlockHitResult;")
requires(method_section(f,"launch"),"descriptor: (Lnet/minecraft/world/phys/Vec3;Lnet/minecraft/world/phys/Vec3;F[F)V")
requires(method_section(f,"tick"),"descriptor: (Lnet/minecraft/client/multiplayer/ClientLevel;)V")
requires(method_section(f,"cap"),"descriptor: ()I")
assert "java.util.List<tailorworks.betterbloodoverlay_1_20_1.BloodFlight$Drop> drops;" in f
drop=javap(blood,prefix+"BloodFlight$Drop")
assert "float vol;" in drop
c = javap(blood,prefix+"ClientEventHandler")
requires(method_section(c,"spurt"),"descriptor: (Lnet/minecraft/world/entity/LivingEntity;Ltailorworks/betterbloodoverlay_1_20_1/WoundRecord;F)V")
requires(method_section(c,"spurt"),"BloodFlight.spurt:")
med = javap(fm,"dev.fieldmed.FieldMedicine")
requires(method_section(med,"state"),"descriptor: (Lnet/minecraft/server/level/ServerPlayer;)Ldev/fieldmed/HealthState;")
health = javap(fm,"dev.fieldmed.HealthState")
requires(method_section(health,"bleedLevel"),"descriptor: ()I")
# FieldMedicine uses its own server clip to send a ground-impact coordinate.
network = javap(fm,"dev.fieldmed.HealthNetwork")
drip = method_section(network,"drip")
requires(drip,"descriptor: (Lnet/minecraft/server/level/ServerPlayer;I)V")
requires(drip,"net/minecraft/server/level/ServerLevel.clip:(Lnet/minecraft/world/level/ClipContext;)Lnet/minecraft/world/phys/BlockHitResult;")
requires(drip,"net/minecraft/server/level/ServerLevel.sendParticles:")
requires(drip,"PacketDistributor.sendToPlayersNear:")
effects = javap(fm,"dev.fieldmed.HealthEffects")
requires(method_section(effects,"updateBlood"),"HealthNetwork.drip:(Lnet/minecraft/server/level/ServerPlayer;I)V")
client = javap(fm,"dev.fieldmed.client.FieldMedicineClient")
requires(method_section(client,"receive"),"BloodSurfaces.impact:")
# Check the pinned mod really uses distinct physical/visible surfaces.
slab = javap(srm,"snownee.snow.block.SnowSlabBlock")
requires(method_section(slab,"getShape"),"Field BOTTOM_RENDER_SHAPE:")
requires(method_section(slab,"getCollisionShape"),"Field BOTTOM_SHAPE:")
assert "double 10.0d" in slab and "double 8.0d" in slab
stairs = javap(srm,"snownee.snow.block.SnowStairsBlock")
requires(method_section(stairs,"getCollisionShape"),"StairBlock.getShape:")
assert "double 0.125d" in stairs and "VoxelShape.move:" in stairs
print("Pinned BetterBloodOverlay, FieldMedicine and Snow Real Magic slab/stair outline callsites verified.")
