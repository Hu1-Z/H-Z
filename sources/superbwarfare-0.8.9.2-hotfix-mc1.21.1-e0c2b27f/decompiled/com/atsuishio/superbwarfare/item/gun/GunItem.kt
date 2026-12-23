package com.atsuishio.superbwarfare.item.gun

import com.atsuishio.superbwarfare.Mod
import com.atsuishio.superbwarfare.api.event.ShootEvent
import com.atsuishio.superbwarfare.client.particle.BulletDecalOption
import com.atsuishio.superbwarfare.client.screens.WeaponEditScreen
import com.atsuishio.superbwarfare.client.tooltip.component.GunImageComponent
import com.atsuishio.superbwarfare.data.PMC
import com.atsuishio.superbwarfare.data.PropertyModifier
import com.atsuishio.superbwarfare.data.gun.DefaultGunData
import com.atsuishio.superbwarfare.data.gun.FireMode
import com.atsuishio.superbwarfare.data.gun.GunData
import com.atsuishio.superbwarfare.data.gun.GunProp
import com.atsuishio.superbwarfare.data.gun.ProjectileInfo
import com.atsuishio.superbwarfare.data.gun.SeekType
import com.atsuishio.superbwarfare.data.gun.ShootParameters
import com.atsuishio.superbwarfare.data.gun.ShootPos
import com.atsuishio.superbwarfare.data.gun.SoundInfo
import com.atsuishio.superbwarfare.data.gun.subdata.Attachment
import com.atsuishio.superbwarfare.data.gun.value.AttachmentType
import com.atsuishio.superbwarfare.entity.mixin.ICustomKnockback
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity
import com.atsuishio.superbwarfare.event.ClientEventHandler
import com.atsuishio.superbwarfare.init.ModDamageTypes
import com.atsuishio.superbwarfare.init.ModItems
import com.atsuishio.superbwarfare.init.ModPerks
import com.atsuishio.superbwarfare.init.ModSounds
import com.atsuishio.superbwarfare.item.EnergyStorageItem
import com.atsuishio.superbwarfare.item.ItemScreenProvider
import com.atsuishio.superbwarfare.network.message.receive.ClientIndicatorMessage
import com.atsuishio.superbwarfare.perk.Perk
import com.atsuishio.superbwarfare.perk.PerkInstance
import com.atsuishio.superbwarfare.resource.gun.GunResource
import com.atsuishio.superbwarfare.tools.DamageHandlerKt
import com.atsuishio.superbwarfare.tools.MinecraftUtil
import com.atsuishio.superbwarfare.tools.ParticleTool
import com.atsuishio.superbwarfare.tools.SoundToolKt
import com.atsuishio.superbwarfare.tools.VectorTool
import com.atsuishio.superbwarfare.world.phys.EntityResult
import java.util.ArrayList
import java.util.LinkedHashMap
import java.util.Locale
import java.util.Optional
import java.util.UUID
import java.util.concurrent.atomic.AtomicReference
import java.util.function.Consumer
import kotlin.jvm.internal.Intrinsics
import kotlin.jvm.internal.SourceDebugExtension
import net.minecraft.client.gui.screens.Screen
import net.minecraft.core.BlockPos
import net.minecraft.core.Direction
import net.minecraft.core.Holder
import net.minecraft.core.RegistryAccess
import net.minecraft.core.component.DataComponents
import net.minecraft.network.protocol.Packet
import net.minecraft.network.protocol.game.ClientboundStopSoundPacket
import net.minecraft.resources.ResourceLocation
import net.minecraft.server.level.ServerLevel
import net.minecraft.server.level.ServerPlayer
import net.minecraft.sounds.SoundEvent
import net.minecraft.sounds.SoundEvents
import net.minecraft.sounds.SoundSource
import net.minecraft.util.Mth
import net.minecraft.util.RandomSource
import net.minecraft.world.InteractionHand
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.EntityType
import net.minecraft.world.entity.EquipmentSlot
import net.minecraft.world.entity.EquipmentSlotGroup
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.entity.ai.attributes.AttributeModifier
import net.minecraft.world.entity.ai.attributes.Attributes
import net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation
import net.minecraft.world.entity.player.Player
import net.minecraft.world.entity.projectile.Projectile
import net.minecraft.world.entity.projectile.ProjectileUtil
import net.minecraft.world.inventory.tooltip.TooltipComponent
import net.minecraft.world.item.Item
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.Item.Properties
import net.minecraft.world.item.component.ItemAttributeModifiers
import net.minecraft.world.item.component.ItemAttributeModifiers.Entry
import net.minecraft.world.item.enchantment.Enchantment
import net.minecraft.world.level.ClipContext
import net.minecraft.world.level.Level
import net.minecraft.world.level.ClipContext.Block
import net.minecraft.world.level.ClipContext.Fluid
import net.minecraft.world.level.block.state.BlockState
import net.minecraft.world.phys.BlockHitResult
import net.minecraft.world.phys.EntityHitResult
import net.minecraft.world.phys.Vec3
import net.neoforged.api.distmarker.Dist
import net.neoforged.api.distmarker.OnlyIn
import net.neoforged.neoforge.capabilities.Capabilities.EnergyStorage
import net.neoforged.neoforge.energy.IEnergyStorage
import org.jetbrains.annotations.NotNull
import org.joml.Math
import software.bernie.geckolib.animatable.GeoItem

