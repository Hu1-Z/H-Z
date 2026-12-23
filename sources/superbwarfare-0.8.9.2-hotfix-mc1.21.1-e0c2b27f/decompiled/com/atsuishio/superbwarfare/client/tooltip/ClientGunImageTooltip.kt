package com.atsuishio.superbwarfare.client.tooltip

import com.atsuishio.superbwarfare.client.tooltip.component.GunImageComponent
import com.atsuishio.superbwarfare.data.gun.FireMode
import com.atsuishio.superbwarfare.data.gun.FireModeInfo
import com.atsuishio.superbwarfare.data.gun.GunData
import com.atsuishio.superbwarfare.data.gun.GunProp
import com.atsuishio.superbwarfare.init.ModKeyMappings
import com.atsuishio.superbwarfare.item.gun.GunItem
import com.atsuishio.superbwarfare.perk.Perk
import com.atsuishio.superbwarfare.perk.PerkInstance
import com.atsuishio.superbwarfare.tools.FormatTool
import java.util.ArrayList
import net.minecraft.ChatFormatting
import net.minecraft.client.gui.Font
import net.minecraft.client.gui.GuiGraphics
import net.minecraft.client.gui.screens.Screen
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipComponent
import net.minecraft.network.chat.Component
import net.minecraft.network.chat.FormattedText
import net.minecraft.network.chat.MutableComponent
import net.minecraft.world.item.Item
import net.minecraft.world.item.ItemStack
import net.neoforged.neoforge.capabilities.Capabilities.EnergyStorage
import net.neoforged.neoforge.energy.IEnergyStorage

public open class ClientGunImageTooltip(tooltip: GunImageComponent) : ClientTooltipComponent {
   protected final val tipWidth: Int
   protected final val tipHeight: Int
   protected final val stack: ItemStack
   protected final val data: GunData

   init {
      this.tipWidth = tooltip.width
      this.tipHeight = tooltip.height
      this.stack = tooltip.stack
      this.data = GunData.Companion.from$default(GunData.Companion, this.stack, null, 2, null)
   }

   public open fun renderImage(font: Font, x: Int, y: Int, guiGraphics: GuiGraphics) {
      guiGraphics.pose().pushPose()
      this.renderDamageAndRpmTooltip(font, guiGraphics, x, y)
      this.renderLevelAndUpgradePointTooltip(font, guiGraphics, x, y + 10)
      var yo: Int = 20
      if (this.shouldRenderBypassAndHeadshotTooltip()) {
         this.renderBypassAndHeadshotTooltip(font, guiGraphics, x, y + 20)
         yo += 10
      }

      if (this.shouldRenderEnergyTooltip()) {
         val var6: Int = yo + 10
         this.renderEnergyTooltip(font, guiGraphics, x, y + yo + 10)
         yo = var6 + 10
      }

      if (this.shouldRenderEditTooltip()) {
         this.renderWeaponEditTooltip(font, guiGraphics, x, y + yo)
         yo += 20
      }

      if (this.shouldRenderPerks()) {
         if (!Screen.hasShiftDown()) {
            this.renderPerksShortcut(font, guiGraphics, x, y + yo)
         } else {
            this.renderPerks(font, guiGraphics, x, y + yo)
         }
      }

      guiGraphics.pose().popPose()
   }

   protected fun shouldRenderBypassAndHeadshotTooltip(): Boolean {
      return true
   }

   protected fun shouldRenderPerks(): Boolean {
      return this.data.perk.get(Perk.Type.AMMO) != null || this.data.perk.get(Perk.Type.DAMAGE) != null || this.data.perk.get(Perk.Type.FUNCTIONAL) != null
   }

   protected fun shouldRenderEnergyTooltip(): Boolean {
      val cap: IEnergyStorage = this.stack.getCapability(EnergyStorage.ITEM) as IEnergyStorage
      return cap != null && cap.getMaxEnergyStored() > 0
   }

