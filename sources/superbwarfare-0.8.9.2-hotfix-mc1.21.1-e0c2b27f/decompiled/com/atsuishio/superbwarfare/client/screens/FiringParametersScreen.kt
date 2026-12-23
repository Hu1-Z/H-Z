package com.atsuishio.superbwarfare.client.screens

import com.atsuishio.superbwarfare.item.misc.FiringParametersItem
import com.atsuishio.superbwarfare.network.message.send.FiringParametersEditMessage
import com.atsuishio.superbwarfare.tools.MinecraftUtil
import com.mojang.blaze3d.vertex.PoseStack
import com.mojang.math.Axis
import net.minecraft.ChatFormatting
import net.minecraft.client.GameNarrator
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
import net.minecraft.world.InteractionHand
import net.minecraft.world.item.ItemStack
import net.neoforged.api.distmarker.Dist
import net.neoforged.api.distmarker.OnlyIn

@OnlyIn(Dist.CLIENT)
public open class FiringParametersScreen(stack: ItemStack, hand: InteractionHand) : Screen(GameNarrator.NO_TITLE) {
   private final val stack: ItemStack
   private final val hand: InteractionHand

   public final lateinit var posX: EditBox
      internal set

   public final lateinit var posY: EditBox
      internal set

   public final lateinit var posZ: EditBox
      internal set

   public final lateinit var radius: EditBox
      internal set

   public final var isDepressed: Boolean
      internal set

   private final var init: Boolean

   protected final var imageWidth: Int
      internal set

   protected final var imageHeight: Int
      internal set

   init {
      this.stack = stack
      this.hand = hand
      this.imageWidth = 94
      this.imageHeight = 126
      if (!this.stack.isEmpty()) {
         this.isDepressed = firingParameters.isDepressed
      }
   }

   public open fun isPauseScreen(): Boolean {
      return false
   }

   public open fun tick() {
      super.tick()
      if (!this.init) {
         if (!this.stack.isEmpty()) {
            val parameters: FiringParametersItem.Parameters = firingParameters
            val pos: BlockPos = parameters.pos
            this.posX.setValue(java.lang.String.valueOf(pos.getX()))
            this.posY.setValue(java.lang.String.valueOf(pos.getY()))
            this.posZ.setValue(java.lang.String.valueOf(pos.getZ()))
            this.radius.setValue(java.lang.String.valueOf(Math.max(0, parameters.radius)))
         }

         this.init = true
      }
   }

   public open fun render(pGuiGraphics: GuiGraphics, pMouseX: Int, pMouseY: Int, pPartialTick: Float) {
      this.renderBlurredBackground(pPartialTick)
      this.renderBg(pGuiGraphics, pMouseX, pMouseY)
      this.renderPositions(pGuiGraphics, pMouseX, pMouseY, pPartialTick)
      super.render(pGuiGraphics, pMouseX, pMouseY, pPartialTick)
   }

   public open fun renderBackground(guiGraphics: GuiGraphics, mouseX: Int, mouseY: Int, partialTick: Float) {
   }

   protected fun renderPositions(pGuiGraphics: GuiGraphics, pMouseX: Int, pMouseY: Int, pPartialTick: Float) {
      val poseStack: PoseStack = pGuiGraphics.pose()
      poseStack.pushPose()
      val i: Int = (this.width - this.imageWidth) / 2
      val j: Int = (this.height - this.imageHeight) / 2
      poseStack.rotateAround(Axis.ZP.rotationDegrees(5.0F), (float)(i + 41), (float)(j + 22), 0.0F)
      this.posX.render(pGuiGraphics, pMouseX, pMouseY, pPartialTick)
      this.posY.render(pGuiGraphics, pMouseX, pMouseY, pPartialTick)
      this.posZ.render(pGuiGraphics, pMouseX, pMouseY, pPartialTick)
      this.radius.render(pGuiGraphics, pMouseX, pMouseY, pPartialTick)
      poseStack.popPose()
   }

   protected fun renderBg(pGuiGraphics: GuiGraphics, pMouseX: Int, pMouseY: Int) {
      val i: Int = (this.width - this.imageWidth) / 2
      val j: Int = (this.height - this.imageHeight) / 2
      pGuiGraphics.blit(TEXTURE, i, (this.height - this.imageHeight) / 2, 0.0F, 0.0F, this.imageWidth, this.imageHeight, 140, 140)
      if (pMouseX >= i + 12 && pMouseX <= i + 47 && pMouseY >= j + 89 && pMouseY <= j + 109) {
         pGuiGraphics.renderTooltip(
            this.font,
            (
               if (this.isDepressed)
                  Component.translatable("tips.superbwarfare.mortar.target_pos.depressed_trajectory").withStyle(ChatFormatting.WHITE)
                  else
                  Component.translatable("tips.superbwarfare.mortar.target_pos.lofted_trajectory").withStyle(ChatFormatting.WHITE)
            ) as Component,
            pMouseX,
            pMouseY
         )
      }
   }

