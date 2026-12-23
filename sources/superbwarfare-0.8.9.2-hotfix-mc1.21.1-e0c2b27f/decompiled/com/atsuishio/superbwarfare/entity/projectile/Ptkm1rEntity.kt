package com.atsuishio.superbwarfare.entity.projectile

import com.atsuishio.superbwarfare.client.animation.entity.Ptkm1rAnimationInstance
import com.atsuishio.superbwarfare.config.server.ExplosionConfig
import com.atsuishio.superbwarfare.entity.living.SenpaiEntity
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity
import com.atsuishio.superbwarfare.entity.vehicle.damage.DamageModifier
import com.atsuishio.superbwarfare.init.ModDamageTypes
import com.atsuishio.superbwarfare.init.ModEntities
import com.atsuishio.superbwarfare.init.ModItems
import com.atsuishio.superbwarfare.init.ModSounds
import com.atsuishio.superbwarfare.resource.model.ProjectileModelReloadListener
import com.atsuishio.superbwarfare.tools.CustomExplosion
import com.atsuishio.superbwarfare.tools.EntityFindUtil
import com.atsuishio.superbwarfare.tools.ParticleTool
import com.atsuishio.superbwarfare.tools.SeekTool
import com.github.mcmodderanchor.simplebedrockmodel.v2.common.model.baked.BakedBedrockModel
import com.github.mcmodderanchor.simplebedrockmodel.v2.common.model.runtime.BakedModelInstance
import java.util.Optional
import java.util.UUID
import net.minecraft.commands.arguments.EntityAnchorArgument.Anchor
import net.minecraft.core.BlockPos
import net.minecraft.core.Position
import net.minecraft.core.particles.ParticleOptions
import net.minecraft.core.particles.ParticleTypes
import net.minecraft.nbt.CompoundTag
import net.minecraft.network.syncher.EntityDataAccessor
import net.minecraft.network.syncher.EntityDataSerializers
import net.minecraft.network.syncher.SynchedEntityData
import net.minecraft.network.syncher.SynchedEntityData.Builder
import net.minecraft.resources.ResourceKey
import net.minecraft.resources.ResourceLocation
import net.minecraft.server.MinecraftServer
import net.minecraft.server.level.ServerLevel
import net.minecraft.server.players.OldUsersConverter
import net.minecraft.sounds.SoundEvent
import net.minecraft.sounds.SoundSource
import net.minecraft.util.Mth
import net.minecraft.world.InteractionHand
import net.minecraft.world.InteractionResult
import net.minecraft.world.damagesource.DamageSource
import net.minecraft.world.damagesource.DamageTypes
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.EntityType
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.entity.MoverType
import net.minecraft.world.entity.OwnableEntity
import net.minecraft.world.entity.player.Player
import net.minecraft.world.item.ItemStack
import net.minecraft.world.level.ItemLike
import net.minecraft.world.level.Level
import net.minecraft.world.level.LevelReader
import net.minecraft.world.phys.Vec3
import net.neoforged.neoforge.items.ItemHandlerHelper
import org.jetbrains.annotations.NotNull

public open class Ptkm1rEntity : Entity, OwnableEntity {
   public final var aimingTime: Int
      internal set

   public final var target: String? = "none"
      internal set

   public open val animationInstance: Ptkm1rAnimationInstance? = if (this.level().isClientSide) Ptkm1rAnimationInstance(this) else null
   public open val modelInstance: BakedModelInstance?

   public constructor(type: EntityType<Ptkm1rEntity>, world: Level) : super(type, world) {
      val var10001: BakedBedrockModel = ProjectileModelReloadListener.INSTANCE.getModel(MODEL)
      this.modelInstance = if (var10001 != null) var10001.createInstance() else null
   }

   public constructor(owner: LivingEntity?, level: Level) : super(ModEntities.PTKM_1R.get() as EntityType, level) {
      val var10001: BakedBedrockModel = ProjectileModelReloadListener.INSTANCE.getModel(MODEL)
      this.modelInstance = if (var10001 != null) var10001.createInstance() else null
      if (owner != null) {
         this.setOwnerUUID(owner.getUUID())
      }
   }

