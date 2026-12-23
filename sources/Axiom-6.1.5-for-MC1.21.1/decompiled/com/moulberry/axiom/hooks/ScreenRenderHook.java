package com.moulberry.axiom.hooks;

import com.mojang.blaze3d.systems.RenderSystem;
import com.moulberry.axiom.Axiom;
import com.moulberry.axiom.AxiomClient;
import com.moulberry.axiom.ContextMenuManager;
import com.moulberry.axiom.Dummy;
import com.moulberry.axiom.FlightSpeedAdjustment;
import com.moulberry.axiom.KeyPressOverlay;
import com.moulberry.axiom.Toasts;
import com.moulberry.axiom.VersionUtilsClient;
import com.moulberry.axiom.buildertools.BuilderToolManager;
import com.moulberry.axiom.capabilities.BuildSymmetry;
import com.moulberry.axiom.displayentity.DisplayEntityManipulator;
import com.moulberry.axiom.editor.EditorUI;
import com.moulberry.axiom.marker.MarkerEntityManipulator;
import com.moulberry.axiom.render.BlockRenderCache;
import com.moulberry.axiom.screen.SwitchBuilderToolScreen;
import com.moulberry.axiom.utils.RenderHelper;
import com.moulberry.axiom.world_modification.Dispatcher;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.class_1041;
import net.minecraft.class_1306;
import net.minecraft.class_1657;
import net.minecraft.class_2561;
import net.minecraft.class_2960;
import net.minecraft.class_310;
import net.minecraft.class_327;
import net.minecraft.class_332;
import net.minecraft.class_4587;

public class ScreenRenderHook {
   private static final class_2960 HOTBAR_SELECTION_SPRITE = class_2960.method_60654("hud/hotbar_selection");
   private static final class_2960 HOTBAR_OFFHAND_LEFT_SPRITE = class_2960.method_60654("hud/hotbar_offhand_left");
   private static final class_2960 HOTBAR_OFFHAND_RIGHT_SPRITE = class_2960.method_60654("hud/hotbar_offhand_right");
   private static final class_2960 TOOL_SWAPPER_LOCATION = class_2960.method_60654("axiom:gui/tool_swapper.png");
   private static int waitingForServerToGiveDispatchSendsTimer = 0;
   private static class_2561 overlayText;
   private static int overlayTextTicks;
   public static List<ScreenRenderHook.ScreenText> renderText = new ArrayList<>();

   public static void renderFirst(class_332 guiGraphics, int scaledWidth, int scaledHeight, float tickDelta) {
      class_310 mc = class_310.method_1551();
      int screenWidth = mc.method_22683().method_4489();
      int screenHeight = mc.method_22683().method_4506();
      int desiredScale = Math.max(1, Math.round(screenHeight / 540.0F));
      float guiScaleFloat = (float)mc.method_22683().method_4495();
      class_4587 pose = guiGraphics.method_51448();

      for (ScreenRenderHook.ScreenText screenText : renderText) {
         class_2561 component = screenText.component;
         int width = mc.field_1772.method_27525(component);
         pose.method_22903();
         pose.method_22905(1.0F / guiScaleFloat, 1.0F / guiScaleFloat, 1.0F / guiScaleFloat);
         pose.method_46416(Math.round(screenText.screenAmountX * screenWidth), Math.round(screenText.screenAmountY * screenHeight), 0.0F);
         pose.method_22905(desiredScale, desiredScale, desiredScale);
         guiGraphics.method_25294(-width / 2 - 2, -9 / 2 - 2, width / 2 + 2, 9 / 2 + 2, Integer.MIN_VALUE);
         guiGraphics.method_27535(mc.field_1772, component, -width / 2, -9 / 2, -1);
         pose.method_22909();
      }

      renderText.clear();
   }