@SourceDebugExtension(["SMAP\nGunItem.kt\nKotlin\n*S Kotlin\n*F\n+ 1 GunItem.kt\ncom/atsuishio/superbwarfare/item/gun/GunItem\n+ 2 Strings.kt\nkotlin/text/StringsKt__StringsKt\n+ 3 _Collections.kt\nkotlin/collections/CollectionsKt___CollectionsKt\n*L\n1#1,1244:1\n106#2:1245\n78#2,22:1246\n1869#3,2:1268\n*S KotlinDebug\n*F\n+ 1 GunItem.kt\ncom/atsuishio/superbwarfare/item/gun/GunItem\n*L\n731#1:1245\n731#1:1246,22\n900#1:1268,2\n*E\n"])
public abstract class GunItem : Item, ItemScreenProvider, EnergyStorageItem, PropertyModifier<GunData, DefaultGunData> {
   protected final val random: RandomSource

   @JvmField
   @NotNull
   public final val reloadTimeBehaviors: MutableMap<Int, Consumer<GunData>?>

   @JvmField
   @NotNull
   public final val boltTimeBehaviors: MutableMap<Int, Consumer<GunData>?>

   open fun GunItem(properties: Properties) {
      super(properties.stacksTo(1))
      val var10001: RandomSource = RandomSource.create()
      this.random = var10001
      this.reloadTimeBehaviors = LinkedHashMap<>()
      this.boltTimeBehaviors = LinkedHashMap<>()
      this.addReloadTimeBehavior(this.reloadTimeBehaviors)
      this.addBoltTimeBehavior(this.boltTimeBehaviors)
   }

   public override fun getMaxEnergy(stack: ItemStack): Int {
      return if (stack.getItem() is GunItem)
         (GunData.Companion.get$default(GunData.Companion, stack, GunProp.MAX_ENERGY, false, 4, null) as java.lang.Number).intValue()
         else
         0
      }

   public override fun getMaxReceiveEnergy(stack: ItemStack): Int {
      return if (stack.getItem() is GunItem)
         (GunData.Companion.get$default(GunData.Companion, stack, GunProp.MAX_RECEIVE_ENERGY, false, 4, null) as java.lang.Number).intValue()
         else
         -1
      }

   public override fun getMaxExtractEnergy(stack: ItemStack): Int {
      return if (stack.getItem() is GunItem)
         (GunData.Companion.get$default(GunData.Companion, stack, GunProp.MAX_EXTRACT_ENERGY, false, 4, null) as java.lang.Number).intValue()
         else
         -1
      }

   public override fun modifyProperty(modifier: PMC<GunData, DefaultGunData>) {
      val `$this$modifyProperty_u24lambda_u240`: GunProp.Companion = GunProp.Companion
      val data: GunData = modifier.data as GunData
      modifier.set(GunProp.DAMAGE, modifier.get(GunProp.DAMAGE).doubleValue() + this.getCustomDamage(data))
      modifier.set(GunProp.HEADSHOT, modifier.get(GunProp.HEADSHOT).doubleValue() + this.getCustomHeadshot(data))
      modifier.set(GunProp.BYPASSES_ARMOR, modifier.get(GunProp.BYPASSES_ARMOR).doubleValue() + this.getCustomBypassArmor(data))
      modifier.set(GunProp.MAGAZINE, modifier.get(GunProp.MAGAZINE).intValue() + this.getCustomMagazine(data))
      modifier.set(GunProp.DEFAULT_ZOOM, modifier.get(GunProp.DEFAULT_ZOOM).doubleValue() + this.getCustomZoom(data))
      modifier.set(GunProp.RPM, modifier.get(GunProp.RPM).intValue() + this.getCustomRPM(data))
      modifier.set(GunProp.WEIGHT, modifier.get(GunProp.WEIGHT).doubleValue() + this.getCustomWeight(data))
      modifier.set(GunProp.VELOCITY, modifier.get(GunProp.VELOCITY).doubleValue() + this.getCustomVelocity(data))
      modifier.set(GunProp.SOUND_RADIUS, modifier.get(GunProp.SOUND_RADIUS).doubleValue() + this.getCustomSoundRadius(data))
      modifier.set(GunProp.BOLT_ACTION_TIME, modifier.get(GunProp.BOLT_ACTION_TIME).intValue() + this.getCustomBoltActionTime(data))
   }

   public open fun isBarVisible(stack: ItemStack): Boolean {
      if (GunData.Companion.from$default(GunData.Companion, stack, null, 2, null).get(GunProp.MAX_DURABILITY).intValue() > 0) {
         return super.isBarVisible(stack)
      } else {
         val cap: IEnergyStorage = stack.getCapability(EnergyStorage.ITEM) as IEnergyStorage
         return cap != null && cap.getEnergyStored() > 0 && cap.getMaxEnergyStored() > 0
      }
   }

   public open fun getBarWidth(stack: ItemStack): Int {
      val data: GunData = GunData.Companion.from$default(GunData.Companion, stack, null, 2, null)
      if (data.get(GunProp.MAX_DURABILITY).intValue() > 0) {
         return super.getBarWidth(stack)
      } else if (data.get(GunProp.MAX_ENERGY).intValue() > 0) {
         val cap: IEnergyStorage = stack.getCapability(EnergyStorage.ITEM) as IEnergyStorage
         return Math.round(
            (float)(if (cap != null) cap.getEnergyStored() else 0)
               * 13.0F
               / (GunData.Companion.get$default(GunData.Companion, stack, GunProp.MAX_ENERGY, false, 4, null) as java.lang.Number).floatValue()
         )
      } else {
         return super.getBarWidth(stack)
      }
   }

