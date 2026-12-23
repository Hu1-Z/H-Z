package com.moulberry.axiom.screen;

import com.moulberry.axiom.Axiom;
import com.moulberry.axiom.Dummy;
import com.moulberry.axiom.VersionUtilsClient;
import com.moulberry.axiom.block_maps.BlockColourMap;
import com.moulberry.axiom.custom_blocks.CustomBlock;
import com.moulberry.axiom.custom_blocks.ServerCustomBlocks;
import com.moulberry.axiom.exceptions.FaultyImplementationError;
import com.moulberry.axiom.hooks.CreativeModeInventoryScreenExt;
import com.moulberry.axiom.utils.AutoCleaningDynamicTexture;
import com.moulberry.axiom.utils.ColourUtils;
import com.moulberry.axiom.utils.OkLabColourUtils;
import com.moulberry.axiom.versioning.input_events.LegacyKeyEvent;
import com.moulberry.axiom.versioning.input_events.LegacyMouseButtonEvent;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.Set;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_1011;
import net.minecraft.class_124;
import net.minecraft.class_1277;
import net.minecraft.class_1657;
import net.minecraft.class_1661;
import net.minecraft.class_1703;
import net.minecraft.class_1713;
import net.minecraft.class_1723;
import net.minecraft.class_1735;
import net.minecraft.class_1761;
import net.minecraft.class_1792;
import net.minecraft.class_1799;
import net.minecraft.class_1802;
import net.minecraft.class_2246;
import net.minecraft.class_2371;
import net.minecraft.class_243;
import net.minecraft.class_2561;
import net.minecraft.class_2680;
import net.minecraft.class_2960;
import net.minecraft.class_310;
import net.minecraft.class_332;
import net.minecraft.class_342;
import net.minecraft.class_465;
import net.minecraft.class_481;
import net.minecraft.class_490;
import net.minecraft.class_5244;
import net.minecraft.class_5916;
import net.minecraft.class_746;
import net.minecraft.class_7706;
import org.jetbrains.annotations.Nullable;

public class CreativeColourScreen extends class_465<CreativeColourScreen.ItemPickerMenu> {
   private static final class_1277 CONTAINER = new class_1277(10);
   private static int scrollAmount = 0;
   private static final class_2960 BACKGROUND_TEXTURE = class_2960.method_60655("axiom", "textures/gui/creative_tab_colour_picker.png");
   private static final class_2960 DYNAMIC_TEXTURE_LOCATION = class_2960.method_60655("axiom", "dynamic/creative_colour_screen");
   private static final class_2960 INSET_CREATIVE_COLOUR_FLAG = class_2960.method_60654("axiom:inset_creative_colour_flag_toggle");
   private final class_481 creativeScreen;
   private AutoCleaningDynamicTexture dynamicTexture = null;
   public static int currentFlags = BlockColourMap.FLAG_SOLID | BlockColourMap.FLAG_OPAQUE | BlockColourMap.FLAG_FULL_CUBE;
   private static float currentHue = 0.0F;
   private static float currentSaturation = 1.0F;
   private static float currentBrightness = 1.0F;
   private float lastHue = currentHue;
   private int lastScale = 1;
   private float lastSaturation = currentSaturation;
   private float lastBrightness = currentBrightness;
   private int draggingElement = -1;
   private static int DRAGGING_SATVAL = 0;
   private static int DRAGGING_LARGE_HUE = 1;
   private static int DRAGGING_RGB_OR_HSV_START = 2;
   private final class_342[] rgbHsbInputs = new class_342[6];
   private class_342 hexEditBox = null;
   private boolean settingEditBoxes = false;

   public CreativeColourScreen(class_746 localPlayer, class_481 creativeScreen) {
      super(new CreativeColourScreen.ItemPickerMenu(localPlayer), localPlayer.method_31548(), class_2561.method_43471("axiom.color_picker"));
      localPlayer.field_7512 = this.field_2797;
      this.creativeScreen = creativeScreen;
      this.field_2792 = 195;
      this.field_2779 = 136;
   }