   public static void render(class_332 guiGraphics, int scaledWidth, int scaledHeight, float tickDelta) {
      class_310 mc = class_310.method_1551();
      if (AxiomClient.isAxiomActive()) {
         BlockRenderCache.renderTick(guiGraphics);
         if (!mc.field_1705.field_2035.field_1690.field_1842) {
            if (mc.field_1705.field_2035.field_1755 == null) {
               guiGraphics.method_51448().method_22903();
               guiGraphics.method_51448().method_46416(0.0F, 0.0F, 5000.0F);
               if (ContextMenuManager.getInstance().isActive()) {
                  ContextMenuManager.getInstance().render(guiGraphics, scaledWidth, scaledHeight, tickDelta);
               } else if (BuilderToolManager.isToolSlotActive()) {
                  BuilderToolManager.renderScreen(guiGraphics, scaledWidth, scaledHeight, tickDelta);
               } else if (FlightSpeedAdjustment.isEnabled()) {
                  FlightSpeedAdjustment.render(guiGraphics, scaledWidth, scaledHeight, tickDelta);
               } else if (BuildSymmetry.isActiveAndHasModifier() && Axiom.configuration.builderTools.showSymmetryEnabledIcon && !EditorUI.isActive()) {
                  VersionUtilsClient.genericBlit(
                     guiGraphics,
                     Dummy.GUI_TEXTURED,
                     TOOL_SWAPPER_LOCATION,
                     scaledWidth / 2 - 8,
                     scaledHeight / 2 + 24,
                     142.0F,
                     0.0F,
                     16,
                     16,
                     16,
                     16,
                     256,
                     256,
                     1090519039
                  );
                  RenderHelper.tryFlush(guiGraphics);
               }

               if (Axiom.configuration.visuals.showKeyHints) {
                  List<String> keyHints = List.of();
                  if (BuilderToolManager.isToolSlotActive()) {
                     keyHints = BuilderToolManager.getKeyHints();
                  } else if (DisplayEntityManipulator.hasActiveGizmo()) {
                     keyHints = DisplayEntityManipulator.getKeyHints();
                  } else if (MarkerEntityManipulator.hasActiveGizmo()) {
                     keyHints = MarkerEntityManipulator.getKeyHints();
                  }

                  if (!keyHints.isEmpty()) {
                     class_327 font = class_310.method_1551().field_1772;
                     int[] widths = new int[keyHints.size()];
                     int maxWidth = 0;

                     for (int i = 0; i < keyHints.size(); i++) {
                        String keyHint = keyHints.get(i);
                        int width = font.method_1727(keyHint);
                        if (width > maxWidth) {
                           maxWidth = width;
                        }

                        widths[i] = width;
                     }

                     class_1041 window = class_310.method_1551().method_22683();
                     double otherScale = 4.0 / window.method_4495();
                     int hintHeight = 9 * keyHints.size();
                     int padding = 2;
                     int y = scaledHeight - (int)(9.0 * otherScale) - hintHeight - 30 - padding + 1;
                     if (Toasts.isRenderingToast()) {
                        y -= 43;
                     }

                     guiGraphics.method_25294(scaledWidth - maxWidth - padding * 2, y - padding, scaledWidth, y + hintHeight + padding - 1, -1728053248);

                     for (int i = 0; i < keyHints.size(); i++) {
                        String keyHint = keyHints.get(i);
                        guiGraphics.method_25303(font, keyHint, scaledWidth - widths[i] - padding, y + 9 * i, -1);
                     }
                  }
               }

               guiGraphics.method_51448().method_22909();
            }

            Toasts.render(guiGraphics, scaledWidth, scaledHeight, tickDelta);
            if (Axiom.configuration.visuals.keypressOverlay) {
               renderKeypressOverlay(guiGraphics, scaledWidth, scaledHeight, mc);
            }

            class_327 font = class_310.method_1551().field_1772;
            if (waitingForServerToGiveDispatchSendsTimer > 10) {
               float timerWithPartial = waitingForServerToGiveDispatchSendsTimer + tickDelta;
               float alphaFactor = timerWithPartial >= 20.0F ? 1.0F : (timerWithPartial - 10.0F) / 10.0F;
               int alpha = (int)(255.0F * alphaFactor);
               guiGraphics.method_25300(
                  font, "[Axiom] Waiting for server to process chunk changes...", scaledWidth / 2, scaledHeight - 90, alpha << 24 | 16777045
               );
            }

            if (overlayText != null && overlayTextTicks > 0 && !ContextMenuManager.getInstance().isActive()) {
               float timerWithPartial = overlayTextTicks - tickDelta;
               float alphaFactor = timerWithPartial >= 10.0F ? 1.0F : timerWithPartial / 10.0F;
               int alpha = (int)(255.0F * alphaFactor);
               int width = font.method_27525(overlayText);
               int x = scaledWidth / 2 - width / 2;
               int y = scaledHeight - 80;
               boolean background = Axiom.configuration.visuals.statusBackground;
               if (background) {
                  guiGraphics.method_25294(x - 2, y - 2, x + width + 1, y + 9 + 1, alpha / 2 << 24);
               }

               guiGraphics.method_51439(font, overlayText, x, y, alpha << 24 | 16777215, !background);
            }

            RenderHelper.tryFlush(guiGraphics);
         }
      }
   }

   public static void setOverlayText(class_2561 component) {
      overlayText = component;
      overlayTextTicks = 60;
   }

