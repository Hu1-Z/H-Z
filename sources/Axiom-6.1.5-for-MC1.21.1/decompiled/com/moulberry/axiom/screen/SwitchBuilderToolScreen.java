package com.moulberry.axiom.screen;

import com.moulberry.axiom.Axiom;
import com.moulberry.axiom.AxiomClient;
import com.moulberry.axiom.ClientEvents;
import com.moulberry.axiom.Dummy;
import com.moulberry.axiom.VersionUtilsClient;
import com.moulberry.axiom.buildertools.BuilderTool;
import com.moulberry.axiom.buildertools.BuilderToolManager;
import com.moulberry.axiom.configuration.BuilderToolMiddleClick;
import com.moulberry.axiom.packets.SupportedProtocol;
import com.moulberry.axiom.utils.ItemStackDataHelper;
import com.moulberry.axiom.versioning.input_events.LegacyMouseButtonEvent;
import net.minecraft.class_1306;
import net.minecraft.class_1657;
import net.minecraft.class_1799;
import net.minecraft.class_2246;
import net.minecraft.class_2561;
import net.minecraft.class_2680;
import net.minecraft.class_2960;
import net.minecraft.class_310;
import net.minecraft.class_332;
import net.minecraft.class_437;
import net.minecraft.class_5250;
import net.minecraft.class_5676;
import net.minecraft.class_7940;
import net.minecraft.class_5676.class_5677;

public class SwitchBuilderToolScreen extends class_437 {
   public static final class_2960 TOOL_SWAPPER_LOCATION = class_2960.method_60654("axiom:gui/tool_swapper.png");
   private static final class_2960 HOTBAR_SELECTION_SPRITE = class_2960.method_60654("hud/hotbar_selection");
   private double accumulatedScroll = 0.0;

   public SwitchBuilderToolScreen() {
      super(class_2561.method_43470("Switch Tool"));
   }

   public void method_25420(class_332 guiGraphics, int i, int j, float f) {
   }

   protected void method_25426() {
      super.method_25426();
      class_2561 copyAirText = class_2561.method_43470("Copy Air");
      this.method_37063(
         class_5676.method_32613(BuilderToolManager.copyAir)
            .method_32617(this.field_22789 / 2 - 91, this.field_22790 - 44, 182, 20, copyAirText, (button, bool) -> BuilderToolManager.copyAir = bool)
      );
      class_2561 copyEntitiesText = class_2561.method_43470("Copy Entities");
      if (!ClientEvents.serverSupportsProtocol(SupportedProtocol.REQUEST_ENTITY)) {
         class_5676<Boolean> widget = (class_5676<Boolean>)this.method_37063(
            class_5676.method_32613(false).method_32617(this.field_22789 / 2 - 91, this.field_22790 - 66, 182, 20, copyEntitiesText, (button, bool) -> {})
         );
         widget.field_22763 = false;
      } else {
         this.method_37063(
            class_5676.method_32613(BuilderToolManager.copyEntities)
               .method_32617(
                  this.field_22789 / 2 - 91, this.field_22790 - 66, 182, 20, copyEntitiesText, (button, bool) -> BuilderToolManager.copyEntities = bool
               )
         );
      }

      class_2561 keepExistingText = class_2561.method_43470("Keep Existing");
      this.method_37063(
         class_5676.method_32613(BuilderToolManager.keepExisting)
            .method_32617(this.field_22789 / 2 - 91, this.field_22790 - 88, 182, 20, keepExistingText, (button, bool) -> BuilderToolManager.keepExisting = bool)
      );
      class_5677<Object> middleClickButton = class_5676.method_32606(
            v -> (Boolean)v
               ? class_2561.method_43471("axiom.config.builder_tools.middle_click.extend_select")
               : class_2561.method_43471("axiom.config.builder_tools.middle_click.magic_select")
         )
         .method_32619(Axiom.configuration.builderTools.middleClick == BuilderToolMiddleClick.EXTEND_SELECT);
      this.method_37063(
         middleClickButton.method_32624(new Object[]{true, false})
            .method_32617(
               this.field_22789 / 2 - 91,
               this.field_22790 - 110,
               182,
               20,
               class_2561.method_43471("axiom.config.builder_tools.middle_click"),
               (button, value) -> {
                  if ((Boolean)value) {
                     Axiom.configuration.builderTools.middleClick = BuilderToolMiddleClick.EXTEND_SELECT;
                  } else {
                     Axiom.configuration.builderTools.middleClick = BuilderToolMiddleClick.MAGIC_SELECT;
                  }
               }
            )
      );
      if (BuilderToolManager.hasSelection() && !Axiom.configuration.internal.usedBuilderToolFill) {
         class_5250 message = class_2561.method_43471("axiom.tutorial.builder_tool_fill");
         class_7940 widget = new class_7940(this.field_22789 / 2 - 88, this.field_22790 - 140, message, this.field_22793);
         widget.method_48984(176);
         this.method_37063(widget);
      }
   }