   protected void method_25426() {
      if (this.field_22787 != null && !this.field_22787.field_1724.method_56992()) {
         this.field_22787.field_1705.field_2035.method_1507(new class_490(this.field_22787.field_1724));
      } else {
         super.method_25426();
         this.creativeScreen.method_25423(this.field_22787, this.field_22789, this.field_22790);
         class_1792 yellowDyeItem = class_1802.field_8192;
         CustomCreativeTabButton button = new CustomCreativeTabButton(
            this.field_2776 - 36,
            this.field_2800 + 30,
            26,
            26,
            class_2561.method_43471("axiom.color_picker"),
            new class_1799(yellowDyeItem),
            () -> class_310.method_1551().field_1705.field_2035.method_1507(new CreativeColourScreen(this.field_22787.field_1724, this.creativeScreen))
         );
         button.field_22763 = false;
         this.method_37063(button);
         if (Axiom.configuration.creativeMenu.showGradientHelper) {
            this.method_37063(
               new CustomCreativeTabButton(
                  this.field_2776 - 36,
                  this.field_2800 + 30 + 36,
                  26,
                  26,
                  class_2561.method_43471("axiom.gradient_helper"),
                  new class_1799(class_1802.field_42716),
                  () -> class_310.method_1551().field_1705.field_2035.method_1507(new CreativeGradientScreen(this.field_22787.field_1724, this.creativeScreen))
               )
            );
         }

         for (int i = 0; i < 6; i++) {
            int y = this.field_2800 + 19 + 11 * i;
            if (i >= 3) {
               y += 6;
            }

            class_342 editBox = new class_342(this.field_22793, this.field_2776 + 156, y, 31, 9, class_5244.field_39003);
            editBox.method_1880(6);
            editBox.method_1858(false);
            editBox.method_1862(true);
            editBox.method_1868(-1);
            int editBoxType = i;
            editBox.method_1863(input -> {
               if (!this.settingEditBoxes) {
                  editBox.method_1868(-65536);

                  try {
                     float value = Float.parseFloat(input);
                     switch (editBoxType) {
                        case 0:
                           this.setRGB(Math.max(0.0F, Math.min(255.0F, value)), -1.0F, -1.0F, true, false);
                           break;
                        case 1:
                           this.setRGB(-1.0F, Math.max(0.0F, Math.min(255.0F, value)), -1.0F, true, false);
                           break;
                        case 2:
                           this.setRGB(-1.0F, -1.0F, Math.max(0.0F, Math.min(255.0F, value)), true, false);
                           break;
                        case 3:
                           this.setHSB(Math.max(0.0F, Math.min(360.0F, value)) / 360.0F, -1.0F, -1.0F, true);
                           break;
                        case 4:
                           this.setHSB(-1.0F, Math.max(0.0F, Math.min(100.0F, value)) / 100.0F, -1.0F, true);
                           break;
                        case 5:
                           this.setHSB(-1.0F, -1.0F, Math.max(0.0F, Math.min(100.0F, value) / 100.0F), true);
                     }

                     editBox.method_1868(-1);
                  } catch (NumberFormatException var5x) {
                  }
               }
            });
            this.method_37063(editBox);
            this.rgbHsbInputs[i] = editBox;
         }

         this.hexEditBox = new class_342(this.field_22793, this.field_2776 + 128, this.field_2800 + 94, 60, 9, class_5244.field_39003);
         this.hexEditBox.method_1880(10);
         this.hexEditBox.method_1858(false);
         this.hexEditBox.method_1868(-1);
         this.hexEditBox.method_47404(class_2561.method_43470("#FF0000"));
         this.hexEditBox.method_1863(input -> {
            if (!this.settingEditBoxes) {
               this.hexEditBox.method_1868(-65536);
               if (input.startsWith("0x")) {
                  input = input.substring(2);
               }

               String replaced = input.trim().toLowerCase(Locale.ROOT).replaceAll("[^0-9a-f]", "");
               if (!replaced.isEmpty()) {
                  if (replaced.length() > 6) {
                     replaced = replaced.substring(0, 6);
                  } else if (replaced.length() < 6) {
                     char lastChar = replaced.charAt(replaced.length() - 1);
                     StringBuilder builder = new StringBuilder(replaced);

                     while (builder.length() < 6) {
                        builder.append(lastChar);
                     }

                     replaced = builder.toString();
                  }

                  try {
                     int hex = (int)Long.parseLong(replaced, 16);
                     int red = hex >> 16 & 0xFF;
                     int green = hex >> 8 & 0xFF;
                     int blue = hex & 0xFF;
                     this.setRGB(red, green, blue, false, true);
                     this.hexEditBox.method_1868(-1);
                  } catch (NumberFormatException var7x) {
                  }
               }
            }
         });
         this.method_37063(this.hexEditBox);
         float[] rgb = new float[3];
         ColourUtils.HSBtoRGB(currentHue, currentSaturation, currentBrightness, rgb);
         this.settingEditBoxes = true;
         this.rgbHsbInputs[0].method_1852(String.format("%.1f", rgb[0]));
         this.rgbHsbInputs[1].method_1852(String.format("%.1f", rgb[1]));
         this.rgbHsbInputs[2].method_1852(String.format("%.1f", rgb[2]));
         this.rgbHsbInputs[3].method_1852(String.format("%.1f", currentHue * 360.0F));
         this.rgbHsbInputs[4].method_1852(String.format("%.1f", currentSaturation * 100.0F));
         this.rgbHsbInputs[5].method_1852(String.format("%.1f", currentBrightness * 100.0F));
         this.hexEditBox.method_1852(String.format("#%06x", (int)rgb[0] << 16 | (int)rgb[1] << 8 | (int)rgb[2]));
         this.settingEditBoxes = false;
      }
   }

   public void method_25410(class_310 minecraft, int width, int height) {
      this.method_25423(minecraft, width, height);
   }

   public boolean method_25400(char character, int modifiers) {
      for (class_342 rgbHsbInput : this.rgbHsbInputs) {
         if (rgbHsbInput.method_25400(character, modifiers)) {
            return true;
         }
      }

      return this.hexEditBox.method_25400(character, modifiers);
   }

   public boolean method_25404(int key, int scancode, int modifiers) {
      return this.keyPressed(new LegacyKeyEvent(key, scancode, modifiers));
   }

   public boolean keyPressed(LegacyKeyEvent keyEvent) {
      boolean hasFocused = false;

      for (class_342 rgbHsbInput : this.rgbHsbInputs) {
         if (VersionUtilsClient.legacyGuiEventListenerKeyPressed(rgbHsbInput, keyEvent)) {
            return true;
         }

         if (rgbHsbInput.method_25370() && keyEvent.key() == 256) {
            rgbHsbInput.method_25365(false);
            return true;
         }

         hasFocused |= rgbHsbInput.method_25370();
      }

      if (VersionUtilsClient.legacyGuiEventListenerKeyPressed(this.hexEditBox, keyEvent)) {
         return true;
      } else if (this.hexEditBox.method_25370() && keyEvent.key() == 256) {
         this.hexEditBox.method_25365(false);
         return true;
      } else {
         hasFocused |= this.hexEditBox.method_25370();
         if (hasFocused) {
            return true;
         } else if (VersionUtilsClient.legacyKeyMappingMatches(this.field_22787.field_1690.field_1890, keyEvent)) {
            ((CreativeModeInventoryScreenExt)this.creativeScreen).axiom$selectTab(class_7706.method_47344());
            this.field_22787.field_1705.field_2035.method_1507(this.creativeScreen);
            return true;
         } else {
            return super.method_25404(keyEvent.key(), keyEvent.scancode(), keyEvent.modifiers());
         }
      }
   }

