package com.atsuishio.superbwarfare.client.overlay

import com.atsuishio.superbwarfare.Mod
import com.atsuishio.superbwarfare.client.RenderHelper
import com.atsuishio.superbwarfare.config.client.DisplayConfig
import com.atsuishio.superbwarfare.config.client.KillMessageConfig
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity
import com.atsuishio.superbwarfare.event.KillMessageHandler
import com.atsuishio.superbwarfare.init.ModDamageTypes
import com.atsuishio.superbwarfare.item.gun.GunItem
import com.atsuishio.superbwarfare.tools.DamageTypeTool
import com.atsuishio.superbwarfare.tools.LivingKillRecord
import com.mojang.blaze3d.platform.GlStateManager.DestFactor
import com.mojang.blaze3d.platform.GlStateManager.SourceFactor
import com.mojang.blaze3d.systems.RenderSystem
import java.util.Optional
import kotlin.jvm.internal.SourceDebugExtension
import kotlin.jvm.internal.Ref.ObjectRef
import net.minecraft.client.Minecraft
import net.minecraft.client.gui.Font
import net.minecraft.client.gui.GuiGraphics
import net.minecraft.core.RegistryAccess
import net.minecraft.network.chat.Component
import net.minecraft.resources.ResourceKey
import net.minecraft.resources.ResourceLocation
import net.minecraft.world.damagesource.DamageTypes
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.entity.OwnableEntity
import net.minecraft.world.entity.player.Player
import net.minecraft.world.item.Item
import net.minecraft.world.item.ItemStack
import net.neoforged.api.distmarker.Dist
import net.neoforged.api.distmarker.OnlyIn
import top.theillusivec4.curios.api.CuriosApi

@OnlyIn(Dist.CLIENT)
@SourceDebugExtension(["SMAP\nKillMessageOverlay.kt\nKotlin\n*S Kotlin\n*F\n+ 1 KillMessageOverlay.kt\ncom/atsuishio/superbwarfare/client/overlay/KillMessageOverlay\n+ 2 ArraysJVM.kt\nkotlin/collections/ArraysKt__ArraysJVMKt\n*L\n1#1,468:1\n37#2,2:469\n*S KotlinDebug\n*F\n+ 1 KillMessageOverlay.kt\ncom/atsuishio/superbwarfare/client/overlay/KillMessageOverlay\n*L\n86#1:469,2\n*E\n"])
public object KillMessageOverlay : CommonOverlay("kill_message") {
   private final val HEADSHOT: ResourceLocation = Mod.Companion.loc("textures/overlay/damage_types/headshot.png")
   private final val KNIFE: ResourceLocation = Mod.Companion.loc("textures/overlay/damage_types/knife.png")
   private final val EXPLOSION: ResourceLocation = Mod.Companion.loc("textures/overlay/damage_types/explosion.png")
   private final val CLAYMORE: ResourceLocation = Mod.Companion.loc("textures/overlay/damage_types/claymore.png")
   private final val GENERIC: ResourceLocation = Mod.Companion.loc("textures/overlay/damage_types/generic.png")
   private final val BEAST: ResourceLocation = Mod.Companion.loc("textures/overlay/damage_types/beast.png")
   private final val SHOCK: ResourceLocation = Mod.Companion.loc("textures/overlay/damage_types/shock.png")
   private final val BURN: ResourceLocation = Mod.Companion.loc("textures/overlay/damage_types/burn.png")
   private final val DRONE: ResourceLocation = Mod.Companion.loc("textures/overlay/damage_types/drone.png")
   private final val LASER: ResourceLocation = Mod.Companion.loc("textures/overlay/damage_types/laser.png")
   private final val VEHICLE: ResourceLocation = Mod.Companion.loc("textures/overlay/damage_types/vehicle_strike.png")

   public override fun shouldRender(): Boolean {
      return super.shouldRender() && KillMessageConfig.SHOW_KILL_MESSAGE.get() as java.lang.Boolean && !KillMessageHandler.INSTANCE.QUEUE.isEmpty()
   }

