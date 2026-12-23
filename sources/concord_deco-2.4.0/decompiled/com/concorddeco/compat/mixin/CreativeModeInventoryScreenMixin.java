package com.concorddeco.compat.mixin;

import com.concorddeco.client.CreativeTabLayout;
import java.util.Collection;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen;
import net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen.ItemPickerMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(CreativeModeInventoryScreen.class)
public abstract class CreativeModeInventoryScreenMixin {
   @Shadow
   private static CreativeModeTab selectedTab;
   @Shadow
   private float scrollOffs;

   @Inject(method = "selectTab", at = @At("TAIL"))
   private void concordDeco$arrangeOnSelect(CreativeModeTab tab, CallbackInfo callback) {
      this.concordDeco$arrange();
   }

   @Inject(method = "refreshCurrentTabContents", at = @At("TAIL"))
   private void concordDeco$arrangeOnRefresh(Collection<ItemStack> items, CallbackInfo callback) {
      this.concordDeco$arrange();
   }

   @Inject(method = "renderBg", at = @At("TAIL"))
   private void concordDeco$tintSlots(GuiGraphics graphics, float partialTick, int mouseX, int mouseY, CallbackInfo callback) {
      if (CreativeTabLayout.applies(selectedTab)) {
         CreativeModeInventoryScreen screen = (CreativeModeInventoryScreen)this;
         CreativeTabLayout.drawBackground(graphics, screen.getGuiLeft(), screen.getGuiTop(), this.scrollOffs);
      }
   }

   @Inject(method = "renderLabels", at = @At("TAIL"))
   private void concordDeco$drawCategory(GuiGraphics graphics, int mouseX, int mouseY, CallbackInfo callback) {
      if (CreativeTabLayout.applies(selectedTab)) {
         Slot hovered = ((CreativeModeInventoryScreen)this).getSlotUnderMouse();
         int var10003 = hovered == null ? -1 : hovered.index;
         CreativeTabLayout.drawLabel(graphics, Minecraft.getInstance().font, this.scrollOffs, var10003);
      }
   }

   private void concordDeco$arrange() {
      if (CreativeTabLayout.applies(selectedTab)) {
         ItemPickerMenu menu = (ItemPickerMenu)((CreativeModeInventoryScreen)this).getMenu();
         CreativeTabLayout.arrange(menu.items);
      }
   }
}