   protected void method_2389(class_332 guiGraphics, float partialTick, int mouseX, int mouseY) {
      for (class_1761 creativeModeTab : class_7706.method_47335()) {
         ((CreativeModeInventoryScreenExt)this.creativeScreen).axiom$renderTabButton(guiGraphics, mouseX, mouseY, creativeModeTab, true);
      }

      VersionUtilsClient.genericBlit(
         guiGraphics, Dummy.GUI_TEXTURED, BACKGROUND_TEXTURE, this.field_2776, this.field_2800, 0.0F, 0.0F, this.field_2792, this.field_2779, 256, 256, -1
      );
      int sliderHeight = 11;

      for (int i = 0; i < 6; i++) {
         class_2561 letter = switch (i) {
            case 0 -> class_2561.method_43471("axiom.color_picker.red_abbreviation");
            case 1 -> class_2561.method_43471("axiom.color_picker.green_abbreviation");
            case 2 -> class_2561.method_43471("axiom.color_picker.blue_abbreviation");
            case 3 -> class_2561.method_43471("axiom.color_picker.hue_abbreviation");
            case 4 -> class_2561.method_43471("axiom.color_picker.saturation_abbreviation");
            case 5 -> class_2561.method_43471("axiom.color_picker.value_abbreviation");
            default -> throw new FaultyImplementationError();
         };
         int y = this.field_2800 + 19 + sliderHeight * i;
         if (i >= 3) {
            y += 6;
         }

         guiGraphics.method_51439(this.field_22793, letter, this.field_2776 + 104, y, -12566464, false);
      }

      guiGraphics.method_51439(
         this.field_22793, class_2561.method_43471("axiom.color_picker.hex"), this.field_2776 + 103, this.field_2800 + 94, -12566464, false
      );
      if ((currentFlags & BlockColourMap.FLAG_FULL_CUBE) != 0) {
         VersionUtilsClient.genericBlitSprite(guiGraphics, Dummy.GUI_TEXTURED, INSET_CREATIVE_COLOUR_FLAG, this.field_2776 + 46, this.field_2800 + 92, 12, 12);
      }

      if ((currentFlags & BlockColourMap.FLAG_SOLID) != 0) {
         VersionUtilsClient.genericBlitSprite(guiGraphics, Dummy.GUI_TEXTURED, INSET_CREATIVE_COLOUR_FLAG, this.field_2776 + 60, this.field_2800 + 92, 12, 12);
      }

      if ((currentFlags & BlockColourMap.FLAG_OPAQUE) != 0) {
         VersionUtilsClient.genericBlitSprite(guiGraphics, Dummy.GUI_TEXTURED, INSET_CREATIVE_COLOUR_FLAG, this.field_2776 + 74, this.field_2800 + 92, 12, 12);
      }

      if ((currentFlags & BlockColourMap.FLAG_SAME_TEXTURE) != 0) {
         VersionUtilsClient.genericBlitSprite(guiGraphics, Dummy.GUI_TEXTURED, INSET_CREATIVE_COLOUR_FLAG, this.field_2776 + 88, this.field_2800 + 92, 12, 12);
      }

      guiGraphics.method_27534(
         this.field_22793, class_2561.method_43471("axiom.color_picker.full_cube_abbreviation"), this.field_2776 + 52, this.field_2800 + 94, -1
      );
      guiGraphics.method_27534(
         this.field_22793, class_2561.method_43471("axiom.color_picker.solid_abbreviation"), this.field_2776 + 66, this.field_2800 + 94, -1
      );
      guiGraphics.method_27534(
         this.field_22793, class_2561.method_43471("axiom.color_picker.opaque_abbreviation"), this.field_2776 + 80, this.field_2800 + 94, -1
      );
      guiGraphics.method_27534(
         this.field_22793, class_2561.method_43471("axiom.color_picker.same_texture_abbreviation"), this.field_2776 + 94, this.field_2800 + 94, -1
      );
      int scale = Math.max(1, (int)class_310.method_1551().method_22683().method_4495());
      if (this.dynamicTexture == null
         || this.lastHue != currentHue
         || this.lastSaturation != currentSaturation
         || this.lastBrightness != currentBrightness
         || this.lastScale != scale) {
         this.lastHue = currentHue;
         this.lastSaturation = currentSaturation;
         this.lastBrightness = currentBrightness;
         if (this.dynamicTexture == null) {
            this.dynamicTexture = new AutoCleaningDynamicTexture(107 * scale, 70 * scale, true);
            this.lastScale = scale;
         } else if (this.lastScale != scale) {
            this.dynamicTexture.close();
            this.dynamicTexture = new AutoCleaningDynamicTexture(107 * scale, 70 * scale, true);
            this.lastScale = scale;
         }

         class_1011 image = this.dynamicTexture.method_4525();
         int currentHueH = (int)(currentHue * (52 * scale - 1));
         float[] rgb = new float[3];

         for (int h = 0; h < 52 * scale; h++) {
            int currentHueDelta = Math.abs(currentHueH - h);
            int argb;
            if (currentHueDelta == 0) {
               argb = -16777216;
            } else if (currentHueDelta <= 1) {
               argb = -1;
            } else {
               float hue = h / (52.0F * scale - 1.0F);
               ColourUtils.HSBtoRGB(hue, 1.0F, 1.0F, rgb);
               argb = 0xFF000000 | (int)rgb[0] << 16 | (int)rgb[1] << 8 | (int)rgb[2];
            }

            for (int x = 45 * scale; x < 54 * scale; x++) {
               image.method_4305(x, h, ColourUtils.argbToAbgr(argb));
            }
         }

         int currentSaturationX = (int)(currentSaturation * (43 * scale - 1));
         int currentBrightnessY = (int)((1.0F - currentBrightness) * (52 * scale - 1));

         for (int x = 0; x < 43 * scale; x++) {
            for (int y = 0; y < 52 * scale; y++) {
               float saturation = x / (43.0F * scale - 1.0F);
               float brightness = 1.0F - y / (52.0F * scale - 1.0F);
               int currentSaturationDelta = Math.abs(currentSaturationX - x);
               int currentBrightnessDelta = Math.abs(currentBrightnessY - y);
               int currentDelta = Math.min(currentSaturationDelta, currentBrightnessDelta);
               int argb;
               if (currentDelta == 0) {
                  argb = -16777216;
               } else if (Math.abs(currentDelta) <= 1) {
                  argb = -1;
               } else {
                  ColourUtils.HSBtoRGB(currentHue, saturation, brightness, rgb);
                  argb = 0xFF000000 | (int)rgb[0] << 16 | (int)rgb[1] << 8 | (int)rgb[2];
               }

               image.method_4305(x, y, ColourUtils.argbToAbgr(argb));
            }
         }

         ColourUtils.HSBtoRGB(currentHue, currentSaturation, currentBrightness, rgb);
         int argb = 0xFF000000 | (int)rgb[0] << 16 | (int)rgb[1] << 8 | (int)rgb[2];

         for (int x = 0; x < 36 * scale; x++) {
            for (int y = 54 * scale; y < 70 * scale; y++) {
               image.method_4305(x, y, ColourUtils.argbToAbgr(argb));
            }
         }

         float currentRed = rgb[0];
         float currentGreen = rgb[1];
         float currentBlue = rgb[2];
         int currentRedX = (int)(currentRed / 255.0F * (42 * scale - 1));
         int currentGreenX = (int)(currentGreen / 255.0F * (42 * scale - 1));
         int currentBlueX = (int)(currentBlue / 255.0F * (42 * scale - 1));
         int currentHX = (int)(currentHue * (42 * scale - 1));
         int currentSX = (int)(currentSaturation * (42 * scale - 1));
         int currentBX = (int)(currentBrightness * (42 * scale - 1));

         for (int i = 0; i < 6; i++) {
            if (i < 3) {
               for (int x = 0; x < 42 * scale; x++) {
                  int currentDelta;
                  if (i == 0) {
                     currentDelta = Math.abs(currentRedX - x);
                  } else if (i == 1) {
                     currentDelta = Math.abs(currentGreenX - x);
                  } else {
                     currentDelta = Math.abs(currentBlueX - x);
                  }

                  if (currentDelta == 0) {
                     argb = -16777216;
                  } else if (Math.abs(currentDelta) <= 1) {
                     argb = -1;
                  } else {
                     float red = i == 0 ? x / (42.0F * scale - 1.0F) * 255.0F : currentRed;
                     float green = i == 1 ? x / (42.0F * scale - 1.0F) * 255.0F : currentGreen;
                     float blue = i == 2 ? x / (42.0F * scale - 1.0F) * 255.0F : currentBlue;
                     argb = 0xFF000000 | (int)red << 16 | (int)green << 8 | (int)blue;
                  }

                  for (int y = 0; y < 9 * scale; y++) {
                     image.method_4305(x + 65 * scale, sliderHeight * i * scale + y, ColourUtils.argbToAbgr(argb));
                  }
               }
            } else {
               for (int x = 0; x < 42 * scale; x++) {
                  int currentDelta;
                  if (i == 3) {
                     currentDelta = Math.abs(currentHX - x);
                  } else if (i == 4) {
                     currentDelta = Math.abs(currentSX - x);
                  } else {
                     currentDelta = Math.abs(currentBX - x);
                  }

                  if (currentDelta == 0) {
                     argb = -16777216;
                  } else if (Math.abs(currentDelta) <= 1) {
                     argb = -1;
                  } else {
                     float h = i == 3 ? x / (42.0F * scale - 1.0F) : currentHue;
                     float s = i == 4 ? x / (42.0F * scale - 1.0F) : currentSaturation;
                     float b = i == 5 ? x / (42.0F * scale - 1.0F) : currentBrightness;
                     ColourUtils.HSBtoRGB(h, s, b, rgb);
                     argb = 0xFF000000 | (int)rgb[0] << 16 | (int)rgb[1] << 8 | (int)rgb[2];
                  }

                  for (int y = 0; y < 9 * scale; y++) {
                     image.method_4305(x + 65 * scale, (6 + sliderHeight * i) * scale + y, ColourUtils.argbToAbgr(argb));
                  }
               }
            }
         }

         this.dynamicTexture.method_4524();
         this.updateNearestBlocks(true);
      }

      class_310.method_1551().method_1531().method_4616(DYNAMIC_TEXTURE_LOCATION, this.dynamicTexture);
      VersionUtilsClient.genericBlit(
         guiGraphics,
         Dummy.GUI_TEXTURED,
         DYNAMIC_TEXTURE_LOCATION,
         this.field_2776 + 46,
         this.field_2800 + 18,
         0.0F,
         0.0F,
         107,
         70,
         107 * scale,
         70 * scale,
         107 * scale,
         70 * scale,
         -1
      );
   }

