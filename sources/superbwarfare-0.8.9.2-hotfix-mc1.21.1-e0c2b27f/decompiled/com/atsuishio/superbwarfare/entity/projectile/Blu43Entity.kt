package com.atsuishio.superbwarfare.entity.projectile

import com.atsuishio.superbwarfare.config.server.ExplosionConfig
import com.atsuishio.superbwarfare.entity.vehicle.damage.DamageModifier
import com.atsuishio.superbwarfare.init.ModDamageTypes
import com.atsuishio.superbwarfare.init.ModEntities
import com.atsuishio.superbwarfare.init.ModItems
import com.atsuishio.superbwarfare.init.ModTags
import com.atsuishio.superbwarfare.resource.model.ProjectileModelReloadListener
import com.atsuishio.superbwarfare.tools.CustomExplosion
import com.atsuishio.superbwarfare.world.saveddata.TDMSavedData
import com.github.mcmodderanchor.simplebedrockmodel.v2.common.model.baked.BakedBedrockModel
import com.github.mcmodderanchor.simplebedrockmodel.v2.common.model.runtime.BakedModelInstance
import java.util.Optional
import java.util.UUID
import net.minecraft.core.BlockPos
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
import net.minecraft.world.InteractionHand
import net.minecraft.world.InteractionResult
import net.minecraft.world.damagesource.DamageSource
import net.minecraft.world.damagesource.DamageTypes
import net.minecraft.world.effect.MobEffectInstance
import net.minecraft.world.effect.MobEffects
import net.minecraft.world.entity.Display
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.EntityType
import net.minecraft.world.entity.EquipmentSlot
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.entity.MoverType
import net.minecraft.world.entity.OwnableEntity
import net.minecraft.world.entity.decoration.HangingEntity
import net.minecraft.world.entity.player.Player
import net.minecraft.world.item.ArmorItem
import net.minecraft.world.item.Item
import net.minecraft.world.item.ItemStack
import net.minecraft.world.level.ItemLike
import net.minecraft.world.level.Level
import net.minecraft.world.level.LevelReader
import net.minecraft.world.level.entity.EntityTypeTest
import net.minecraft.world.phys.AABB
import net.minecraft.world.phys.Vec3
import net.neoforged.neoforge.items.ItemHandlerHelper
import org.jetbrains.annotations.NotNull

public open class Blu43Entity : Entity, OwnableEntity {
   public open val modelInstance: BakedModelInstance?

   public constructor(type: EntityType<Blu43Entity>, world: Level) : super(type, world) {
      val var10001: BakedBedrockModel = ProjectileModelReloadListener.INSTANCE.getModel(MODEL)
      this.modelInstance = if (var10001 != null) var10001.createInstance() else null
   }

   public constructor(owner: LivingEntity?, level: Level) : super(ModEntities.BLU_43.get() as EntityType, level) {
      val var10001: BakedBedrockModel = ProjectileModelReloadListener.INSTANCE.getModel(MODEL)
      this.modelInstance = if (var10001 != null) var10001.createInstance() else null
      if (owner != null) {
         this.setOwnerUUID(owner.getUUID())
      }
   }