   protected open fun defineSynchedData(builder: Builder) {
      builder.define(OWNER_UUID, Optional.empty())
      builder.define(LAST_ATTACKER_UUID, "undefined")
      builder.define(TARGET_UUID, "undefined")
      builder.define(HEALTH, 40.0F)
   }

   public open fun isPickable(): Boolean {
      return !this.isRemoved()
   }

   public open fun hurt(source: DamageSource, amount: Float): Boolean {
      val damage: Float = DAMAGE_MODIFIER.compute(this, source, amount)
      if (source.getEntity() != null) {
         val var10000: SynchedEntityData = this.entityData
         val var10001: EntityDataAccessor = LAST_ATTACKER_UUID
         val var10002: Entity = source.getEntity()
         var10000.set(var10001, var10002.getStringUUID())
      }

      this.entityData.set(HEALTH, (this.entityData.get(HEALTH) as java.lang.Number).floatValue() - damage)
      return super.hurt(source, damage)
   }

   public fun setOwnerUUID(pUuid: UUID?) {
      this.entityData.set(OWNER_UUID, Optional.ofNullable(pUuid))
   }

   public open fun getOwnerUUID(): UUID? {
      return (this.entityData.get(OWNER_UUID) as Optional).orElse(null) as UUID
   }

   public fun isOwnedBy(pEntity: LivingEntity?): Boolean {
      return pEntity === this.getOwner()
   }

   public open fun addAdditionalSaveData(compound: CompoundTag) {
      val var10002: Any = this.entityData.get(HEALTH)
      compound.putFloat("Health", (var10002 as java.lang.Number).floatValue())
      compound.putString("LastAttacker", this.entityData.get(LAST_ATTACKER_UUID) as java.lang.String)
      compound.putString("Target", this.entityData.get(TARGET_UUID) as java.lang.String)
      if (this.getOwnerUUID() != null) {
         val var2: UUID = this.getOwnerUUID()
         compound.putUUID("Owner", var2)
      }
   }

   public open fun readAdditionalSaveData(compound: CompoundTag) {
      if (compound.contains("Health")) {
         this.entityData.set(HEALTH, compound.getFloat("Health"))
      }

      if (compound.contains("LastAttacker")) {
         this.entityData.set(LAST_ATTACKER_UUID, compound.getString("LastAttacker"))
      }

      if (compound.contains("Target")) {
         this.entityData.set(TARGET_UUID, compound.getString("Target"))
      }

      val var9: UUID
      if (compound.hasUUID("Owner")) {
         var9 = compound.getUUID("Owner")
      } else {
         val s: java.lang.String = compound.getString("Owner")
         val server: MinecraftServer = this.getServer()
         val var10000: UUID
         if (server == null) {
            var var5: UUID
            try {
               var5 = UUID.fromString(s)
            } catch (var8: Exception) {
               var5 = null
            }

            var10000 = var5
         } else {
            var10000 = OldUsersConverter.convertMobOwnerIfNecessary(server, s)
         }

         var9 = var10000
      }

      if (var9 != null) {
         try {
            this.setOwnerUUID(var9)
         } catch (var7: java.lang.Throwable) {
         }
      }
   }

   public open fun interact(player: Player, hand: InteractionHand): InteractionResult {
      if (this.isOwnedBy(player as LivingEntity) && player.isShiftKeyDown()) {
         if (!this.level().isClientSide()) {
            this.discard()
         }

         if (!player.getAbilities().instabuild) {
            ItemHandlerHelper.giveItemToPlayer(player, ItemStack(ModItems.PTKM_1R.get() as ItemLike))
         }
      }

      val var10000: InteractionResult = InteractionResult.sidedSuccess(this.level().isClientSide())
      return var10000
   }