   public override fun RenderContext.render() {
      val pos: KillMessageConfig.KillMessagePosition = KillMessageConfig.KILL_MESSAGE_POSITION.get() as KillMessageConfig.KillMessagePosition
var posY: Float = 0.0F
var left: Boolean = false
var bottom: Boolean = false
var var12: Int
      when (if (pos == null) -1 else KillMessageOverlay.WhenMappings.$EnumSwitchMapping$0[pos.ordinal()]) {
         1 -> {
            val var25: Any = KillMessageConfig.KILL_MESSAGE_MARGIN_X.get()
            var12 = (var25 as java.lang.Number).intValue()
            posY = (KillMessageConfig.KILL_MESSAGE_MARGIN_Y.get() as java.lang.Number).intValue()
            left = true
         }
         2 -> {
            val var24: Int = `$this$render`.screenWidth
            val var32: Any = KillMessageConfig.KILL_MESSAGE_MARGIN_X.get()
            var12 = var24 - (var32 as java.lang.Number).intValue()
            posY = (KillMessageConfig.KILL_MESSAGE_MARGIN_Y.get() as java.lang.Number).intValue()
         }
         3 -> {
            val var22: Any = KillMessageConfig.KILL_MESSAGE_MARGIN_X.get()
            var12 = (var22 as java.lang.Number).intValue()
            val var23: Int = `$this$render`.screenHeight
            val var31: Any = KillMessageConfig.KILL_MESSAGE_MARGIN_Y.get()
            posY = var23 - (var31 as java.lang.Number).intValue() - 10
            left = true
            bottom = true
         }
         4 -> {
            var var10000: Int = `$this$render`.screenWidth
            var var10001: Any = KillMessageConfig.KILL_MESSAGE_MARGIN_X.get()
            var12 = var10000 - (var10001 as java.lang.Number).intValue()
            var10000 = `$this$render`.screenHeight
            var10001 = KillMessageConfig.KILL_MESSAGE_MARGIN_Y.get()
            posY = var10000 - (var10001 as java.lang.Number).intValue() - 10
            bottom = true
         }
         else -> throw NoWhenBranchMatchedException()
      }

      val arr: Array<LivingKillRecord> = KillMessageHandler.INSTANCE.QUEUE.toArray(arrayOfNulls(0))
      var var26: LivingKillRecord = arr[0]
      if (var26.freeze) {
         for (playerKillRecord in arr) {
            playerKillRecord.freeze = false
         }
      }

      if (var26.tick >= 80 && arr.length > 1) {
         val var27: Int = var26.tick
         val var33: LivingKillRecord = arr[1]
         if (var27 - var33.tick < (if (var26.fastRemove) 2 else 20)) {
            val var28: LivingKillRecord = arr[1]
            var28.fastRemove = true
            var26.fastRemove = true
            var var16: Int = 1

            for (var19 in arr.length..var16) {
               var26 = arr[var16]
               var26.freeze = true
            }
         }
      }

      for (var20 in KillMessageHandler.INSTANCE.QUEUE) {
         posY = this.renderKillMessages(
            var20, `$this$render`.guiGraphics, `$this$render`.deltaTracker.getGameTimeDeltaPartialTick(true), var12, posY, left, bottom
         )
      }
   }