   public open fun getBarColor(stack: ItemStack): Int {
      val data: GunData = GunData.Companion.from$default(GunData.Companion, stack, null, 2, null)
      if (data.get(GunProp.MAX_DURABILITY).intValue() > 0) {
         return super.getBarColor(stack)
      } else {
         val resource: GunResource = GunResource.from(stack)
         if (data.get(GunProp.MAX_ENERGY).intValue() > 0) {
            return this.getEnergyBarColor(resource)
         } else {
            return super.getBarColor(stack)
         }
      }
   }

   public open fun getEnergyBarColor(resource: GunResource): Int {
      return resource.compute().energyBarColor.get()
   }

   public open fun init(data: GunData) {
      if (!this.isInitialized(data)) {
         data.gunDataTag.putUUID("UUID", UUID.randomUUID())
      }
   }

   public open fun isInitialized(data: GunData): Boolean {
      return data.gunDataTag.hasUUID("UUID")
   }

   public open fun canAttackBlock(pState: BlockState, pLevel: Level, pPos: BlockPos, pPlayer: Player): Boolean {
      return false
   }

   public open fun inventoryTick(stack: ItemStack, level: Level, entity: Entity, slot: Int, selected: Boolean) {
      if (stack.getItem() is GunItem && !level.isClientSide) {
         if (level is ServerLevel) {
            GeoItem.getOrAssignId(stack, level as ServerLevel)
         }

         GunData.Companion.from$default(GunData.Companion, stack, null, 2, null)
            .tick(entity, entity is LivingEntity && (entity as LivingEntity).getMainHandItem() == stack)
         }
   }

   public open fun onDroppedByPlayer(stack: ItemStack, player: Player): Boolean {
      player.getInventory().removeItem(stack)
      player.drop(stack, true)
      return false
   }

   public open fun shouldCauseReequipAnimation(oldStack: ItemStack, newStack: ItemStack, slotChanged: Boolean): Boolean {
      return false
   }

   public open fun getDefaultAttributeModifiers(stack: ItemStack): ItemAttributeModifiers {
      val list: ArrayList = ArrayList(super.getDefaultAttributeModifiers(stack).modifiers())
      val data: GunData = GunData.Companion.from$default(GunData.Companion, stack, null, 2, null)
      list.add(
         Entry(
            Attributes.MOVEMENT_SPEED,
            AttributeModifier(SPEED_ID, (double)-0.01F - (double)0.005F * data.get(GunProp.WEIGHT).doubleValue(), Operation.ADD_MULTIPLIED_BASE),
            EquipmentSlotGroup.MAINHAND
         )
      )
      if (data.get(GunProp.MELEE_DAMAGE).doubleValue() > 0.0) {
         list.add(
            Entry(
               Attributes.ATTACK_DAMAGE,
               AttributeModifier(Item.BASE_ATTACK_DAMAGE_ID, data.get(GunProp.MELEE_DAMAGE).doubleValue(), Operation.ADD_VALUE),
               EquipmentSlotGroup.MAINHAND
            )
         )
      }

      return ItemAttributeModifiers(list, true)
   }

   public open fun getTooltipImage(pStack: ItemStack): Optional<TooltipComponent> {
      val var10000: Optional = Optional.of(GunImageComponent(pStack))
      return var10000
   }

   public open fun getGunIcon(stack: ItemStack): ResourceLocation {
      return this.getGunIcon(GunData.Companion.from$default(GunData.Companion, stack, null, 2, null))
   }

   public open fun getGunIcon(data: GunData): ResourceLocation {
      return data.get(GunProp.ICON)
   }

   public open fun isFoil(stack: ItemStack): Boolean {
      return false
   }

   public open fun isEnchantable(stack: ItemStack): Boolean {
      return false
   }

   public open fun supportsEnchantment(stack: ItemStack, enchantment: Holder<Enchantment?>): Boolean {
      return false
   }

   public open fun getMaxDamage(stack: ItemStack): Int {
      val maxDurability: Int = GunData.Companion.from$default(GunData.Companion, stack, null, 2, null).get(GunProp.MAX_DURABILITY).intValue()
      if (maxDurability > 0) {
         if (!stack.has(DataComponents.MAX_DAMAGE) || !stack.has(DataComponents.DAMAGE)) {
            stack.set(DataComponents.MAX_DAMAGE, maxDurability)
            stack.set(DataComponents.DAMAGE, 0)
         }
      } else {
         stack.remove(DataComponents.MAX_DAMAGE)
      }

      return maxDurability
   }

   public open fun isOpenBolt(data: GunData): Boolean {
      return false
   }

   public open fun hasBulletInBarrel(data: GunData): Boolean {
      return false
   }

   public open fun hasCustomBarrel(data: GunData): Boolean {
      return false
   }

   public open val validBarrels: IntArray
      public open get() {
         return intArrayOf(0, 1, 2)
      }


   public open fun hasCustomGrip(data: GunData): Boolean {
      return false
   }

   public open val validGrips: IntArray
      public open get() {
         return intArrayOf(0, 1, 2, 3)
      }


   public open fun hasCustomMagazine(data: GunData): Boolean {
      return false
   }

   public open val validMagazines: IntArray
      public open get() {
         return intArrayOf(0, 1, 2)
      }


   public open fun hasCustomScope(data: GunData): Boolean {
      return false
   }

   public open val validScopes: IntArray
      public open get() {
         return intArrayOf(0, 1, 2, 3)
      }


