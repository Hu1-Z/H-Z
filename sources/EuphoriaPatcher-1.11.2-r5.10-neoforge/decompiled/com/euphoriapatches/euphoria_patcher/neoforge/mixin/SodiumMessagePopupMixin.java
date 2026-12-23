package com.euphoriapatches.euphoria_patcher.neoforge.mixin;

import com.euphoriapatches.euphoria_patcher.EuphoriaPatcher;
import com.euphoriapatches.euphoria_patcher.integration.ShaderLoader;
import com.euphoriapatches.euphoria_patcher.integration.sodium.SodiumDonationPrompt;
import com.euphoriapatches.euphoria_patcher.logging.EuphoriaLogger;
import com.euphoriapatches.euphoria_patcher.services.ShaderDetector;
import com.euphoriapatches.euphoria_patcher.util.ReflectionUtils;
import com.euphoriapatches.euphoria_patcher.util.UserPersistentData;
import java.net.URI;
import java.util.ArrayList;
import java.util.List;
import org.spongepowered.asm.mixin.Dynamic;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Coerce;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Pseudo
@Mixin(targets = "net.irisshaders.iris.gui.screen.ShaderPackScreen", remap = false)
public class SodiumMessagePopupMixin {
   @Unique
   private static final int euphoriaPatcher$MARGIN = 5;
   @Unique
   private static final int euphoriaPatcher$MIN_WIDTH = 200;
   @Unique
   private static final int euphoriaPatcher$PREFERRED_WIDTH = 250;
   @Unique
   private static final int euphoriaPatcher$LINE_HEIGHT = 11;
   @Unique
   private static final String euphoriaPatcher$URL = "https://euphoriapatches.com/support";
   @Unique
   private static boolean euphoriaPatcher$resolvedThisSession;
   @Unique
   private Object euphoriaPatcher$prompt;
   @Unique
   private boolean euphoriaPatcher$renderHookLogged;

   @Inject(method = "init", at = @At("TAIL"), require = 0)
   private void euphoriaPatcher$initPrompt(CallbackInfo ci) {
      try {
         this.euphoriaPatcher$tryInitPrompt();
      } catch (Throwable t) {
         euphoriaPatcher$debugLog("Donation prompt setup failed, skipping: " + t);
      }
   }

   @Unique
   private void euphoriaPatcher$tryInitPrompt() {
      if (this.euphoriaPatcher$prompt != null && SodiumDonationPrompt.isShowing(this.euphoriaPatcher$prompt)) {
         SodiumDonationPrompt.relayout(
            this.euphoriaPatcher$prompt, this.euphoriaPatcher$screenDim("width", "field_22789"), this.euphoriaPatcher$screenDim("height", "field_22790")
         );
      } else if (!euphoriaPatcher$resolvedThisSession && this.euphoriaPatcher$optionMenuOpen() && this.euphoriaPatcher$isEuphoriaShaderActive()) {
         euphoriaPatcher$resolvedThisSession = true;
         boolean sodium = SodiumDonationPrompt.isAvailable();
         boolean eligible = SodiumDonationPrompt.shouldShow();
         boolean noBlockingPacks = this.euphoriaPatcher$noBlockingShaderpacks();
         if (sodium && eligible && noBlockingPacks) {
            List<Object> lines = this.euphoriaPatcher$message();
            Object font = this.euphoriaPatcher$font();
            int boxWidth = this.euphoriaPatcher$boxWidth(font, lines);
            this.euphoriaPatcher$prompt = SodiumDonationPrompt.show(
               this.euphoriaPatcher$screenDim("width", "field_22789"),
               this.euphoriaPatcher$screenDim("height", "field_22790"),
               boxWidth,
               this.euphoriaPatcher$boxHeight(font, lines, boxWidth),
               lines,
               this.euphoriaPatcher$text("euphoria_patcher.donation.button"),
               () -> this.euphoriaPatcher$openUrl(),
               () -> UserPersistentData.save(UserPersistentData.SaveData.of(UserPersistentData.DataField.CLICKED_SUPPORT_POPUP, true))
            );
            euphoriaPatcher$debugLog("Donation prompt " + (this.euphoriaPatcher$prompt != null ? "shown" : "failed to build"));
         } else {
            euphoriaPatcher$debugLog(
               "Donation prompt not shown this session: sodium=" + sodium + ", eligible=" + eligible + ", noBlockingPacks=" + noBlockingPacks
            );
         }
      }
   }

