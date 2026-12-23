package com.atsuishio.superbwarfare.item.gun

import com.atsuishio.superbwarfare.data.ObjectToList
import com.atsuishio.superbwarfare.data.StringToObject
import com.atsuishio.superbwarfare.data.gun.AmmoConsumer
import com.atsuishio.superbwarfare.data.gun.DefaultGunData
import com.atsuishio.superbwarfare.data.gun.GunData
import com.atsuishio.superbwarfare.data.gun.ProjectileInfo
import com.atsuishio.superbwarfare.data.gun.ShootPos
import java.util.ArrayList
import kotlin.jvm.internal.SourceDebugExtension
import net.minecraft.ChatFormatting
import net.minecraft.network.chat.Component
import net.minecraft.network.chat.MutableComponent
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.TooltipFlag
import net.minecraft.world.item.Item.Properties
import net.minecraft.world.item.Item.TooltipContext
import org.jetbrains.annotations.NotNull

@SourceDebugExtension(["SMAP\nEmptyGunItem.kt\nKotlin\n*S Kotlin\n*F\n+ 1 EmptyGunItem.kt\ncom/atsuishio/superbwarfare/item/gun/EmptyGunItem\n+ 2 fake.kt\nkotlin/jvm/internal/FakeKt\n*L\n1#1,143:1\n1#2:144\n*E\n"])
public class EmptyGunItem : GunItem(Properties()) {
   public open fun appendHoverText(stack: ItemStack, context: TooltipContext, tooltipComponents: MutableList<Component>, tooltipFlag: TooltipFlag) {
      val var10001: MutableComponent = Component.translatable("des.superbwarfare.empty_gun").withStyle(ChatFormatting.RED)
      tooltipComponents.add(var10001)
   }

   public override fun getDefaultData(data: GunData): DefaultGunData {
      return EMPTY_GUN_DATA
   }

   @JvmStatic
   fun {
      val var0: DefaultGunData = DefaultGunData()
      var0.itemId = "superbwarfare:empty_gun"
      var0.isDefaultData = true
      var0.maxDurability = 0
      var0.durabilityPerShoot = 0
      var0.maxEnergy = 0
      var0.maxReceiveEnergy = 0
      var0.maxExtractEnergy = 0
      var0.recoilX = 0.0
      var0.recoilY = 0.0
      var0.recoil = 0.0
      var0.recoilTime = 0
      var0.recoilForce = 0.0F
      var0.shootShake = null
      var0.defaultZoom = 0.0
      var0.minZoom = 0.0
      var0.maxZoom = 0.0
      var0.spread = 0.0
      var0.damage = 0.0
      var0.headshot = 0.0
      var0.velocity = 0.0
      var0.magazine = 0
      var0.range = 0
      var0.meleeDamage = 0.0
      var0.meleeDuration = 0
      var0.meleeDamageTime = 0
      var0.meleeAngle = 0
      var0.meleeRange = 0.0
      val var3: ProjectileInfo = ProjectileInfo()
      var3.itemId = "empty"
      var0.projectile = StringToObject<>(var3)
      val var14: ShootPos = ShootPos()
      var14.positions = ArrayList<>()
      var14.directions = ArrayList<>()
      var0.shootPos = var14
      var0.seekWeaponInfo = null
      var0.projectileDummyInfo = null
      var0.ammoCostPerShoot = 0
      var0.projectileAmount = 0
      var0.weight = 0.0
      var0.defaultFireMode = ""
      var0.availableFireModes = ObjectToList<>()
      var0.reloadTypes = SetsKt.emptySet()
      var0.seekType = null
      var0.autoReload = null
      var0.withdrawAmmoWhenChangeSlot = false
      var0.zoomReload = false
      var0.clearHoldProgressAfterShoot = false
      var0.burstAmount = 0
      var0.bypassesArmor = 0.0
      val var15: Array<StringToObject> = arrayOfNulls(1)
      val var17: AmmoConsumer = AmmoConsumer()
      var17.ammo = "empty"
      var17.init()
      var15[0] = StringToObject<>(var17)
      var0.ammoConsumers = ObjectToList<>(CollectionsKt.mutableListOf(var15))
      var0.useNacelleCamera = false
      var0.normalReloadTime = 0
      var0.emptyReloadTime = 0
      var0.boltActionTime = 0
      var0.prepareTime = 0
      var0.prepareLoadTime = 0
      var0.prepareAmmoLoadTime = 0
      var0.prepareEmptyTime = 0
      var0.iterativeTime = 0
      var0.iterativeAmmoLoadTime = 0
      var0.iterativeLoadAmount = 0
      var0.finishTime = 0
      var0.burstCooldown = 0
      var0.soundRadius = 0.0
      var0.rpm = 0
      var0.explosionDamage = 0.0
      var0.explosionRadius = 0.0
      var0.gravity = 0.0
      var0.shootDelay = 0
      var0.shootDelayTime = 0
      var0.heatPerShoot = 0.0
      var0.availablePerks = ObjectToList<>()
      var0.naturalCooldown = 0.0
      var0.inWaterCooldownRate = 0.0
      var0.inSnowCooldownRate = 0.0
      var0.inFireCooldownRate = 0.0
      var0.inLavaCooldownRate = 0.0
      var0.zoomSpreadRate = 0.0
      var0.seekTime = 0
      var0.seekAngle = 0.0
      var0.seekRange = 0.0
      var0.maxGuidedRange = 0.0
      var0.canGuidedByRadar = false
      var0.affectedByStealthTarget = false
      var0.minTargetHeight = 0.0
      var0.maxTargetHeight = 0.0
      var0.shootAnimationTime = 0
      var0.spreadAmount = 0
      var0.spreadAngle = 0
      var0.apDurability = 0
      var0.projectileLife = 0
      var0.addShooterDeltaMovement = false
      var0.underwaterMotionScale = 0.0F
      var0.explosionDestroy = false
      EMPTY_GUN_DATA = var0
   }

   public companion object {
      public const val EMPTY_GUN_ID: String = "superbwarfare:empty_gun"

      @JvmField
      @NotNull
      public final val EMPTY_GUN_DATA: DefaultGunData
   }
}