   public open fun hasCustomStock(data: GunData): Boolean {
      return false
   }

   public open val validStocks: IntArray
      public open get() {
         return intArrayOf(0, 1, 2)
      }


   public open fun hasBipod(data: GunData): Boolean {
      return false
   }

   public open fun hasMeleeAttack(data: GunData): Boolean {
      return data.get(GunProp.MELEE_DAMAGE).doubleValue() > 0.0
   }

   public open fun getCustomDamage(data: GunData): Double {
      return 0.0
   }

   public open fun getCustomHeadshot(data: GunData): Double {
      return 0.0
   }

   public open fun getCustomBypassArmor(data: GunData): Double {
      return 0.0
   }

   public open fun getCustomMagazine(data: GunData): Int {
      return 0
   }

   public open fun getCustomBoltActionTime(data: GunData): Int {
      return 0
   }

   public open fun getCustomZoom(data: GunData): Double {
      return 0.0
   }

   public open fun getCustomRPM(data: GunData): Int {
      return 0
   }

   public open fun getCustomWeight(data: GunData): Double {
      val attachment: Attachment = data.attachment
var var10000: Double
      when (data.attachment.get(AttachmentType.SCOPE)) {
         1 -> var10000 = 0.5
         2 -> var10000 = 1.0
         3 -> var10000 = 1.5
         else -> var10000 = 0.0
      }

      when (attachment.get(AttachmentType.BARREL)) {
         1 -> var10000 = 0.5
         2 -> var10000 = 1.0
         else -> var10000 = 0.0
      }

      when (attachment.get(AttachmentType.MAGAZINE)) {
         1 -> var10000 = 1.0
         2 -> var10000 = 2.0
         else -> var10000 = 0.0
      }

      when (attachment.get(AttachmentType.STOCK)) {
         1 -> var10000 = -2.0
         2 -> var10000 = 1.5
         else -> var10000 = 0.0
      }

      when (attachment.get(AttachmentType.GRIP)) {
         1, 2 -> var10000 = 0.25
         3 -> var10000 = 1.0
         else -> var10000 = 0.0
      }

      return var10000 + var10000 + var10000 + var10000 + var10000
   }

   public open fun getCustomVelocity(data: GunData): Double {
      return 0.0
   }

   public open fun getCustomSoundRadius(data: GunData): Double {
      return if (data.attachment.get(AttachmentType.BARREL) == 2) 0.6 else 1.0
   }

   public open fun canAdjustZoom(data: GunData): Boolean {
      return false
   }

   public open fun canSwitchScope(data: GunData): Boolean {
      return false
   }

   public open fun addReloadTimeBehavior(behaviors: MutableMap<Int, Consumer<GunData>?>?) {
   }

   public open fun addBoltTimeBehavior(behaviors: MutableMap<Int, Consumer<GunData>?>?) {
   }

   public open fun canShoot(data: GunData, shooter: Entity?): Boolean {
      return data.get(GunProp.PROJECTILE_AMOUNT).intValue() > 0
         && !data.overHeat.get()
         && data.get(GunProp.HEAT_PER_SHOOT).doubleValue() <= 100 + data.get(GunProp.HEAT_PER_SHOOT).doubleValue() - data.heat.get()
         && !data.reloading()
         && !data.charging()
         && !data.bolt.needed.get()
         && data.hasEnoughAmmoToShoot(shooter)
      }

   public open fun useSpecialFireProcedure(data: GunData): Boolean {
      return false
   }

   public open fun hideBulletChainBelowShots(): Int {
      return -1
   }

   public open fun whenNoAmmo(data: GunData) {
   }

   public open fun beforeShoot(parameters: ShootParameters) {
      val data: GunData = parameters.data
      val ammoSupplier: Entity = parameters.ammoSupplier
      MinecraftUtil.postEvent(ShootEvent.Pre(parameters))
      if (data.get(GunProp.BOLT_ACTION_TIME).intValue() > 0 && data.hasEnoughAmmoToShoot(ammoSupplier)) {
         data.bolt.needed.set(true)
      }

      if (data.currentAvailableShots(ammoSupplier) <= this.hideBulletChainBelowShots()) {
         data.hideBulletChain.set(true)
      }
   }

   @Deprecated(message = "")
   public fun beforeShoot(shooter: Entity?, level: ServerLevel, shootPosition: Vec3, shootDirection: Vec3, data: GunData, spread: Double, zoom: Boolean) {
   }

   public open fun afterShoot(parameters: ShootParameters) {
      val data: GunData = parameters.data
      val shooter: Entity = parameters.shooter
      val ammoSupplier: Entity = parameters.ammoSupplier
      val level: ServerLevel = parameters.level
      MinecraftUtil.postEvent(ShootEvent.Post(parameters))
      if (!data.useBackpackAmmo()) {
         data.ammo.set(data.ammo.get() - data.get(GunProp.AMMO_COST_PER_SHOOT).intValue())
      } else {
         data.consumeBackupAmmo(ammoSupplier, data.get(GunProp.AMMO_COST_PER_SHOOT).intValue())
      }

      if (!data.hasEnoughAmmoToShoot(ammoSupplier)) {
         data.burstAmount.reset()
      }

      val stack: ItemStack = data.stack()
      if (this.getMaxDamage(stack) > 0) {
         if (shooter is LivingEntity) {
            stack.hurtAndBreak(data.get(GunProp.DURABILITY_PER_SHOOT).intValue(), shooter as LivingEntity, EquipmentSlot.MAINHAND)
         } else {
            stack.hurtAndBreak(data.get(GunProp.DURABILITY_PER_SHOOT).intValue(), level, null, { it: Item ->
            })
         }
      }

      data.closeStrike.set(true)
      if (shooter != null && data.get(GunProp.RECOIL).doubleValue() != 0.0) {
         shooter.setDeltaMovement(shooter.getDeltaMovement().add(shooter.getViewVector(1.0F).scale(-data.get(GunProp.RECOIL).doubleValue())))
      }

      val size: Int = (data.get(GunProp.SHOOT_POS) as ShootPos).positions.size()
      if (size > 0 && !(data.get(GunProp.SHOOT_POS) as ShootPos).boundUpWithAmmoAmount) {
         data.fireIndex.set((data.fireIndex.get() + 1) % size)
      } else {
         data.fireIndex.reset()
      }

      data.clearTempModifications()
   }