   private fun renderKillMessages(
      record: LivingKillRecord,
      guiGraphics: GuiGraphics,
      partialTick: Float,
      width: Int,
      baseTop: Float,
      left: Boolean,
      bottom: Boolean
   ): Float {
      val font: Font = Minecraft.getInstance().font
      val target: Entity = record.target
      val targetName: java.lang.String = this.getTargetName(target)
      val targetNameWidth: Int = font.width(targetName)
      guiGraphics.pose().pushPose()
      RenderSystem.disableDepthTest()
      RenderSystem.depthMask(false)
      RenderSystem.enableBlend()
      RenderSystem.blendFuncSeparate(SourceFactor.ONE, DestFactor.ONE, SourceFactor.ONE, DestFactor.ONE)
      if (record.tick < 3) {
         guiGraphics.pose().translate(((float)(3 - record.tick) - partialTick) * (float)33 * (float)(if (left) -1 else 1), 0.0F, 0.0F)
      }

      val var18: Float
      if (record.tick >= 80) {
         val attackerName: Float = (float)Math.pow((double)(((float)record.tick + partialTick - (float)80) / (float)(if (record.fastRemove) 2 else 20)), 5.0)
         guiGraphics.pose().translate(attackerName * (float)100 * (float)(if (left) -1 else 1), 0.0F, 0.0F)
         guiGraphics.setColor(1.0F, 1.0F, 1.0F, (float)1 - attackerName)
         var18 = baseTop + 10 * (1 - attackerName) * (if (bottom) -1 else 1)
      } else {
         var18 = baseTop + 10 * (if (bottom) -1 else 1)
      }

      if (!left) {
         var var19: Float = width - targetNameWidth - 10.0F
         guiGraphics.drawString(Minecraft.getInstance().font, targetName, (float)(width - targetNameWidth) - 10.0F, baseTop, target.getTeamColor(), false)
         if (target is LivingEntity && this.shouldRenderDogTagIcon(target as LivingEntity)) {
            var19 -= 14.0F
            this.renderDogTagIcon(guiGraphics, target as LivingEntity, var19, baseTop - 0.5F)
         }

         val var24: ResourceLocation = this.getDamageTypeIcon(record)
         if (var24 != null) {
            var19 -= 18.0F
            RenderHelper.preciseBlit(guiGraphics, var24, var19, baseTop - (float)2, 0.0F, 0.0F, 12.0F, 12.0F, 12.0F, 12.0F)
         }

         val currentWeaponIcon: ResourceLocation = this.getWeaponIcon(record)
         if (currentWeaponIcon != null) {
            var19 -= 36.0F
            RenderHelper.preciseBlit(guiGraphics, currentWeaponIcon, var19, baseTop, 0.0F, 0.0F, 32.0F, 8.0F, -32.0F, 8.0F)
         }

         val damageTypeIcon: java.lang.String = this.getEntityName(record.attacker as Entity)
         var19 = var19 - (font.width(damageTypeIcon) + 6)
         guiGraphics.drawString(Minecraft.getInstance().font, damageTypeIcon, var19, baseTop, record.attacker.getTeamColor(), false)
         if (this.shouldRenderDogTagIcon(record.attacker)) {
            this.renderDogTagIcon(guiGraphics, record.attacker, var19 - 14.0F, baseTop - 0.5F)
         }
      } else {
         var var22: Float = width + 10.0F
         if (this.shouldRenderDogTagIcon(record.attacker)) {
            this.renderDogTagIcon(guiGraphics, record.attacker, var22, baseTop - 0.5F)
            var22 += 14.0F
         }

         val var25: java.lang.String = this.getEntityName(record.attacker as Entity)
         guiGraphics.drawString(Minecraft.getInstance().font, var25, var22, baseTop, record.attacker.getTeamColor(), false)
         var22 = var22 + (font.width(var25) + 6)
         val var26: ResourceLocation = this.getWeaponIcon(record)
         if (var26 != null) {
            RenderHelper.preciseBlit(guiGraphics, var26, var22, baseTop, 0.0F, 0.0F, 32.0F, 8.0F, -32.0F, 8.0F)
            var22 += 36.0F
         }

         val var27: ResourceLocation = this.getDamageTypeIcon(record)
         if (var27 != null) {
            RenderHelper.preciseBlit(guiGraphics, var27, var22, baseTop - (float)2, 0.0F, 0.0F, 12.0F, 12.0F, 12.0F, 12.0F)
            var22 += 18.0F
         }

         if (target is LivingEntity && this.shouldRenderDogTagIcon(target as LivingEntity)) {
            this.renderDogTagIcon(guiGraphics, target as LivingEntity, var22, baseTop - 0.5F)
            var22 += 14.0F
         }

         guiGraphics.drawString(Minecraft.getInstance().font, targetName, var22, baseTop, target.getTeamColor(), false)
      }

      RenderSystem.defaultBlendFunc()
      RenderSystem.disableBlend()
      RenderSystem.depthMask(true)
      RenderSystem.enableDepthTest()
      guiGraphics.setColor(1.0F, 1.0F, 1.0F, 1.0F)
      guiGraphics.pose().popPose()
      return var18
   }

   private fun getDamageTypeIcon(record: LivingKillRecord): ResourceLocation? {
      var var4: ResourceLocation
      if (record.headshot) {
         var4 = HEADSHOT
      } else {
         val item: ItemStack = record.attacker.getMainHandItem()
         val var10000: ResourceKey = record.damageType
         val var10001: RegistryAccess = record.target.level().registryAccess()
         if (DamageTypeTool.isCompatGunDamage(var10000, var10001) && (item.getItem() is GunItem || item.getDescriptionId() == "tacz:modern_kinetic_gun")) {
            var4 = null
            if (record.damageType === ModDamageTypes.PROJECTILE_HIT) {
               var4 = GENERIC
            } else if (record.damageType === ModDamageTypes.LASER || record.damageType === ModDamageTypes.LASER_HEADSHOT) {
               var4 = LASER
            }
         } else if (record.damageType === DamageTypes.EXPLOSION
            || record.damageType === DamageTypes.PLAYER_EXPLOSION
            || record.damageType === ModDamageTypes.PROJECTILE_EXPLOSION
            || record.damageType === DamageTypes.FIREWORKS
            || record.damageType === ModDamageTypes.CUSTOM_EXPLOSION) {
            var4 = EXPLOSION
         } else if (record.damageType === DamageTypes.PLAYER_ATTACK) {
            var4 = KNIFE
         } else if (record.damageType === ModDamageTypes.BEAST) {
            var4 = BEAST
         } else if (record.damageType === ModDamageTypes.MINE) {
            var4 = CLAYMORE
         } else if (record.damageType === ModDamageTypes.SHOCK) {
            var4 = SHOCK
         } else if (record.damageType === ModDamageTypes.BURN
            || record.damageType === DamageTypes.IN_FIRE
            || record.damageType === DamageTypes.ON_FIRE
            || record.damageType === DamageTypes.LAVA) {
            var4 = BURN
         } else if (record.damageType === ModDamageTypes.DRONE_HIT) {
            var4 = DRONE
         } else if (record.damageType === ModDamageTypes.LASER_STATIC) {
            var4 = LASER
         } else if (record.damageType === ModDamageTypes.VEHICLE_STRIKE) {
            var4 = VEHICLE
         } else {
            var4 = GENERIC
         }
      }

      return var4
   }