   protected fun shouldRenderEditTooltip(): Boolean {
      val item: Item = this.stack.getItem()
      return item is GunItem && (item as GunItem).canEditAttachments(GunData.Companion.from$default(GunData.Companion, this.stack, null, 2, null))
   }

   protected fun renderDamageAndRpmTooltip(font: Font, guiGraphics: GuiGraphics, x: Int, y: Int) {
      guiGraphics.drawString(font, this.damageComponent, x, y, 16777215)
      guiGraphics.drawString(font, this.rpmComponent, x + font.width(this.damageComponent.getVisualOrderText()) + 16, y, 16777215)
   }

   protected open val damageComponent: Component
      protected open get() {
         val damage: Double = this.data.get(GunProp.DAMAGE).doubleValue()
         val explosionDamage: Double = this.data.get(GunProp.EXPLOSION_DAMAGE).doubleValue()
         var dmgStr: java.lang.String = FormatTool.format1D$default(damage, null, 2, null)
         if (this.data.get(GunProp.PROJECTILE_AMOUNT).intValue() > 1) {
            dmgStr = "$dmgStr * ${this.data.get(GunProp.PROJECTILE_AMOUNT)}"
         }

         var component: MutableComponent = Component.translatable("des.superbwarfare.guns.damage")
            .withStyle(ChatFormatting.GRAY)
            .append(Component.empty().withStyle(ChatFormatting.RESET) as Component)
            .append(Component.literal(dmgStr).withStyle(ChatFormatting.GREEN) as Component)
            if (explosionDamage > 0.0) {
            var expDmgStr: java.lang.String = FormatTool.format1D$default(explosionDamage, null, 2, null)
            if (this.data.get(GunProp.PROJECTILE_AMOUNT).intValue() > 1) {
               expDmgStr = "$expDmgStr * ${this.data.get(GunProp.PROJECTILE_AMOUNT)}"
            }

            component = component.append(Component.empty().withStyle(ChatFormatting.RESET) as Component)
               .append(Component.literal(" + $expDmgStr").withStyle(ChatFormatting.GOLD) as Component)
            }

         return component as Component
      }


   protected final val rpmComponent: Component
      protected final get() {
         if (this.stack.getItem() !is GunItem) {
            val var4: MutableComponent = Component.empty()
            return var4 as Component
         } else {
            val data: GunData = GunData.Companion.from$default(GunData.Companion, this.stack, null, 2, null)
            val info: FireModeInfo = GunData.selectedFireModeInfo$default(data, null, 1, null)
            if (info.mode != FireMode.AUTO && info.mode != FireMode.BURST) {
               val var3: MutableComponent = Component.empty()
               return var3 as Component
            } else {
               val var10000: MutableComponent = Component.translatable("des.superbwarfare.guns.rpm")
                  .withStyle(ChatFormatting.GRAY)
                  .append(Component.empty().withStyle(ChatFormatting.RESET) as Component)
                  .append(
                     Component.literal(FormatTool.format0D$default((double)data.get(GunProp.RPM).intValue(), null, 2, null)).withStyle(ChatFormatting.GREEN) as Component
                  )
                  return var10000 as Component
            }
         }
      }


   protected fun renderLevelAndUpgradePointTooltip(font: Font, guiGraphics: GuiGraphics, x: Int, y: Int) {
      guiGraphics.drawString(font, this.levelComponent, x, y, 16777215)
      guiGraphics.drawString(font, this.upgradePointComponent, x + font.width(this.levelComponent.getVisualOrderText()) + 16, y, 16777215)
   }