   protected open fun defineSynchedData(builder: Builder) {
      builder.define(OWNER_UUID, Optional.empty())
      builder.define(LAST_ATTACKER_UUID, "undefined")
      builder.define(HEALTH, 5.0F)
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
            ItemHandlerHelper.giveItemToPlayer(player, ItemStack(ModItems.BLU_43_MINE.get() as ItemLike))
         }
      }

      val var10000: InteractionResult = InteractionResult.sidedSuccess(this.level().isClientSide())
      return var10000
   }

   public open fun tick() {
      super.tick()
      if (this.tickCount >= 20 && this.onGround()) {
         this.touchEntity()
      }

      this.setDeltaMovement(this.getDeltaMovement().add(0.0, -0.03, 0.0))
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

      this.refreshDimensions()
   }

   public open fun touchEntity() {
      if (this.level() is ServerLevel) {
         val frontBox: AABB = this.getBoundingBox().inflate(0.2)
         var trigger: Boolean = false
         val var4: java.util.List = this.level().getEntities(EntityTypeTest.forClass(Entity.class), frontBox, { p0: Any ->
            `$tmp0`(p0)
         })

         for (entity in SequencesKt.toList(
            SequencesKt.filter(
               CollectionsKt.asSequence(var4),
               lambda_3@{ it: Entity ->
                  if (!(it == `this$0`)
                     && (it !is Player || !(it as Player).isSpectator())
                     && it !is HangingEntity
                     && it !is Display
                     && !it.getType().is(ModTags.EntityTypes.DECOY)
                     && it.getBoundingBox().getSize() > 0.4) {
                     var var3: Boolean
                     if (ExplosionConfig.FRIENDLY_MINES.get() as java.lang.Boolean) {
                        if (`this$0`.getOwner() == null) {
                           var3 = true
                        } else {
                           run label69@{
                              if (!(`this$0`.getOwner() == it)) {
                                 val var4: LivingEntity = `this$0`.getOwner()
                                 if (!var4.isAlliedTo(it)) {
                                    var3 = true
                                    return@label69
                                 }
                              }

                              var3 = false
                           }
                        }
                     } else {
                        run label76@{
                           run label75@{
                              if (`this$0`.getOwner() != null && !(`this$0`.getOwner() == it)) {
                                 val var10000: LivingEntity = `this$0`.getOwner()
                                 if (!var10000.isAlliedTo(it)) {
                                    return@label75
                                 }
                              }

                              if (it.getTeam() != null) {
                                 val var2: TDMSavedData.Companion = TDMSavedData.Companion
                                 if (!var2.enabledTDM(it)) {
                                    var3 = false
                                    return@label76
                                 }
                              }
                           }

                           var3 = true
                        }
                     }

                     if (var3) {
                        return@lambda_3 true
                     }
                  }

                  return@lambda_3 false
               }
            )
         )) {
            if (entity != null) {
               trigger = true
               if (!entity.level().isClientSide() && entity is LivingEntity) {
                  var baseAmplifier: Int = 3
                  var baseDuration: Int = 600
                  val boot: ItemStack = (entity as LivingEntity).getItemBySlot(EquipmentSlot.FEET)
                  val leggings: ItemStack = (entity as LivingEntity).getItemBySlot(EquipmentSlot.LEGS)
                  if (!boot.isEmpty()) {
                     baseAmplifier--
                     baseDuration -= 100
                     val item: Item = boot.getItem()
                     if (item is ArmorItem) {
                        baseDuration -= (item as ArmorItem).getDefense() * 10
                     }
                  }

                  if (!leggings.isEmpty()) {
                     baseAmplifier--
                     baseDuration -= 100
                     val var12: Item = leggings.getItem()
                     if (var12 is ArmorItem) {
                        baseDuration -= (var12 as ArmorItem).getDefense() * 10
                     }
                  }

                  (entity as LivingEntity)
                     .addEffect(
                        MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, Math.max(baseDuration, 20), baseAmplifier, false, false), this.getOwner() as Entity
                     )
                     (entity as LivingEntity)
                     .addEffect(MobEffectInstance(MobEffects.WEAKNESS, Math.max(baseDuration, 20), baseAmplifier, false, false), this.getOwner() as Entity)
                     (entity as LivingEntity).addEffect(MobEffectInstance(MobEffects.BLINDNESS, 30, 0, false, false), this.getOwner() as Entity)
               }
               break
            }
         }

         if (trigger) {
            this.triggerExplode()
         }
      }
   }

   private fun triggerExplode() {
      CustomExplosion.Builder(this)
         .attacker(this.getOwner() as Entity)
         .damage((float)(ExplosionConfig.BLU_43_EXPLOSION_DAMAGE.get() as java.lang.Number).intValue())
         .radius((float)(ExplosionConfig.BLU_43_EXPLOSION_RADIUS.get() as java.lang.Number).intValue())
         .keepBlock()
         .explode()
         this.discard()
   }

   public open fun isPushable(): Boolean {
      return true
   }

   public open fun shoot(pX: Double, pY: Double, pZ: Double, pVelocity: Float, pInaccuracy: Float) {
      this.setDeltaMovement(
         Vec3(pX, pY, pZ)
            .normalize()
            .add(
               this.random.triangle(0.0, 0.0172275 * (double)pInaccuracy),
               this.random.triangle(0.0, 0.0172275 * (double)pInaccuracy),
               this.random.triangle(0.0, 0.0172275 * (double)pInaccuracy)
            )
            .scale((double)pVelocity)
      )
   }

   @JvmStatic
   fun {
      var var10000: EntityDataAccessor = SynchedEntityData.defineId(Blu43Entity.class, EntityDataSerializers.OPTIONAL_UUID)
      OWNER_UUID = var10000
      var10000 = SynchedEntityData.defineId(Blu43Entity.class, EntityDataSerializers.STRING)
      LAST_ATTACKER_UUID = var10000
      var10000 = SynchedEntityData.defineId(Blu43Entity.class, EntityDataSerializers.FLOAT)
      HEALTH = var10000
      val var2: DamageModifier = DamageModifier.Companion
         .createDefaultModifier()
         .multiply(0.02F, ModDamageTypes.CUSTOM_EXPLOSION)
         .multiply(0.02F, ModDamageTypes.MINE)
         .multiply(0.02F, ModDamageTypes.PROJECTILE_EXPLOSION)
         val var10002: ResourceKey = DamageTypes.EXPLOSION
      DAMAGE_MODIFIER = var2.multiply(0.02F, var10002)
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
