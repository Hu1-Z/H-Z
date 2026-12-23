package com.atsuishio.superbwarfare.client.overlay

import com.atsuishio.superbwarfare.Mod
import com.atsuishio.superbwarfare.client.RenderHelper
import com.atsuishio.superbwarfare.config.client.DisplayConfig
import com.atsuishio.superbwarfare.data.gun.Ammo
import com.atsuishio.superbwarfare.data.gun.AmmoConsumer
import com.atsuishio.superbwarfare.data.gun.GunData
import com.atsuishio.superbwarfare.data.gun.GunProp
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity
import com.atsuishio.superbwarfare.init.ModItems
import com.atsuishio.superbwarfare.init.ModKeyMappings
import com.atsuishio.superbwarfare.item.gun.GunItem
import com.atsuishio.superbwarfare.tools.FormatTool
import com.mojang.blaze3d.vertex.PoseStack
import java.util.function.Function
import java.util.regex.Pattern
import net.minecraft.Util
import net.minecraft.client.Minecraft
import net.minecraft.client.gui.Font
import net.minecraft.resources.ResourceLocation
import net.minecraft.util.Mth
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.entity.player.Player
import net.minecraft.world.item.Item
import net.minecraft.world.item.ItemStack
import net.minecraft.world.level.ItemLike
import net.neoforged.api.distmarker.Dist
import net.neoforged.api.distmarker.OnlyIn
import net.neoforged.neoforge.capabilities.Capabilities.EnergyStorage
import net.neoforged.neoforge.energy.IEnergyStorage

@OnlyIn(Dist.CLIENT)
public object AmmoBarOverlay : CommonOverlay("ammo_bar") {
   private final val LINE: ResourceLocation = Mod.Companion.loc("textures/overlay/ammo_bar/fire_mode/line.png")
   private final val MOUSE: ResourceLocation = Mod.Companion.loc("textures/overlay/ammo_bar/fire_mode/mouse.png")
   private final val CHOSEN: ResourceLocation = Mod.Companion.loc("textures/gui/attachment/chosen.png")
   private final val NOT_CHOSEN: ResourceLocation = Mod.Companion.loc("textures/gui/attachment/not_chosen.png")
   private final val AMMO_STACK: ResourceLocation = Mod.Companion.loc("textures/gui/attachment/ammo_stack.png")

   private final val TO_RESOURCE_LOCATION: Function<String, ResourceLocation> = Util.memoize({ str: java.lang.String ->
      Mod.Companion.loc("textures/overlay/ammo_bar/fire_mode/$str.png")
   })

   private final val REPLACE_FORMAT_CODE: Pattern

   public override fun shouldRender(): Boolean {
      return super.shouldRender() && DisplayConfig.AMMO_HUD.get() as java.lang.Boolean
   }