   @Deprecated(message = "")
   public fun afterShoot(
      shooter: Entity?,
      level: ServerLevel,
      shootPosition: Vec3,
      shootDirection: Vec3,
      data: GunData,
      spread: Double,
      zoom: Boolean,
      uuid: UUID?
   ) {
   }

   public fun shoot(level: ServerLevel, shootPosition: Vec3, shootDirection: Vec3, data: GunData, spread: Double, zoom: Boolean, uuid: UUID?) {
      this.shoot(ShootParameters(null, null, level, shootPosition, shootDirection, data, spread, zoom, uuid, null))
   }

   public fun shoot(data: GunData, shooter: Entity, spread: Double, zoom: Boolean, uuid: UUID?) {
      val var8: Level = shooter.level()
      val var10000: ServerLevel = var8 as? ServerLevel
      if ((var8 as? ServerLevel) != null) {
         val var10006: Vec3 = Vec3(shooter.getX(), shooter.getEyeY(), shooter.getZ())
         val var10007: Vec3 = shooter.getLookAngle()
         this.shoot(ShootParameters(shooter, shooter, var10000, var10006, var10007, data, spread, zoom, uuid, null))
      }
   }

   public fun shoot(data: GunData, shooter: Entity, spread: Double, zoom: Boolean, uuid: UUID?, pos: Vec3?) {
      val var9: Level = shooter.level()
      val var10000: ServerLevel = var9 as? ServerLevel
      if ((var9 as? ServerLevel) != null) {
         val var10006: Vec3 = Vec3(shooter.getX(), shooter.getEyeY(), shooter.getZ())
         val var10007: Vec3 = shooter.getLookAngle()
         this.shoot(ShootParameters(shooter, shooter, var10000, var10006, var10007, data, spread, zoom, uuid, pos))
      }
   }

   public open fun shoot(parameters: ShootParameters) {
      val data: GunData = parameters.data
      val shooter: Entity = parameters.shooter
      val zoom: Boolean = parameters.zoom
      if (parameters.data.canShoot(parameters.ammoSupplier)) {
         data.item.beforeShoot(parameters)
         val projectileAmount: Int = data.get(GunProp.PROJECTILE_AMOUNT).intValue()

         repeat(projectileAmount) { amount ->
            if (!this.shootBullet(parameters)) {
               return
            }
         }

         if (GunData.selectedFireModeInfo$default(data, null, 1, null).mode === FireMode.BURST) {
            val var10: Int = data.burstAmount.get()
            data.burstAmount.set(if (var10 == 0) data.get(GunProp.BURST_AMOUNT).intValue() - 1 else Math.max(0, var10 - 1))
         }

         data.heat.set(Math.max(data.heat.get() + data.get(GunProp.HEAT_PER_SHOOT).doubleValue(), 0.0))
         if (data.item.enableShootTimer()) {
            data.shootAnimationTimer.set(data.get(GunProp.SHOOT_ANIMATION_TIME).intValue())
            data.shootTimer.set(Math.min(data.shootTimer.get() + 3, 5))
         }

         if (data.heat.get() >= 100.0 && !data.overHeat.get()) {
            data.overHeat.set(true)
            if (shooter is ServerPlayer) {
               val var10000: Player = shooter as Player
               val var10001: Any = ModSounds.OVERHEAT.get()
               SoundToolKt.playLocalSound(var10000, var10001 as SoundEvent, 2.0F, 1.0F)
            }
         }

         this.playFireSounds(data, shooter, zoom)
         data.item.afterShoot(parameters)
         data.save()
      }
   }

   @Deprecated(message = "")
   public fun shoot(shooter: Entity?, level: ServerLevel, shootPosition: Vec3, shootDirection: Vec3, data: GunData, spread: Double, zoom: Boolean, uuid: UUID?) {
   }

   public open fun playFireSounds(data: GunData, shooter: Entity?, zoom: Boolean) {
      if (shooter != null) {
         val pitch: Float = if (data.heat.get() <= 75.0) 1.0F else (float)(1 - 0.02 * Math.abs((double)75 - data.heat.get()))
         if (data.perk.get(Perk.Type.AMMO) === ModPerks.INSTANCE.BEAST_BULLET.get()) {
            shooter.playSound(ModSounds.HENG.get() as SoundEvent, 4.0F, pitch)
         }

         val soundRadius: Float = (float)data.get(GunProp.SOUND_RADIUS).doubleValue()
         val soundInfo: SoundInfo = data.get(GunProp.SOUND_INFO)
         val isSilent: Boolean = data.attachment.get(AttachmentType.BARREL) == 2
         val sound3p: SoundEvent = if (isSilent) soundInfo.fire3PSilent else soundInfo.fire3P
         if (sound3p != null) {
            shooter.playSound(sound3p, soundRadius * 0.4F, pitch)
         }

         val soundFar: SoundEvent = if (isSilent) soundInfo.fire3PFarSilent else soundInfo.fire3PFar
         if (soundFar != null) {
            shooter.playSound(soundFar, soundRadius * 0.7F, pitch)
         }

         val soundVeryFar: SoundEvent = if (isSilent) soundInfo.fire3PVeryFarSilent else soundInfo.fire3PVeryFar
         if (soundVeryFar != null) {
            shooter.playSound(soundVeryFar, soundRadius, pitch)
         }
      }
   }