   private void updateNearestBlocks(boolean resetScroll) {
      if (resetScroll) {
         scrollAmount = 0;
      }

      float[] rgb = new float[3];
      ColourUtils.HSBtoRGB(currentHue, currentSaturation, currentBrightness, rgb);
      double[] lab = new double[3];
      OkLabColourUtils.rgb2lab(rgb[0], rgb[1], rgb[2], lab);
      List<class_2680> blocks = BlockColourMap.getNearestLabN(lab[0], lab[1], lab[2], currentFlags, 20 + scrollAmount);
      CONTAINER.method_5448();
      int toSkip = scrollAmount;
      int index = 0;
      Set<class_1799> addedItems = new HashSet<>();

      for (class_2680 blockState : blocks) {
         class_1799 itemStack = ServerCustomBlocks.getCustomOrVanillaStateFor(blockState).getCustomBlock().axiom$asItemStack();
         if (!itemStack.method_7960() && addedItems.add(itemStack)) {
            if (toSkip > 0) {
               toSkip--;
            } else {
               CONTAINER.method_5447(index, itemStack);
               if (++index >= 10) {
                  break;
               }
            }
         }
      }
   }

   protected void method_2388(class_332 guiGraphics, int i, int j) {
      guiGraphics.method_51439(this.field_22793, this.field_22785, 8, 6, -12566464, false);
   }