   public static void tick() {
      if (Dispatcher.exhaustedDispatchSends()) {
         if (waitingForServerToGiveDispatchSendsTimer < 30) {
            waitingForServerToGiveDispatchSendsTimer++;
         }
      } else if (waitingForServerToGiveDispatchSendsTimer > 0) {
         waitingForServerToGiveDispatchSendsTimer--;
      }

      if (overlayTextTicks > 0) {
         overlayTextTicks--;
      }
   }

   private static void renderKeypressOverlay(class_332 guiGraphics, int screenWidth, int screenHeight, class_310 mc) {
      List<KeyPressOverlay.StringWithOpacity> strings = KeyPressOverlay.getStrings(mc.field_1772);
      if (!strings.isEmpty()) {
         class_1041 window = class_310.method_1551().method_22683();
         float scale = 4.0F / (float)window.method_4495();
         int width = 0;

         for (KeyPressOverlay.StringWithOpacity string : strings) {
            width += string.width();
         }

         int scaledWidth = (int)Math.ceil(width * scale);
         int hotbarRight = screenWidth / 2 + 120;
         int centerX = (hotbarRight + screenWidth) / 2;
         if (centerX + scaledWidth / 2 > screenWidth) {
            centerX = screenWidth - scaledWidth / 2;
         }

         int baseY = screenHeight - 24;
         class_4587 pose = guiGraphics.method_51448();
         pose.method_22903();
         pose.method_46416(centerX, baseY, 0.0F);
         pose.method_22905(scale, scale, scale);
         pose.method_46416(-centerX, -baseY, 0.0F);
         int x = centerX - width / 2;
         int y = baseY - 9;
         guiGraphics.method_25294(x - 1, y - 1, x + width + 1, y + 9, -1728053248);

         for (KeyPressOverlay.StringWithOpacity string : strings) {
            String str = string.string();
            int opacity = string.opacity();
            guiGraphics.method_25303(mc.field_1772, str, x, y, 16777215 | opacity << 24);
            x += string.width();
         }

         pose.method_22909();
      }
   }

   public static void renderHotbar(class_332 guiGraphics, int scaledWidth, int scaledHeight, float tickDelta) {
      if (class_310.method_1551().field_1719 instanceof class_1657 player) {
         if (!(ContextMenuManager.getInstance().getActiveScreen() instanceof SwitchBuilderToolScreen)) {
            if (BuilderToolManager.isToolSlotActive() || Axiom.configuration.builderTools.showBuilderToolSlot) {
               RenderSystem.enableBlend();
               RenderSystem.defaultBlendFunc();
               int mid = scaledWidth / 2;
               class_1306 humanoidArm = player.method_6068();
               if (humanoidArm == class_1306.field_6182) {
                  VersionUtilsClient.genericBlitSprite(guiGraphics, Dummy.GUI_TEXTURED, HOTBAR_OFFHAND_LEFT_SPRITE, mid - 91 - 29, scaledHeight - 23, 29, 24);
                  if (BuilderToolManager.isToolSlotActive()) {
                     VersionUtilsClient.genericBlitSprite(guiGraphics, Dummy.GUI_TEXTURED, HOTBAR_SELECTION_SPRITE, mid - 91 - 30, scaledHeight - 23, 24, 23);
                  }

                  VersionUtilsClient.blit256(
                     guiGraphics, TOOL_SWAPPER_LOCATION, mid - 91 - 26, scaledHeight - 19, 46 + 16 * BuilderToolManager.getToolSlotSelected(), 0, 16, 16
                  );
                  if (!BuilderToolManager.canUseBuilderTools()) {
                     guiGraphics.method_25294(mid - 91 - 26, scaledHeight - 19, mid - 91 - 26 + 16, scaledHeight - 19 + 16, -1442840576);
                  }
               } else {
                  VersionUtilsClient.genericBlitSprite(guiGraphics, Dummy.GUI_TEXTURED, HOTBAR_OFFHAND_RIGHT_SPRITE, mid + 91, scaledHeight - 23, 29, 24);
                  if (BuilderToolManager.isToolSlotActive()) {
                     VersionUtilsClient.genericBlitSprite(guiGraphics, Dummy.GUI_TEXTURED, HOTBAR_SELECTION_SPRITE, mid + 91 + 6, scaledHeight - 23, 24, 23);
                  }

                  VersionUtilsClient.blit256(
                     guiGraphics, TOOL_SWAPPER_LOCATION, mid + 101, scaledHeight - 19, 46 + 16 * BuilderToolManager.getToolSlotSelected(), 0, 16, 16
                  );
                  if (!BuilderToolManager.canUseBuilderTools()) {
                     guiGraphics.method_25294(mid + 101, scaledHeight - 19, mid + 101 + 16, scaledHeight - 19 + 16, -1442840576);
                  }
               }
            }
         }
      }
   }

   public record ScreenText(class_2561 component, float screenAmountX, float screenAmountY) {
   }
}
