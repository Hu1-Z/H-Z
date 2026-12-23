package dev.mobscene.admin.client;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ItemLike;

final class SceneScreen extends Screen {
   private final ResourceLocation tool;
   private int x;
   private int y;
   private int panelWidth;

   SceneScreen(ResourceLocation var1) {
      super(MobSceneClient.tr("panel.title"));
      this.tool = var1;
   }

   protected void init() {
      this.panelWidth = Math.min(330, this.width - 18);
      this.x = (this.width - this.panelWidth) / 2;
      this.y = (this.height - 116) / 2;
      int var1 = (this.panelWidth - 30) / 2;
      Button var2 = (Button)this.addRenderableWidget(
         Button.builder(MobSceneClient.tr("panel.set"), var0 -> MobSceneClient.send("set", new CompoundTag()))
            .bounds(this.x + 12, this.y + 65, var1, 20)
            .build()
      );
      var2.active = !this.minecraft.player.getMainHandItem().isEmpty();
      Button var3 = (Button)this.addRenderableWidget(
         Button.builder(MobSceneClient.tr("panel.clear"), var0 -> MobSceneClient.send("clear", new CompoundTag()))
            .bounds(this.x + 18 + var1, this.y + 65, var1, 20)
            .build()
      );
      var3.active = this.tool != null;
      this.addRenderableWidget(
         Button.builder(MobSceneClient.tr("panel.close"), var1x -> this.onClose()).bounds(this.x + 12, this.y + 90, this.panelWidth - 24, 20).build()
      );
   }

   public void renderBackground(GuiGraphics var1, int var2, int var3, float var4) {
      var1.fill(0, 0, this.width, this.height, -1610612736);
      var1.fill(this.x - 1, this.y - 1, this.x + this.panelWidth + 1, this.y + 117, -9153477);
      var1.fill(this.x, this.y, this.x + this.panelWidth, this.y + 116, -14475751);
      var1.fill(this.x, this.y, this.x + this.panelWidth, this.y + 2, -1197720);
      var1.drawString(this.font, this.title, this.x + 12, this.y + 10, -1197720);
      ItemStack var5 = this.tool == null ? ItemStack.EMPTY : new ItemStack((ItemLike)BuiltInRegistries.ITEM.get(this.tool));
      if (!var5.isEmpty()) {
         var1.renderItem(var5, this.x + 14, this.y + 26);
      }

      String var6 = MobSceneClient.tr("panel.item", var5.isEmpty() ? MobSceneClient.tr("panel.none") : var5.getHoverName()).getString();
      var1.drawString(this.font, this.font.plainSubstrByWidth(var6, this.panelWidth - 52), this.x + 36, this.y + 31, -988189);
      var1.drawString(
         this.font, this.font.plainSubstrByWidth(MobSceneClient.tr("panel.hint").getString(), this.panelWidth - 24), this.x + 12, this.y + 51, -4279903
      );
   }

   public boolean isPauseScreen() {
      return false;
   }
}