   public void method_25394(class_332 guiGraphics, int mouseX, int mouseY, float partialTick) {
      super.method_25394(guiGraphics, mouseX, mouseY, partialTick);
      if (this.draggingElement == -1) {
         if (mouseX >= this.field_2776 + 8 && mouseX <= this.field_2776 + 44 && mouseY >= this.field_2800 + 16 && mouseY <= this.field_2800 + 16 + 90) {
            guiGraphics.method_51448().method_22903();
            int scale = Math.max(1, (int)class_310.method_1551().method_22683().method_4495());
            float offset = (float)Math.floor(scale / 2.0F + 0.4F) / scale;
            guiGraphics.method_51448().method_46416(offset, offset, 266.0F);

            for (int i = 0; i < 10; i++) {
               int x = 17 + i % 2 * 18;
               int y = 22 + i / 2 * 18;
               guiGraphics.method_25300(this.field_22793, "#" + (i + 1 + scrollAmount), this.field_2776 + x, this.field_2800 + y, 1090519039);
            }

            guiGraphics.method_51448().method_22909();
         }

         if (mouseY >= this.field_2800 + 92 && mouseY <= this.field_2800 + 104) {
            if (mouseX >= this.field_2776 + 46 && mouseX <= this.field_2776 + 58) {
               class_2561 enabledOrDisabled;
               if ((currentFlags & BlockColourMap.FLAG_FULL_CUBE) != 0) {
                  enabledOrDisabled = class_2561.method_43470("[Enabled]").method_27692(class_124.field_1060);
               } else {
                  enabledOrDisabled = class_2561.method_43470("[Disabled]").method_27692(class_124.field_1061);
               }

               guiGraphics.method_51437(
                  this.field_22793,
                  List.of(
                     class_2561.method_43470("Full Cube").method_27692(class_124.field_1054),
                     class_2561.method_43470("Must be a full 1x1x1 cube"),
                     enabledOrDisabled
                  ),
                  Optional.empty(),
                  mouseX,
                  mouseY
               );
               return;
            }

            if (mouseX >= this.field_2776 + 60 && mouseX <= this.field_2776 + 72) {
               class_2561 enabledOrDisabled;
               if ((currentFlags & BlockColourMap.FLAG_SOLID) != 0) {
                  enabledOrDisabled = class_2561.method_43470("[Enabled]").method_27692(class_124.field_1060);
               } else {
                  enabledOrDisabled = class_2561.method_43470("[Disabled]").method_27692(class_124.field_1061);
               }

               guiGraphics.method_51437(
                  this.field_22793,
                  List.of(class_2561.method_43470("Solid").method_27692(class_124.field_1054), class_2561.method_43470("Must be collidable"), enabledOrDisabled),
                  Optional.empty(),
                  mouseX,
                  mouseY
               );
               return;
            }

            if (mouseX >= this.field_2776 + 74 && mouseX <= this.field_2776 + 86) {
               class_2561 enabledOrDisabled;
               if ((currentFlags & BlockColourMap.FLAG_OPAQUE) != 0) {
                  enabledOrDisabled = class_2561.method_43470("[Enabled]").method_27692(class_124.field_1060);
               } else {
                  enabledOrDisabled = class_2561.method_43470("[Disabled]").method_27692(class_124.field_1061);
               }

               guiGraphics.method_51437(
                  this.field_22793,
                  List.of(
                     class_2561.method_43470("Opaque").method_27692(class_124.field_1054),
                     class_2561.method_43470("Must not be transparent"),
                     enabledOrDisabled
                  ),
                  Optional.empty(),
                  mouseX,
                  mouseY
               );
               return;
            }

            if (mouseX >= this.field_2776 + 88 && mouseX <= this.field_2776 + 100) {
               class_2561 enabledOrDisabled;
               if ((currentFlags & BlockColourMap.FLAG_SAME_TEXTURE) != 0) {
                  enabledOrDisabled = class_2561.method_43470("[Enabled]").method_27692(class_124.field_1060);
               } else {
                  enabledOrDisabled = class_2561.method_43470("[Disabled]").method_27692(class_124.field_1061);
               }

               guiGraphics.method_51437(
                  this.field_22793,
                  List.of(
                     class_2561.method_43470("Same Texture").method_27692(class_124.field_1054),
                     class_2561.method_43470("Must have the same texture on all sides"),
                     enabledOrDisabled
                  ),
                  Optional.empty(),
                  mouseX,
                  mouseY
               );
               return;
            }
         }

         for (class_1761 creativeModeTab : class_7706.method_47335()) {
            if (((CreativeModeInventoryScreenExt)this.creativeScreen).axiom$checkTabHovering(guiGraphics, creativeModeTab, mouseX, mouseY)) {
               break;
            }
         }

         this.method_2380(guiGraphics, mouseX, mouseY);
      }
   }

   public boolean method_25403(double mouseX, double mouseY, int button, double deltaX, double deltaY) {
      return this.mouseDragged(new LegacyMouseButtonEvent(mouseX, mouseY, button), deltaX, deltaY);
   }

   public boolean mouseDragged(LegacyMouseButtonEvent event, double deltaX, double deltaY) {
      if (this.draggingElement != -1) {
         float relX = (float)event.x() - this.field_2776;
         float relY = (float)event.y() - this.field_2800;
         if (this.draggingElement == DRAGGING_SATVAL) {
            float s = Math.max(0.0F, Math.min(1.0F, (relX - 46.0F) / 43.0F));
            float b = 1.0F - Math.max(0.0F, Math.min(1.0F, (relY - 18.0F) / 52.0F));
            this.setHSB(-1.0F, s, b, false);
         } else if (this.draggingElement == DRAGGING_LARGE_HUE) {
            float h = Math.max(0.0F, Math.min(1.0F, (relY - 18.0F) / 52.0F));
            this.setHSB(h, -1.0F, -1.0F, false);
         } else {
            float value = Math.max(0.0F, Math.min(1.0F, (relX - 111.0F) / 42.0F));
            switch (this.draggingElement) {
               case 2:
                  this.setRGB(value * 255.0F, -1.0F, -1.0F, false, false);
                  break;
               case 3:
                  this.setRGB(-1.0F, value * 255.0F, -1.0F, false, false);
                  break;
               case 4:
                  this.setRGB(-1.0F, -1.0F, value * 255.0F, false, false);
                  break;
               case 5:
                  this.setHSB(value, -1.0F, -1.0F, false);
                  break;
               case 6:
                  this.setHSB(-1.0F, value, -1.0F, false);
                  break;
               case 7:
                  this.setHSB(-1.0F, -1.0F, value, false);
            }
         }

         return true;
      } else {
         return super.method_25403(event.x(), event.y(), event.button(), deltaX, deltaY);
      }
   }