   protected final val levelComponent: Component
      protected final get() {
         val level: Int = this.data.level.get()
         val rate: Double = this.data.exp.get() / (20 * Math.pow((double)level, 2.0) + 160 * level + 20)
         val formatting: ChatFormatting = if (level < 10)
            ChatFormatting.WHITE
            else
            (
               if (level < 20)
                  ChatFormatting.AQUA
                  else
                  (if (level < 30) ChatFormatting.LIGHT_PURPLE else (if (level < 40) ChatFormatting.GOLD else ChatFormatting.RED))
            )
            val var10000: MutableComponent = Component.translatable("des.superbwarfare.guns.level")
            .withStyle(ChatFormatting.GRAY)
            .append(Component.empty().withStyle(ChatFormatting.RESET) as Component)
            .append(Component.literal("$level").withStyle(formatting).withStyle(ChatFormatting.BOLD) as Component)
            .append(Component.empty().withStyle(ChatFormatting.RESET) as Component)
            .append(Component.literal(" (${FormatTool.DECIMAL_FORMAT_2ZZZ.format(rate * (double)100)}%)").withStyle(ChatFormatting.GRAY) as Component)
            return var10000 as Component
      }


   protected final val upgradePointComponent: Component
      protected final get() {
         var upgradePoint: Int = this.data.level.get()

         for (type in Perk.Type.getEntries()) {
            val list: java.util.List = this.data.perk.getInstances(type)
            if (!list.isEmpty()) {
               for (perkInstance in list) {
                  upgradePoint -= perkInstance.level - 1
               }
            }
         }

         val var10000: MutableComponent = Component.translatable("des.superbwarfare.guns.upgrade_point")
            .withStyle(ChatFormatting.GRAY)
            .append(Component.empty().withStyle(ChatFormatting.RESET) as Component)
            .append(
               Component.literal(java.lang.String.valueOf(Math.max(upgradePoint, 0))).withStyle(ChatFormatting.WHITE).withStyle(ChatFormatting.BOLD) as Component
            )
            return var10000 as Component
      }


   protected fun renderBypassAndHeadshotTooltip(font: Font, guiGraphics: GuiGraphics, x: Int, y: Int) {
      guiGraphics.drawString(font, this.bypassComponent, x, y, 16777215)
      guiGraphics.drawString(font, this.headshotComponent, x + font.width(this.bypassComponent.getVisualOrderText()) + 16, y, 16777215)
   }

   protected final val bypassComponent: Component
      protected final get() {
         val var10000: MutableComponent = Component.translatable("des.superbwarfare.guns.bypass")
            .withStyle(ChatFormatting.GRAY)
            .append(Component.empty().withStyle(ChatFormatting.RESET) as Component)
            .append(
               Component.literal(FormatTool.format2D(Math.max(this.data.get(GunProp.BYPASSES_ARMOR).doubleValue(), 0.0) * (double)100, "%"))
                  .withStyle(ChatFormatting.GOLD) as Component
            )
            return var10000 as Component
      }


   protected final val headshotComponent: Component
      protected final get() {
         val var10000: MutableComponent = Component.translatable("des.superbwarfare.guns.headshot")
            .withStyle(ChatFormatting.GRAY)
            .append(Component.empty().withStyle(ChatFormatting.RESET) as Component)
            .append(Component.literal(FormatTool.format1D(this.data.get(GunProp.HEADSHOT).doubleValue(), "x")).withStyle(ChatFormatting.AQUA) as Component)
            return var10000 as Component
      }


   protected fun renderEnergyTooltip(font: Font, guiGraphics: GuiGraphics, x: Int, y: Int) {
      guiGraphics.drawString(font, this.energyComponent, x, y, 16777215)
   }

