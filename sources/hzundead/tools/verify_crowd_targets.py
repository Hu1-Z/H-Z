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