   private void setRGB(float r, float g, float b, boolean skipSameEditBox, boolean skipHex) {
      float[] rgb = new float[3];
      ColourUtils.HSBtoRGB(currentHue, currentSaturation, currentBrightness, rgb);
      if (r >= 0.0F) {
         rgb[0] = r;
      }

      if (g >= 0.0F) {
         rgb[1] = g;
      }

      if (b >= 0.0F) {
         rgb[2] = b;
      }

      float[] hsb = new float[3];
      ColourUtils.RGBtoHSB(rgb[0], rgb[1], rgb[2], hsb);
      currentHue = hsb[0];
      currentSaturation = hsb[1];
      currentBrightness = hsb[2];
      this.settingEditBoxes = true;
      if (!skipSameEditBox || r < 0.0F) {
         setValueIfDifferent(this.rgbHsbInputs[0], String.format("%.1f", rgb[0]));
      }

      if (!skipSameEditBox || g < 0.0F) {
         setValueIfDifferent(this.rgbHsbInputs[1], String.format("%.1f", rgb[1]));
      }

      if (!skipSameEditBox || b < 0.0F) {
         setValueIfDifferent(this.rgbHsbInputs[2], String.format("%.1f", rgb[2]));
      }

      setValueIfDifferent(this.rgbHsbInputs[3], String.format("%.1f", currentHue * 360.0F));
      setValueIfDifferent(this.rgbHsbInputs[4], String.format("%.1f", currentSaturation * 100.0F));
      setValueIfDifferent(this.rgbHsbInputs[5], String.format("%.1f", currentBrightness * 100.0F));
      if (!skipHex) {
         setValueIfDifferent(this.hexEditBox, String.format("#%06x", (int)rgb[0] << 16 | (int)rgb[1] << 8 | (int)rgb[2]));
      }

      this.settingEditBoxes = false;
   }

   private void setHSB(float h, float s, float b, boolean skipSameEditBox) {
      if (h >= 0.0F) {
         currentHue = h;
      }

      if (s >= 0.0F) {
         currentSaturation = s;
      }

      if (b >= 0.0F) {
         currentBrightness = b;
      }

      float[] rgb = new float[3];
      ColourUtils.HSBtoRGB(currentHue, currentSaturation, currentBrightness, rgb);
      this.settingEditBoxes = true;
      setValueIfDifferent(this.rgbHsbInputs[0], String.format("%.1f", rgb[0]));
      setValueIfDifferent(this.rgbHsbInputs[1], String.format("%.1f", rgb[1]));
      setValueIfDifferent(this.rgbHsbInputs[2], String.format("%.1f", rgb[2]));
      if (!skipSameEditBox || h < 0.0F) {
         setValueIfDifferent(this.rgbHsbInputs[3], String.format("%.1f", currentHue * 360.0F));
      }

      if (!skipSameEditBox || s < 0.0F) {
         setValueIfDifferent(this.rgbHsbInputs[4], String.format("%.1f", currentSaturation * 100.0F));
      }

      if (!skipSameEditBox || b < 0.0F) {
         setValueIfDifferent(this.rgbHsbInputs[5], String.format("%.1f", currentBrightness * 100.0F));
      }

      setValueIfDifferent(this.hexEditBox, String.format("#%06x", (int)rgb[0] << 16 | (int)rgb[1] << 8 | (int)rgb[2]));
      this.settingEditBoxes = false;
   }

   private static void setValueIfDifferent(class_342 editBox, String value) {
      if (!editBox.method_1882().equals(value)) {
         editBox.method_1852(value);
      }
   }

   public boolean method_25402(double mouseX, double mouseY, int button) {
      return this.mouseClicked(new LegacyMouseButtonEvent(mouseX, mouseY, button), false);
   }

