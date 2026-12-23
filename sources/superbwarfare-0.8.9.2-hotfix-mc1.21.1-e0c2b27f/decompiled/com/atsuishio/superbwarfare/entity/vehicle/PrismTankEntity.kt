package com.atsuishio.superbwarfare.entity.vehicle

import com.atsuishio.superbwarfare.data.gun.GunData
import com.atsuishio.superbwarfare.data.gun.GunProp
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity
import com.atsuishio.superbwarfare.init.ModDamageTypes
import com.atsuishio.superbwarfare.init.ModSounds
import com.atsuishio.superbwarfare.network.message.receive.ClientIndicatorMessage
import com.atsuishio.superbwarfare.tools.DamageHandlerKt
import com.atsuishio.superbwarfare.tools.MinecraftUtil
import com.atsuishio.superbwarfare.tools.ParticleTool
import com.atsuishio.superbwarfare.tools.SeekTool
import net.minecraft.core.Holder
import net.minecraft.core.RegistryAccess
import net.minecraft.core.particles.ParticleOptions
import net.minecraft.core.particles.ParticleTypes
import net.minecraft.core.particles.SimpleParticleType
import net.minecraft.network.chat.Component
import net.minecraft.network.chat.MutableComponent
import net.minecraft.network.protocol.Packet
import net.minecraft.network.protocol.game.ClientboundSoundPacket
import net.minecraft.server.level.ServerLevel
import net.minecraft.server.level.ServerPlayer
import net.minecraft.sounds.SoundSource
import net.minecraft.util.Mth
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.EntityType
import net.minecraft.world.entity.player.Player
import net.minecraft.world.level.Level
import net.minecraft.world.phys.Vec3
import net.neoforged.api.distmarker.Dist
import net.neoforged.api.distmarker.OnlyIn

public open class PrismTankEntity(type: EntityType<PrismTankEntity>, world: Level) : VehicleEntity(type, world) {
   init {
      this.noCulling = true
   }

   public fun hitBlock(pos: Vec3, gunData: GunData, shooter: Entity?) {
      val var5: Level = this.level()
      val var10000: ServerLevel = var5 as? ServerLevel
      if ((var5 as? ServerLevel) != null) {
         if (gunData.get(GunProp.EXPLOSION_RADIUS).doubleValue() > 0.0) {
            this.findNearEntity(pos, gunData, shooter)
            var var10001: SimpleParticleType = ParticleTypes.END_ROD
            ParticleTool.sendParticle(var10000, var10001 as ParticleOptions, pos.x, pos.y, pos.z, 24, 0.0, 0.0, 0.0, 0.2, true)
            var10001 = ParticleTypes.LAVA
            ParticleTool.sendParticle(var10000, var10001 as ParticleOptions, pos.x, pos.y, pos.z, 8, 0.0, 0.0, 0.0, 0.4, true)
         } else {
            var var7: SimpleParticleType = ParticleTypes.END_ROD
            ParticleTool.sendParticle(var10000, var7 as ParticleOptions, pos.x, pos.y, pos.z, 4, 0.0, 0.0, 0.0, 0.05, true)
            var7 = ParticleTypes.LAVA
            ParticleTool.sendParticle(var10000, var7 as ParticleOptions, pos.x, pos.y, pos.z, 2, 0.0, 0.0, 0.0, 0.15, true)
         }
      }
   }