   public fun getEntityName(entity: Entity): String {
      val var10000: Component = entity.getDisplayName()
      val entityName: java.lang.String = var10000.getString()
      val name: ObjectRef = ObjectRef()
      name.element = entityName
      if (entity is LivingEntity && entity is OwnableEntity) {
         val owner: LivingEntity = (entity as OwnableEntity).getOwner()
         if (owner is Player) {
            if (DisplayConfig.DOG_TAG_NAME_VISIBLE.get() as java.lang.Boolean) {
               val var10001: Component = (owner as Player).getDisplayName()
               name.element = "${if (var10001 != null) var10001.getString() else null} + $entityName"
               CuriosApi.getCuriosInventory(owner).ifPresent({ p0: Any ->
                  `$tmp0`(p0)
               })
            } else {
               val var7: Component = (owner as Player).getDisplayName()
               name.element = "${var7.getString()} + $entityName"
            }
         }
      } else if (entity is Player) {
         if (!DisplayConfig.DOG_TAG_NAME_VISIBLE.get() as java.lang.Boolean) {
            val var5: Any = name.element
            return var5 as java.lang.String
         }

         CuriosApi.getCuriosInventory(entity as LivingEntity).ifPresent({ p0: Any ->
            `$tmp0`(p0)
         })
      }

      val var6: Any = name.element
      return var6 as java.lang.String
   }

   public fun getTargetName(entity: Entity): String {
      val var10000: Component = entity.getDisplayName()
      val entityName: java.lang.String = var10000.getString()
      val name: ObjectRef = ObjectRef()
      name.element = entityName
      if (entity is Player) {
         if (!DisplayConfig.DOG_TAG_NAME_VISIBLE.get() as java.lang.Boolean) {
            val var5: Any = name.element
            return var5 as java.lang.String
         }

         CuriosApi.getCuriosInventory(entity as LivingEntity).ifPresent({ p0: Any ->
            `$tmp0`(p0)
         })
      }

      val var4: Any = name.element
      return var4 as java.lang.String
   }

   public fun getWeaponIcon(record: LivingKillRecord): ResourceLocation? {
      val attacker: LivingEntity = record.attacker
      val vehicleEntity: Entity = attacker.getVehicle()
      val item: Item = record.stack.getItem()
      if (vehicleEntity is VehicleEntity) {
         if ((vehicleEntity as VehicleEntity).banHand(attacker) || record.damageType === ModDamageTypes.VEHICLE_STRIKE) {
            return (vehicleEntity as VehicleEntity).vehicleIcon
         }

         if (item is GunItem) {
            return (item as GunItem).getGunIcon(record.stack)
         }
      } else if (item is GunItem) {
         return (item as GunItem).getGunIcon(record.stack)
      }

      return null
   }

   public fun shouldRenderDogTagIcon(living: LivingEntity?): Boolean {
      val flag: BooleanArray = booleanArrayOf(false)
      CuriosApi.getCuriosInventory(living).flatMap({ p0: Any ->
         `$tmp0`(p0) as Optional
      }).ifPresent({ p0: Any ->
         `$tmp0`(p0)
      })
      return flag[0] && DisplayConfig.DOG_TAG_ICON_VISIBLE.get() as java.lang.Boolean
   }

   public fun renderDogTagIcon(guiGraphics: GuiGraphics, living: LivingEntity?, x: Float, y: Float) {
      CuriosApi.getCuriosInventory(living).flatMap({ p0: Any ->
         `$tmp0`(p0) as Optional
      }).ifPresent({ p0: Any ->
         `$tmp0`(p0)
      })
   }
}