   public void method_25394(class_332 guiGraphics, int mouseX, int mouseY, float partialTick) {
      super.method_25394(guiGraphics, mouseX, mouseY, partialTick);
      if (class_310.method_1551().field_1719 instanceof class_1657 player) {
         if (BuilderToolManager.hasSelection() && mouseY > this.field_22790 - 23) {
            int left = this.field_22789 / 2 - 90;
            int hoveredIndex = (mouseX - left) / 20;
            if (hoveredIndex >= 0 && hoveredIndex < 9) {
               VersionUtilsClient.genericBlitSprite(
                  guiGraphics, Dummy.GUI_TEXTURED, HOTBAR_SELECTION_SPRITE, left + hoveredIndex * 20 - 2, this.field_22790 - 23, 24, 23
               );
            }
         }

         int mid = this.field_22789 / 2;
         int slotCount = BuilderToolManager.getToolCount();
         int slot = BuilderToolManager.getToolSlotSelected();
         String string = BuilderToolManager.getToolName(slot);
         if (player.method_6068() == class_1306.field_6182) {
            VersionUtilsClient.blit256(guiGraphics, TOOL_SWAPPER_LOCATION, mid - 91 - 29, this.field_22790 - 2 - slotCount * 20, 0, 0, 22, 2 + slotCount * 20);
            VersionUtilsClient.blit256(guiGraphics, TOOL_SWAPPER_LOCATION, mid - 91 - 30, this.field_22790 - 23 - 20 * slot, 22, 0, 24, 24);
            int width = this.field_22793.method_1727(string);
            guiGraphics.method_25303(this.field_22793, string, mid - 91 - 31 - width, this.field_22790 - 15 - 20 * slot, -1);

            for (int i = 0; i < slotCount; i++) {
               int x = mid - 91 - 26;
               int y = this.field_22790 - 19 - 20 * i;
               VersionUtilsClient.blit256(guiGraphics, TOOL_SWAPPER_LOCATION, x, y, 46 + 16 * i, 0, 16, 16);
               BuilderTool tool = BuilderToolManager.getToolForIndex(i);
               if (!AxiomClient.hasPermissions(tool.requiredPermissions())) {
                  guiGraphics.method_25294(x, y, x + 16, y + 16, -1442840576);
               }
            }
         } else {
            VersionUtilsClient.blit256(guiGraphics, TOOL_SWAPPER_LOCATION, mid + 98, this.field_22790 - 2 - slotCount * 20, 0, 0, 22, 2 + slotCount * 20);
            VersionUtilsClient.blit256(guiGraphics, TOOL_SWAPPER_LOCATION, mid + 98 - 1, this.field_22790 - 23 - 20 * slot, 22, 0, 24, 24);
            guiGraphics.method_25303(this.field_22793, string, mid + 98 + 24, this.field_22790 - 15 - 20 * slot, -1);

            for (int i = 0; i < slotCount; i++) {
               int x = mid + 101;
               int y = this.field_22790 - 19 - 20 * i;
               VersionUtilsClient.blit256(guiGraphics, TOOL_SWAPPER_LOCATION, x, y, 46 + 16 * i, 0, 16, 16);
               BuilderTool tool = BuilderToolManager.getToolForIndex(i);
               if (!AxiomClient.hasPermissions(tool.requiredPermissions())) {
                  guiGraphics.method_25294(x, y, x + 16, y + 16, -1442840576);
               }
            }
         }
      }
   }