   public override fun RenderContext.render() {
      val stack: ItemStack = `$this$render`.player.getMainHandItem()
      val vehicle: Entity = `$this$render`.player.getVehicle()
      val item: Item = stack.getItem()
      if (item is GunItem && (vehicle !is VehicleEntity || !(vehicle as VehicleEntity).banHand(`$this$render`.player as LivingEntity))) {
         var var10000: Int = `$this$render`.screenWidth
         var var10001: Any = DisplayConfig.WEAPON_HUD_X_OFFSET.get()
         val x: Int = var10000 + (var10001 as java.lang.Number).intValue()
         var10000 = `$this$render`.screenHeight
         var10001 = DisplayConfig.WEAPON_HUD_Y_OFFSET.get()
         val y: Int = var10000 + (var10001 as java.lang.Number).intValue()
         val poseStack: PoseStack = `$this$render`.guiGraphics.pose()
         val var32: GunData.Companion = GunData.Companion
         val data: GunData = GunData.Companion.from$default(var32, stack, null, 2, null)
         `$this$render`.guiGraphics.blit((item as GunItem).getGunIcon(data), x - 135, y - 40, 0.0F, 0.0F, 64, 16, 64, 16)
         val font: Font = Minecraft.getInstance().font
         if (item != ModItems.MINIGUN.get()) {
            val fireMode: java.lang.String = "[${ModKeyMappings.FIRE_MODE.getKey().getDisplayName().getString()}]"
            `$this$render`.guiGraphics.drawString(font, fireMode, (float)x - 100.0F - (float)font.width(fireMode), (float)(y - 20), 16777215, false)
         }

         var var22: ResourceLocation = this.getFireMode(data)
         val selectedFireMode: Int = data.selectedFireMode.get()
         val fireModes: java.util.List = data.get(GunProp.AVAILABLE_FIRE_MODES)
         if (DisplayConfig.ADVANCED_AMMO_HUD.get() as java.lang.Boolean && fireModes.size() > 3) {
            `$this$render`.guiGraphics.drawCenteredString(font, "${selectedFireMode + 1}/${fireModes.size()}", x - 75, y - 20, 13421772)
         }

         if (item === ModItems.MINIGUN.get()) {
            var22 = MOUSE
            `$this$render`.guiGraphics.drawString(font, "${data.get(GunProp.RPM)} RPM", (float)x - 111.0F, (float)(y - 20), 16777215, false)
            `$this$render`.guiGraphics.blit(var22, x - 126, y - 22, 0.0F, 0.0F, 12, 12, 12, 12)
         } else {
            `$this$render`.guiGraphics.blit(var22, x - 95, y - 21, 0.0F, 0.0F, 8, 8, 8, 8)
            `$this$render`.guiGraphics.blit(LINE, x - 95, y - 16, 0.0F, 0.0F, 8, 8, 8, 8)
         }

         val size: Int = data.get(GunProp.AMMO_CONSUMER).size()
         if (DisplayConfig.ADVANCED_AMMO_HUD.get() as java.lang.Boolean
            && (size > 1 || size == 1 && GunData.selectedAmmoConsumer$default(data, null, 1, null).type != AmmoConsumer.AmmoConsumeType.PLAYER_AMMO)) {
            val gunAmmoY: AmmoConsumer = GunData.selectedAmmoConsumer$default(data, null, 1, null)
            RenderHelper.preciseBlit(`$this$render`.guiGraphics, AMMO_STACK, (float)(x - 62), (float)y - 20.5F, 0.0F, 0.0F, 24.0F, 8.5F, 24.0F, 24.0F)
            poseStack.pushPose()
            poseStack.translate((float)(x - 57), (float)(y - 21), 0.0F)
            poseStack.scale(0.75F, 0.75F, 1.0F)
            val gunName: AmmoConsumer.AmmoConsumeType = gunAmmoY.type
            val ammoName: Boolean = gunName === AmmoConsumer.AmmoConsumeType.ITEM || gunName === AmmoConsumer.AmmoConsumeType.PLAYER_AMMO
            if (gunName === AmmoConsumer.AmmoConsumeType.ITEM || gunName === AmmoConsumer.AmmoConsumeType.PLAYER_AMMO) {
               val var27: ItemStack
               if (gunName === AmmoConsumer.AmmoConsumeType.PLAYER_AMMO) {
                  val var33: Ammo = gunAmmoY.playerAmmoType
var var34: ItemStack
                  when (AmmoBarOverlay.WhenMappings.$EnumSwitchMapping$0[var33.ordinal()]) {
                     1 -> var34 = ItemStack(ModItems.HANDGUN_AMMO.get() as ItemLike)
                     2 -> var34 = ItemStack(ModItems.RIFLE_AMMO.get() as ItemLike)
                     3 -> var34 = ItemStack(ModItems.SHOTGUN_AMMO.get() as ItemLike)
                     4 -> var34 = ItemStack(ModItems.SNIPER_AMMO.get() as ItemLike)
                     5 -> var34 = ItemStack(ModItems.HEAVY_AMMO.get() as ItemLike)
                     else -> throw NoWhenBranchMatchedException()
                  }

                  var27 = var34
               } else {
                  var27 = gunAmmoY.stack()
               }

               poseStack.translate(1.75F, 0.0F, 0.0F)
               `$this$render`.guiGraphics.renderFakeItem(var27, 3, -1)
               poseStack.translate(-1.75F, 0.0F, 0.0F)
               `$this$render`.guiGraphics.drawString(font, "${data.countBackupAmmoItem(`$this$render`.player as Entity)}", 24, 8, 16777215, true)
            }

            poseStack.popPose()
            if (!ammoName) {
               when (AmmoBarOverlay.WhenMappings.$EnumSwitchMapping$1[gunName.ordinal()]) {
                  1 -> RenderHelper.preciseBlit(
                        `$this$render`.guiGraphics, AMMO_STACK, (float)(x - 50), (float)y - 19.5F, 12.0F, 8.5F, 5.0F, 8.0F, 24.0F, 24.0F
                     )
                  2 -> RenderHelper.preciseBlit(
                        `$this$render`.guiGraphics, AMMO_STACK, (float)(x - 50), (float)y - 19.5F, 12.0F, 16.5F, 5.0F, 8.0F, 24.0F, 24.0F
                     )
                  else -> RenderHelper.preciseBlit(
                        `$this$render`.guiGraphics, AMMO_STACK, (float)x - 51.0F, (float)(y - 20), 0.0F, 8.5F, 7.0F, 8.0F, 24.0F, 24.0F
                     )
               }
            }

            if (size > 1) {
               val var28: Float = 47.0F
               val posX: Float = if (size % 2 == 0) x - size / 2 * 6 + 1 else x - size / 2 * 6 - 2
               val posY: Float = y - 8

               repeat(size) { i ->
                  RenderHelper.preciseBlit(
                     `$this$render`.guiGraphics,
                     if (i == data.selectedAmmoType.get()) CHOSEN else NOT_CHOSEN,
                     posX - var28 + (float)(6 * i),
                     posY,
                     0.0F,
                     0.0F,
                     4.0F,
                     4.0F,
                     4.0F,
                     4.0F
                  )
               }
            }
         }

         poseStack.pushPose()
         poseStack.scale(1.5F, 1.5F, 1.0F)
         `$this$render`.guiGraphics
            .drawString(
               font,
               this.getGunAmmoString(data, `$this$render`.player as Player),
               (float)x / 1.5F - 42.666668F,
               (float)(if (data.useBackpackAmmo()) y - 38 else y + 5 - 48) / 1.5F,
               16777215,
               true
            )
            poseStack.popPose()
         if (data.virtualAmmo.get() > 0 && !data.meleeOnly()) {
            `$this$render`.guiGraphics
               .drawString(
                  font,
                  "+${data.virtualAmmo.get()}",
                  (float)(x - 62) + (float)font.width(this.getGunAmmoString(data, `$this$render`.player as Player)) * 1.5F,
                  (float)(y - 46),
                  5636095,
                  true
               )
            }

         `$this$render`.guiGraphics.drawString(font, this.getBackupAmmoString(data, `$this$render`.player as Player), x - 64, y - 30, 13421772, true)
         poseStack.pushPose()
         poseStack.scale(0.9F, 0.9F, 1.0F)
         val var25: java.lang.String = this.getGunDisplayName(stack)
         `$this$render`.guiGraphics
            .drawString(font, var25, (float)x / 0.9F - ((float)100 + (float)font.width(var25) / 2.0F) / 0.9F, (float)y / 0.9F - 66.66667F, 16777215, true)
            val var35: java.lang.String = REPLACE_FORMAT_CODE.matcher(this.getAmmoDisplayName(data)).replaceAll("")
         `$this$render`.guiGraphics
            .drawString(font, var35, (float)x / 0.9F - ((float)100 + (float)font.width(var35) / 2.0F) / 0.9F, (float)y / 0.9F - 56.666668F, 13149817, true)
            poseStack.popPose()
      }
   }

