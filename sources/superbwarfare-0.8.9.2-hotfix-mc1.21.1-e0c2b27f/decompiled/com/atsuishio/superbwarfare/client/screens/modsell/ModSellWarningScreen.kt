package com.atsuishio.superbwarfare.client.screens.modsell

import com.atsuishio.superbwarfare.config.client.EnvironmentChecksumConfig
import java.net.InetAddress
import java.security.MessageDigest
import java.util.HexFormat
import net.minecraft.ChatFormatting
import net.minecraft.client.gui.components.AbstractButton
import net.minecraft.client.gui.components.Button
import net.minecraft.client.gui.components.Checkbox
import net.minecraft.client.gui.layouts.Layout
import net.minecraft.client.gui.layouts.LayoutElement
import net.minecraft.client.gui.layouts.LinearLayout
import net.minecraft.client.gui.screens.Screen
import net.minecraft.client.gui.screens.multiplayer.JoinMultiplayerScreen
import net.minecraft.client.gui.screens.multiplayer.WarningScreen
import net.minecraft.network.chat.CommonComponents
import net.minecraft.network.chat.Component
import net.neoforged.api.distmarker.Dist
import net.neoforged.api.distmarker.OnlyIn

@OnlyIn(Dist.CLIENT)
public class ModSellWarningScreen(lastScreen: Screen) : WarningScreen(
      Component.literal(TranslationRecord.INSTANCE.get(TranslationRecord.INSTANCE.TITLE)).withStyle(ChatFormatting.BOLD) as Component,
      Component.literal(TranslationRecord.INSTANCE.get(TranslationRecord.INSTANCE.CONTENT)) as Component,
      Component.literal(TranslationRecord.INSTANCE.get(TranslationRecord.INSTANCE.CHECK)) as Component,
      Component.literal(TranslationRecord.INSTANCE.get(TranslationRecord.INSTANCE.TITLE))
         .withStyle(ChatFormatting.BOLD)
         .append("\n")
         .append(Component.literal(TranslationRecord.INSTANCE.get(TranslationRecord.INSTANCE.CONTENT)) as Component) as Component
   ) {
   public final val lastScreen: Screen

   init {
      this.lastScreen = lastScreen
   }

   protected open fun addFooterButtons(): Layout {
      val linearlayout: LinearLayout = LinearLayout.horizontal().spacing(8)
      linearlayout.addChild(Button.builder(CommonComponents.GUI_PROCEED, { it: Button ->
         if (`this$0`.stopShowing != null) {
            val var10000: Checkbox = `this$0`.stopShowing
            if (var10000.selected()) {
               EnvironmentChecksumConfig.ENVIRONMENT_CHECKSUM.set(ENVIRONMENT_CHECKSUM)
               EnvironmentChecksumConfig.ENVIRONMENT_CHECKSUM.save()
            }
         }

         mc.setScreen(JoinMultiplayerScreen(`this$0`.lastScreen) as Screen)
      }).build() as LayoutElement)
      linearlayout.addChild(Button.builder(CommonComponents.GUI_BACK, { it: Button ->
         `this$0`.onClose()
      }).build() as LayoutElement)
      return linearlayout as Layout
   }

   private fun createProceedButton(yOffset: Int): AbstractButton {
      val var10000: Button = Button.builder(CommonComponents.GUI_PROCEED, { it: Button ->
         if (`this$0`.stopShowing != null) {
            val var10000: Checkbox = `this$0`.stopShowing
            if (var10000.selected()) {
               EnvironmentChecksumConfig.ENVIRONMENT_CHECKSUM.set(ENVIRONMENT_CHECKSUM)
               EnvironmentChecksumConfig.ENVIRONMENT_CHECKSUM.save()
            }
         }

         mc.setScreen(JoinMultiplayerScreen(`this$0`.lastScreen) as Screen)
      }).bounds(this.width / 2 - 155, 100 + yOffset, 150, 20).build()
      return var10000 as AbstractButton
   }

   public companion object {
      public final val ENVIRONMENT_CHECKSUM: String

      public fun generateEnvironmentHash(): String {
         return this.sha256(
            CollectionsKt.joinToString$default(
               CollectionsKt.listOf(
                  arrayOf(
                     System.getProperty("os.name"),
                     System.getProperty("os.arch"),
                     System.getProperty("java.vm.version"),
                     System.getProperty("java.home"),
                     System.getProperty("user.name"),
                     this.getHostName(),
                     "stupidNoPayWarningChecksum"
                  )
               ),
               "|",
               null,
               null,
               0,
               null,
               null,
               62,
               null
            )
         )
      }

      private fun getHostName(): String {
         try {
            val var10000: java.lang.String = InetAddress.getLocalHost().getHostName()
            return var10000
         } catch (var2: Exception) {
            System.err.println(var2.getMessage())
            return "error"
         }
      }

      private fun sha256(input: String): String {
         try {
            val digest: MessageDigest = MessageDigest.getInstance("SHA-256")
            val var10001: ByteArray = input.getBytes(Charsets.UTF_8)
            val var10000: java.lang.String = HexFormat.of().formatHex(digest.digest(var10001))
            return var10000
         } catch (var5: Exception) {
            System.err.println(var5.getMessage())
            return ""
         }
      }
   }
}