   public open fun tick() {
      super.tick()
      this.setDeltaMovement(this.getDeltaMovement().add(0.0, -0.04, 0.0))
      if (!this.level().noCollision(this.getBoundingBox())) {
         this.moveTowardsClosestSpace(this.getX(), (this.getBoundingBox().minY + this.getBoundingBox().maxY) / 2.0, this.getZ())
      }

      this.move(MoverType.SELF, this.getDeltaMovement())
      var f: Float = 0.98F
      if (this.onGround()) {
         val pos: BlockPos = this.getBlockPosBelowThatAffectsMyMovement()
         f = this.level().getBlockState(pos).getFriction(this.level() as LevelReader, pos, this) * 0.98F
      }

      this.setDeltaMovement(this.getDeltaMovement().multiply((double)f, 0.98, (double)f))
      if (this.onGround()) {
         this.setDeltaMovement(this.getDeltaMovement().multiply(1.0, -0.9, 1.0))
      }

      if ((this.entityData.get(HEALTH) as java.lang.Number).floatValue() <= 0.0F) {
         this.triggerExplode()
      }

      if (this.tickCount == 1) {
         this.level()
            .playSound(null, BlockPos.containing(this.position() as Position), ModSounds.PTKM_1R_DEPLOY.get() as SoundEvent, SoundSource.PLAYERS, 1.0F, 1.0F)
         }

      if (this.tickCount > 20 && this.onGround()) {
         this.findTarget()
      }

      this.refreshDimensions()
   }

   public open fun findTarget() {
      if (StringsKt.equals$default(this.target, "none", false, 2, null) && this.tickCount % 10 == 0) {
         for (distance in SeekTool.Builder(this, false, 2, null).withinRange((double)40).build()) {
            var var14: Boolean
            run label98@{
               if (distance.onGround()
                  && this.getOwner() != distance
                  && (distance !is Player || !(distance as Player).isCreative() && !(distance as Player).isSpectator())
                  && !distance.isShiftKeyDown()
                  && (distance.getBoundingBox().getSize() > 1.5 || distance is VehicleEntity || distance is SenpaiEntity)
                  && distance.getDeltaMovement().lengthSqr() > 0.009) {
                  val var10000: LivingEntity = this.getOwner()
                  if ((if (var10000 != null) var10000.getVehicle() else null) != distance
                     && (!ExplosionConfig.FRIENDLY_MINES.get() as java.lang.Boolean || !SeekTool.IS_FRIENDLY.test(this.getOwner(), distance))) {
                     var14 = true
                     return@label98
                  }
               }

               var14 = false
            }

            if (var14) {
               this.target = distance.getStringUUID()
               break
            }
         }
      }

      val var15: Level = this.level()
      val var7: Entity = EntityFindUtil.findEntity(var15, this.target)
      if (var7 == null) {
         this.target = "none"
         if (this.aimingTime > 0) {
            this.aimingTime += -1
         }
      } else {
         var var9: Float = 0.0F
         val var11: Double = var7.distanceTo(this)
         if (var11 < 40) {
            var9 = -40.0F
            val var10001: Vec3 = var7.position()
            this.look(var10001)
            if (var11 < 40 - 5) {
               val diffX: Int = this.aimingTime++
            } else if (this.aimingTime > 0) {
               this.aimingTime += -1
            }
         } else {
            this.setXRot(0.0F)
            var9 = 0.0F
         }

         this.setXRot(this.getXRot() + 0.25F * RangesKt.coerceIn(Mth.wrapDegrees(var9 - this.getXRot()), -60.0F, 60.0F))
         if (this.aimingTime > 10) {
            this.shoot(var7, var11)
         }
      }
   }

