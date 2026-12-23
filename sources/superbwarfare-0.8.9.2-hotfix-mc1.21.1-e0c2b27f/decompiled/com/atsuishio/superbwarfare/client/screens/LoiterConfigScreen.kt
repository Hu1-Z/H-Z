package com.atsuishio.superbwarfare.client.screens

import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity
import com.atsuishio.superbwarfare.network.message.send.LoiterConfigMessage
import com.atsuishio.superbwarfare.tools.MinecraftUtil
import kotlin.jvm.internal.Intrinsics
import net.minecraft.client.GameNarrator
import net.minecraft.client.gui.GuiGraphics
import net.minecraft.client.gui.components.AbstractButton
import net.minecraft.client.gui.components.EditBox
import net.minecraft.client.gui.components.events.GuiEventListener
import net.minecraft.client.gui.narration.NarrationElementOutput
import net.minecraft.client.gui.screens.Screen
import net.minecraft.network.chat.Component
import net.minecraft.resources.ResourceLocation
import net.neoforged.api.distmarker.Dist
import net.neoforged.api.distmarker.OnlyIn

@OnlyIn(Dist.CLIENT)
public class LoiterConfigScreen(vehicle: VehicleEntity) : Screen(GameNarrator.NO_TITLE) {
   private final val vehicle: VehicleEntity
   private final val imageWidth: Int
   private final val imageHeight: Int
   private final lateinit var editX: EditBox
   private final lateinit var editY: EditBox
   private final lateinit var editZ: EditBox
   private final lateinit var editR: EditBox
   private final var active: Boolean
   private final var skipTerrain: Boolean
   private final lateinit var terrainCheckbox: com.atsuishio.superbwarfare.client.screens.LoiterConfigScreen.TerrainCheckbox
   private final lateinit var toggleButton: com.atsuishio.superbwarfare.client.screens.LoiterConfigScreen.ToggleButton
   private final var initDone: Boolean

   init {
      this.vehicle = vehicle
      this.imageWidth = 176
      this.imageHeight = 84
   }

   public open fun isPauseScreen(): Boolean {
      return false
   }

   protected open fun init() {
      super.init()
      val i: Int = (this.width - this.imageWidth) / 2
      val j: Int = (this.height - this.imageHeight) / 2
      this.editX = EditBox(this.font, i + 24, (this.height - this.imageHeight) / 2 + 20, 60, 12, Component.empty() as Component)
      var var10001: EditBox = this.editX
      if (this.editX == null) {
         Intrinsics.throwUninitializedPropertyAccessException("editX")
         var10001 = null
      }

      this.initEditBox(var10001)
      this.editY = EditBox(this.font, i + 24, j + 33, 60, 12, Component.empty() as Component)
      var10001 = this.editY
      if (this.editY == null) {
         Intrinsics.throwUninitializedPropertyAccessException("editY")
         var10001 = null
      }

      this.initEditBox(var10001)
      this.editZ = EditBox(this.font, i + 24, j + 46, 60, 12, Component.empty() as Component)
      var10001 = this.editZ
      if (this.editZ == null) {
         Intrinsics.throwUninitializedPropertyAccessException("editZ")
         var10001 = null
      }

      this.initEditBox(var10001)
      this.editR = EditBox(this.font, i + 24, j + 59, 60, 12, Component.empty() as Component)
      var10001 = this.editR
      if (this.editR == null) {
         Intrinsics.throwUninitializedPropertyAccessException("editR")
         var10001 = null
      }

      this.initEditBox(var10001)
      var var10000: EditBox = this.editR
      if (this.editR == null) {
         Intrinsics.throwUninitializedPropertyAccessException("editR")
         var10000 = null
      }

      var10000.setMaxLength(5)
      var10000 = this.editR
      if (this.editR == null) {
         Intrinsics.throwUninitializedPropertyAccessException("editR")
         var10000 = null
      }

      var10000.setFilter({ it: java.lang.String ->
         Regex("\\d*").matches(it)
      })
      this.toggleButton = LoiterConfigScreen.ToggleButton(i + 97, j + 18, 51, 24)
      var var7: LoiterConfigScreen.ToggleButton = this.toggleButton
      if (this.toggleButton == null) {
         Intrinsics.throwUninitializedPropertyAccessException("toggleButton")
         var7 = null
      }

      this.addRenderableWidget(var7 as GuiEventListener)
      this.addRenderableWidget(LoiterConfigScreen.ConfirmButton(i + 97, j + 45, 51, 24) as GuiEventListener)
      this.terrainCheckbox = LoiterConfigScreen.TerrainCheckbox(i + 153, j + 54, 15)
      var var8: LoiterConfigScreen.TerrainCheckbox = this.terrainCheckbox
      if (this.terrainCheckbox == null) {
         Intrinsics.throwUninitializedPropertyAccessException("terrainCheckbox")
         var8 = null
      }

      this.addRenderableWidget(var8 as GuiEventListener)
   }

