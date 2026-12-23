package com.moulberry.axiom.screen;

import com.moulberry.axiom.Axiom;
import com.moulberry.axiom.Dummy;
import com.moulberry.axiom.VersionUtilsClient;
import com.moulberry.axiom.block_maps.BlockColourMap;
import com.moulberry.axiom.custom_blocks.CustomBlock;
import com.moulberry.axiom.custom_blocks.CustomBlockState;
import com.moulberry.axiom.custom_blocks.ServerCustomBlocks;
import com.moulberry.axiom.editor.EditorUI;
import com.moulberry.axiom.hooks.CreativeModeInventoryScreenExt;
import com.moulberry.axiom.tools.ToolManager;
import com.moulberry.axiom.tools.gradient_painter.GradientPainterTool;
import com.moulberry.axiom.tools.painter.PainterTool;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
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
import net.minecraft.class_4587;
import net.minecraft.class_465;
import net.minecraft.class_481;
import net.minecraft.class_490;
import net.minecraft.class_5916;
import net.minecraft.class_746;
import net.minecraft.class_7706;
import org.jetbrains.annotations.Nullable;

public class CreativeGradientScreen extends class_465<CreativeGradientScreen.ItemPickerMenu> {
   private static final class_1277 CONTAINER = new class_1277(18);
   private static final int[] GRADIENT_REFRESH_COUNT = new int[]{-1, -1, -1, -1, -1, -1, -1, -1, -1};
   private static final class_2960 BACKGROUND_TEXTURE = class_2960.method_60655("axiom", "textures/gui/creative_tab_gradient_helper.png");
   private static final class_2960 INSET_CREATIVE_COLOUR_FLAG = class_2960.method_60654("axiom:inset_creative_colour_flag_toggle");
   private static final class_2960 CREATIVE_GRADIENT_REFRESH = class_2960.method_60654("axiom:creative_gradient_refresh");
   private static final class_1799 COPY_BUTTON_ICON = new class_1799(class_1802.field_8674);
   private static final class_1799 GRADIENT_PAINTER_ICON = new class_1799(class_1802.field_8318);
   private static final class_1799 GRADIENT_BRUSH_ICON = new class_1799(class_1802.field_42716);
   private final class_481 creativeScreen;
   private boolean blockTakenFromGradientInput = false;
   private boolean isHoveringRefresh = false;

