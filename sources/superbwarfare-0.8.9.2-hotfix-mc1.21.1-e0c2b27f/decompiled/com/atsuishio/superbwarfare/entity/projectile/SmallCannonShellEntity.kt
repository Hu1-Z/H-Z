package com.atsuishio.superbwarfare.entity.projectile

import com.atsuishio.superbwarfare.config.server.ExplosionConfig
import com.atsuishio.superbwarfare.init.ModDamageTypes
import com.atsuishio.superbwarfare.init.ModItems
import com.atsuishio.superbwarfare.init.ModSounds
import com.atsuishio.superbwarfare.network.message.receive.ClientIndicatorMessage
import com.atsuishio.superbwarfare.resource.model.ProjectileModelReloadListener
import com.atsuishio.superbwarfare.tools.CustomExplosion
import com.atsuishio.superbwarfare.tools.DamageHandlerKt
import com.atsuishio.superbwarfare.tools.MinecraftUtil
import com.github.mcmodderanchor.simplebedrockmodel.v2.common.model.baked.BakedBedrockModel
import com.github.mcmodderanchor.simplebedrockmodel.v2.common.model.runtime.BakedModelInstance
import java.util.ArrayList
import kotlin.jvm.internal.SourceDebugExtension
import net.minecraft.core.BlockPos
import net.minecraft.core.RegistryAccess
import net.minecraft.resources.ResourceLocation
import net.minecraft.server.level.ServerLevel
import net.minecraft.server.level.ServerPlayer
import net.minecraft.sounds.SoundEvent
import net.minecraft.sounds.SoundSource
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.EntityType
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.entity.player.Player
import net.minecraft.world.entity.projectile.Projectile
import net.minecraft.world.item.Item
import net.minecraft.world.level.Level
import net.minecraft.world.level.entity.EntityTypeTest
import net.minecraft.world.phys.BlockHitResult
import net.minecraft.world.phys.EntityHitResult
import net.minecraft.world.phys.Vec3

@SourceDebugExtension(["SMAP\nSmallCannonShellEntity.kt\nKotlin\n*S Kotlin\n*F\n+ 1 SmallCannonShellEntity.kt\ncom/atsuishio/superbwarfare/entity/projectile/SmallCannonShellEntity\n+ 2 _Collections.kt\nkotlin/collections/CollectionsKt___CollectionsKt\n*L\n1#1,145:1\n774#2:146\n865#2,2:147\n2423#2,14:149\n*S KotlinDebug\n*F\n+ 1 SmallCannonShellEntity.kt\ncom/atsuishio/superbwarfare/entity/projectile/SmallCannonShellEntity\n*L\n100#1:146\n100#1:147,2\n101#1:149,14\n*E\n"])
public open class SmallCannonShellEntity(type: EntityType<out SmallCannonShellEntity>, level: Level) : FastThrowableProjectile(type, level) {
   private final var aa: Boolean
   public open val modelInstance: BakedModelInstance?

   init {
      val var10001: BakedBedrockModel = ProjectileModelReloadListener.INSTANCE.getModel(MODEL)
      this.modelInstance = if (var10001 != null) var10001.createInstance() else null
      this.setDamageValue(40.0F)
      this.setExplosionDamageValue(80.0F)
      this.setExplosionRadiusValue(5.0F)
   }

   protected open fun getDefaultItem(): Item {
      val var10000: Any = ModItems.SMALL_SHELL_AP.get()
      return var10000 as Item
   }

   public override fun afterHitEntity(result: EntityHitResult) {
      if (this.level() is ServerLevel && this.tickCount > 0) {
         val var10001: Vec3 = result.getLocation()
         this.causeExplode(var10001, true)
      }

      this.discard()
   }

