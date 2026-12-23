package com.atsuishio.superbwarfare.entity.vehicle

import com.atsuishio.superbwarfare.Mod
import com.atsuishio.superbwarfare.client.animation.AnimationPlayType
import com.atsuishio.superbwarfare.client.animation.entity.VehicleAnimationContext
import com.atsuishio.superbwarfare.client.animation.entity.VehicleAnimationInstance
import com.atsuishio.superbwarfare.client.particle.CannonMuzzleFlareOption
import com.atsuishio.superbwarfare.entity.vehicle.base.ArtilleryEntity
import com.atsuishio.superbwarfare.init.ModSounds
import com.atsuishio.superbwarfare.item.misc.FiringParametersItem
import com.atsuishio.superbwarfare.tools.ParticleTool
import com.atsuishio.superbwarfare.tools.VectorToolKt
import net.minecraft.core.BlockPos
import net.minecraft.core.Position
import net.minecraft.core.particles.ParticleOptions
import net.minecraft.core.particles.ParticleTypes
import net.minecraft.core.particles.SimpleParticleType
import net.minecraft.server.level.ServerLevel
import net.minecraft.sounds.SoundEvent
import net.minecraft.sounds.SoundSource
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.EntityType
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.item.ItemStack
import net.minecraft.world.level.Level
import net.minecraft.world.phys.Vec3

public open class HappiestGhastEntity(type: EntityType<HappiestGhastEntity>, world: Level) : ArtilleryEntity(type, world) {
   public open var wasOpen: Boolean
      internal final set

   public override fun baseTick() {
      super.baseTick()
      val doorOpen: Boolean = this.getWeaponIndex(0) == 2
      if (this.level().isClientSide) {
         val var10000: VehicleAnimationInstance = this.getAnim()
         if (var10000 == null) {
            return
         }

         val var3: VehicleAnimationContext = var10000.context
         if (var3 == null) {
            return
         }

         if (doorOpen && !this.wasOpen) {
            var3.playAnimation("animation.door.open", AnimationPlayType.LOOP, 40)
            val var5: Level = this.level()
            val var6: Vec3 = this.getBoundingBox().getCenter()
            var5.playLocalSound(VectorToolKt.toBlockPos(var6), ModSounds.HAPPIEST_GHAST_DOOR_OPEN.get() as SoundEvent, SoundSource.AMBIENT, 1.0F, 1.0F, false)
         } else if (!doorOpen && this.wasOpen) {
            var3.stopAnimation("animation.door.open", 30)
            val var4: Level = this.level()
            val var10001: Vec3 = this.getBoundingBox().getCenter()
            var4.playLocalSound(
               VectorToolKt.toBlockPos(var10001), ModSounds.HAPPIEST_GHAST_DOOR_CLOSE.get() as SoundEvent, SoundSource.AMBIENT, 1.0F, 1.0F, false
            )
         }

         this.wasOpen = doorOpen
      }
   }

   public fun missileLaunchEffect(serverLevel: ServerLevel, pos: Vec3, direct: Vec3) {
      repeat(10) { i ->
         Mod.Companion
            .queueServerWork(
               i,
               { 
                  val var10001: SimpleParticleType = ParticleTypes.CLOUD
                  ParticleTool.sendParticle(
                     `$serverLevel`,
                     var10001 as ParticleOptions,
                     `$position`.x,
                     `$position`.y,
                     `$position`.z,
                     (int)((double)1 + 1.3 * (double)`$i`),
                     `$s`,
                     `$s`,
                     `$s`,
                     0.002 * (double)`$i`,
                     true
                  )
               }
            )
         }

      ParticleTool.spawnDirectionalParticles(
         1, 0.0, serverLevel, CannonMuzzleFlareOption(1.0F, 1.0F, 1.0F, 45, 0.88F, 2, 0.05F), direct, pos.add(direct.scale(3.5)), 0.15
      )
      ParticleTool.spawnDirectionalParticles(
         1, 0.0, serverLevel, CannonMuzzleFlareOption(1.0F, 1.0F, 1.0F, 47, 0.9F, 2, 0.03F), direct, pos.add(direct.scale(3.5)), 0.125
      )
      ParticleTool.spawnDirectionalParticles(
         1, 0.0, serverLevel, CannonMuzzleFlareOption(1.0F, 1.0F, 1.0F, 48, 0.92F, 2, 0.01F), direct, pos.add(direct.scale(3.5)), 0.1
      )
   }

   public override fun setTarget(stack: ItemStack, entity: Entity?, weaponName: String) {
      val parameters: FiringParametersItem.Parameters = firingParameters
      this.setRadius(parameters.radius)
      this.setOriginPos(parameters.pos)
      val var10000: Vec3 = this.getOriginPos().getCenter()
      val var10001: BlockPos = BlockPos.containing(VectorToolKt.randomPos(var10000, this.getRadius()).add(0.0, -1.0, 0.0) as Position)
      this.setTargetPos(var10001)
   }

   public override fun resetTarget(weaponName: String) {
      if (!this.isWreck()) {
         val var10000: Vec3 = this.getOriginPos().getCenter()
         val var10001: BlockPos = BlockPos.containing(VectorToolKt.randomPos(var10000, this.getRadius()).add(0.0, -1.0, 0.0) as Position)
         this.setTargetPos(var10001)
      }
   }

   public override fun beforeShoot(living: LivingEntity?, weaponName: String?) {
      val serverLevel: Level = this.level()
      if (serverLevel is ServerLevel && (weaponName == "Main" || weaponName == "AAMissile")) {
         this.missileLaunchEffect(serverLevel as ServerLevel, this.getShootPos(weaponName, 1.0F), this.getShootVec(weaponName, 1.0F))
      }
   }

   public override fun canBind(): Boolean {
      return true
   }
}