   public boolean mouseClicked(LegacyMouseButtonEvent mouseButtonEvent, boolean doubleClicked) {
      this.method_48267();
      double mouseX = mouseButtonEvent.x();
      double mouseY = mouseButtonEvent.y();
      if (mouseButtonEvent.button() == 0) {
         this.draggingElement = -1;
         double relX = mouseButtonEvent.x() - this.field_2776;
         double relY = mouseButtonEvent.y() - this.field_2800;
         if (mouseY >= this.field_2800 + 92 && mouseY <= this.field_2800 + 104) {
            if (mouseX >= this.field_2776 + 46 && mouseX <= this.field_2776 + 58) {
               if ((currentFlags & BlockColourMap.FLAG_FULL_CUBE) != 0) {
                  currentFlags = currentFlags & ~BlockColourMap.FLAG_FULL_CUBE;
               } else {
                  currentFlags = currentFlags | BlockColourMap.FLAG_FULL_CUBE;
               }

               this.updateNearestBlocks(true);
               return true;
            }

            if (mouseX >= this.field_2776 + 60 && mouseX <= this.field_2776 + 72) {
               if ((currentFlags & BlockColourMap.FLAG_SOLID) != 0) {
                  currentFlags = currentFlags & ~BlockColourMap.FLAG_SOLID;
               } else {
                  currentFlags = currentFlags | BlockColourMap.FLAG_SOLID;
               }

               this.updateNearestBlocks(true);
               return true;
            }

            if (mouseX >= this.field_2776 + 74 && mouseX <= this.field_2776 + 86) {
               if ((currentFlags & BlockColourMap.FLAG_OPAQUE) != 0) {
                  currentFlags = currentFlags & ~BlockColourMap.FLAG_OPAQUE;
               } else {
                  currentFlags = currentFlags | BlockColourMap.FLAG_OPAQUE;
               }

               this.updateNearestBlocks(true);
               return true;
            }

            if (mouseX >= this.field_2776 + 88 && mouseX <= this.field_2776 + 100) {
               if ((currentFlags & BlockColourMap.FLAG_SAME_TEXTURE) != 0) {
                  currentFlags = currentFlags & ~BlockColourMap.FLAG_SAME_TEXTURE;
               } else {
                  currentFlags = currentFlags | BlockColourMap.FLAG_SAME_TEXTURE;
               }

               this.updateNearestBlocks(true);
               return true;
            }
         }

         for (class_1761 creativeModeTab : class_7706.method_47335()) {
            if (((CreativeModeInventoryScreenExt)this.creativeScreen).axiom$checkTabClicked(creativeModeTab, relX, relY)) {
               return true;
            }
         }

         if (relX >= 46.0 && relX <= 89.0 && relY >= 18.0 && relY <= 70.0) {
            this.draggingElement = DRAGGING_SATVAL;
         } else if (relX >= 91.0 && relX <= 100.0 && relY >= 18.0 && relY <= 70.0) {
            this.draggingElement = DRAGGING_LARGE_HUE;
         } else if (relX >= 111.0 && relX <= 153.0) {
            for (int i = 0; i < 6; i++) {
               int y = 18 + 11 * i;
               if (i >= 3) {
                  y += 6;
               }

               if (relY >= y && relY <= y + 9) {
                  this.draggingElement = DRAGGING_RGB_OR_HSV_START + i;
               }
            }
         }

         if (this.draggingElement != -1) {
            this.mouseDragged(new LegacyMouseButtonEvent(mouseX, mouseY, mouseButtonEvent.button()), 0.0, 0.0);
            return true;
         }
      }

      return super.method_25402(mouseButtonEvent.x(), mouseButtonEvent.y(), mouseButtonEvent.button());
   }

   public boolean method_25406(double mouseX, double mouseY, int button) {
      return this.mouseReleased(new LegacyMouseButtonEvent(mouseX, mouseY, button));
   }

   public boolean mouseReleased(LegacyMouseButtonEvent event) {
      int mouseButton = event.button();
      double mouseX = event.x();
      double mouseY = event.y();
      if (mouseButton == 0) {
         if (this.draggingElement != -1) {
            this.draggingElement = -1;
            return true;
         }

         double relX = mouseX - this.field_2776;
         double relY = mouseY - this.field_2800;

         for (class_1761 creativeModeTab : class_7706.method_47335()) {
            if (((CreativeModeInventoryScreenExt)this.creativeScreen).axiom$checkTabClicked(creativeModeTab, relX, relY)) {
               ((CreativeModeInventoryScreenExt)this.creativeScreen).axiom$selectTab(creativeModeTab);
               class_310.method_1551().field_1705.field_2035.method_1507(this.creativeScreen);
               return true;
            }
         }
      }

      return super.method_25406(event.x(), event.y(), event.button());
   }

   public boolean method_25401(double mouseX, double mouseY, double f, double scroll) {
      if (super.method_25401(mouseX, mouseY, f, scroll)) {
         return true;
      }

      if (mouseX >= this.field_2776 + 8 && mouseX <= this.field_2776 + 44 && mouseY >= this.field_2800 + 16 && mouseY <= this.field_2800 + 16 + 90) {
         int newScrollAmount = Math.max(0, Math.min(90, scrollAmount - (int)Math.signum(scroll) * 2));
         if (newScrollAmount != scrollAmount) {
            scrollAmount = newScrollAmount;
            this.updateNearestBlocks(false);
            return true;
         }
      }

      return false;
   }