   @Inject(method = {"render", "extractRenderState"}, at = @At("TAIL"), require = 0)
   @Dynamic
   private void euphoriaPatcher$renderPrompt(@Coerce Object guiGraphics, int mouseX, int mouseY, float delta, CallbackInfo ci) {
      if (!this.euphoriaPatcher$renderHookLogged) {
         this.euphoriaPatcher$renderHookLogged = true;
         euphoriaPatcher$debugLog("Render hook fired with " + (guiGraphics == null ? "null" : guiGraphics.getClass().getName()));
      }

      SodiumDonationPrompt.render(this.euphoriaPatcher$prompt, guiGraphics, mouseX, mouseY, delta);
   }

   @Inject(method = "mouseClicked(DDI)Z", at = @At("HEAD"), cancellable = true, require = 0)
   @Dynamic
   private void euphoriaPatcher$mouseClickedLegacy(double mouseX, double mouseY, int button, CallbackInfoReturnable<Boolean> cir) {
      if (SodiumDonationPrompt.forwardInput(this.euphoriaPatcher$prompt, new Class[]{double.class, double.class, int.class}, mouseX, mouseY, button)) {
         cir.setReturnValue(true);
      }
   }

   @Inject(method = "mouseClicked(Lnet/minecraft/client/input/MouseButtonEvent;Z)Z", at = @At("HEAD"), cancellable = true, require = 0)
   @Dynamic
   private void euphoriaPatcher$mouseClickedEvent(@Coerce Object event, boolean doubleClick, CallbackInfoReturnable<Boolean> cir) {
      if (event != null && SodiumDonationPrompt.forwardInput(this.euphoriaPatcher$prompt, new Class[]{event.getClass(), boolean.class}, event, doubleClick)) {
         cir.setReturnValue(true);
      }
   }

   @Inject(method = "keyPressed(III)Z", at = @At("HEAD"), cancellable = true, require = 0)
   @Dynamic
   private void euphoriaPatcher$keyPressedLegacy(int keyCode, int scanCode, int modifiers, CallbackInfoReturnable<Boolean> cir) {
      if (SodiumDonationPrompt.forwardInput(this.euphoriaPatcher$prompt, new Class[]{int.class, int.class, int.class}, keyCode, scanCode, modifiers)) {
         cir.setReturnValue(true);
      }
   }

   @Inject(method = "keyPressed(Lnet/minecraft/client/input/KeyEvent;)Z", at = @At("HEAD"), cancellable = true, require = 0)
   @Dynamic
   private void euphoriaPatcher$keyPressedEvent(@Coerce Object event, CallbackInfoReturnable<Boolean> cir) {
      if (event != null && SodiumDonationPrompt.forwardInput(this.euphoriaPatcher$prompt, new Class[]{event.getClass()}, event)) {
         cir.setReturnValue(true);
      }
   }

   @Unique
   private boolean euphoriaPatcher$optionMenuOpen() {
      return Boolean.TRUE.equals(ReflectionUtils.getFieldValue(this, "optionMenuOpen"));
   }

   @Unique
   private int euphoriaPatcher$screenDim(String mojmapName, String intermediaryName) {
      Object value = ReflectionUtils.getFieldValue(this, mojmapName, intermediaryName);
      return value instanceof Integer ? (Integer)value : 480;
   }

   @Unique
   private boolean euphoriaPatcher$isEuphoriaShaderActive() {
      try {
         ShaderDetector detector = EuphoriaPatcher.getInstance().getShaderDetector();
         return detector != null && detector.isEuphoriaPatchesShader(ShaderLoader.getCurrentShaderpackPath());
      } catch (Throwable t) {
         return false;
      }
   }

   @Unique
   private boolean euphoriaPatcher$noBlockingShaderpacks() {
      try {
         ShaderDetector detector = EuphoriaPatcher.getInstance().getShaderDetector();
         return detector == null ? true : detector.noDevVersionsInstalled() && !detector.hasShaderpackNamed("ComplementaryReimagined-Testing");
      } catch (Throwable t) {
         return true;
      }
   }

   @Unique
   private List<Object> euphoriaPatcher$message() {
      List<Object> lines = new ArrayList<>();
      lines.add(this.euphoriaPatcher$text("euphoria_patcher.donation.line1"));
      lines.add(
         this.euphoriaPatcher$text("euphoria_patcher.donation.line2", this.euphoriaPatcher$coloured("euphoria_patcher.donation.line2.highlight", 14699220))
      );
      lines.add(
         this.euphoriaPatcher$text("euphoria_patcher.donation.line3", this.euphoriaPatcher$coloured("euphoria_patcher.donation.line3.highlight", 8575994))
      );
      lines.add(
         this.euphoriaPatcher$text("euphoria_patcher.donation.line4", this.euphoriaPatcher$coloured("euphoria_patcher.donation.line4.highlight", 16754263))
      );
      lines.add(this.euphoriaPatcher$text("euphoria_patcher.donation.line5"));
      return lines;
   }