   protected final val energyComponent: Component
      protected final get() {
         val storage: IEnergyStorage = this.stack.getCapability(EnergyStorage.ITEM) as IEnergyStorage
         if (storage == null) {
            throw IllegalStateException("Required value was null.".toString())
         } else {
            val energy: Int = storage.getEnergyStored()
            val maxEnergy: Int = storage.getMaxEnergyStored()
            val percentage: Float = RangesKt.coerceIn((float)energy / (float)maxEnergy, 0.0F, 1.0F)
            val component: MutableComponent = Component.empty()
            val format: ChatFormatting = if (percentage <= 0.2F)
               ChatFormatting.RED
               else
               (if (percentage <= 0.6F) ChatFormatting.YELLOW else ChatFormatting.GREEN)
               val count: Int = (int)(percentage * 50)

            repeat(count) { var8 ->
               component.append(Component.literal("|").withStyle(format) as Component)
            }

            component.append(Component.empty().withStyle(ChatFormatting.RESET) as Component)
            val var13: Int = 50 - count

            repeat(var13) {
               component.append(Component.literal("|").withStyle(ChatFormatting.GRAY) as Component)
            }

            component.append(Component.literal(" $energy/$maxEnergy FE").withStyle(ChatFormatting.GRAY) as Component)
            return component as Component
         }
      }


   protected fun renderWeaponEditTooltip(font: Font, guiGraphics: GuiGraphics, x: Int, y: Int) {
      guiGraphics.drawString(font, this.editComponent, x, y + 10, 16777215)
   }

   protected final val editComponent: Component
      protected final get() {
         val var10000: MutableComponent = Component.translatable(
               "des.superbwarfare.guns.edit", arrayOf("[${ModKeyMappings.EDIT_MODE.getKey().getDisplayName().getString()}]")
            )
            .withStyle(ChatFormatting.LIGHT_PURPLE)
            .withStyle(ChatFormatting.ITALIC)
            return var10000 as Component
      }


   protected fun renderPerksShortcut(font: Font, guiGraphics: GuiGraphics, x: Int, y: Int) {
      guiGraphics.pose().pushPose()
      var xOffset: Int = -20
      val count: Int = 0

      for (type in Perk.Type.getEntries()) {
         val list: java.util.List = this.data.perk.getInstances(type)
         if (!list.isEmpty()) {
            for (perkInstance in list) {
               if (++count <= 5) {
                  xOffset += 20
                  val perkStack: ItemStack = (perkInstance.perk.getItem().get() as Item).getDefaultInstance()
                  perkStack.setCount(perkInstance.level)
                  guiGraphics.renderItem(perkStack, x + xOffset, y + 2)
                  guiGraphics.renderItemDecorations(font, perkStack, x + xOffset, y + 2)
               }
            }
         }
      }

      if (count > 5) {
         guiGraphics.drawString(font, "(+${count - 5})", x + xOffset + 20, y + 8, 11184810)
      }

      guiGraphics.pose().popPose()
   }

   protected fun renderPerks(font: Font, guiGraphics: GuiGraphics, x: Int, y: Int) {
      guiGraphics.pose().pushPose()
      var tip: MutableComponent = Component.empty()
         .append(Component.translatable("perk.superbwarfare.tips").withStyle(ChatFormatting.GOLD).withStyle(ChatFormatting.UNDERLINE) as Component)
         var yOffset: Int = -5
      val list: java.util.List = ArrayList()

      for (count in Perk.Type.getEntries()) {
         list.addAll(this.data.perk.getInstances(count))
      }

      val var18: Int = Companion.getCurrentPage(list.size()) - 1
      val var19: Int = var18 * 4
      val maxPage: Int = (int)Math.ceil((double)list.size() / 4.0)
      if (maxPage > 1) {
         tip = tip.append(
            Component.empty()
               .withStyle(ChatFormatting.RESET)
               .append(Component.literal(" (${var18 + 1} / $maxPage)").withStyle(ChatFormatting.GRAY) as Component) as Component
         )
      }

      guiGraphics.drawString(font, tip as Component, x, y + 10, 16777215)
      var i: Int = var19

      for (var12 in Math.min(list.size(), var19 + 4)..i) {
         yOffset += 25
         val perkInstance: PerkInstance = list.get(i) as PerkInstance
         guiGraphics.renderItem((perkInstance.perk.getItem().get() as Item).getDefaultInstance(), x, y + 4 + yOffset)
         val id: java.lang.String = perkInstance.perk.descriptionId
         val component: MutableComponent = Component.translatable("item.superbwarfare.$id")
            .withStyle(perkInstance.perk.type.color)
            .append(Component.literal(" ").withStyle(ChatFormatting.RESET) as Component)
            .append(Component.literal(" Lvl. ${perkInstance.level}").withStyle(ChatFormatting.WHITE) as Component)
            val descComponent: MutableComponent = Component.translatable("des.superbwarfare.$id").withStyle(ChatFormatting.GRAY)
         guiGraphics.drawString(font, component as Component, x + 20, y + yOffset + 2, 16777215)
         guiGraphics.drawString(font, descComponent as Component, x + 20, y + yOffset + 12, 16777215)
      }

      guiGraphics.pose().popPose()
   }