   public override fun afterHitBlock(result: BlockHitResult) {
      val resultPos: BlockPos = result.getBlockPos()
      if (this.level() is ServerLevel) {
         val hardness: Float = this.level().getBlockState(resultPos).getBlock().defaultDestroyTime()
         if (hardness != -1.0F
            && ExplosionConfig.EXPLOSION_DESTROY.get() as java.lang.Boolean
            && ExplosionConfig.EXTRA_EXPLOSION_EFFECT.get() as java.lang.Boolean
            && this.getExplosionDestroyValue()
            && Math.random() < RangesKt.coerceIn(1.0 - (double)hardness / 50.0, 0.1, 1.0)) {
            this.level().destroyBlock(resultPos, true)
         }

         val var10001: Vec3 = result.getLocation()
         this.causeExplode(var10001, false)
      }

      this.discard()
   }

   private fun causeExplode(vec3: Vec3, hitEntity: Boolean) {
      CustomExplosion.Builder(this as Entity)
         .attacker(this.getOwner())
         .damage(this.getExplosionDamageValue())
         .radius(this.getExplosionRadiusValue())
         .position(vec3)
         .beast(this.isBeast())
         .destroyBlock(!hitEntity && this.getExplosionDestroyValue())
         .beast(this.isBeast())
         .explode()
      }

   public override fun tick() {
      super.tick()
      if (this.aa) {
         val var10001: Vec3 = this.getDeltaMovement()
         this.crushProjectile(var10001)
      }

      if (this.getOwner() != null) {
         val var1: Entity = this.getOwner()
         if (this.distanceToSqr(var1) > 1048576.0) {
            if (this.level() is ServerLevel) {
               val var2: Vec3 = this.position()
               this.causeExplode(var2)
            }

            this.discard()
         }
      }
   }

   public open fun crushProjectile(velocity: Vec3) {
      if (this.level() is ServerLevel) {
         val owner: java.util.List = this.level()
            .getEntities(EntityTypeTest.forClass(Projectile.class), this.getBoundingBox().inflate(0.5).expandTowards(velocity), { p0: Any ->
               `$tmp0`(p0)
            })
            val `iterator$iv`: java.lang.Iterable = owner
         val `minElem$iv`: java.util.Collection = ArrayList()

         for (`v$iv` in `iterator$iv`) {
            if ((`v$iv` as Projectile) !is SmallCannonShellEntity
               && ((`v$iv` as Projectile).getBbWidth() >= 0.3 || (`v$iv` as Projectile).getBbHeight() >= 0.3)) {
               `minElem$iv`.add(`v$iv`)
            }
         }

         val var19: java.util.Iterator = (`minElem$iv` as java.util.List).iterator()
         val var10000: Any
         if (!var19.hasNext()) {
            var10000 = null
         } else {
            var var20: Any = var19.next()
            if (!var19.hasNext()) {
               var10000 = var20
            } else {
               var var22: Double = (var20 as Projectile).position().distanceTo(this.position())

               do {
                  val var24: Any = var19.next()
                  val var26: Double = (var24 as Projectile).position().distanceTo(this.position())
                  if (java.lang.Double.compare(var22, var26) > 0) {
                     var20 = var24
                     var22 = var26
                  }
               } while (var19.hasNext())

               var10000 = var20
            }
         }

         val target: Projectile = var10000 as Projectile
         if (var10000 as Projectile != null) {
            val var10001: Vec3 = target.position()
            this.causeExplode(var10001, false)
            if (target is DestroyableProjectile) {
               val var17: Entity = this.getOwner()
               if (var17 is LivingEntity && var17 is ServerPlayer) {
                  (var17 as ServerPlayer)
                     .level()
                     .playSound(null, (var17 as ServerPlayer).blockPosition(), ModSounds.INDICATION.get() as SoundEvent, SoundSource.VOICE, 1.0F, 1.0F)
                     MinecraftUtil.sendPacketTo(var17 as Player, ClientIndicatorMessage(0, 5))
               }

               val var28: Entity = target as Entity
               val var29: RegistryAccess = this.level().registryAccess()
               DamageHandlerKt.forceHurt(var28, ModDamageTypes.causeProjectileHitDamage(var29, this as Entity, var17), this.getDamageValue())
            } else {
               target.discard()
            }

            this.discard()
         }
      }
   }

   public fun antiAir(antiAir: Boolean) {
      this.aa = antiAir
   }

   public override fun isFastMoving(): Boolean {
      return false
   }

   public companion object {
      public final val MODEL: ResourceLocation
   }
}
