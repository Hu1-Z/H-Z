package com.atsuishio.superbwarfare.entity.living

import com.atsuishio.superbwarfare.client.animation.entity.TargetAnimationInstance
import com.atsuishio.superbwarfare.entity.EntityUtilKt
import com.atsuishio.superbwarfare.entity.vehicle.damage.DamageModifier
import com.atsuishio.superbwarfare.init.ModItems
import com.atsuishio.superbwarfare.init.ModSounds
import com.atsuishio.superbwarfare.init.ModTags
import com.atsuishio.superbwarfare.resource.model.EntityModelReloadListener
import com.atsuishio.superbwarfare.tools.FormatTool
import com.atsuishio.superbwarfare.tools.SoundTool
import com.github.mcmodderanchor.simplebedrockmodel.v2.common.model.baked.BakedBedrockModel
import com.github.mcmodderanchor.simplebedrockmodel.v2.common.model.runtime.BakedModelInstance
import net.minecraft.commands.arguments.EntityAnchorArgument.Anchor
import net.minecraft.core.BlockPos
import net.minecraft.core.NonNullList
import net.minecraft.network.chat.Component
import net.minecraft.network.syncher.EntityDataAccessor
import net.minecraft.network.syncher.EntityDataSerializers
import net.minecraft.network.syncher.SynchedEntityData
import net.minecraft.network.syncher.SynchedEntityData.Builder
import net.minecraft.resources.ResourceKey
import net.minecraft.resources.ResourceLocation
import net.minecraft.sounds.SoundEvent
import net.minecraft.sounds.SoundSource
import net.minecraft.world.InteractionHand
import net.minecraft.world.InteractionResult
import net.minecraft.world.damagesource.DamageSource
import net.minecraft.world.damagesource.DamageTypes
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.EntityType
import net.minecraft.world.entity.EquipmentSlot
import net.minecraft.world.entity.HumanoidArm
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.entity.Mob
import net.minecraft.world.entity.Entity.RemovalReason
import net.minecraft.world.entity.ai.attributes.Attributes
import net.minecraft.world.entity.player.Player
import net.minecraft.world.item.ItemStack
import net.minecraft.world.level.ItemLike
import net.minecraft.world.level.Level
import net.minecraft.world.phys.Vec3
import net.neoforged.bus.api.SubscribeEvent
import net.neoforged.fml.common.EventBusSubscriber
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent
import org.jetbrains.annotations.NotNull

public open class TargetEntity(type: EntityType<TargetEntity>, level: Level) : LivingEntity(type, level) {
   public open val animationInstance: TargetAnimationInstance? = if (this.level().isClientSide) TargetAnimationInstance(this) else null
   public open val modelInstance: BakedModelInstance?

   init {
      val var10001: BakedBedrockModel = EntityModelReloadListener.INSTANCE.getModel(MODEL)
      this.modelInstance = if (var10001 != null) var10001.createInstance() else null
      this.noCulling = true
   }

   public open var downTime: Int
      public open get() {
         return EntityUtilKt.<java.lang.Number>getValue(DOWN_TIME, this, $$delegatedProperties[0]).intValue()
      }

      public open set(<set-?>) {
         EntityUtilKt.setValue(DOWN_TIME, this, $$delegatedProperties[0], var1)
      }


   @JvmStatic
   fun `getDownTime$delegate`(var0: TargetEntity) {
      DOWN_TIME
   }

   protected open fun defineSynchedData(builder: Builder) {
      super.defineSynchedData(builder)
      builder.define(DOWN_TIME, 0)
   }

   public open fun getArmorSlots(): Iterable<ItemStack> {
      val var10000: NonNullList = NonNullList.withSize(1, ItemStack.EMPTY)
      return var10000 as MutableIterable<ItemStack>
   }

   public open fun getItemBySlot(pSlot: EquipmentSlot): ItemStack {
      val var10000: ItemStack = ItemStack.EMPTY
      return var10000
   }

   public open fun setItemSlot(pSlot: EquipmentSlot, pStack: ItemStack) {
   }

   public open fun causeFallDamage(l: Float, d: Float, source: DamageSource): Boolean {
      return false
   }

   public open fun shouldRenderAtSqrDistance(pDistance: Double): Boolean {
      return true
   }

   public open fun hurt(source: DamageSource, amount: Float): Boolean {
      if (source.is(DamageTypes.GENERIC_KILL)) {
         this.remove(RemovalReason.KILLED)
         return super.hurt(source, amount)
      } else {
         val var4: Float = DAMAGE_MODIFIER.compute(this as Entity, source, amount)
         if (!(var4 <= 0.0F) && this.downTime <= 0) {
            if (!this.level().isClientSide()) {
               this.level()
                  .playSound(
                     null, BlockPos.containing(this.getX(), this.getY(), this.getZ()), ModSounds.HIT.get() as SoundEvent, SoundSource.BLOCKS, 1.0F, 1.0F
                  )
               } else {
               this.level().playLocalSound(this.getX(), this.getY(), this.getZ(), ModSounds.HIT.get() as SoundEvent, SoundSource.BLOCKS, 1.0F, 1.0F, false)
            }

            return super.hurt(source, var4)
         } else {
            return false
         }
      }
   }

   public open fun isPickable(): Boolean {
      return this.downTime == 0
   }