   public fun onFireKeyPress(data: GunData, player: Player, zoom: Boolean) {
      if (data.reload.prepareTimer.get() == 0 && data.reloading() && data.hasEnoughAmmoToShoot(player as Entity)) {
         data.forceStop.set(true)
      }

      if (player is ServerPlayer && data.stack.is(ModItems.QL_1031.get() as Item) && GunData.selectedFireModeInfo$default(data, null, 1, null).name == "Hold") {
         (player as ServerPlayer).connection.send(ClientboundStopSoundPacket(Mod.Companion.loc("ql_1031_discharge"), SoundSource.PLAYERS) as Packet)
      }
   }

   public open fun onFireKeyRelease(data: GunData, player: Player, power: Double, zoom: Boolean) {
      if (player is ServerPlayer && data.get(GunProp.SEEK_TYPE) === SeekType.HOLD_FIRE) {
         val origin: java.lang.String = data.stack.getItem().getDescriptionId()
         val var10000: java.lang.String = origin.substring(StringsKt.lastIndexOf$default(origin, ".", 0, false, 6, null) + 1)
         (player as ServerPlayer).connection.send(ClientboundStopSoundPacket(Mod.Companion.loc("$var10000_lock"), SoundSource.PLAYERS) as Packet)
      }

      if (player is ServerPlayer && data.stack.is(ModItems.QL_1031.get() as Item) && GunData.selectedFireModeInfo$default(data, null, 1, null).name == "Hold") {
         (player as ServerPlayer).connection.send(ClientboundStopSoundPacket(Mod.Companion.loc("ql_1031_charge"), SoundSource.PLAYERS) as Packet)
      }
   }

   public open fun shootBullet(parameters: ShootParameters): Boolean {
      val data: GunData = parameters.data
      val level: ServerLevel = parameters.level
      val shootPosition: Vec3 = parameters.shootPosition
      val shootDirection: Vec3 = parameters.shootDirection
      val shooter: Entity = parameters.shooter
      val zoom: Boolean = parameters.zoom
      val spread: Double = parameters.spread
      val uuid: UUID = parameters.targetEntityUUID
      val targetPos: Vec3 = parameters.targetPos
      val stack: ItemStack = parameters.data.stack
      val projectileInfo: ProjectileInfo = parameters.data.get(GunProp.PROJECTILE)
      val projectileType: java.lang.String = projectileInfo.itemId
      val damage: java.lang.CharSequence = projectileType
      var velocity: Int = 0
      var bypassArmorRate: Int = damage.length() - 1
      var `startFound$iv$iv`: Boolean = false

      while (velocity <= bypassArmorRate) {
         val var42: Boolean = Intrinsics.compare(damage.charAt(if (!`startFound$iv$iv`) velocity else bypassArmorRate), 32) <= 0
         if (!`startFound$iv$iv`) {
            if (!var42) {
               `startFound$iv$iv` = true
            } else {
               velocity++
            }
         } else {
            if (!var42) {
               break
            }

            bypassArmorRate--
         }
      }

      val var10000: java.lang.String = damage.subSequence(velocity, bypassArmorRate + 1).toString().toLowerCase(Locale.ROOT)
      if (var10000 == "empty") {
         return true
      } else if (var10000 == "ray") {
         return this.shootRay(parameters)
      } else {
         val var37: Double = data.get(GunProp.HEADSHOT).doubleValue()
         val var38: Double = data.get(GunProp.DAMAGE).doubleValue()
         var var39: Float = (float)data.get(GunProp.VELOCITY).doubleValue()
         val var40: Double = data.get(GunProp.BYPASSES_ARMOR).doubleValue()
         if (VectorTool.isInLiquid(level as Level, shootPosition)) {
            var39 = 2 + 0.05F * var39
         }

         val var43: AtomicReference = AtomicReference()
         EntityType.byString(projectileType).ifPresent({ p0: Any ->
            `$tmp0`(p0)
         })
         val var44: Entity = var43.get() as Entity
         if (var44 == null) {
            Mod.LOGGER.warn("Failed to create projectile entity {}", projectileType)
            return false
         } else {
            for (y in GunData.PERK_TYPES) {
               for (vec3 in data.perk.getInstances(y)) {
                  (vec3 as PerkInstance).perk.modifyProjectile(data, vec3 as PerkInstance, var44)
               }
            }

            val var45: Entity = if (shooter != null) shooter.getRootVehicle() else null
            if (var45 != null && data.get(GunProp.ADD_SHOOTER_DELTA_MOVEMENT)) {
               var39 = (float)(var45.getDeltaMovement().length() * data.get(GunProp.VELOCITY).doubleValue())
            }

            val var46: Double = shootDirection.x
            val var47: Double = shootDirection.y
            val var48: Double = shootDirection.z
            var44.setPos(shootPosition.x, shootPosition.y, shootPosition.z)
            if (var44 is Projectile) {
               (var44 as Projectile).shoot(var46, var47, var48, var39, (float)spread)
            } else {
               val var49: RandomSource = RandomSource.create()
               val var50: Vec3 = Vec3(var46, var47, var48)
                  .normalize()
                  .add(var49.triangle(0.0, 0.0172275 * spread), var49.triangle(0.0, 0.0172275 * spread), var49.triangle(0.0, 0.0172275 * spread))
                  .scale((double)var39)
                  var44.setDeltaMovement(var50)
               var44.hasImpulse = true
               val var51: Double = var50.horizontalDistance()
               var44.setYRot((float)(Mth.atan2(var50.x, var50.z) * (double)180.0F / (double)(float) java.lang.Math.PI))
               var44.setXRot((float)(Mth.atan2(var50.y, var51) * (double)180.0F / (double)(float) java.lang.Math.PI))
               var44.yRotO = var44.getYRot()
               var44.xRotO = var44.getXRot()
            }

            level.addFreshEntity(var44)
            return true
         }
      }
   }