   public boolean method_25406(double x, double y, int button) {
      boolean ret = super.method_25406(x, y, button);
      this.method_48267();
      return ret;
   }

   public boolean method_25402(double mouseX, double mouseY, int button) {
      return this.mouseClicked(new LegacyMouseButtonEvent(mouseX, mouseY, button), false);
   }

   public boolean mouseClicked(LegacyMouseButtonEvent event, boolean doubleClicked) {
      if (class_310.method_1551().field_1719 instanceof class_1657 player) {
         double mouseX = event.x();
         double mouseY = event.y();
         int mid = this.field_22789 / 2;
         if (BuilderToolManager.hasSelection() && mouseY > this.field_22790 - 23) {
            int left = this.field_22789 / 2 - 90;
            int hoveredIndex = ((int)mouseX - left) / 20;
            if (hoveredIndex >= 0 && hoveredIndex < 9) {
               class_1799 hovered = player.method_31548().method_5438(hoveredIndex);
               if (hovered.method_7960()) {
                  BuilderToolManager.fillSelection(class_2246.field_10124.method_9564());
               } else {
                  class_2680 blockState = ItemStackDataHelper.itemStackToBlockState(hovered).getVanillaState();
                  if (!blockState.method_26215()) {
                     BuilderToolManager.fillSelection(blockState);
                  }
               }
            }
         }

         if (player.method_6068() == class_1306.field_6182) {
            if (mouseX >= mid - 91 - 29 && mouseX <= mid - 91 - 7) {
               int slot = (int)(this.field_22790 - mouseY - 1.0) / 20;
               if (slot >= 0 && slot < BuilderToolManager.getToolCount()) {
                  BuilderToolManager.setToolSlotSelected(slot);
               }
            }
         } else if (mouseX >= mid + 98 && mouseX <= mid + 120) {
            int slot = (int)(this.field_22790 - mouseY - 1.0) / 20;
            if (slot >= 0 && slot < BuilderToolManager.getToolCount()) {
               BuilderToolManager.setToolSlotSelected(slot);
            }
         }
      }

      return super.method_25402(event.x(), event.y(), event.button());
   }

   public void slotSelected(int slot) {
      if (slot < BuilderToolManager.getToolCount()) {
         BuilderToolManager.setToolSlotSelected(slot);
      }
   }

   public boolean method_25401(double mouseX, double mouseY, double scrollX, double scrollY) {
      if (this.accumulatedScroll != 0.0 && Math.signum(scrollY) != Math.signum(this.accumulatedScroll)) {
         this.accumulatedScroll = 0.0;
      }

      this.accumulatedScroll += scrollY;
      int i = (int)this.accumulatedScroll;
      if (i == 0) {
         return true;
      }

      int slot = BuilderToolManager.getToolSlotSelected();
      int count = BuilderToolManager.getToolCount();
      int start = slot;

      while (true) {
         slot = (int)(slot + Math.signum(i));
         if (slot < 0) {
            slot += count;
         }

         if (slot >= count) {
            slot -= count;
         }

         if (slot == start) {
            break;
         }

         if (AxiomClient.hasPermissions(BuilderToolManager.getToolForIndex(slot).requiredPermissions())) {
            BuilderToolManager.setToolSlotSelected(slot);
            break;
         }
      }

      return true;
   }
}
