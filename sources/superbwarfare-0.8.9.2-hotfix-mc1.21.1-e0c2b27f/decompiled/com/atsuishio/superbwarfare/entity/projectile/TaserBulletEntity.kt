package com.atsuishio.superbwarfare.entity.projectile

import com.atsuishio.superbwarfare.client.animation.entity.BasicProjectileAnimationInstance
import com.atsuishio.superbwarfare.init.ModDamageTypes
import com.atsuishio.superbwarfare.init.ModMobEffects
import com.atsuishio.superbwarfare.init.ModSounds
import com.atsuishio.superbwarfare.network.message.receive.ClientIndicatorMessage
import com.atsuishio.superbwarfare.tools.DamageHandlerKt
import com.atsuishio.superbwarfare.tools.MinecraftUtil
import com.github.mcmodderanchor.simplebedrockmodel.v2.common.model.runtime.BakedModelInstance
import net.minecraft.core.BlockPos
import net.minecraft.core.RegistryAccess
import net.minecraft.resources.ResourceLocation
import net.minecraft.server.level.ServerLevel
import net.minecraft.server.level.ServerPlayer
import net.minecraft.sounds.SoundEvent
import net.minecraft.sounds.SoundSource
import net.minecraft.world.effect.MobEffectInstance
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.EntityType
import net.minecraft.world.entity.LightningBolt
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.entity.monster.Creeper
import net.minecraft.world.entity.player.Player
import net.minecraft.world.entity.projectile.AbstractArrow
import net.minecraft.world.entity.projectile.ItemSupplier
import net.minecraft.world.item.ItemStack
import net.minecraft.world.level.Level
import net.minecraft.world.level.block.BellBlock
import net.minecraft.world.level.block.Block
import net.minecraft.world.phys.BlockHitResult
import net.minecraft.world.phys.EntityHitResult
import net.minecraft.world.phys.Vec3
import net.neoforged.api.distmarker.Dist
import net.neoforged.api.distmarker.OnlyIn

@OnlyIn(value = Dist.CLIENT, _interface = ItemSupplier::class)
public open class TaserBulletEntity(type: EntityType<out TaserBulletEntity>, level: Level) : AbstractArrow(type, level), BasicGeoProjectileEntity {
   private final var initialPos: Vec3?

   public final var damage: Float = 1.0F
      internal set

   public final var volt: Int
      internal set

   public final var wireLength: Int
      internal set

   private final var stopped: Boolean

   init {
      this.noCulling = true
   }

   public open fun playerTouch(pEntity: Player) {
   }

   protected open fun getPickupItem(): ItemStack {
      val var10000: ItemStack = ItemStack.EMPTY
      return var10000
   }

   protected open fun getDefaultPickupItem(): ItemStack {
      val var10000: ItemStack = ItemStack.EMPTY
      return var10000
   }

   protected open fun onHitEntity(result: EntityHitResult) {
      val entity: Entity = result.getEntity()
      val owner: Entity = this.getOwner()
      if (owner == null || owner.getVehicle() == null || !(entity == owner.getVehicle())) {
         if (owner is ServerPlayer) {
            (owner as ServerPlayer)
               .level()
               .playSound(null, (owner as ServerPlayer).blockPosition(), ModSounds.INDICATION.get() as SoundEvent, SoundSource.VOICE, 1.0F, 1.0F)
               MinecraftUtil.sendPacketTo(owner as Player, ClientIndicatorMessage(0, 5))
         }

         if (entity is LivingEntity) {
            (entity as LivingEntity).invulnerableTime = 0
            val var10001: RegistryAccess = this.level().registryAccess()
            DamageHandlerKt.forceHurt(entity, ModDamageTypes.causeShockDamage(var10001, owner), this.damage)
            if (entity is Player && (entity as Player).isCreative()) {
               return
            }

            val level: Level = (entity as LivingEntity).level()
            if (level is ServerLevel) {
               if (entity is Creeper) {
                  (entity as Creeper).thunderHit(level as ServerLevel, LightningBolt(EntityType.LIGHTNING_BOLT, level))
               } else {
                  (entity as LivingEntity).addEffect(MobEffectInstance(ModMobEffects.SHOCK, 100 + this.volt * 30, this.volt), owner)
               }
            }
         }

         this.discard()
      }
   }

   public open fun onHitBlock(blockHitResult: BlockHitResult) {
      super.onHitBlock(blockHitResult)
      val resultPos: BlockPos = blockHitResult.getBlockPos()
      val block: Block = this.level().getBlockState(resultPos).getBlock()
      if (block is BellBlock) {
         (block as BellBlock).attemptToRing(this.level(), resultPos, blockHitResult.getDirection())
      }
   }

   public open fun tick() {
      super.tick()
      if (this.tickCount == 1) {
         this.initialPos = this.position()
      }

      if (this.initialPos != null) {
         val var10000: Vec3 = this.position()
         val var10001: Vec3 = this.initialPos
         if (var10000.distanceTo(var10001) > 10 + 4 * this.wireLength && !this.stopped) {
            this.stopped = true
            this.setDeltaMovement(Vec3(0.0, 0.0, 0.0))
         }
      }

      if (this.tickCount > 200) {
         this.discard()
      }
   }

   /** @deprecated */
   @Deprecated(message = "Model location is auto loaded now")
   override fun getModel(): ResourceLocation {
      BasicGeoProjectileEntity.DefaultImpls.getModel(this)
   }

   /** @deprecated */
   @Deprecated(message = "Animation location is auto loaded now")
   override fun getAnimation(): ResourceLocation {
      BasicGeoProjectileEntity.DefaultImpls.getAnimation(this)
   }

   override fun getAnimationInstance(): BasicProjectileAnimationInstance<*>? {
      BasicGeoProjectileEntity.DefaultImpls.getAnimationInstance(this)
   }

   override fun getEmissiveTexture(): ResourceLocation? {
      BasicGeoProjectileEntity.DefaultImpls.getEmissiveTexture(this)
   }

   override fun getHiddenTicks(): Int {
      BasicGeoProjectileEntity.DefaultImpls.getHiddenTicks(this)
   }

   override fun getFlareHiddenTicks(): Int {
      BasicGeoProjectileEntity.DefaultImpls.getFlareHiddenTicks(this)
   }

   override fun getModelInstance(): BakedModelInstance? {
      BasicGeoProjectileEntity.DefaultImpls.getModelInstance(this)
   }
}