   protected void method_2383(@Nullable class_1735 slot, int i, int j, class_1713 clickType) {
      boolean isShiftClick = clickType == class_1713.field_7794;
      clickType = i == -999 && clickType == class_1713.field_7790 ? class_1713.field_7795 : clickType;
      if (slot == null && clickType != class_1713.field_7789) {
         ((CreativeColourScreen.ItemPickerMenu)this.field_2797).method_34254(class_1799.field_8037);
      } else if (slot == null || slot.method_7674(this.field_22787.field_1724)) {
         if (slot == ((CreativeColourScreen.ItemPickerMenu)this.field_2797).pickColourItemSlot) {
            class_1799 carried = ((CreativeColourScreen.ItemPickerMenu)this.field_2797).method_34255();
            CustomBlock block = ServerCustomBlocks.getFromItemStack(carried);
            if (block != null && block != class_2246.field_10124) {
               class_243 lab = BlockColourMap.getLab(block);
               if (lab != null) {
                  int rgb = OkLabColourUtils.lab2rgb(lab.field_1352, lab.field_1351, lab.field_1350);
                  float[] hsb = new float[3];
                  ColourUtils.RGBtoHSB(rgb >> 16 & 0xFF, rgb >> 8 & 0xFF, rgb & 0xFF, hsb);
                  this.setHSB(hsb[0], hsb[1], hsb[2], false);
               }
            }
         } else if (slot == ((CreativeColourScreen.ItemPickerMenu)this.field_2797).destroyItemSlot && isShiftClick) {
            for (int slotIndex = 0; slotIndex < this.field_22787.field_1724.field_7498.method_7602().size(); slotIndex++) {
               if (class_1723.method_36211(slotIndex)) {
                  this.field_22787.field_1724.field_7498.method_7611(slotIndex).method_7673(class_1799.field_8037);
                  this.field_22787.field_1761.method_2909(class_1799.field_8037, slotIndex);
               }
            }
         } else if (slot == ((CreativeColourScreen.ItemPickerMenu)this.field_2797).destroyItemSlot) {
            ((CreativeColourScreen.ItemPickerMenu)this.field_2797).method_34254(class_1799.field_8037);
         } else {
            if (clickType != class_1713.field_7789 && slot.field_7871 == CONTAINER) {
               class_1799 itemStack = ((CreativeColourScreen.ItemPickerMenu)this.field_2797).method_34255();
               class_1799 itemStack2 = slot.method_7677();
               if (clickType == class_1713.field_7791) {
                  if (!itemStack2.method_7960()) {
                     this.field_22787.field_1724.method_31548().method_5447(j, itemStack2.method_46651(itemStack2.method_7914()));
                     ((CreativeColourScreen.ItemPickerMenu)this.field_2797).method_7623();
                     this.field_22787.field_1724.field_7498.method_7623();
                  }

                  return;
               }

               if (clickType == class_1713.field_7796) {
                  if (((CreativeColourScreen.ItemPickerMenu)this.field_2797).method_34255().method_7960() && slot.method_7681()) {
                     class_1799 itemStack3 = slot.method_7677();
                     ((CreativeColourScreen.ItemPickerMenu)this.field_2797).method_34254(itemStack3.method_46651(itemStack3.method_7914()));
                  }

                  return;
               }

               if (!itemStack.method_7960() && !itemStack2.method_7960() && class_1799.method_31577(itemStack, itemStack2)) {
                  if (j == 0) {
                     if (isShiftClick) {
                        itemStack.method_7939(itemStack.method_7914());
                     } else if (itemStack.method_7947() < itemStack.method_7914()) {
                        itemStack.method_7933(1);
                     }
                  } else {
                     itemStack.method_7934(1);
                  }
               } else if (!itemStack2.method_7960() && itemStack.method_7960()) {
                  int l = isShiftClick ? itemStack2.method_7914() : itemStack2.method_7947();
                  ((CreativeColourScreen.ItemPickerMenu)this.field_2797).method_34254(itemStack2.method_46651(l));
               } else if (j == 0) {
                  ((CreativeColourScreen.ItemPickerMenu)this.field_2797).method_34254(class_1799.field_8037);
               } else if (!((CreativeColourScreen.ItemPickerMenu)this.field_2797).method_34255().method_7960()) {
                  ((CreativeColourScreen.ItemPickerMenu)this.field_2797).method_34255().method_7934(1);
               }
            } else if (this.field_2797 != null) {
               ((CreativeColourScreen.ItemPickerMenu)this.field_2797)
                  .method_7593(slot == null ? i : slot.field_7874, j, clickType, this.field_22787.field_1724);
               ((CreativeColourScreen.ItemPickerMenu)this.field_2797).method_7623();
               this.field_22787.field_1724.field_7498.method_7623();
            }
         }
      }
   }

   @Environment(EnvType.CLIENT)
   public static class ItemPickerMenu extends class_1703 {
      private final class_1703 inventoryMenu;
      private final class_1735 destroyItemSlot;
      private final class_1735 pickColourItemSlot;

      public ItemPickerMenu(class_1657 player) {
         super(null, 0);
         this.inventoryMenu = player.field_7498;
         class_1661 inventory = player.method_31548();

         for (int i = 0; i < CreativeColourScreen.CONTAINER.method_5439(); i++) {
            this.method_7621(new class_1735(CreativeColourScreen.CONTAINER, i, 9 + i % 2 * 18, 18 + i / 2 * 18));
         }

         for (int k = 0; k < 9; k++) {
            this.method_7621(new class_1735(inventory, k, 9 + k * 18, 112));
         }

         this.pickColourItemSlot = new class_1735(CreativeColourScreen.CONTAINER, 999, 84, 72);
         this.method_7621(this.pickColourItemSlot);
         this.destroyItemSlot = new class_1735(CreativeColourScreen.CONTAINER, 999, 173, 112);
         this.method_7621(this.destroyItemSlot);
         this.method_34248(new class_5916() {
            public void method_34263(class_1703 abstractContainerMenu, class_2371<class_1799> nonNullList, class_1799 itemStack, int[] is) {
            }

            public void method_34261(class_1703 abstractContainerMenu, int index, class_1799 itemStack) {
               if (index >= CreativeColourScreen.CONTAINER.method_5439() && index < CreativeColourScreen.CONTAINER.method_5439() + 9) {
                  class_310.method_1551().field_1761.method_2909(itemStack, 36 + index - CreativeColourScreen.CONTAINER.method_5439());
               }
            }

            public void method_34262(class_1703 abstractContainerMenu, class_1799 itemStack) {
            }

            public void method_34260(class_1703 abstractContainerMenu, int i, int j) {
            }
         });
      }

      public boolean method_7597(class_1657 player) {
         return true;
      }

      public class_1799 method_7601(class_1657 player, int i) {
         if (i >= this.field_7761.size() - 11 && i < this.field_7761.size() - 2) {
            class_1735 slot = (class_1735)this.field_7761.get(i);
            if (slot != null && slot.method_7681()) {
               slot.method_53512(class_1799.field_8037);
            }
         }

         return class_1799.field_8037;
      }

      public boolean method_7613(class_1799 itemStack, class_1735 slot) {
         return slot.field_7871 != CreativeColourScreen.CONTAINER;
      }

      public boolean method_7615(class_1735 slot) {
         return slot.field_7871 != CreativeColourScreen.CONTAINER;
      }

      public class_1799 method_34255() {
         return this.inventoryMenu.method_34255();
      }

      public void method_34254(class_1799 itemStack) {
         this.inventoryMenu.method_34254(itemStack);
      }

      public void method_7619(int index, int state, class_1799 itemStack) {
         if (index >= CreativeColourScreen.CONTAINER.method_5439() && index < CreativeColourScreen.CONTAINER.method_5439() + 9) {
            super.method_7619(index, state, itemStack);
         }
      }
   }
}
