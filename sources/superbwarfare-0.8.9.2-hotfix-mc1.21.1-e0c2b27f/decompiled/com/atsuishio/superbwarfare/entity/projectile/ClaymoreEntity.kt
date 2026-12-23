package com.atsuishio.superbwarfare.entity.projectile

import com.atsuishio.superbwarfare.Mod
import com.atsuishio.superbwarfare.config.server.ExplosionConfig
import com.atsuishio.superbwarfare.entity.living.TargetEntity
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity
import com.atsuishio.superbwarfare.entity.vehicle.damage.DamageModifier
import com.atsuishio.superbwarfare.init.ModEntities
import com.atsuishio.superbwarfare.init.ModItems
import com.atsuishio.superbwarfare.init.ModParticleTypes
import com.atsuishio.superbwarfare.init.ModSounds
import com.atsuishio.superbwarfare.resource.model.ProjectileModelReloadListener
import com.atsuishio.superbwarfare.tools.CustomExplosion
import com.atsuishio.superbwarfare.tools.EntityFindUtil
import com.atsuishio.superbwarfare.tools.ParticleTool
import com.atsuishio.superbwarfare.world.saveddata.TDMSavedData
import com.github.mcmodderanchor.simplebedrockmodel.v2.common.model.baked.BakedBedrockModel
import com.github.mcmodderanchor.simplebedrockmodel.v2.common.model.runtime.BakedModelInstance
import java.util.Optional
import java.util.UUID
import net.minecraft.core.BlockPos
import net.minecraft.core.particles.ParticleOptions
import net.minecraft.nbt.CompoundTag
import net.minecraft.network.syncher.EntityDataAccessor
import net.minecraft.network.syncher.EntityDataSerializers
import net.minecraft.network.syncher.SynchedEntityData
import net.minecraft.network.syncher.SynchedEntityData.Builder
import net.minecraft.resources.ResourceLocation
import net.minecraft.server.MinecraftServer
import net.minecraft.server.level.ServerLevel
import net.minecraft.server.players.OldUsersConverter
import net.minecraft.sounds.SoundEvent
import net.minecraft.sounds.SoundSource
import net.minecraft.world.InteractionHand
import net.minecraft.world.InteractionResult
import net.minecraft.world.damagesource.DamageSource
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
import net.minecraft.world.phys.AABB
import net.minecraft.world.phys.Vec3
import net.neoforged.neoforge.items.ItemHandlerHelper
import org.jetbrains.annotations.NotNull

public open class ClaymoreEntity(type: EntityType<ClaymoreEntity>, level: Level) : Entity(type, level), OwnableEntity {
   public open val modelInstance: BakedModelInstance?

   init {
      val var10001: BakedBedrockModel = ProjectileModelReloadListener.INSTANCE.getModel(MODEL)
      this.modelInstance = if (var10001 != null) var10001.createInstance() else null
      this.noCulling = true
   }

   public constructor(owner: LivingEntity?, level: Level)  {
      val var10001: Any = ModEntities.CLAYMORE.get()
      this(var10001 as EntityType<ClaymoreEntity>, level)
      if (owner != null) {
         this.setOwnerUUID(owner.getUUID())
      }
   }