   public fun faceTowards(x: Double, z: Double) {
      this.lookAt(Anchor.EYES, Vec3(x, this.getY(), z))
      this.setXRot(0.0F)
      this.xRotO = this.getXRot()
      this.yHeadRotO = this.getYRot()
      this.yBodyRotO = this.getYRot()
   }

   public fun facePlayer(player: Player) {
      this.faceTowards(player.getX(), player.getZ())
   }

   public open fun interact(player: Player, hand: InteractionHand): InteractionResult {
      if (!player.getMainHandItem().isEmpty() && !player.getMainHandItem().is(ModTags.Items.TOOLS_CROWBAR)) {
         return InteractionResult.PASS
      } else {
         if (player.isShiftKeyDown()) {
            if (!this.level().isClientSide()) {
               this.discard()
            }

            if (!player.getAbilities().instabuild) {
               player.addItem(ItemStack(ModItems.TARGET_DEPLOYER.get() as ItemLike))
            }
         } else {
            this.facePlayer(player)
            this.downTime = 0
         }

         val var10000: InteractionResult = InteractionResult.sidedSuccess(this.level().isClientSide())
         return var10000
      }
   }

   public open fun tick() {
      super.tick()
      if (this.yHeadRot != this.getYRot() || this.yBodyRot != this.getYRot()) {
         this.yHeadRot = this.getYRot()
         this.yBodyRot = this.getYRot()
         this.yHeadRotO = this.getYRot()
         this.yBodyRotO = this.getYRot()
      }

      if (this.downTime > 0) {
         this.downTime = this.downTime - 1
      }
   }

   public open fun getDeltaMovement(): Vec3 {
      return Vec3(0.0, 0.0, 0.0)
   }

   public open fun isPushable(): Boolean {
      return false
   }

   public open fun getMainArm(): HumanoidArm {
      return HumanoidArm.RIGHT
   }

   protected open fun doPush(entityIn: Entity) {
   }

   protected open fun pushEntities() {
   }

   public open fun setNoGravity(ignored: Boolean) {
      super.setNoGravity(true)
   }

   public open fun aiStep() {
      super.aiStep()
      this.updateSwingTime()
      this.setNoGravity(true)
   }

   protected open fun tickDeath() {
      this.deathTime++
      if (this.deathTime >= 100) {
         this.spawnAtLocation(ItemStack(ModItems.TARGET_DEPLOYER.get() as ItemLike))
         this.remove(RemovalReason.KILLED)
      }
   }

   public open fun getPickResult(): ItemStack? {
      return ItemStack(ModItems.TARGET_DEPLOYER.get() as ItemLike)
   }

   @JvmStatic
   fun {
      val var10000: EntityDataAccessor = SynchedEntityData.defineId(TargetEntity.class, EntityDataSerializers.INT)
      DOWN_TIME = var10000
      val var1: DamageModifier = DamageModifier.Companion.createDefaultModifier()
      var var10001: ResourceKey = DamageTypes.LIGHTNING_BOLT
      val var2: DamageModifier = var1.immuneTo(var10001)
      var10001 = DamageTypes.FALLING_ANVIL
      val var3: DamageModifier = var2.immuneTo(var10001)
      var10001 = DamageTypes.MAGIC
      DAMAGE_MODIFIER = var3.immuneTo(var10001)
   }

   @EventBusSubscriber
   public companion object {
      @JvmField
      @NotNull
      public final val DOWN_TIME: EntityDataAccessor<Int>

      public final val MODEL: ResourceLocation
      private final val DAMAGE_MODIFIER: DamageModifier

      @SubscribeEvent
      public fun onTargetDown(event: LivingDeathEvent) {
         val entity: LivingEntity = event.getEntity()
         if (!event.getSource().is(DamageTypes.GENERIC_KILL)) {
            val sourceEntity: Entity = event.getSource().getEntity()
            if (entity is TargetEntity) {
               event.setCanceled(true)
               (entity as TargetEntity).setHealth((entity as TargetEntity).getMaxHealth())
               if (sourceEntity is Player) {
                  (sourceEntity as Player)
                     .displayClientMessage(
                        Component.translatable(
                           "tips.superbwarfare.target.down",
                           arrayOf(FormatTool.format1D((entity as TargetEntity).position().distanceTo((sourceEntity as Player).position()), "m"))
                        ) as Component,
                        true
                     )
                     val var10000: Player = sourceEntity as Player
                  val var10001: Any = ModSounds.TARGET_DOWN.get()
                  SoundTool.playLocalSound(var10000, var10001 as SoundEvent, 1.0F, 1.0F)
                  (entity as TargetEntity).downTime = 40
               }
            }
         }
      }

      public fun createAttributes(): net.minecraft.world.entity.ai.attributes.AttributeSupplier.Builder {
         val var10000: net.minecraft.world.entity.ai.attributes.AttributeSupplier.Builder = Mob.createMobAttributes()
            .add(Attributes.MOVEMENT_SPEED, 0.0)
            .add(Attributes.MAX_HEALTH, 40.0)
            .add(Attributes.ARMOR, 0.0)
            .add(Attributes.ATTACK_DAMAGE, 0.0)
            .add(Attributes.FOLLOW_RANGE, 16.0)
            .add(Attributes.KNOCKBACK_RESISTANCE, 10.0)
            .add(Attributes.FLYING_SPEED, 0.0)
            return var10000
      }
   }
}