   private fun shoot(entity: Entity?, distance: Double) {
      val level: Level = this.level()
      if (level is ServerLevel) {
         val ptkmProjectile: PtkmProjectileEntity = PtkmProjectileEntity(this.getOwner(), level)
         ptkmProjectile.setDamage((float)(ExplosionConfig.PTKM_1R_PROJECTILE_HIT_DAMAGE.get() as java.lang.Number).intValue())
         ptkmProjectile.setExplosionDamage((float)(ExplosionConfig.PTKM_1R_PROJECTILE_EXPLOSION_DAMAGE.get() as java.lang.Number).intValue())
         ptkmProjectile.setExplosionRadius((float)(ExplosionConfig.PTKM_1R_PROJECTILE_EXPLOSION_RADIUS.get() as java.lang.Number).intValue())
         ptkmProjectile.setTarget(entity)
         ptkmProjectile.setShootTime((int)((double)0.5F * distance))
         ptkmProjectile.setPos(this.position().x, this.getEyePosition().y, this.position().z)
         ptkmProjectile.shoot(this.getLookAngle().x, this.getLookAngle().y, this.getLookAngle().z, 4.0F, 0.4F)
         (level as ServerLevel).addFreshEntity(ptkmProjectile as Entity)
         var count: Int = 6

         // $VF: Unable to resugar Kotlin loop from Java for loop
         var i: Float = 1.0F
         while (true) {
            if (i < 8.0F) break
            (level as ServerLevel)
               .sendParticles(
                  ParticleTypes.CAMPFIRE_COSY_SMOKE as ParticleOptions,
                  this.position().x + (double)i * this.getLookAngle().x,
                  this.getEyePosition().y + (double)i * this.getLookAngle().y,
                  this.position().z + (double)i * this.getLookAngle().z,
                  Mth.clamp(count--, 1, 3),
                  0.15,
                  0.15,
                  0.15,
                  0.0025
               )

            i += 0.5F
         }

         val var8: Vec3 = this.position()
         ParticleTool.spawnSmallExplosionParticles(level, var8)
         this.discard()
      }
   }

   public fun look(pTarget: Vec3) {
      val vec3: Vec3 = Anchor.EYES.apply(this)
      val d0: Double = (pTarget.x - vec3.x) * 0.2
      this.setYRot(
         this.getYRot()
            + 0.5F * Mth.wrapDegrees(Mth.wrapDegrees((float)(Mth.atan2((pTarget.z - vec3.z) * 0.2, d0) * 180.0F / (float)Math.PI) - 90.0F) - this.getYRot())
      )
   }

   private fun triggerExplode() {
      CustomExplosion.Builder(this)
         .damage((float)(ExplosionConfig.PTKM_1R_EXPLOSION_DAMAGE.get() as java.lang.Number).intValue())
         .radius((float)(ExplosionConfig.PTKM_1R_EXPLOSION_RADIUS.get() as java.lang.Number).intValue())
         .attacker(this.getOwner() as Entity)
         .explode()
         this.discard()
   }

   @JvmStatic
   fun {
      var var10000: EntityDataAccessor = SynchedEntityData.defineId(Ptkm1rEntity.class, EntityDataSerializers.OPTIONAL_UUID)
      OWNER_UUID = var10000
      var10000 = SynchedEntityData.defineId(Ptkm1rEntity.class, EntityDataSerializers.STRING)
      LAST_ATTACKER_UUID = var10000
      var10000 = SynchedEntityData.defineId(Ptkm1rEntity.class, EntityDataSerializers.FLOAT)
      HEALTH = var10000
      var10000 = SynchedEntityData.defineId(Ptkm1rEntity.class, EntityDataSerializers.STRING)
      TARGET_UUID = var10000
      val var3: DamageModifier = DamageModifier.Companion
         .createDefaultModifier()
         .multiply(0.02F, ModDamageTypes.CUSTOM_EXPLOSION)
         .multiply(0.02F, ModDamageTypes.MINE)
         .multiply(0.02F, ModDamageTypes.PROJECTILE_EXPLOSION)
         val var10002: ResourceKey = DamageTypes.EXPLOSION
      DAMAGE_MODIFIER = var3.multiply(0.02F, var10002)
   }

   public companion object {
      public final val MODEL: ResourceLocation

      @JvmField
      @NotNull
      protected final val OWNER_UUID: EntityDataAccessor<Optional<UUID>>

      @JvmField
      @NotNull
      protected final val LAST_ATTACKER_UUID: EntityDataAccessor<String>

      @JvmField
      @NotNull
      public final val HEALTH: EntityDataAccessor<Float>

      @JvmField
      @NotNull
      protected final val TARGET_UUID: EntityDataAccessor<String>

      private final val DAMAGE_MODIFIER: DamageModifier
   }
}