   public open fun tick() {
      if ((if (this.minecraft != null && this.minecraft.player != null) this.minecraft.player.getVehicle() else null) === this.vehicle
         && !this.vehicle.isRemoved()) {
         if (!this.initDone) {
            this.seedFromVehicle()
            this.initDone = true
         }

         super.tick()
      } else {
         this.onClose()
      }
   }

   public open fun render(guiGraphics: GuiGraphics, mouseX: Int, mouseY: Int, partialTick: Float) {
      this.renderBlurredBackground(partialTick)
      val i: Int = (this.width - this.imageWidth) / 2
      val j: Int = (this.height - this.imageHeight) / 2
      guiGraphics.blit(TEXTURE, i, (this.height - this.imageHeight) / 2, 0.0F, 0.0F, this.imageWidth, this.imageHeight, 256, 256)
      guiGraphics.drawString(this.font, Component.translatable("container.superbwarfare.loiter_config.title") as Component, i + 6, j + 6, -16777216, false)
      super.render(guiGraphics, mouseX, mouseY, partialTick)
      var var10000: EditBox = this.editX
      if (this.editX == null) {
         Intrinsics.throwUninitializedPropertyAccessException("editX")
         var10000 = null
      }

      var10000.render(guiGraphics, mouseX, mouseY, partialTick)
      var10000 = this.editY
      if (this.editY == null) {
         Intrinsics.throwUninitializedPropertyAccessException("editY")
         var10000 = null
      }

      var10000.render(guiGraphics, mouseX, mouseY, partialTick)
      var10000 = this.editZ
      if (this.editZ == null) {
         Intrinsics.throwUninitializedPropertyAccessException("editZ")
         var10000 = null
      }

      var10000.render(guiGraphics, mouseX, mouseY, partialTick)
      var10000 = this.editR
      if (this.editR == null) {
         Intrinsics.throwUninitializedPropertyAccessException("editR")
         var10000 = null
      }

      var10000.render(guiGraphics, mouseX, mouseY, partialTick)
      var var11: LoiterConfigScreen.ToggleButton = this.toggleButton
      if (this.toggleButton == null) {
         Intrinsics.throwUninitializedPropertyAccessException("toggleButton")
         var11 = null
      }

      if (var11.isHovered()) {
         val var10001: ResourceLocation = TEXTURE
         var var10002: LoiterConfigScreen.ToggleButton = this.toggleButton
         if (this.toggleButton == null) {
            Intrinsics.throwUninitializedPropertyAccessException("toggleButton")
            var10002 = null
         }

         val var14: Int = var10002.getX()
         var var10003: LoiterConfigScreen.ToggleButton = this.toggleButton
         if (this.toggleButton == null) {
            Intrinsics.throwUninitializedPropertyAccessException("toggleButton")
            var10003 = null
         }

         guiGraphics.blit(var10001, var14, var10003.getY(), 177.0F, 100.0F, 51, 24, 256, 256)
         guiGraphics.renderTooltip(
            this.font,
            Component.translatable(if (this.active) "container.superbwarfare.loiter_config.loiter_on" else "container.superbwarfare.loiter_config.loiter_off") as Component,
            mouseX,
            mouseY
         )
      }

      var var12: LoiterConfigScreen.TerrainCheckbox = this.terrainCheckbox
      if (this.terrainCheckbox == null) {
         Intrinsics.throwUninitializedPropertyAccessException("terrainCheckbox")
         var12 = null
      }

      if (var12.isHovered()) {
         val var13: ResourceLocation = TEXTURE
         var var15: LoiterConfigScreen.TerrainCheckbox = this.terrainCheckbox
         if (this.terrainCheckbox == null) {
            Intrinsics.throwUninitializedPropertyAccessException("terrainCheckbox")
            var15 = null
         }

         val var16: Int = var15.getX()
         var var17: LoiterConfigScreen.TerrainCheckbox = this.terrainCheckbox
         if (this.terrainCheckbox == null) {
            Intrinsics.throwUninitializedPropertyAccessException("terrainCheckbox")
            var17 = null
         }

         guiGraphics.blit(var13, var16, var17.getY(), 229.0F, 0.0F, 15, 15, 256, 256)
         guiGraphics.renderTooltip(this.font, Component.translatable("container.superbwarfare.loiter_config.skip_terrain") as Component, mouseX, mouseY)
      }
   }