   protected open fun defineSynchedData(builder: Builder) {
      builder.define(OWNER_UUID, Optional.empty()).define(LAST_ATTACKER_UUID, "undefined").define(HEALTH, 10.0F)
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

      val level: Level = this.level()
      if (level is ServerLevel) {
         val var5: ServerLevel = level as ServerLevel
         val var6: Any = ModParticleTypes.FIRE_STAR.get()
         ParticleTool.sendParticle(var5, var6 as ParticleOptions, this.getX(), this.getY() + 0.2, this.getZ(), 2, 0.02, 0.02, 0.02, 0.1, false)
      }

      level.playSound(null, this.getOnPos(), ModSounds.HIT.get() as SoundEvent, SoundSource.PLAYERS, 1.0F, 1.0F)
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
            ItemHandlerHelper.giveItemToPlayer(player, ItemStack(ModItems.CLAYMORE_MINE.get() as ItemLike))
         }
      }

      val var10000: InteractionResult = InteractionResult.sidedSuccess(this.level().isClientSide())
      return var10000
   }

   public open fun tick() {
      super.tick()
      val level: Level = this.level()
      val x: Double = this.getX()
      val y: Double = this.getY()
      val z: Double = this.getZ()
      if (this.tickCount >= 12000 && !this.level().isClientSide()) {
         this.discard()
      }

      if (this.tickCount >= 40) {
         val f: Vec3 = Vec3(x + 1.5 * this.getLookAngle().x, y + 1.5 * this.getLookAngle().y, z + 1.5 * this.getLookAngle().z)

         for (target in level.getEntitiesOfClass(Entity::class.java, AABB(f, f).inflate(1.25), { p0: Any ->
            `$tmp0`(p0)
         })) {
            var var16: Boolean
            run label121@{
               if (this.getOwner() != target
                  && (target is LivingEntity || target is VehicleEntity)
                  && target !is TargetEntity
                  && (target !is Player || !(target as Player).isCreative() && !(target as Player).isSpectator())
                  && !target.isShiftKeyDown()) {
                  if (ExplosionConfig.FRIENDLY_MINES.get() as java.lang.Boolean) {
                     if (this.getOwner() == null) {
                        var16 = true
                     } else {
                        run label110@{
                           if (!(this.getOwner() == target)) {
                              val var15: LivingEntity = this.getOwner()
                              if (!var15.isAlliedTo(target)) {
                                 var16 = true
                                 return@label110
                              }
                           }

                           var16 = false
                        }
                     }
                  } else {
                     run label116@{
                        run label115@{
                           if (this.getOwner() != null && !(this.getOwner() == target)) {
                              val var10000: LivingEntity = this.getOwner()
                              if (!var10000.isAlliedTo(target)) {
                                 return@label115
                              }
                           }

                           if (target.getTeam() != null && !TDMSavedData.Companion.enabledTDM(target)) {
                              var16 = false
                              return@label116
                           }
                        }

                        var16 = true
                     }
                  }

                  if (var16) {
                     var16 = true
                     return@label121
                  }
               }

               var16 = false
            }

            if (var16) {
               val var17: Level = this.level()
               val var10001: Vec3 = this.position()
               ParticleTool.spawnMediumExplosionParticles(var17, var10001)
               this.discard()
               Mod.Companion.queueServerWork(1, { 
                  if (!`$level`.isClientSide()) {
                     `this$0`.triggerExplode()
                  }
               })
               break
            }
         }
      }

      this.setDeltaMovement(this.getDeltaMovement().add(0.0, -0.03, 0.0))
      if (!this.level().noCollision(this.getBoundingBox())) {
         this.moveTowardsClosestSpace(this.getX(), (this.getBoundingBox().minY + this.getBoundingBox().maxY) / 2.0, this.getZ())
      }

      this.move(MoverType.SELF, this.getDeltaMovement())
      var var12: Float = 0.98F
      if (this.onGround()) {
         val var13: BlockPos = this.getBlockPosBelowThatAffectsMyMovement()
         var12 = this.level().getBlockState(var13).getFriction(this.level() as LevelReader, var13, this) * 0.98F
      }

      this.setDeltaMovement(this.getDeltaMovement().multiply((double)var12, 0.98, (double)var12))
      if (this.onGround()) {
         this.setDeltaMovement(this.getDeltaMovement().multiply(1.0, -0.9, 1.0))
      }

      if ((this.entityData.get(HEALTH) as java.lang.Number).floatValue() <= 0.0F) {
         this.destroy()
      }

      this.refreshDimensions()
   }

   public fun destroy() {
      if (this.level() is ServerLevel) {
         val var10000: Level = this.level()
         val attacker: Entity = EntityFindUtil.findEntity(var10000, this.entityData.get(LAST_ATTACKER_UUID) as java.lang.String)
         val var2: CustomExplosion.Builder = CustomExplosion.Builder
         var var10002: Entity = attacker
         if (attacker == null) {
            var10002 = this
         }

         var2./* $VF: Unable to resugar constructor */<init>(var10002)
         val var3: CustomExplosion.Builder = var2.damage((float)(ExplosionConfig.CLAYMORE_EXPLOSION_DAMAGE.get() as java.lang.Number).intValue() / (float)5)
            .radius((float)(ExplosionConfig.CLAYMORE_EXPLOSION_RADIUS.get() as java.lang.Number).intValue())
            val var10001: Vec3 = this.position()
         var3.position(var10001).explode()
         this.discard()
      }
   }

   private fun triggerExplode() {
      CustomExplosion.Builder(this)
         .attacker(this.getOwner() as Entity)
         .damage((float)(ExplosionConfig.CLAYMORE_EXPLOSION_DAMAGE.get() as java.lang.Number).intValue())
         .radius((float)(ExplosionConfig.CLAYMORE_EXPLOSION_RADIUS.get() as java.lang.Number).intValue())
         .explode()
      }

   public open fun isPushable(): Boolean {
      return true
   }

   @JvmStatic
   fun {
      var var10000: EntityDataAccessor = SynchedEntityData.defineId(ClaymoreEntity.class, EntityDataSerializers.OPTIONAL_UUID)
      OWNER_UUID = var10000
      var10000 = SynchedEntityData.defineId(ClaymoreEntity.class, EntityDataSerializers.STRING)
      LAST_ATTACKER_UUID = var10000
      var10000 = SynchedEntityData.defineId(ClaymoreEntity.class, EntityDataSerializers.FLOAT)
      HEALTH = var10000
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

      private final val DAMAGE_MODIFIER: DamageModifier
   }
}
