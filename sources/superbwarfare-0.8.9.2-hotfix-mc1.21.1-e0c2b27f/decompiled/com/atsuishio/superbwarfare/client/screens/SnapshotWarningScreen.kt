package com.atsuishio.superbwarfare.client.screens

import java.util.Locale
import net.minecraft.ChatFormatting
import net.minecraft.client.Minecraft
import net.minecraft.client.gui.GuiGraphics
import net.minecraft.client.gui.components.AbstractButton
import net.minecraft.client.gui.components.Button
import net.minecraft.client.gui.components.MultiLineLabel
import net.minecraft.client.gui.components.events.GuiEventListener
import net.minecraft.client.gui.screens.Screen
import net.minecraft.client.gui.screens.TitleScreen
import net.minecraft.network.chat.Component
import net.minecraft.network.chat.FormattedText
import net.neoforged.api.distmarker.Dist
import net.neoforged.api.distmarker.OnlyIn
import net.neoforged.bus.api.EventPriority
import net.neoforged.bus.api.SubscribeEvent
import net.neoforged.fml.common.EventBusSubscriber
import net.neoforged.fml.loading.FMLEnvironment
import net.neoforged.fml.loading.LoadingModList
import net.neoforged.fml.loading.moddiscovery.ModFileInfo
import net.neoforged.neoforge.client.event.ScreenEvent.Init.Post
import org.apache.maven.artifact.versioning.DefaultArtifactVersion

@OnlyIn(Dist.CLIENT)
public class SnapshotWarningScreen(lastScreen: Screen) : Screen(
      Component.translatable("warning.superbwarfare.title.snapshot").withStyle(ChatFormatting.BOLD) as Component
   ) {
   public final val lastScreen: Screen
   private final var message: MultiLineLabel
   private final var freezeTicks: Int
   private final var button: AbstractButton?

   init {
      this.lastScreen = lastScreen
      val var10001: MultiLineLabel = MultiLineLabel.EMPTY
      this.message = var10001
      this.freezeTicks = 100
   }

   public fun initButtons(yOffset: Int) {
      val button: AbstractButton = this.createProceedButton(yOffset)
      this.button = button
      this.addRenderableWidget(button as GuiEventListener)
      if (this.button != null) {
         this.button.active = false
      }
   }

   public open fun renderBackground(guiGraphics: GuiGraphics, mouseX: Int, mouseY: Int, partialTick: Float) {
      val var10000: Minecraft = this.minecraft
      if (var10000.level == null) {
         this.renderPanorama(guiGraphics, partialTick)
      }

      this.renderMenuBackground(guiGraphics)
   }

   protected open fun init() {
      super.init()
      val var10001: MultiLineLabel = MultiLineLabel.create(
         this.font, Component.translatable("warning.superbwarfare.content.snapshot") as Component, this.width - 100
      )
      this.message = var10001
      this.initButtons((this.message.getLineCount() + 1) * 18)
   }

   public open fun tick() {
      super.tick()
      if (this.button != null) {
         this.button.setMessage(Component.translatable("gui.proceed").append(" (${this.freezeTicks / 20}s)") as Component)
      }

      if (this.freezeTicks > 0) {
         this.freezeTicks += -1
      } else if (this.button != null) {
         this.button.active = true
      }
   }

   private fun createProceedButton(yOffset: Int): AbstractButton {
      val var10000: Button = Button.builder(Component.translatable("gui.proceed").append(" (${this.freezeTicks / 20}s)") as Component, { it: Button ->
         mc.setScreen(`this$0`.lastScreen)
      }).bounds(this.width / 2 - 75, 100 + yOffset, 150, 20).build()
      return var10000 as AbstractButton
   }

   public open fun render(pGuiGraphics: GuiGraphics, pMouseX: Int, pMouseY: Int, pPartialTick: Float) {
      this.renderBackground(pGuiGraphics, pMouseX, pMouseY, pPartialTick)
      pGuiGraphics.drawString(this.font, this.title, (this.width - this.font.width(this.title as FormattedText)) / 2, 30, 16777215)
      this.message.renderLeftAligned(pGuiGraphics, this.width / 2 - this.message.getWidth() / 2, 70, 18, 16777215)
      super.render(pGuiGraphics, pMouseX, pMouseY, pPartialTick)
   }

   public open fun onClose() {
      mc.setScreen(this.lastScreen)
   }

   @EventBusSubscriber([Dist.CLIENT])
   public companion object {
      public final var firstTimeStart: Boolean
         internal set

      @SubscribeEvent(priority = EventPriority.HIGH)
      public fun onTitleScreenOpen(event: Post) {
         if (FMLEnvironment.production) {
            if (!this.firstTimeStart && event.getScreen() is TitleScreen) {
               val var10000: DefaultArtifactVersion = this.getVersion()
               if (var10000 != null) {
                  val var3: java.lang.String = var10000.toString()
                  val var4: java.lang.String = var3.toLowerCase(Locale.ROOT)
                  if (StringsKt.contains$default(var4, "snapshot", false, 2, null)) {
                     val var5: Minecraft = mc
                     val var10003: Screen = event.getScreen()
                     var5.setScreen(SnapshotWarningScreen(var10003))
                     this.firstTimeStart = true
                  }
               }
            }
         }
      }

      public fun getVersion(): DefaultArtifactVersion? {
         val var10000: ModFileInfo = LoadingModList.get().getModFileById("superbwarfare")
         return if (var10000 == null) null else DefaultArtifactVersion(var10000.versionString())
      }
   }
}