   public open fun renderBackground(guiGraphics: GuiGraphics, mouseX: Int, mouseY: Int, partialTick: Float) {
   }

   public open fun keyPressed(keyCode: Int, scanCode: Int, modifiers: Int): Boolean {
      when (keyCode) {
         257, 335 -> {
            this.sendLoiterConfigToServer()
            this.onClose()
            return true
         }
         else -> return super.keyPressed(keyCode, scanCode, modifiers)
      }
   }

   private fun initEditBox(editBox: EditBox) {
      editBox.setCanLoseFocus(true)
      editBox.setTextColor(-1)
      editBox.setTextColorUneditable(-1)
      editBox.setBordered(false)
      editBox.setMaxLength(9)
      this.addWidget(editBox as GuiEventListener)
      editBox.setEditable(true)
      editBox.setFilter({ it: java.lang.String ->
         Regex("-?\\d*").matches(it)
      })
   }

   private fun seedFromVehicle() {
      var var10000: EditBox = this.editX
      if (this.editX == null) {
         Intrinsics.throwUninitializedPropertyAccessException("editX")
         var10000 = null
      }

      var10000.setValue(java.lang.String.valueOf((int)this.vehicle.loiterCenterX))
      var10000 = this.editY
      if (this.editY == null) {
         Intrinsics.throwUninitializedPropertyAccessException("editY")
         var10000 = null
      }

      var10000.setValue(java.lang.String.valueOf((int)this.vehicle.loiterCenterY))
      var10000 = this.editZ
      if (this.editZ == null) {
         Intrinsics.throwUninitializedPropertyAccessException("editZ")
         var10000 = null
      }

      var10000.setValue(java.lang.String.valueOf((int)this.vehicle.loiterCenterZ))
      var10000 = this.editR
      if (this.editR == null) {
         Intrinsics.throwUninitializedPropertyAccessException("editR")
         var10000 = null
      }

      var10000.setValue(java.lang.String.valueOf((int)this.vehicle.loiterRadius))
      this.active = this.vehicle.loiterActive
   }

