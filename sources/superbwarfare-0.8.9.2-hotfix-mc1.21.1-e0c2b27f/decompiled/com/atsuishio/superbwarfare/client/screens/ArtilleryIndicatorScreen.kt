package com.atsuishio.superbwarfare.client.screens

import com.atsuishio.superbwarfare.item.misc.FiringParametersItem
import com.atsuishio.superbwarfare.network.message.send.FiringParametersEditMessage
import com.atsuishio.superbwarfare.tools.MinecraftUtil
import com.mojang.blaze3d.vertex.PoseStack
import net.minecraft.ChatFormatting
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
public open class ArtilleryIndicatorScreen(stack: ItemStack, hand: InteractionHand) : Screen(
      Component.translatable("item.superbwarfare.artillery_indicator") as Component
   ) {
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
      this.imageWidth = 176
      this.imageHeight = 84
      if (!this.stack.isEmpty()) {
         this.isDepressed = firingParameters.isDepressed
      }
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

   public open fun isPauseScreen(): Boolean {
      return false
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
      this.posX.render(pGuiGraphics, pMouseX, pMouseY, pPartialTick)
      this.posY.render(pGuiGraphics, pMouseX, pMouseY, pPartialTick)
      this.posZ.render(pGuiGraphics, pMouseX, pMouseY, pPartialTick)
      this.radius.render(pGuiGraphics, pMouseX, pMouseY, pPartialTick)
      poseStack.popPose()
   }

   protected fun renderBg(pGuiGraphics: GuiGraphics, pMouseX: Int, pMouseY: Int) {
      val i: Int = (this.width - this.imageWidth) / 2
      val j: Int = (this.height - this.imageHeight) / 2
      pGuiGraphics.blit(TEXTURE, i, (this.height - this.imageHeight) / 2, 0.0F, 0.0F, this.imageWidth, this.imageHeight, 256, 256)
      if (pMouseX >= i + 98 && pMouseX <= i + 162 && pMouseY >= j + 19 && pMouseY <= j + 49) {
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

      pGuiGraphics.drawString(this.font, this.title, i + 6, j + 6, 4210752, false)
   }

   protected open fun init() {
      super.init()
      this.subInit()
      val i: Int = (this.width - this.imageWidth) / 2
      val j: Int = (this.height - this.imageHeight) / 2
      this.addRenderableWidget(ArtilleryIndicatorScreen.ModeButton(i + 99, (this.height - this.imageHeight) / 2 + 19, 64, 30) as GuiEventListener)
      this.addRenderableWidget(ArtilleryIndicatorScreen.DoneButton(i + 113, j + 54, 48, 15) as GuiEventListener)
   }

   protected fun subInit() {
      val i: Int = (this.width - this.imageWidth) / 2
      val j: Int = (this.height - this.imageHeight) / 2
      this.posX = EditBox(this.font, i + 24, (this.height - this.imageHeight) / 2 + 20, 60, 12, Component.empty() as Component)
      this.initEditBox(this.posX)
      this.posY = EditBox(this.font, i + 24, j + 33, 60, 12, Component.empty() as Component)
      this.initEditBox(this.posY)
      this.posZ = EditBox(this.font, i + 24, j + 46, 60, 12, Component.empty() as Component)
      this.initEditBox(this.posZ)
      this.radius = EditBox(this.font, i + 24, j + 59, 20, 12, Component.empty() as Component)
      this.initEditBox(this.radius)
      this.radius.setMaxLength(2)
      this.radius.setFilter({ it: java.lang.String ->
         Regex("\\d*").matches(it)
      })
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
         if (ArtilleryIndicatorScreen.this.init) {
            if (ArtilleryIndicatorScreen.this.minecraft != null) {
               val var10000: Minecraft = ArtilleryIndicatorScreen.this.minecraft
               var10000.setScreen(null)
            }

            val var10003: java.lang.String = ArtilleryIndicatorScreen.this.posX.getValue()
            val var10002: Int = this.getEditBoxValue(var10003)
            val var10004: java.lang.String = ArtilleryIndicatorScreen.this.posY.getValue()
            val var3: Int = this.getEditBoxValue(var10004)
            val var10005: java.lang.String = ArtilleryIndicatorScreen.this.posZ.getValue()
            val var4: Int = this.getEditBoxValue(var10005)
            val var10006: java.lang.String = ArtilleryIndicatorScreen.this.radius.getValue()
            MinecraftUtil.sendPacketToServer(
               FiringParametersEditMessage(
                  var10002,
                  var3,
                  var4,
                  Math.max(0, this.getEditBoxValue(var10006)),
                  ArtilleryIndicatorScreen.this.isDepressed,
                  ArtilleryIndicatorScreen.this.hand === InteractionHand.MAIN_HAND
               )
            )
         }
      }

      protected open fun renderWidget(pGuiGraphics: GuiGraphics, pMouseX: Int, pMouseY: Int, pPartialTick: Float) {
         pGuiGraphics.blit(ArtilleryIndicatorScreen.TEXTURE, this.getX(), this.getY(), 177.0F, (float)(if (this.isHovered) 16 else 0), 48, 15, 256, 256)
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
         ArtilleryIndicatorScreen.this.isDepressed = !ArtilleryIndicatorScreen.this.isDepressed
      }

      protected open fun renderWidget(pGuiGraphics: GuiGraphics, pMouseX: Int, pMouseY: Int, pPartialTick: Float) {
         val isDepressed: Boolean = ArtilleryIndicatorScreen.this.isDepressed
         pGuiGraphics.blit(
            ArtilleryIndicatorScreen.TEXTURE,
            this.getX(),
            if (isDepressed) this.getY() + 14 else this.getY(),
            177.0F,
            (float)(if (isDepressed) 62 else 33),
            61,
            if (isDepressed) 14 else 28,
            256,
            256
         )
      }

      protected open fun updateWidgetNarration(pNarrationElementOutput: NarrationElementOutput) {
      }
   }
}