   @Unique
   private Object euphoriaPatcher$text(String key, Object... args) {
      for (String[] names : new String[][]{
         {"net.minecraft.network.chat.Component", "translatable", "translatable"}, {"net.minecraft.class_2561", "method_43471", "method_43469"}
      }) {
         try {
            Class<?> component = Class.forName(names[0]);
            return args.length == 0
               ? component.getMethod(names[1], String.class).invoke(null, key)
               : component.getMethod(names[2], String.class, Object[].class).invoke(null, key, args);
         } catch (Throwable var8) {
         }
      }

      euphoriaPatcher$debugLog("Could not build translatable text for " + key);
      return null;
   }

   @Unique
   private Object euphoriaPatcher$coloured(String key, int rgb) {
      Object text = this.euphoriaPatcher$text(key);
      if (text == null) {
         return null;
      }

      Object direct = ReflectionUtils.invokeMethod(text, new String[]{"withColor", "method_54663"}, new Class[]{int.class}, rgb);
      if (direct != null) {
         return direct;
      }

      try {
         Class<?> textColorClass = ReflectionUtils.firstClass("net.minecraft.network.chat.TextColor", "net.minecraft.class_5251");
         Class<?> styleClass = ReflectionUtils.firstClass("net.minecraft.network.chat.Style", "net.minecraft.class_2583");
         Object color = ReflectionUtils.invokeMethod(textColorClass, new String[]{"fromRgb", "method_27717"}, new Class[]{int.class}, rgb);
         Object emptyStyle = ReflectionUtils.getFieldValue(styleClass, "EMPTY", "field_24360");
         Object style = ReflectionUtils.invokeMethod(emptyStyle, new String[]{"withColor", "method_27703"}, new Class[]{textColorClass}, color);
         Object styled = ReflectionUtils.invokeMethod(text, new String[]{"setStyle", "method_10862"}, new Class[]{styleClass}, style);
         return styled != null ? styled : text;
      } catch (Throwable t) {
         euphoriaPatcher$debugLog("Could not colour text " + key + ": " + t);
         return text;
      }
   }

   @Unique
   private int euphoriaPatcher$boxWidth(Object font, List<Object> lines) {
      int widest = 0;

      for (Object line : lines) {
         widest = Math.max(widest, this.euphoriaPatcher$textWidth(font, line));
      }

      return Math.max(200, Math.min(250, widest + 10));
   }

   @Unique
   private int euphoriaPatcher$boxHeight(Object font, List<Object> lines, int width) {
      int wrapWidth = width - 10;
      int height = 34;

      for (Object line : lines) {
         int rows = Math.max(1, -Math.floorDiv(-this.euphoriaPatcher$textWidth(font, line), wrapWidth));
         height += rows * 11 + 8;
      }

      return height;
   }

   @Unique
   private Object euphoriaPatcher$font() {
      Class<?> minecraft = ReflectionUtils.firstClass("net.minecraft.client.Minecraft", "net.minecraft.class_310");
      if (minecraft == null) {
         return null;
      }

      for (String getInstance : new String[]{"getInstance", "method_1551"}) {
         Object instance = ReflectionUtils.invokeMethod(minecraft, getInstance, new Class[0]);
         if (instance != null) {
            return ReflectionUtils.getFieldValue(instance, "font", "field_1772");
         }
      }

      return null;
   }

   @Unique
   private int euphoriaPatcher$textWidth(Object font, Object line) {
      Class<?> formattedText = ReflectionUtils.firstClass("net.minecraft.network.chat.FormattedText", "net.minecraft.class_5348");
      if (font != null && line != null && formattedText != null) {
         for (String name : new String[]{"width", "method_27525"}) {
            Object width = ReflectionUtils.invokeMethod(font, name, new Class[]{formattedText}, line);
            if (width instanceof Integer) {
               return (Integer)width;
            }
         }

         return 250;
      } else {
         return 250;
      }
   }

   @Unique
   private void euphoriaPatcher$openUrl() {
      try {
         Class<?> blaze3dClass = Class.forName("com.mojang.blaze3d.Blaze3D");
         blaze3dClass.getMethod("openUri", URI.class).invoke(null, URI.create("https://euphoriapatches.com/support"));
      } catch (Throwable var4) {
         try {
            Class<?> util = ReflectionUtils.firstClass("net.minecraft.Util", "net.minecraft.util.Util");
            Object platform = util.getMethod("getPlatform").invoke(null);
            platform.getClass().getMethod("openUri", String.class).invoke(platform, "https://euphoriapatches.com/support");
         } catch (Throwable t) {
            euphoriaPatcher$debugLog("Failed to open https://euphoriapatches.com/support: " + t);
         }
      }
   }

   @Unique
   private static void euphoriaPatcher$debugLog(String message) {
      EuphoriaLogger.debugLog("[SodiumMessagePopupMixin] " + message);
   }
}
