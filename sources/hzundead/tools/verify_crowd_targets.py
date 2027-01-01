"""Check the real mapped NeoForge/Minecraft and pinned FieldMedicine signatures used by crowd hooks."""
import subprocess, sys
cp=sys.argv[1]
def inspect(cls):
    return subprocess.check_output(['javap','-p','-s','-c','-classpath',cp,cls],text=True)
mob=inspect('net.minecraft.world.entity.Mob')
assert 'boolean doHurtTarget(net.minecraft.world.entity.Entity)' in mob, 'missing Mob melee hook'
renderer=inspect('net.minecraft.client.renderer.entity.LivingEntityRenderer')
assert 'net/minecraft/client/model/EntityModel.setupAnim:(Lnet/minecraft/world/entity/Entity;FFFFF)V' in renderer, 'missing render overlay hook'
fm=inspect('dev.fieldmed.FieldMedicine')
assert 'state(net.minecraft.server.level.ServerPlayer)' in fm and 'enabled(net.minecraft.server.level.ServerPlayer)' in fm, 'missing medicine state access'
state=inspect('dev.fieldmed.HealthState')
assert 'grade(dev.fieldmed.BodyPart)' in state, 'missing medicine grade access'
print('Mapped Mob melee / renderer setupAnim and FieldMedicine state, enabled, grade callsites verified.')

spawn=inspect('net.minecraft.world.level.NaturalSpawner')
assert 'spawnForChunk(net.minecraft.server.level.ServerLevel, net.minecraft.world.level.chunk.LevelChunk, net.minecraft.world.level.NaturalSpawner$SpawnState, boolean, boolean, boolean)' in spawn, 'missing natural spawn scope target'
state=inspect('net.minecraft.world.level.NaturalSpawner$SpawnState')
assert 'canSpawnForCategory(net.minecraft.world.entity.MobCategory, net.minecraft.world.level.ChunkPos)' in state, 'missing natural spawn budget target'
assert 'getSpawnableChunkCount()' in state and 'getMobCategoryCounts()' in state, 'missing spawn budget getters'
eo=inspect('com.vinlanx.explosionoverhaul.ServerExplosionHandler')
assert 'PacketHandler.send:(Lcom/vinlanx/explosionoverhaul/PacketHandler$PacketTarget;Lnet/minecraft/network/protocol/common/custom/CustomPacketPayload;)V' in eo, 'missing native visual packet filter target'
print('Regional cap and Explosion Overhaul native visual call sites verified.')