   @Deprecated(message = "")
   public fun shootBullet(
      shooter: Entity?,
      level: ServerLevel,
      shootPosition: Vec3,
      shootDirection: Vec3,
      data: GunData,
      spread: Double,
      zoom: Boolean,
      uuid: UUID?
   ): Boolean {
      return false
   }

   public open fun shootRay(parameters: ShootParameters): Boolean {
      val shooter: Entity = parameters.shooter
      val level: ServerLevel = parameters.level
      val data: GunData = parameters.data
      val shootPosition: Vec3 = parameters.shootPosition
      val shootDirection: Vec3 = parameters.shootDirection
      if (parameters.shooter == null) {
         return false
      } else {
         val range: Int = parameters.data.get(GunProp.RANGE).intValue()
         var target: Entity = null
         val distance: Double = range * range
         val blockHitResult: BlockHitResult = shooter.level()
            .clip(ClipContext(shootPosition, shootPosition.add(shootDirection.scale((double)range)), Block.VISUAL, Fluid.NONE, shooter))
            val state: BlockState = level.getBlockState(blockHitResult.getBlockPos())
         var pos: Vec3 = null
         if (state.canOcclude()) {
            pos = blockHitResult.getLocation()
         }

         val entityHitResult: EntityHitResult = ProjectileUtil.getEntityHitResult(
            shooter,
            shootPosition,
            shootPosition.add(shootDirection.x * (double)range, shootDirection.y * (double)range, shootDirection.z * (double)range),
            shooter.getBoundingBox().expandTowards(shootDirection.scale((double)range)).inflate(1.0),
            { p: Entity ->
               !p.isSpectator() && p.isAlive() && !(p == `$shooter`) && !(p == `$shooter`.getVehicle())
            },
            distance
         )
         var hitPos: Vec3 = null
         if (entityHitResult != null) {
            hitPos = entityHitResult.getLocation()
            target = entityHitResult.getEntity()
         }

         if (pos != null && hitPos != null) {
            if (shootPosition.distanceToSqr(pos) < shootPosition.distanceToSqr(hitPos)) {
               this.onRayHitBlock(shooter, level, target, data, shootDirection, blockHitResult, pos)
            } else {
               this.rayHitEntity(shooter, target, level, data, hitPos, shootPosition, shootDirection)
            }

            return true
         } else {
            val var20: Entity = shooter.getVehicle()
            val vehicle: VehicleEntity = var20 as? VehicleEntity
            if ((var20 as? VehicleEntity) != null) {
               vehicle.laserLength = (float)range
               vehicle.laserScale = (float)data.get(GunProp.SHOOT_ANIMATION_TIME).intValue()
            }

            if (hitPos != null) {
               this.rayHitEntity(shooter, target, level, data, hitPos, shootPosition, shootDirection)
               return true
            } else if (pos != null) {
               this.onRayHitBlock(shooter, level, target, data, shootDirection, blockHitResult, pos)
               return true
            } else {
               return true
            }
         }
      }
   }

   protected fun rayHitEntity(shooter: Entity?, target: Entity?, level: ServerLevel, data: GunData, hitPos: Vec3, shootPosition: Vec3?, shootDirection: Vec3?) {
      if (target != null && target.isAlive()) {
         val hitBoxPos: Vec3 = hitPos.subtract(target.position())
         val var10000: GunItem.Companion = Companion
         this.onRayHitEntity(shooter, level, data, var10000.getEntityResult(target, hitBoxPos, hitPos), shootPosition, shootDirection)
      }
   }

   public open fun onRayHitBlock(shooter: Entity?, level: ServerLevel, target: Entity?, data: GunData, shootDirection: Vec3?, result: BlockHitResult, pos: Vec3) {
      val blockPos: BlockPos = result.getBlockPos()
      if (target == null) {
         val var10002: Direction = result.getDirection()
         ParticleTool.sendParticle(level, BulletDecalOption(var10002, blockPos, 0.0F, 0.0F, 0.0F, 28, null), pos.x, pos.y, pos.z, 1, 0.0, 0.0, 0.0, 0.0, true)
      }

      level.playSound(
         null,
         pos.x,
         pos.y,
         pos.z,
         this.getRayHitBlockSound(data),
         SoundSource.BLOCKS,
         0.7F,
         (float)(((double)2 * Math.random() - (double)1) * (double)0.05F + (double)1.0F)
      )
   }

   public open fun getRayHitBlockSound(data: GunData): SoundEvent {
      val var10000: SoundEvent = SoundEvents.EMPTY
      return var10000
   }