   protected fun getDefaultMaxWidth(font: Font): Int {
      var var3: Int = Math.max(
         font.width(this.damageComponent.getVisualOrderText()) + font.width(this.rpmComponent.getVisualOrderText()) + 16,
         font.width(this.levelComponent.getVisualOrderText()) + font.width(this.upgradePointComponent.getVisualOrderText()) + 16
      )
      if (this.shouldRenderBypassAndHeadshotTooltip()) {
         var3 = Math.max(var3, font.width(this.bypassComponent.getVisualOrderText()) + font.width(this.headshotComponent.getVisualOrderText()) + 16)
      }

      if (this.shouldRenderEditTooltip()) {
         var3 = Math.max(var3, font.width(this.editComponent.getVisualOrderText()) + 16)
      }

      return var3 + 4
   }

   protected fun getMaxPerkDesWidth(font: Font): Int {
      if (!this.shouldRenderPerks()) {
         return 0
      } else {
         var width: Int = 0

         for (type in Perk.Type.getEntries()) {
            val list: java.util.List = this.data.perk.getInstances(type)
            if (!list.isEmpty()) {
               for (perkInstance in list) {
                  width = Math.max(
                     width,
                     font.width(Component.translatable("des.superbwarfare.${perkInstance.perk.descriptionId}").withStyle(ChatFormatting.GRAY) as FormattedText)
                  )
               }
            }
         }

         return width + 25
      }
   }

   public open fun getHeight(): Int {
      var height: Int = Math.max(20, this.tipHeight)
      if (this.shouldRenderBypassAndHeadshotTooltip()) {
         height += 10
      }

      if (this.shouldRenderEnergyTooltip()) {
         height += 20
      }

      if (this.shouldRenderEditTooltip()) {
         height += 20
      }

      if (this.shouldRenderPerks()) {
         height += 16
         if (Screen.hasShiftDown()) {
            var count: Int = 0

            for (type in Perk.Type.getEntries()) {
               count += this.data.perk.getInstances(type).size()
               if (count >= 4) {
                  break
               }
            }

            height += 25 * Math.min(count, 4)
         }
      }

      return height
   }

   public open fun getWidth(font: Font): Int {
      var width: Int = this.getMaxPerkDesWidth(font)
      width = if (Screen.hasShiftDown())
         (if (width == 0) Math.max(this.tipWidth, this.getDefaultMaxWidth(font)) else Math.max(width, this.getDefaultMaxWidth(font)))
         else
         this.getDefaultMaxWidth(font)
         if (this.shouldRenderEnergyTooltip()) {
         width = Math.max(width, font.width(this.energyComponent.getVisualOrderText()) + 10)
      }

      return width
   }

   public companion object {
      public const val PAGE_SIZE: Int = 4

      public fun getCurrentPage(size: Int): Int {
         if (size <= 4) {
            return 1
         } else {
            val totalPages: Int = (int)Math.ceil((double)size / 4.0)
            return if (totalPages <= 1) 1 else (int)(System.currentTimeMillis() / 5000 % totalPages) + 1
         }
      }
   }
}