   public CreativeGradientScreen(class_746 localPlayer, class_481 creativeScreen) {
      super(new CreativeGradientScreen.ItemPickerMenu(localPlayer), localPlayer.method_31548(), class_2561.method_43471("axiom.gradient_helper"));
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
         if (Axiom.configuration.creativeMenu.showColorPicker) {
            class_1792 yellowDyeItem = class_1802.field_8192;
            this.method_37063(
               new CustomCreativeTabButton(
                  this.field_2776 - 36,
                  this.field_2800 + 30,
                  26,
                  26,
                  class_2561.method_43471("axiom.color_picker"),
                  new class_1799(yellowDyeItem),
                  () -> class_310.method_1551().field_1705.field_2035.method_1507(new CreativeColourScreen(this.field_22787.field_1724, this.creativeScreen))
               )
            );
         }

         CustomCreativeTabButton button = new CustomCreativeTabButton(
            this.field_2776 - 36,
            this.field_2800 + 30 + 36,
            26,
            26,
            class_2561.method_43471("axiom.gradient_helper"),
            new class_1799(class_1802.field_42716),
            () -> class_310.method_1551().field_1705.field_2035.method_1507(new CreativeGradientScreen(this.field_22787.field_1724, this.creativeScreen))
         );
         button.field_22763 = false;
         this.method_37063(button);
      }
   }

   public void method_25410(class_310 minecraft, int width, int height) {
      this.method_25423(minecraft, width, height);
   }

   private void updateGradient(boolean resetRefreshCount) {
      if (resetRefreshCount) {
         Arrays.fill(GRADIENT_REFRESH_COUNT, -1);
      }

      CustomBlock from = null;
      int fromIndex = -1;

      for (int i = 9; i < 18; i++) {
         CONTAINER.method_5447(i, class_1799.field_8037);
      }

      double[][] labForBlocks = new double[9][];
      CustomBlock[] originalBlocksWithoutRefresh = new CustomBlock[9];

      for (int index = 0; index < 9; index++) {
         class_1799 itemStack = CONTAINER.method_5438(index);
         CustomBlock block = ServerCustomBlocks.getFromItemStack(itemStack);
         if (block != class_2246.field_10124) {
            CONTAINER.method_5447(index + 9, itemStack);
            originalBlocksWithoutRefresh[index] = block;
            if (from != null) {
               int gradientSteps = index - fromIndex - 1;
               class_243 fromLab = BlockColourMap.getLab(from);
               class_243 toLab = BlockColourMap.getLab(block);
               if (fromLab != null && toLab != null) {
                  for (int step = 0; step < gradientSteps; step++) {
                     float partial = (float)(step + 1) / (gradientSteps + 1);
                     double l = fromLab.field_1352 + (toLab.field_1352 - fromLab.field_1352) * partial;
                     double a = fromLab.field_1351 + (toLab.field_1351 - fromLab.field_1351) * partial;
                     double b = fromLab.field_1350 + (toLab.field_1350 - fromLab.field_1350) * partial;
                     int gradientIndex = fromIndex + step + 1;
                     int refreshCount = GRADIENT_REFRESH_COUNT[gradientIndex];
                     class_2680 targetBlock;
                     if (refreshCount > 0) {
                        List<class_2680> targetBlocks = BlockColourMap.getNearestLabN(l, a, b, CreativeColourScreen.currentFlags, refreshCount + 1);
                        targetBlock = targetBlocks.get(targetBlocks.size() - 1);
                        originalBlocksWithoutRefresh[gradientIndex] = ServerCustomBlocks.getCustomOrVanillaStateFor(targetBlocks.get(0)).getCustomBlock();
                     } else {
                        targetBlock = BlockColourMap.getNearestLab(l, a, b, CreativeColourScreen.currentFlags);
                        originalBlocksWithoutRefresh[gradientIndex] = ServerCustomBlocks.getCustomOrVanillaStateFor(targetBlock).getCustomBlock();
                     }

                     labForBlocks[gradientIndex] = new double[]{l, a, b};
                     CONTAINER.method_5447(gradientIndex + 9, ServerCustomBlocks.getCustomOrVanillaStateFor(targetBlock).getCustomBlock().axiom$asItemStack());
                     if (GRADIENT_REFRESH_COUNT[gradientIndex] < 0) {
                        GRADIENT_REFRESH_COUNT[gradientIndex] = 0;
                     }
                  }
               }
            }

            from = block;
            fromIndex = index;
         }
      }

      for (int i = 1; i < 8; i++) {
         double[] lab = labForBlocks[i];
         if (lab != null) {
            CustomBlock block = originalBlocksWithoutRefresh[i];
            if (block != class_2246.field_10124) {
               CustomBlock leftBlock = originalBlocksWithoutRefresh[i - 1];
               if (leftBlock != class_2246.field_10124) {
                  CustomBlock rightBlock = originalBlocksWithoutRefresh[i + 1];
                  if (rightBlock != class_2246.field_10124 && leftBlock != rightBlock && (block == leftBlock || block == rightBlock)) {
                     List<class_2680> targetBlocks = BlockColourMap.getNearestLabN(lab[0], lab[1], lab[2], CreativeColourScreen.currentFlags, 2);
                     CustomBlock targetBlock = ServerCustomBlocks.getCustomOrVanillaStateFor(targetBlocks.get(targetBlocks.size() - 1)).getCustomBlock();
                     if (targetBlock != leftBlock && targetBlock != rightBlock) {
                        originalBlocksWithoutRefresh[i] = targetBlock;
                        if (GRADIENT_REFRESH_COUNT[i] == 0) {
                           CONTAINER.method_5447(i + 9, targetBlock.axiom$asItemStack());
                           GRADIENT_REFRESH_COUNT[i] = 1;
                        }
                     }
                  }
               }
            }
         }
      }
   }

   public boolean method_25404(int i, int j, int k) {
      if (this.field_22787.field_1690.field_1890.method_1417(i, j)) {
         ((CreativeModeInventoryScreenExt)this.creativeScreen).axiom$selectTab(class_7706.method_47344());
         this.field_22787.method_1507(this.creativeScreen);
         return true;
      } else {
         return super.method_25404(i, j, k);
      }
   }

   protected void method_2389(class_332 guiGraphics, float partialTick, int mouseX, int mouseY) {
      for (class_1761 creativeModeTab : class_7706.method_47335()) {
         ((CreativeModeInventoryScreenExt)this.creativeScreen).axiom$renderTabButton(guiGraphics, mouseX, mouseY, creativeModeTab, true);
      }

      VersionUtilsClient.genericBlit(
         guiGraphics, Dummy.GUI_TEXTURED, BACKGROUND_TEXTURE, this.field_2776, this.field_2800, 0.0F, 0.0F, this.field_2792, this.field_2779, 256, 256, -1
      );
      guiGraphics.method_51445(COPY_BUTTON_ICON, this.field_2776 + 173, this.field_2800 + 90);
      guiGraphics.method_51445(GRADIENT_PAINTER_ICON, this.field_2776 + 173, this.field_2800 + 72);
      guiGraphics.method_51445(GRADIENT_BRUSH_ICON, this.field_2776 + 173, this.field_2800 + 54);
      if ((CreativeColourScreen.currentFlags & BlockColourMap.FLAG_FULL_CUBE) != 0) {
         VersionUtilsClient.genericBlitSprite(guiGraphics, Dummy.GUI_TEXTURED, INSET_CREATIVE_COLOUR_FLAG, this.field_2776 + 116, this.field_2800 + 39, 12, 12);
      }

      if ((CreativeColourScreen.currentFlags & BlockColourMap.FLAG_SOLID) != 0) {
         VersionUtilsClient.genericBlitSprite(guiGraphics, Dummy.GUI_TEXTURED, INSET_CREATIVE_COLOUR_FLAG, this.field_2776 + 130, this.field_2800 + 39, 12, 12);
      }

      if ((CreativeColourScreen.currentFlags & BlockColourMap.FLAG_OPAQUE) != 0) {
         VersionUtilsClient.genericBlitSprite(guiGraphics, Dummy.GUI_TEXTURED, INSET_CREATIVE_COLOUR_FLAG, this.field_2776 + 144, this.field_2800 + 39, 12, 12);
      }

      if ((CreativeColourScreen.currentFlags & BlockColourMap.FLAG_SAME_TEXTURE) != 0) {
         VersionUtilsClient.genericBlitSprite(guiGraphics, Dummy.GUI_TEXTURED, INSET_CREATIVE_COLOUR_FLAG, this.field_2776 + 158, this.field_2800 + 39, 12, 12);
      }

      guiGraphics.method_27534(
         this.field_22793, class_2561.method_43471("axiom.color_picker.full_cube_abbreviation"), this.field_2776 + 122, this.field_2800 + 41, -1
      );
      guiGraphics.method_27534(
         this.field_22793, class_2561.method_43471("axiom.color_picker.solid_abbreviation"), this.field_2776 + 136, this.field_2800 + 41, -1
      );
      guiGraphics.method_27534(
         this.field_22793, class_2561.method_43471("axiom.color_picker.opaque_abbreviation"), this.field_2776 + 150, this.field_2800 + 41, -1
      );
      guiGraphics.method_27534(
         this.field_22793, class_2561.method_43471("axiom.color_picker.same_texture_abbreviation"), this.field_2776 + 164, this.field_2800 + 41, -1
      );
   }

   protected void method_2388(class_332 graphics, int i, int j) {
      graphics.method_51439(this.field_22793, this.field_22785, 8, 6, -12566464, false);
      graphics.method_51439(this.field_22793, class_2561.method_43471("axiom.gradient_helper.inputs"), 8, 42, -12566464, false);
      graphics.method_51439(this.field_22793, class_2561.method_43471("axiom.gradient_helper.outputs"), 8, 78, -12566464, false);
   }

   protected boolean method_2378(int i, int j, int k, int l, double d, double e) {
      return this.isHoveringRefresh ? false : super.method_2378(i, j, k, l, d, e);
   }

   public void method_25394(class_332 guiGraphics, int mouseX, int mouseY, float partialTick) {
      this.isHoveringRefresh = false;

      for (int i = 0; i < 9; i++) {
         int refreshes = GRADIENT_REFRESH_COUNT[i];
         if (refreshes >= 0) {
            int x = this.field_2776 + 17 + 18 * i;
            int y = this.field_2800 + 100;
            if (mouseX >= x && mouseX <= x + 9 && mouseY >= y && mouseY <= y + 7) {
               this.isHoveringRefresh = true;
               break;
            }
         }
      }

      super.method_25394(guiGraphics, mouseX, mouseY, partialTick);
      class_4587 pose = guiGraphics.method_51448();
      pose.method_22903();
      pose.method_46416(0.0F, 0.0F, 266.0F);

      for (int i = 0; i < 9; i++) {
         int refreshes = GRADIENT_REFRESH_COUNT[i];
         if (refreshes >= 0) {
            int x = this.field_2776 + 17 + 18 * i;
            int y = this.field_2800 + 100;
            if (refreshes >= 32) {
               VersionUtilsClient.genericBlitSprite(guiGraphics, Dummy.GUI_TEXTURED, CREATIVE_GRADIENT_REFRESH, x, y, 9, 7, -8355712);
            } else {
               VersionUtilsClient.genericBlitSprite(guiGraphics, Dummy.GUI_TEXTURED, CREATIVE_GRADIENT_REFRESH, x, y, 9, 7);
            }

            if (this.isHoveringRefresh && mouseX >= x && mouseX <= x + 9 && mouseY >= y && mouseY <= y + 7) {
               List<class_2561> lines = List.of(
                  refreshes >= 32
                     ? class_2561.method_43470("Refresh (32) (Max)")
                     : (refreshes == 0 ? class_2561.method_43470("Refresh") : class_2561.method_43470("Refresh (" + refreshes + ")")),
                  class_2561.method_43470("Left Click - Next Block"),
                  class_2561.method_43470("Right Click - Previous Block")
               );
               guiGraphics.method_51437(this.field_22793, lines, Optional.empty(), mouseX, mouseY);
            }
         }
      }

      pose.method_22909();
      if (!this.isHoveringRefresh) {
         if (mouseY >= this.field_2800 + 39 && mouseY <= this.field_2800 + 51) {
            if (mouseX >= this.field_2776 + 116 && mouseX <= this.field_2776 + 128) {
               class_2561 enabledOrDisabled;
               if ((CreativeColourScreen.currentFlags & BlockColourMap.FLAG_FULL_CUBE) != 0) {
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

            if (mouseX >= this.field_2776 + 130 && mouseX <= this.field_2776 + 142) {
               class_2561 enabledOrDisabled;
               if ((CreativeColourScreen.currentFlags & BlockColourMap.FLAG_SOLID) != 0) {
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

            if (mouseX >= this.field_2776 + 144 && mouseX <= this.field_2776 + 156) {
               class_2561 enabledOrDisabled;
               if ((CreativeColourScreen.currentFlags & BlockColourMap.FLAG_OPAQUE) != 0) {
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

            if (mouseX >= this.field_2776 + 158 && mouseX <= this.field_2776 + 170) {
               class_2561 enabledOrDisabled;
               if ((CreativeColourScreen.currentFlags & BlockColourMap.FLAG_SAME_TEXTURE) != 0) {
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

         if (mouseX >= this.field_2776 + 172 && mouseX <= this.field_2776 + 190 && mouseY >= this.field_2800 + 90 && mouseY <= this.field_2800 + 108) {
            guiGraphics.method_51438(this.field_22793, class_2561.method_43470("Copy to Hotbar"), mouseX, mouseY);
         }

         if (mouseX >= this.field_2776 + 172 && mouseX <= this.field_2776 + 190 && mouseY >= this.field_2800 + 72 && mouseY <= this.field_2800 + 90) {
            guiGraphics.method_51438(this.field_22793, class_2561.method_43470("Export to Editor Gradient Painter"), mouseX, mouseY);
         }

         if (mouseX >= this.field_2776 + 172 && mouseX <= this.field_2776 + 190 && mouseY >= this.field_2800 + 54 && mouseY <= this.field_2800 + 72) {
            guiGraphics.method_51438(this.field_22793, class_2561.method_43470("Export to Editor Gradient Brush"), mouseX, mouseY);
         }

         this.method_2380(guiGraphics, mouseX, mouseY);
      }
   }

   public boolean method_25402(double mouseX, double mouseY, int mouseButton) {
      this.method_48267();
      if (mouseButton == 0 || mouseButton == 1) {
         int change = mouseButton == 0 ? 1 : -1;

         for (int i = 0; i < 9; i++) {
            int refreshes = GRADIENT_REFRESH_COUNT[i];
            if (refreshes >= 0 && refreshes + change >= 0 && refreshes + change <= 32) {
               int x = this.field_2776 + 17 + 18 * i;
               int y = this.field_2800 + 100;
               if (mouseX >= x && mouseX <= x + 9 && mouseY >= y && mouseY <= y + 7) {
                  GRADIENT_REFRESH_COUNT[i] = GRADIENT_REFRESH_COUNT[i] + change;
                  this.updateGradient(false);
                  return true;
               }
            }
         }
      }

      if (mouseButton == 0) {
         double relX = mouseX - this.field_2776;
         double relY = mouseY - this.field_2800;
         if (mouseY >= this.field_2800 + 39 && mouseY <= this.field_2800 + 51) {
            if (mouseX >= this.field_2776 + 116 && mouseX <= this.field_2776 + 128) {
               if ((CreativeColourScreen.currentFlags & BlockColourMap.FLAG_FULL_CUBE) != 0) {
                  CreativeColourScreen.currentFlags = CreativeColourScreen.currentFlags & ~BlockColourMap.FLAG_FULL_CUBE;
               } else {
                  CreativeColourScreen.currentFlags = CreativeColourScreen.currentFlags | BlockColourMap.FLAG_FULL_CUBE;
               }

               this.updateGradient(false);
               return true;
            }

            if (mouseX >= this.field_2776 + 130 && mouseX <= this.field_2776 + 142) {
               if ((CreativeColourScreen.currentFlags & BlockColourMap.FLAG_SOLID) != 0) {
                  CreativeColourScreen.currentFlags = CreativeColourScreen.currentFlags & ~BlockColourMap.FLAG_SOLID;
               } else {
                  CreativeColourScreen.currentFlags = CreativeColourScreen.currentFlags | BlockColourMap.FLAG_SOLID;
               }

               this.updateGradient(false);
               return true;
            }

            if (mouseX >= this.field_2776 + 144 && mouseX <= this.field_2776 + 156) {
               if ((CreativeColourScreen.currentFlags & BlockColourMap.FLAG_OPAQUE) != 0) {
                  CreativeColourScreen.currentFlags = CreativeColourScreen.currentFlags & ~BlockColourMap.FLAG_OPAQUE;
               } else {
                  CreativeColourScreen.currentFlags = CreativeColourScreen.currentFlags | BlockColourMap.FLAG_OPAQUE;
               }

               this.updateGradient(false);
               return true;
            }

            if (mouseX >= this.field_2776 + 158 && mouseX <= this.field_2776 + 170) {
               if ((CreativeColourScreen.currentFlags & BlockColourMap.FLAG_SAME_TEXTURE) != 0) {
                  CreativeColourScreen.currentFlags = CreativeColourScreen.currentFlags & ~BlockColourMap.FLAG_SAME_TEXTURE;
               } else {
                  CreativeColourScreen.currentFlags = CreativeColourScreen.currentFlags | BlockColourMap.FLAG_SAME_TEXTURE;
               }

               this.updateGradient(false);
               return true;
            }
         }

         for (class_1761 creativeModeTab : class_7706.method_47335()) {
            if (((CreativeModeInventoryScreenExt)this.creativeScreen).axiom$checkTabClicked(creativeModeTab, relX, relY)) {
               return true;
            }
         }

         if (mouseX >= this.field_2776 + 172 && mouseX <= this.field_2776 + 190) {
            if (mouseY >= this.field_2800 + 90 && mouseY <= this.field_2800 + 108) {
               for (int index = 0; index < 9; index++) {
                  class_1799 itemStack = CONTAINER.method_5438(index + 9);
                  this.field_22787.field_1724.method_31548().method_5447(index, itemStack);
                  this.field_22787.field_1761.method_2909(itemStack, 36 + index);
               }

               return true;
            }

            if (mouseY >= this.field_2800 + 72 && mouseY <= this.field_2800 + 90) {
               class_310.method_1551().field_1705.field_2035.method_1507(null);
               EditorUI.enable();
               ToolManager.setToolSelected(true);
               ToolManager.setTool(GradientPainterTool.class);
               if (ToolManager.getCurrentTool() instanceof GradientPainterTool gradientPainterTool) {
                  List<CustomBlockState> blocks = new ArrayList<>();

                  for (int index = 0; index < 9; index++) {
                     class_1799 itemStack = CONTAINER.method_5438(index + 9);
                     if (!itemStack.method_7960()) {
                        blocks.add(ServerCustomBlocks.getFromItemStack(itemStack).axiom$defaultCustomState());
                     }
                  }

                  gradientPainterTool.setBlocks(blocks);
               }

               return true;
            }

            if (mouseY >= this.field_2800 + 54 && mouseY <= this.field_2800 + 72) {
               class_310.method_1551().field_1705.field_2035.method_1507(null);
               EditorUI.enable();
               ToolManager.setToolSelected(true);
               ToolManager.setTool(PainterTool.class);
               if (ToolManager.getCurrentTool() instanceof PainterTool painterTool) {
                  List<CustomBlockState> blocks = new ArrayList<>();

                  for (int index = 0; index < 9; index++) {
                     class_1799 itemStack = CONTAINER.method_5438(index + 9);
                     if (!itemStack.method_7960()) {
                        blocks.add(ServerCustomBlocks.getFromItemStack(itemStack).axiom$defaultCustomState());
                     }
                  }

                  painterTool.setGradientBlocks(blocks);
               }

               return true;
            }
         }
      }

      return super.method_25402(mouseX, mouseY, mouseButton);
   }

   public boolean method_25406(double mouseX, double mouseY, int mouseButton) {
      if (mouseButton == 0) {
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

      return super.method_25406(mouseX, mouseY, mouseButton);
   }

   protected void method_2383(@Nullable class_1735 slot, int i, int j, class_1713 clickType) {
      boolean isShiftClick = clickType == class_1713.field_7794;
      clickType = i == -999 && clickType == class_1713.field_7790 ? class_1713.field_7795 : clickType;
      boolean wasTakenFromGradientInput = this.blockTakenFromGradientInput;
      this.blockTakenFromGradientInput = false;
      if (slot == null && clickType != class_1713.field_7789) {
         ((CreativeGradientScreen.ItemPickerMenu)this.field_2797).method_34254(class_1799.field_8037);
      } else if (slot == null || slot.method_7674(this.field_22787.field_1724)) {
         if (slot == ((CreativeGradientScreen.ItemPickerMenu)this.field_2797).destroyItemSlot && isShiftClick) {
            for (int slotIndex = 0; slotIndex < this.field_22787.field_1724.field_7498.method_7602().size(); slotIndex++) {
               if (class_1723.method_36211(slotIndex)) {
                  this.field_22787.field_1724.field_7498.method_7611(slotIndex).method_7673(class_1799.field_8037);
                  this.field_22787.field_1761.method_2909(class_1799.field_8037, slotIndex);
               }
            }
         } else if (slot == ((CreativeGradientScreen.ItemPickerMenu)this.field_2797).destroyItemSlot) {
            ((CreativeGradientScreen.ItemPickerMenu)this.field_2797).method_34254(class_1799.field_8037);
         } else {
            if (clickType != class_1713.field_7789 && slot.field_7871 == CONTAINER) {
               class_1799 carried = ((CreativeGradientScreen.ItemPickerMenu)this.field_2797).method_34255();
               class_1799 target = slot.method_7677();
               if (clickType == class_1713.field_7791) {
                  if (!target.method_7960()) {
                     this.field_22787.field_1724.method_31548().method_5447(j, target.method_46651(target.method_7914()));
                     ((CreativeGradientScreen.ItemPickerMenu)this.field_2797).method_7623();
                     this.field_22787.field_1724.field_7498.method_7623();
                  }

                  return;
               }

               if (clickType == class_1713.field_7796) {
                  if (((CreativeGradientScreen.ItemPickerMenu)this.field_2797).method_34255().method_7960() && slot.method_7681()) {
                     class_1799 itemStack3 = slot.method_7677();
                     ((CreativeGradientScreen.ItemPickerMenu)this.field_2797).method_34254(itemStack3.method_46651(itemStack3.method_7914()));
                  }

                  return;
               }

               if (!carried.method_7960() && !target.method_7960() && class_1799.method_31577(carried, target)) {
                  if (slot.field_7874 < 9) {
                     slot.method_7673(class_1799.field_8037);
                     this.blockTakenFromGradientInput = wasTakenFromGradientInput;
                     this.updateGradient(true);
                  } else if (j == 0) {
                     if (isShiftClick) {
                        carried.method_7939(carried.method_7914());
                     } else if (carried.method_7947() < carried.method_7914()) {
                        carried.method_7933(1);
                     }
                  } else {
                     carried.method_7934(1);
                  }
               } else if (!target.method_7960() && carried.method_7960()) {
                  if (slot.field_7874 < 9) {
                     slot.method_7673(class_1799.field_8037);
                     this.updateGradient(true);
                     if (!isShiftClick) {
                        this.blockTakenFromGradientInput = true;
                        ((CreativeGradientScreen.ItemPickerMenu)this.field_2797).method_34254(target.method_7972());
                     }
                  } else {
                     int count = isShiftClick ? target.method_7914() : target.method_7947();
                     ((CreativeGradientScreen.ItemPickerMenu)this.field_2797).method_34254(target.method_46651(count));
                  }
               } else if (j == 0) {
                  if (slot.field_7874 < 9) {
                     slot.method_7673(carried.method_46651(1));
                     if (wasTakenFromGradientInput) {
                        ((CreativeGradientScreen.ItemPickerMenu)this.field_2797).method_34254(class_1799.field_8037);
                     }

                     if (carried.method_7909() != target.method_7909()) {
                        this.updateGradient(true);
                     }
                  } else {
                     ((CreativeGradientScreen.ItemPickerMenu)this.field_2797).method_34254(class_1799.field_8037);
                  }
               } else if (!((CreativeGradientScreen.ItemPickerMenu)this.field_2797).method_34255().method_7960()) {
                  if (slot.field_7874 < 9) {
                     slot.method_7673(carried.method_46651(1));
                     if (wasTakenFromGradientInput) {
                        ((CreativeGradientScreen.ItemPickerMenu)this.field_2797).method_34254(class_1799.field_8037);
                     }

                     if (carried.method_7909() != target.method_7909()) {
                        this.updateGradient(true);
                     }
                  } else {
                     ((CreativeGradientScreen.ItemPickerMenu)this.field_2797).method_34255().method_7934(1);
                  }
               }
            } else if (this.field_2797 != null) {
               ((CreativeGradientScreen.ItemPickerMenu)this.field_2797)
                  .method_7593(slot == null ? i : slot.field_7874, j, clickType, this.field_22787.field_1724);
               ((CreativeGradientScreen.ItemPickerMenu)this.field_2797).method_7623();
               this.field_22787.field_1724.field_7498.method_7623();
            }
         }
      }
   }

   @Environment(EnvType.CLIENT)
   public static class ItemPickerMenu extends class_1703 {
      private final class_1703 inventoryMenu;
      private final class_1735 destroyItemSlot;

      public ItemPickerMenu(class_1657 player) {
         super(null, 0);
         this.inventoryMenu = player.field_7498;
         class_1661 inventory = player.method_31548();

         for (int i = 0; i < CreativeGradientScreen.CONTAINER.method_5439(); i++) {
            if (i < 9) {
               this.method_7621(new class_1735(CreativeGradientScreen.CONTAINER, i, 9 + i * 18, 54));
            } else {
               this.method_7621(new class_1735(CreativeGradientScreen.CONTAINER, i, 9 + (i - 9) * 18, 90));
            }
         }

         for (int k = 0; k < 9; k++) {
            this.method_7621(new class_1735(inventory, k, 9 + k * 18, 112));
         }

         this.destroyItemSlot = new class_1735(CreativeGradientScreen.CONTAINER, 999, 173, 112);
         this.method_7621(this.destroyItemSlot);
         this.method_34248(new class_5916() {
            public void method_34263(class_1703 abstractContainerMenu, class_2371<class_1799> nonNullList, class_1799 itemStack, int[] is) {
            }

            public void method_34261(class_1703 abstractContainerMenu, int index, class_1799 itemStack) {
               if (index >= CreativeGradientScreen.CONTAINER.method_5439() && index < CreativeGradientScreen.CONTAINER.method_5439() + 9) {
                  class_310.method_1551().field_1761.method_2909(itemStack, 36 + index - CreativeGradientScreen.CONTAINER.method_5439());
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
         if (i >= this.field_7761.size() - 10 && i < this.field_7761.size() - 1) {
            class_1735 slot = (class_1735)this.field_7761.get(i);
            if (slot != null && slot.method_7681()) {
               slot.method_53512(class_1799.field_8037);
            }
         }

         return class_1799.field_8037;
      }

      public boolean method_7613(class_1799 itemStack, class_1735 slot) {
         return slot.field_7871 != CreativeGradientScreen.CONTAINER;
      }

      public boolean method_7615(class_1735 slot) {
         return slot.field_7871 != CreativeGradientScreen.CONTAINER;
      }

      public class_1799 method_34255() {
         return this.inventoryMenu.method_34255();
      }

      public void method_34254(class_1799 itemStack) {
         this.inventoryMenu.method_34254(itemStack);
      }

      public void method_7619(int index, int state, class_1799 itemStack) {
         if (index >= CreativeGradientScreen.CONTAINER.method_5439() && index < CreativeGradientScreen.CONTAINER.method_5439() + 9) {
            super.method_7619(index, state, itemStack);
         }
      }
   }
}
