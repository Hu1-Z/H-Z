package com.atsuishio.superbwarfare.client.screens

import com.atsuishio.superbwarfare.event.ClientEventHandler
import com.mojang.blaze3d.vertex.PoseStack
import net.minecraft.client.Minecraft
import net.minecraft.client.gui.GuiGraphics
import net.minecraft.client.gui.components.AbstractButton
import net.minecraft.client.gui.components.EditBox
import net.minecraft.client.gui.components.events.GuiEventListener
import net.minecraft.client.gui.narration.NarrationElementOutput
import net.minecraft.client.gui.screens.Screen
import net.minecraft.core.BlockPos
import net.minecraft.network.chat.Component
import net.minecraft.resources.ResourceLocation
import net.neoforged.api.distmarker.Dist
import net.neoforged.api.distmarker.OnlyIn

@OnlyIn(Dist.CLIENT)
public open class MissilePosInputScreen : Screen(Component.translatable("container.superbwarfare.missile_pos_input") as Component) {
   public final lateinit var posX: EditBox
      internal set

   public final lateinit var posY: EditBox
      internal set

   public final lateinit var posZ: EditBox
      internal set

   private final var init: Boolean

   protected final var imageWidth: Int = 92
      internal set

   protected final var imageHeight: Int = 75
      internal set

   public open fun tick() {
      super.tick()
      if (!this.init) {
         val pos: BlockPos = ClientEventHandler.missileLockingPos
         if (ClientEventHandler.missileLockingPos != null) {
            this.posX.setValue(java.lang.String.valueOf(pos.getX()))
            this.posY.setValue(java.lang.String.valueOf(pos.getY()))
            this.posZ.setValue(java.lang.String.valueOf(pos.getZ()))
         }

         this.init = true
      }
   }

   public open fun isPauseScreen(): Boolean {
      return false
   }

   public open fun render(pGuiGraphics: GuiGraphics, pMouseX: Int, pMouseY: Int, pPartialTick: Float) {
      this.renderBlurredBackground(pPartialTick)
      val i: Int = (this.width - this.imageWidth) / 2
      val j: Int = (this.height - this.imageHeight) / 2
      pGuiGraphics.blit(TEXTURE, i, (this.height - this.imageHeight) / 2, 0.0F, 0.0F, this.imageWidth, this.imageHeight, 128, 128)
      pGuiGraphics.drawString(this.font, this.title, i + 6, j + 3, 4210752, false)
      super.render(pGuiGraphics, pMouseX, pMouseY, pPartialTick)
      this.renderPositions(pGuiGraphics, pMouseX, pMouseY, pPartialTick)
   }

   public open fun renderBackground(guiGraphics: GuiGraphics, mouseX: Int, mouseY: Int, partialTick: Float) {
   }

   protected fun renderPositions(pGuiGraphics: GuiGraphics, pMouseX: Int, pMouseY: Int, pPartialTick: Float) {
      val poseStack: PoseStack = pGuiGraphics.pose()
      poseStack.pushPose()
      this.posX.render(pGuiGraphics, pMouseX, pMouseY, pPartialTick)
      this.posY.render(pGuiGraphics, pMouseX, pMouseY, pPartialTick)
      this.posZ.render(pGuiGraphics, pMouseX, pMouseY, pPartialTick)
      poseStack.popPose()
   }

   protected open fun init() {
      super.init()
      val i: Int = (this.width - this.imageWidth) / 2
      val j: Int = (this.height - this.imageHeight) / 2
      this.posX = EditBox(this.font, i + 19, (this.height - this.imageHeight) / 2 + 14, 60, 12, Component.empty() as Component)
      this.initEditBox(this.posX)
      this.posY = EditBox(this.font, i + 19, j + 27, 60, 12, Component.empty() as Component)
      this.initEditBox(this.posY)
      this.posZ = EditBox(this.font, i + 19, j + 40, 60, 12, Component.empty() as Component)
      this.initEditBox(this.posZ)
      this.addRenderableWidget(MissilePosInputScreen.DoneButton(i + 24, j + 54, 48, 15) as GuiEventListener)
   }

   protected fun initEditBox(editBox: EditBox) {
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

   public companion object {
      private final val TEXTURE: ResourceLocation
   }

   @OnlyIn(Dist.CLIENT)
   internal inner class DoneButton(pX: Int, pY: Int, pWidth: Int, pHeight: Int) : AbstractButton(pX, pY, pWidth, pHeight, Component.empty() as Component) {
      public open fun onPress() {
         if (MissilePosInputScreen.this.init) {
            if (MissilePosInputScreen.this.minecraft != null) {
               val var10000: Minecraft = MissilePosInputScreen.this.minecraft
               var10000.setScreen(null)
            }

            var var10001: java.lang.String = MissilePosInputScreen.this.posX.getValue()
            var var4: Int = this.getEditBoxValue(var10001)
            if (var4 != null) {
               val x: Int = var4
               var10001 = MissilePosInputScreen.this.posY.getValue()
               var4 = this.getEditBoxValue(var10001)
               if (var4 != null) {
                  val y: Int = var4
                  var10001 = MissilePosInputScreen.this.posZ.getValue()
                  var4 = this.getEditBoxValue(var10001)
                  if (var4 != null) {
                     ClientEventHandler.missileLockingPos = BlockPos(x, y, var4)
                  }
               }
            }
         }
      }

      protected open fun updateWidgetNarration(pNarrationElementOutput: NarrationElementOutput) {
      }

      protected open fun renderWidget(pGuiGraphics: GuiGraphics, pMouseX: Int, pMouseY: Int, pPartialTick: Float) {
         pGuiGraphics.blit(MissilePosInputScreen.TEXTURE, this.getX(), this.getY(), 0.0F, if (this.isHovered) 92.0F else 76.0F, 48, 15, 128, 128)
      }

      public fun getEditBoxValue(value: String): Int? {
         var var2: Int
         try {
            var2 = Integer.parseInt(value)
         } catch (var4: NumberFormatException) {
            var2 = null
         }

         return var2
      }
   }
}