   private fun sendLoiterConfigToServer() {
      var var10000: EditBox = this.editX
      if (this.editX == null) {
         Intrinsics.throwUninitializedPropertyAccessException("editX")
         var10000 = null
      }

      val var5: java.lang.String = var10000.getValue()
      val var6: java.lang.Float = StringsKt.toFloatOrNull(var5)
      if (var6 != null) {
         val x: Float = var6
         var10000 = this.editY
         if (this.editY == null) {
            Intrinsics.throwUninitializedPropertyAccessException("editY")
            var10000 = null
         }

         val var8: java.lang.String = var10000.getValue()
         val var9: java.lang.Float = StringsKt.toFloatOrNull(var8)
         if (var9 != null) {
            val y: Float = var9
            var10000 = this.editZ
            if (this.editZ == null) {
               Intrinsics.throwUninitializedPropertyAccessException("editZ")
               var10000 = null
            }

            val var11: java.lang.String = var10000.getValue()
            val var12: java.lang.Float = StringsKt.toFloatOrNull(var11)
            if (var12 != null) {
               val z: Float = var12
               var10000 = this.editR
               if (this.editR == null) {
                  Intrinsics.throwUninitializedPropertyAccessException("editR")
                  var10000 = null
               }

               val var14: java.lang.String = var10000.getValue()
               val var15: java.lang.Float = StringsKt.toFloatOrNull(var14)
               if (var15 != null) {
                  MinecraftUtil.sendPacketToServer(LoiterConfigMessage(x, y, z, var15, this.active, this.skipTerrain))
               }
            }
         }
      }
   }

   private fun drawRectBorder(guiGraphics: GuiGraphics, left: Int, top: Int, width: Int, height: Int, color: Int) {
      guiGraphics.fill(left, top, left + width, top + 1, color)
      guiGraphics.fill(left, top + height - 1, left + width, top + height, color)
      guiGraphics.fill(left, top, left + 1, top + height, color)
      guiGraphics.fill(left + width - 1, top, left + width, top + height, color)
   }

   public companion object {
      private final val TEXTURE: ResourceLocation
   }

   @OnlyIn(Dist.CLIENT)
   private inner class ConfirmButton(x: Int, y: Int, width: Int, height: Int) : AbstractButton(x, y, width, height, Component.empty() as Component) {
      public open fun onPress() {
         LoiterConfigScreen.this.sendLoiterConfigToServer()
         LoiterConfigScreen.this.onClose()
      }

      protected open fun renderWidget(guiGraphics: GuiGraphics, mouseX: Int, mouseY: Int, partialTick: Float) {
         val vOffset: Int = if (this.isHovered) 75 else 50
         guiGraphics.blit(LoiterConfigScreen.TEXTURE, this.getX(), this.getY(), 177.0F, (float)vOffset, 51, 24, 256, 256)
      }

      protected open fun updateWidgetNarration(narration: NarrationElementOutput) {
      }
   }

   @OnlyIn(Dist.CLIENT)
   private inner class TerrainCheckbox(x: Int, y: Int, size: Int) : AbstractButton(x, y, size, size, Component.empty() as Component) {
      public open fun onPress() {
         LoiterConfigScreen.this.skipTerrain = !LoiterConfigScreen.this.skipTerrain
      }

      protected open fun renderWidget(guiGraphics: GuiGraphics, mouseX: Int, mouseY: Int, partialTick: Float) {
         if (LoiterConfigScreen.this.skipTerrain) {
            guiGraphics.blit(LoiterConfigScreen.TEXTURE, this.getX(), this.getY(), 229.0F, 16.0F, 15, 15, 256, 256)
         }
      }

      protected open fun updateWidgetNarration(narration: NarrationElementOutput) {
      }
   }

   @OnlyIn(Dist.CLIENT)
   private inner class ToggleButton(x: Int, y: Int, width: Int, height: Int) : AbstractButton(x, y, width, height, Component.empty() as Component) {
      public open fun onPress() {
         LoiterConfigScreen.this.active = !LoiterConfigScreen.this.active
         LoiterConfigScreen.this.sendLoiterConfigToServer()
      }

      protected open fun renderWidget(guiGraphics: GuiGraphics, mouseX: Int, mouseY: Int, partialTick: Float) {
         guiGraphics.blit(
            LoiterConfigScreen.TEXTURE, this.getX(), this.getY(), 177.0F, (float)(if (LoiterConfigScreen.this.active) 0 else 25), 51, 24, 256, 256
         )
      }

      protected open fun updateWidgetNarration(narration: NarrationElementOutput) {
      }
   }
}