   protected open fun init() {
      super.init()
      this.subInit()
      val i: Int = (this.width - this.imageWidth) / 2
      val j: Int = (this.height - this.imageHeight) / 2
      this.addRenderableWidget(FiringParametersScreen.ModeButton(i + 12, (this.height - this.imageHeight) / 2 + 89, 35, 20) as GuiEventListener)
      this.addRenderableWidget(FiringParametersScreen.DoneButton(i + 50, j + 94, 23, 14) as GuiEventListener)
   }

   protected fun subInit() {
      val i: Int = (this.width - this.imageWidth) / 2
      val j: Int = (this.height - this.imageHeight) / 2
      this.posX = EditBox(this.font, i + 44, (this.height - this.imageHeight) / 2 + 20, 60, 12, Component.empty() as Component)
      this.initEditBox(this.posX)
      this.posY = EditBox(this.font, i + 43, j + 37, 60, 12, Component.empty() as Component)
      this.initEditBox(this.posY)
      this.posZ = EditBox(this.font, i + 42, j + 54, 60, 12, Component.empty() as Component)
      this.initEditBox(this.posZ)
      this.radius = EditBox(this.font, i + 41, j + 71, 20, 12, Component.empty() as Component)
      this.initEditBox(this.radius)
      this.radius.setMaxLength(2)
      this.radius.setFilter({ it: java.lang.String ->
         Regex("\\d*").matches(it)
      })
   }

   protected fun initEditBox(editBox: EditBox) {
      editBox.setCanLoseFocus(true)
      editBox.setTextColor(11706236)
      editBox.setTextColorUneditable(5983292)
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
         if (FiringParametersScreen.this.init) {
            if (FiringParametersScreen.this.minecraft != null) {
               val var10000: Minecraft = FiringParametersScreen.this.minecraft
               var10000.setScreen(null)
            }

            val var10003: java.lang.String = FiringParametersScreen.this.posX.getValue()
            val var10002: Int = this.getEditBoxValue(var10003)
            val var10004: java.lang.String = FiringParametersScreen.this.posY.getValue()
            val var3: Int = this.getEditBoxValue(var10004)
            val var10005: java.lang.String = FiringParametersScreen.this.posZ.getValue()
            val var4: Int = this.getEditBoxValue(var10005)
            val var10006: java.lang.String = FiringParametersScreen.this.radius.getValue()
            MinecraftUtil.sendPacketToServer(
               FiringParametersEditMessage(
                  var10002,
                  var3,
                  var4,
                  Math.max(0, this.getEditBoxValue(var10006)),
                  FiringParametersScreen.this.isDepressed,
                  FiringParametersScreen.this.hand === InteractionHand.MAIN_HAND
               )
            )
         }
      }

      protected open fun renderWidget(pGuiGraphics: GuiGraphics, pMouseX: Int, pMouseY: Int, pPartialTick: Float) {
         if (this.isHovered) {
            pGuiGraphics.blit(FiringParametersScreen.TEXTURE, this.getX(), this.getY(), 95.0F, 1.0F, 23, 14, 140, 140)
         }
      }

      protected open fun updateWidgetNarration(pNarrationElementOutput: NarrationElementOutput) {
      }

      public fun getEditBoxValue(value: String): Int {
         if (value == "-") {
            return 0
         } else {
            var var2: Int
            try {
               var2 = Integer.parseInt(value)
            } catch (var4: NumberFormatException) {
               var2 = 0
            }

            return var2
         }
      }
   }

   @OnlyIn(Dist.CLIENT)
   internal inner class ModeButton(pX: Int, pY: Int, pWidth: Int, pHeight: Int) : AbstractButton(pX, pY, pWidth, pHeight, Component.empty() as Component) {
      public open fun onPress() {
         FiringParametersScreen.this.isDepressed = !FiringParametersScreen.this.isDepressed
      }

      protected open fun renderWidget(pGuiGraphics: GuiGraphics, pMouseX: Int, pMouseY: Int, pPartialTick: Float) {
         val isDepressed: Boolean = FiringParametersScreen.this.isDepressed
         pGuiGraphics.blit(
            FiringParametersScreen.TEXTURE,
            this.getX(),
            if (isDepressed) this.getY() + 10 else this.getY(),
            96.0F,
            (float)(if (isDepressed) 37 else 16),
            35,
            if (isDepressed) 10 else 20,
            140,
            140
         )
      }

      protected open fun updateWidgetNarration(pNarrationElementOutput: NarrationElementOutput) {
      }
   }
}