   public open fun getRayHitEntitySound(data: GunData): SoundEvent {
      val var10000: SoundEvent = SoundEvents.EMPTY
      return var10000
   }

   public open fun onRayHitEntity(shooter: Entity?, level: ServerLevel, data: GunData, result: EntityResult, shootPosition: Vec3?, shootDirection: Vec3?) {
      val target: Entity = result.entity
      val damage: Float = (float)data.get(GunProp.DAMAGE).doubleValue()
      val headshot: Float = (float)data.get(GunProp.HEADSHOT).doubleValue()
      var type: Int = 0
      if (target is LivingEntity) {
         val iCustomKnockback: ICustomKnockback = ICustomKnockback.Companion.getInstance(target as LivingEntity)
         iCustomKnockback.superbWarfare$setKnockbackStrength(0.0)
         if (result.headshot) {
            val var10001: RegistryAccess = level.registryAccess()
            DamageHandlerKt.forceHurt(target, ModDamageTypes.causeLaserHeadshotDamage(var10001, null, shooter), damage * headshot)
            type = 1
         } else if (result.legShot) {
            val var12: RegistryAccess = level.registryAccess()
            DamageHandlerKt.forceHurt(target, ModDamageTypes.causeLaserDamage(var12, null, shooter), damage * 0.5F)
         } else {
            val var13: RegistryAccess = level.registryAccess()
            DamageHandlerKt.forceHurt(target, ModDamageTypes.causeLaserDamage(var13, null, shooter), damage)
         }

         target.invulnerableTime = 0
         iCustomKnockback.superbWarfare$resetKnockbackStrength()
      } else {
         if (result.headshot) {
            val var14: RegistryAccess = level.registryAccess()
            DamageHandlerKt.forceHurt(target, ModDamageTypes.causeLaserHeadshotDamage(var14, null, shooter), damage * headshot)
            type = 1
         } else if (result.legShot) {
            val var15: RegistryAccess = level.registryAccess()
            DamageHandlerKt.forceHurt(target, ModDamageTypes.causeLaserDamage(var15, null, shooter), damage * 0.5F)
         } else {
            val var16: RegistryAccess = level.registryAccess()
            DamageHandlerKt.forceHurt(target, ModDamageTypes.causeLaserDamage(var16, null, shooter), damage)
         }

         if (target is VehicleEntity) {
            type = 3
         }
      }

      if (shooter is ServerPlayer) {
         (shooter as ServerPlayer)
            .level()
            .playSound(
               null,
               (shooter as ServerPlayer).blockPosition(),
               if (result.headshot) ModSounds.HEADSHOT.get() as SoundEvent else ModSounds.INDICATION.get() as SoundEvent,
               SoundSource.VOICE,
               0.1F,
               1.0F
            )
            MinecraftUtil.sendPacket(shooter as Player, ClientIndicatorMessage(type, 5))
      }

      level.playSound(
         null,
         result.hitVec.x,
         result.hitVec.y,
         result.hitVec.z,
         this.getRayHitEntitySound(data),
         SoundSource.PLAYERS,
         0.7F,
         (float)(((double)2 * Math.random() - (double)1) * (double)0.05F + (double)1.0F)
      )
   }

   protected fun randomVec(vec3: Vec3, spread: Double): Vec3 {
      return VectorTool.INSTANCE.randomSpreadVec(this.random, vec3, spread)
   }

   public open fun canEditAttachments(data: GunData): Boolean {
      return data.get(GunProp.AMMO_CONSUMER).size() > 1
   }

   public open fun enableShootTimer(): Boolean {
      return false
   }

   public open fun onChangeSlot(data: GunData, ammoSupplier: Entity) {
      if (data.get(GunProp.WITHDRAW_AMMO_WHEN_CHANGE_SLOT)) {
         data.withdrawAmmo(ammoSupplier)
      }
   }

   @OnlyIn(Dist.CLIENT)
   public override fun getItemScreen(stack: ItemStack, player: Player, hand: InteractionHand): Screen? {
      return if (ClientEventHandler.canOpenEditScreen(stack, hand)
            && stack.getItem() is GunItem
            && this.canEditAttachments(GunData.Companion.from$default(GunData.Companion, stack, null, 2, null)))
         WeaponEditScreen(stack)
         else
         null
      }

   public open fun tick(shooter: Entity?, data: GunData, inMainHand: Boolean) {
   }

   public open fun getDefaultData(data: GunData): DefaultGunData {
      return GunData.Companion.getDefault(data.id)
   }

   public open fun getEnergyProvider(data: GunData, ammoSupplier: Entity?): IEnergyStorage? {
      return data.stack.getCapability(EnergyStorage.ITEM) as IEnergyStorage
   }

   public companion object {
      private final val SPEED_ID: ResourceLocation

      protected fun getEntityResult(target: Entity, hitBoxPos: Vec3, hitPos: Vec3): EntityResult {
         var headshot: Boolean = false
         var legShot: Boolean = false
         val eyeHeight: Float = target.getEyeHeight()
         val bodyHeight: Float = target.getBbHeight()
         if (target is LivingEntity) {
            if (eyeHeight - 0.25 < hitBoxPos.y && hitBoxPos.y < eyeHeight + 0.3) {
               headshot = true
            }

            if (hitBoxPos.y < 0.33 * bodyHeight) {
               legShot = true
            }
         }

         return EntityResult(target, hitPos, headshot, legShot)
      }
   }
}
