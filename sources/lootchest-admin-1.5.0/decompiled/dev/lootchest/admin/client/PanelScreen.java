package dev.lootchest.admin.client;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.components.Button.OnPress;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ItemLike;

final class PanelScreen extends AdminScreen {
   private final ResourceLocation tool;

   PanelScreen(ResourceLocation var1) {
      super(LootClient.tr("panel.title"));
      this.tool = var1;
   }

   protected void init() {
      this.sizePanel(326, 139);
      this.tabs(false);
      this.addRenderableWidget(new PanelScreen.CatButton(this.x + this.panelWidth - 32, this.y + 4, var1x -> this.minecraft.setScreen(new MemeScreen(this))));
      int var1 = (this.panelWidth - 30) / 2;
      this.button(this.x + 12, this.y + 92, var1, LootClient.tr("panel.choose"), var1x -> this.minecraft.setScreen(new ItemPicker(this, PanelScreen::assign)));
      Button var2 = this.button(this.x + 18 + var1, this.y + 92, var1, LootClient.tr("panel.hand"), var1x -> assign(this.minecraft.player.getMainHandItem()));
      var2.active = !this.minecraft.player.getMainHandItem().isEmpty();
      Button var3 = this.button(this.x + 12, this.y + 115, var1, LootClient.tr("panel.clear"), var0 -> LootClient.send("clear_tool", new CompoundTag()));
      var3.active = this.tool != null;
      this.button(this.x + 18 + var1, this.y + 115, var1, LootClient.tr("close"), var1x -> this.onClose());
   }

   private static void assign(ItemStack var0) {
      if (!var0.isEmpty()) {
         CompoundTag var1 = new CompoundTag();
         var1.putString("item", BuiltInRegistries.ITEM.getKey(var0.getItem()).toString());
         LootClient.send("set_tool", var1);
      }
   }

   @Override
   public void render(GuiGraphics var1, int var2, int var3, float var4) {
      super.render(var1, var2, var3, var4);
      ItemStack var5 = this.tool == null ? ItemStack.EMPTY : new ItemStack((ItemLike)BuiltInRegistries.ITEM.get(this.tool));
      var1.fill(this.x + 12, this.y + 49, this.x + this.panelWidth - 12, this.y + 73, -13358560);
      if (!var5.isEmpty()) {
         var1.renderItem(var5, this.x + 16, this.y + 53);
      }

      var1.drawString(
         this.font,
         this.font
            .plainSubstrByWidth(
               LootClient.tr("panel.current", var5.isEmpty() ? LootClient.tr("panel.none") : var5.getHoverName()).getString(), this.panelWidth - 54
            ),
         this.x + 38,
         this.y + 57,
         -856345
      );
      var1.drawString(
         this.font, this.font.plainSubstrByWidth(LootClient.tr("panel.hint").getString(), this.panelWidth - 24), this.x + 12, this.y + 78, -4739682
      );
   }

   private static final class CatButton extends Button {
      private static final String[] CAT = new String[]{
         "##        ##",
         "#+#      #+#",
         "#+########+#",
         "############",
         "############",
         "##.######.##",
         "############",
         "+####++####+",
         " ########## ",
         "  ########  "
      };

      CatButton(int var1, int var2, OnPress var3) {
         super(var1, var2, 20, 19, LootClient.tr("panel.cat"), var3, DEFAULT_NARRATION);
         this.setTooltip(Tooltip.create(this.getMessage()));
      }

      protected void renderWidget(GuiGraphics var1, int var2, int var3, float var4) {
         int var5 = this.getX();
         int var6 = this.getY();
         var1.fill(var5, var6, var5 + 20, var6 + 19, this.isHoveredOrFocused() ? -1065113 : -10006470);
         var1.fill(var5 + 1, var6 + 1, var5 + 19, var6 + 18, -13161952);

         for (int var7 = 0; var7 < CAT.length; var7++) {
            for (int var8 = 0; var8 < CAT[var7].length(); var8++) {
               int var9 = switch (CAT[var7].charAt(var8)) {
                  case '#' -> -14475;
                  case '+' -> -1471871;
                  case '.' -> -14016999;
                  default -> 0;
               };
               if (var9 != 0) {
                  var1.fill(var5 + 4 + var8, var6 + 4 + var7, var5 + 5 + var8, var6 + 5 + var7, var9);
               }
            }
         }
      }
   }
}