   public fun hitEntity(pos: Vec3, gunData: GunData, shooter: Entity?) {
      val var5: Level = this.level()
      val var10000: ServerLevel = var5 as? ServerLevel
      if ((var5 as? ServerLevel) != null) {
         if (gunData.get(GunProp.EXPLOSION_RADIUS).doubleValue() > 0.0) {
            this.findNearEntity(pos, gunData, shooter)
            var var10001: SimpleParticleType = ParticleTypes.END_ROD
            ParticleTool.sendParticle(var10000, var10001 as ParticleOptions, pos.x, pos.y, pos.z, 24, 0.0, 0.0, 0.0, 0.2, true)
            var10001 = ParticleTypes.LAVA
            ParticleTool.sendParticle(var10000, var10001 as ParticleOptions, pos.x, pos.y, pos.z, 8, 0.0, 0.0, 0.0, 0.4, true)
         } else {
            var var7: SimpleParticleType = ParticleTypes.END_ROD
            ParticleTool.sendParticle(var10000, var7 as ParticleOptions, pos.x, pos.y, pos.z, 4, 0.0, 0.0, 0.0, 0.05, true)
            var7 = ParticleTypes.LAVA
            ParticleTool.sendParticle(var10000, var7 as ParticleOptions, pos.x, pos.y, pos.z, 2, 0.0, 0.0, 0.0, 0.15, true)
         }
      }
   }

   public fun findNearEntity(vec: Vec3, gunData: GunData, shooter: Entity?) {
      val var6: Level = this.level()
      val var10000: ServerLevel = var6 as? ServerLevel
      if ((var6 as? ServerLevel) != null) {
         val serverLevel: ServerLevel = var10000
         val aoeDamage: Double = gunData.get(GunProp.EXPLOSION_DAMAGE).doubleValue()
         val range: Double = gunData.get(GunProp.EXPLOSION_RADIUS).doubleValue()

         for (e in SeekTool.Builder(this, false, 2, null).withinRange(vec, range).notItsVehicle().baseFilter().noVehicle().notFriendly().isNotMyOwner().build()) {
            val dis: Double = vec.distanceTo(e.getEyePosition())

            // $VF: Unable to resugar Kotlin loop from Java for loop
            var i: Float = 0.0F
            while (true) {
               if (i < dis) break
               val pos: Vec3 = vec.add(vec.vectorTo(e.getEyePosition()).normalize().scale((double)i))
               val var10001: SimpleParticleType = ParticleTypes.END_ROD
               ParticleTool.sendParticle(serverLevel, var10001 as ParticleOptions, pos.x, pos.y, pos.z, 1, 0.0, 0.0, 0.0, 0.0, true)

               i += 0.1F
            }

            val var18: SimpleParticleType = ParticleTypes.LAVA
            ParticleTool.sendParticle(serverLevel, var18 as ParticleOptions, e.getX(), e.getEyeY(), e.getZ(), 4, 0.0, 0.0, 0.0, 0.15, true)
            val var19: RegistryAccess = this.level().registryAccess()
            DamageHandlerKt.forceHurt(
               e, ModDamageTypes.causeLaserDamage(var19, this, shooter), (float)(aoeDamage - Mth.clamp(dis / range, 0.0, 0.75) * aoeDamage)
            )
            if (shooter is ServerPlayer) {
               (shooter as ServerPlayer)
                  .connection
                  .send(
                     ClientboundSoundPacket(
                        Holder.direct(ModSounds.INDICATION.get()),
                        SoundSource.PLAYERS,
                        (shooter as ServerPlayer).getX(),
                        (shooter as ServerPlayer).getY(),
                        (shooter as ServerPlayer).getZ(),
                        1.0F,
                        1.0F,
                        (shooter as ServerPlayer).level().random.nextLong()
                     ) as Packet
                  )
                  MinecraftUtil.sendPacket(shooter as Player, ClientIndicatorMessage(0, 5))
            }
         }
      }
   }

   @OnlyIn(Dist.CLIENT)
   public override fun firstPersonAmmoComponent(data: GunData, player: Player?): Component {
      val name: java.lang.String = data.get(GunProp.NAME)
      if (name == null || StringsKt.isBlank(name)) {
         val var6: MutableComponent = Component.empty()
         return var6 as Component
      } else {
         val var10000: MutableComponent = Component.translatable(name, arrayOf("${(int)((double)25 + data.heat.get())} °C"))
         return var10000 as Component
      }
   }
}