   private fun getFireMode(data: GunData): ResourceLocation {
      val var10000: Any = TO_RESOURCE_LOCATION.apply(this.toUnderScores(GunData.selectedFireModeInfo$default(data, null, 1, null).name))
      return var10000 as ResourceLocation
   }

   private fun toUnderScores(str: String): String {
      val builder: StringBuilder = StringBuilder()
      var var3: Int = 0

      for (var4 in str.length()..var3) {
         val c: Char = str.charAt(var3)
         if (Character.isUpperCase(c)) {
            if (var3 != 0) {
               builder.append('_')
            }

            builder.append(Character.toLowerCase(c))
         } else {
            builder.append(c)
         }
      }

      val var10000: java.lang.String = builder.toString()
      return var10000
   }

   private fun getGunAmmoString(data: GunData, player: Player?): String {
      if (GunData.selectedAmmoConsumer$default(data, null, 1, null).type === AmmoConsumer.AmmoConsumeType.ENERGY) {
         val storage: IEnergyStorage = data.stack.getCapability(EnergyStorage.ITEM) as IEnergyStorage
         return "${FormatTool.format1DZZ$default(
            (if (storage == null) 0.0 else Mth.clamp((double)storage.getEnergyStored() / (double)Math.max(1, storage.getMaxEnergyStored()), 0.0, 1.0))
               * (double)100,
            null,
            2,
            null
         )}%"
      } else if (!data.meleeOnly() && (!data.useBackpackAmmo() || !data.hasInfiniteBackupAmmo(player as Entity))) {
         return if (data.useBackpackAmmo()) "${data.countBackupAmmo(player as Entity) - data.virtualAmmo.get()}" else "${data.ammo.get()}"
      } else {
         return "∞"
      }
   }

   private fun getBackupAmmoString(data: GunData, player: Player?): String {
      if (!data.meleeOnly() && !data.useBackpackAmmo() && GunData.selectedAmmoConsumer$default(data, null, 1, null).type != AmmoConsumer.AmmoConsumeType.ENERGY
         )
       {
         return if (data.hasInfiniteBackupAmmo(player as Entity)) "∞" else "${data.countBackupAmmo(player as Entity) - data.virtualAmmo.get()}"
      } else {
         return ""
      }
   }

   private fun getGunDisplayName(stack: ItemStack): String {
      val var10000: java.lang.String
      if (!stack.isEmpty()) {
         val var2: java.lang.String = EN_US.getOrDefault(stack.getDescriptionId())
         var10000 = var2
      } else {
         var10000 = ""
      }

      return var10000
   }

   private fun getAmmoDisplayName(data: GunData): String {
      if (data.meleeOnly()) {
         return "Melee"
      } else {
         val consumer: AmmoConsumer = GunData.selectedAmmoConsumer$default(data, null, 1, null)
         return consumer.strategy.getDisplayName(consumer)
      }
   }

   @JvmStatic
   fun {
      val var10000: Pattern = Pattern.compile("§.")
      REPLACE_FORMAT_CODE = var10000
   }
}
